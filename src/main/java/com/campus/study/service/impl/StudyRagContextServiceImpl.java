package com.campus.study.service.impl;

import com.campus.study.entity.Course;
import com.campus.study.entity.Student;
import com.campus.study.entity.Teacher;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.ClassInfoRepository.ClassInfoAdvisorView;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.CourseRepository.CourseTeacherView;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.repository.StudentRepository;
import com.campus.study.repository.StudentRepository.StudentClassView;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.StudentService;
import com.campus.study.service.CourseService;
import com.campus.study.service.StudyRagContextService;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AI/RAG 业务数据检索上下文服务实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyRagContextServiceImpl implements StudyRagContextService {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassInfoRepository classInfoRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final StudentService studentService;
    private final CourseService courseService;
    private final StudentCourseService studentCourseService;

    @Override
    public String buildContextForQuery(String query, int limit) {
        String keyword = ServiceUtils.trimToNull(query);
        int safeLimit = limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);
        Pageable pageable = PageRequest.of(0, safeLimit);

        StringBuilder sb = new StringBuilder();
        sb.append("【学生信息管理查询系统 - 业务数据检索上下文】\n");
        if (keyword != null) {
            sb.append("检索关键字：").append(keyword).append("\n");
        }

        List<StudentClassView> students = studentRepository
                .searchWithClass(keyword, null, null, null, null, null, pageable)
                .getContent();
        appendStudents(sb, students);

        List<CourseTeacherView> courses = courseRepository
                .searchWithTeacher(keyword, null, null, null, pageable)
                .getContent();
        appendCourses(sb, courses);

        List<Teacher> teachers = teacherRepository
                .search(keyword, null, null, pageable)
                .getContent();
        appendTeachers(sb, teachers);

        List<ClassInfoAdvisorView> classes = classInfoRepository
                .searchWithAdvisor(keyword, null, null, pageable)
                .getContent();
        appendClasses(sb, classes);

        List<StudentCourseDetailView> studentDetails = studentCourseRepository
                .searchDetails(null, null, null, keyword, null);
        List<StudentCourseDetailView> courseDetails = keyword == null
                ? List.of()
                : studentCourseRepository.searchDetails(null, null, null, null, keyword);
        appendEnrollmentDetails(sb, studentDetails, courseDetails, safeLimit);

        return sb.toString();
    }

    @Override
    public String buildStudentContext(String studentNo) {
        Student student = studentService.getByStudentNo(studentNo);
        StudentAcademicSummary summary = studentCourseService.getStudentAcademicSummary(student.getId());
        List<StudentCourseDetailView> details = studentCourseRepository
                .searchDetails(student.getId(), null, null, null, null);

        StringBuilder sb = new StringBuilder();
        sb.append("【学生个人学业档案】\n");
        sb.append(String.format("学号：%s | 姓名：%s | 性别：%s | 专业：%s | 年级：%s | 状态：%s%n",
                student.getStudentNo(), student.getName(), nullToDash(student.getGender()),
                nullToDash(student.getMajor()), nullToDash(student.getGrade()), nullToDash(student.getStatus())));
        sb.append(String.format("学业汇总：选课 %d 门，已出分 %d 门，已及格 %d 门，累计学分 %.1f，平均分 %s%n",
                summary.getTotalCourseCount(), summary.getGradedCourseCount(), summary.getPassedCourseCount(),
                summary.getTotalCreditsEarned(), formatScore(summary.getAverageScore())));

        if (details.isEmpty()) {
            sb.append("选课明细：暂无选课记录\n");
        } else {
            sb.append("选课与成绩明细：\n");
            for (StudentCourseDetailView d : details) {
                sb.append(String.format("- [%s] %s (%s) | 学分：%.1f | 教师：%s | 成绩：%s | 状态：%s%n",
                        nullToDash(d.getSemester()), d.getCourseName(), d.getCourseNo(),
                        d.getCredit() != null ? d.getCredit() : 0.0,
                        nullToDash(d.getTeacherName()), formatScore(d.getScore()), nullToDash(d.getStatus())));
            }
        }
        return sb.toString();
    }

    @Override
    public String buildCourseContext(String courseNo, String semester) {
        Course course = courseService.getByCourseNo(courseNo);
        CourseScoreStats stats = studentCourseService.getCourseScoreStats(course.getId(), semester);

        StringBuilder sb = new StringBuilder();
        sb.append("【课程信息与成绩统计】\n");
        sb.append(String.format("课程编号：%s | 课程名称：%s | 类型：%s | 学分：%s | 学时：%s | 开课学期：%s%n",
                course.getCourseNo(), course.getName(), nullToDash(course.getType()),
                course.getCredit() != null ? course.getCredit() : "-",
                course.getHours() != null ? course.getHours() : "-",
                nullToDash(course.getSemester())));
        if (ServiceUtils.trimToNull(course.getDescription()) != null) {
            sb.append("课程简介：").append(course.getDescription()).append("\n");
        }
        sb.append(String.format("成绩统计（学期：%s）：选课 %d 人，已出分 %d 人，及格 %d 人，及格率 %.1f%%，平均分 %s，最高分 %s，最低分 %s%n",
                stats.getSemester() != null ? stats.getSemester() : "全部",
                stats.getTotalCount(), stats.getGradedCount(), stats.getPassCount(),
                stats.getPassRate() * 100.0,
                formatScore(stats.getAverageScore()),
                formatScore(stats.getMaxScore()),
                formatScore(stats.getMinScore())));
        return sb.toString();
    }

    private void appendStudents(StringBuilder sb, List<StudentClassView> students) {
        sb.append("\n[学生数据]\n");
        if (students.isEmpty()) {
            sb.append("无匹配学生记录\n");
            return;
        }
        for (StudentClassView s : students) {
            sb.append(String.format("- 学号：%s | 姓名：%s | 性别：%s | 专业：%s | 年级：%s | 班级：%s | 状态：%s%n",
                    s.getStudentNo(), s.getName(), nullToDash(s.getGender()),
                    nullToDash(s.getMajor()), nullToDash(s.getGrade()),
                    nullToDash(s.getClassName()), nullToDash(s.getStatus())));
        }
    }

    private void appendCourses(StringBuilder sb, List<CourseTeacherView> courses) {
        sb.append("\n[课程数据]\n");
        if (courses.isEmpty()) {
            sb.append("无匹配课程记录\n");
            return;
        }
        for (CourseTeacherView c : courses) {
            sb.append(String.format("- 课程号：%s | 名称：%s | 类型：%s | 学分：%s | 学期：%s | 授课教师：%s（%s）%n",
                    c.getCourseNo(), c.getName(), nullToDash(c.getType()),
                    c.getCredit() != null ? c.getCredit() : "-",
                    nullToDash(c.getSemester()),
                    nullToDash(c.getTeacherName()), nullToDash(c.getTeacherCollege())));
        }
    }

    private void appendTeachers(StringBuilder sb, List<Teacher> teachers) {
        sb.append("\n[教师数据]\n");
        if (teachers.isEmpty()) {
            sb.append("无匹配教师记录\n");
            return;
        }
        for (Teacher t : teachers) {
            sb.append(String.format("- 工号：%s | 姓名：%s | 职称：%s | 学院：%s%n",
                    t.getTeacherNo(), t.getName(), nullToDash(t.getTitle()), nullToDash(t.getCollege())));
        }
    }

    private void appendClasses(StringBuilder sb, List<ClassInfoAdvisorView> classes) {
        sb.append("\n[班级数据]\n");
        if (classes.isEmpty()) {
            sb.append("无匹配班级记录\n");
            return;
        }
        for (ClassInfoAdvisorView ci : classes) {
            sb.append(String.format("- 班级：%s | 专业：%s | 年级：%s | 班主任：%s%n",
                    ci.getClassName(), nullToDash(ci.getMajor()),
                    nullToDash(ci.getGrade()), nullToDash(ci.getAdvisorName())));
        }
    }

    private void appendEnrollmentDetails(StringBuilder sb,
                                         List<StudentCourseDetailView> studentDetails,
                                         List<StudentCourseDetailView> courseDetails,
                                         int limit) {
        sb.append("\n[选课与成绩明细]\n");
        List<StudentCourseDetailView> merged = new java.util.ArrayList<>(studentDetails);
        for (StudentCourseDetailView d : courseDetails) {
            boolean exists = merged.stream().anyMatch(item -> item.getId().equals(d.getId()));
            if (!exists) {
                merged.add(d);
            }
        }
        if (merged.isEmpty()) {
            sb.append("无匹配选课成绩记录\n");
            return;
        }
        merged.stream().limit(limit).forEach(d ->
                sb.append(String.format("- [%s] %s(%s) 选修 %s(%s) | 教师：%s | 成绩：%s | 状态：%s%n",
                        nullToDash(d.getSemester()), d.getStudentName(), d.getStudentNo(),
                        d.getCourseName(), d.getCourseNo(), nullToDash(d.getTeacherName()),
                        formatScore(d.getScore()), nullToDash(d.getStatus()))));
    }

    private static String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private static String formatScore(Double score) {
        return score == null ? "未出分" : String.format("%.1f", score);
    }
}
