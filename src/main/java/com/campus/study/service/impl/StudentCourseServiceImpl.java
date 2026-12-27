package com.campus.study.service.impl;

import com.campus.study.entity.Course;
import com.campus.study.entity.Student;
import com.campus.study.entity.StudentCourse;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.repository.StudentRepository;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 选课与成绩业务层实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentCourseServiceImpl implements StudentCourseService {

    private static final double PASS_SCORE = 60.0;
    private static final String DEFAULT_ENROLL_STATUS = "已选";
    private static final String STATUS_GRADED = "已出分";

    private final StudentCourseRepository studentCourseRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public StudentCourse enroll(Long studentId, Long courseId, String semester) {
        ServiceUtils.requireNonNull(studentId, "学生ID");
        ServiceUtils.requireNonNull(courseId, "课程ID");
        String normalizedSemester = ServiceUtils.requireNonBlank(semester, "学期");

        if (!studentRepository.existsById(studentId)) {
            throw ResourceNotFoundException.of("学生", studentId);
        }
        if (!courseRepository.existsById(courseId)) {
            throw ResourceNotFoundException.of("课程", courseId);
        }
        if (studentCourseRepository.existsByStudentIdAndCourseIdAndSemester(studentId, courseId, normalizedSemester)) {
            throw new BusinessException("该学生本学期已选修该课程，请勿重复选课");
        }

        StudentCourse record = new StudentCourse();
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setSemester(normalizedSemester);
        record.setStatus(DEFAULT_ENROLL_STATUS);
        return studentCourseRepository.save(record);
    }

    @Override
    @Transactional
    public StudentCourse updateScore(Long id, Double score, String status) {
        StudentCourse existing = getById(id);
        if (score != null && (score < 0.0 || score > 100.0)) {
            throw new BusinessException("成绩必须在 0 到 100 之间");
        }

        existing.setScore(score);
        String normalizedStatus = ServiceUtils.trimToNull(status);
        if (normalizedStatus != null) {
            existing.setStatus(normalizedStatus);
        } else if (score != null && DEFAULT_ENROLL_STATUS.equals(existing.getStatus())) {
            existing.setStatus(STATUS_GRADED);
        }
        return studentCourseRepository.save(existing);
    }

    @Override
    @Transactional
    public void dropCourse(Long id) {
        StudentCourse existing = getById(id);
        studentCourseRepository.delete(existing);
    }

    @Override
    @Transactional
    public void dropCourse(Long studentId, Long courseId, String semester) {
        ServiceUtils.requireNonNull(studentId, "学生ID");
        ServiceUtils.requireNonNull(courseId, "课程ID");
        String normalizedSemester = ServiceUtils.requireNonBlank(semester, "学期");

        StudentCourse existing = studentCourseRepository
                .findByStudentIdAndCourseIdAndSemester(studentId, courseId, normalizedSemester)
                .orElseThrow(() -> new ResourceNotFoundException("未找到对应的选课记录"));
        studentCourseRepository.delete(existing);
    }

    @Override
    public StudentCourse getById(Long id) {
        ServiceUtils.requireNonNull(id, "选课记录ID");
        return studentCourseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("选课记录", id));
    }

    @Override
    public List<StudentCourse> listByStudentId(Long studentId, boolean orderBySemesterDesc) {
        ServiceUtils.requireNonNull(studentId, "学生ID");
        return orderBySemesterDesc
                ? studentCourseRepository.findByStudentIdOrderBySemesterDesc(studentId)
                : studentCourseRepository.findByStudentId(studentId);
    }

    @Override
    public List<StudentCourse> listByCourseId(Long courseId, boolean orderByScoreDesc) {
        ServiceUtils.requireNonNull(courseId, "课程ID");
        return orderByScoreDesc
                ? studentCourseRepository.findByCourseIdOrderByScoreDesc(courseId)
                : studentCourseRepository.findByCourseId(courseId);
    }

    @Override
    public List<StudentCourse> listByStudentAndSemester(Long studentId, String semester) {
        ServiceUtils.requireNonNull(studentId, "学生ID");
        return studentCourseRepository.findByStudentIdAndSemester(
                studentId, ServiceUtils.requireNonBlank(semester, "学期"));
    }

    @Override
    public List<StudentCourse> listByCourseAndSemester(Long courseId, String semester) {
        ServiceUtils.requireNonNull(courseId, "课程ID");
        return studentCourseRepository.findByCourseIdAndSemester(
                courseId, ServiceUtils.requireNonBlank(semester, "学期"));
    }

    @Override
    public List<StudentCourseDetailView> searchDetails(Long studentId, Long courseId, String semester,
                                                       String studentKeyword, String courseKeyword) {
        return studentCourseRepository.searchDetails(
                studentId,
                courseId,
                ServiceUtils.trimToNull(semester),
                ServiceUtils.trimToNull(studentKeyword),
                ServiceUtils.trimToNull(courseKeyword)
        );
    }

    @Override
    public CourseScoreStats getCourseScoreStats(Long courseId, String semester) {
        ServiceUtils.requireNonNull(courseId, "课程ID");
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> ResourceNotFoundException.of("课程", courseId));

        String normalizedSemester = ServiceUtils.trimToNull(semester);
        List<StudentCourse> records = normalizedSemester == null
                ? studentCourseRepository.findByCourseId(courseId)
                : studentCourseRepository.findByCourseIdAndSemester(courseId, normalizedSemester);

        List<Double> scores = records.stream()
                .map(StudentCourse::getScore)
                .filter(Objects::nonNull)
                .toList();

        long passCount = scores.stream().filter(s -> s >= PASS_SCORE).count();
        double passRate = scores.isEmpty() ? 0.0 : (double) passCount / scores.size();
        Double averageScore = studentCourseRepository.findAverageScore(courseId, normalizedSemester);
        Double maxScore = scores.stream().max(Double::compareTo).orElse(null);
        Double minScore = scores.stream().min(Double::compareTo).orElse(null);

        return CourseScoreStats.builder()
                .courseId(course.getId())
                .courseNo(course.getCourseNo())
                .courseName(course.getName())
                .semester(normalizedSemester)
                .totalCount(records.size())
                .gradedCount(scores.size())
                .passCount(passCount)
                .passRate(passRate)
                .averageScore(averageScore)
                .maxScore(maxScore)
                .minScore(minScore)
                .build();
    }

    @Override
    public StudentAcademicSummary getStudentAcademicSummary(Long studentId) {
        ServiceUtils.requireNonNull(studentId, "学生ID");
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> ResourceNotFoundException.of("学生", studentId));

        List<StudentCourseDetailView> details = studentCourseRepository
                .searchDetails(studentId, null, null, null, null);

        long gradedCount = 0;
        long passedCount = 0;
        double totalCreditsEarned = 0.0;
        double scoreSum = 0.0;

        for (StudentCourseDetailView detail : details) {
            Double score = detail.getScore();
            if (score != null) {
                gradedCount++;
                scoreSum += score;
                if (score >= PASS_SCORE) {
                    passedCount++;
                    if (detail.getCredit() != null) {
                        totalCreditsEarned += detail.getCredit();
                    }
                }
            }
        }

        Double averageScore = gradedCount == 0 ? null : scoreSum / gradedCount;

        return StudentAcademicSummary.builder()
                .studentId(student.getId())
                .studentNo(student.getStudentNo())
                .studentName(student.getName())
                .major(student.getMajor())
                .grade(student.getGrade())
                .totalCourseCount(details.size())
                .gradedCourseCount(gradedCount)
                .passedCourseCount(passedCount)
                .totalCreditsEarned(totalCreditsEarned)
                .averageScore(averageScore)
                .build();
    }
}
