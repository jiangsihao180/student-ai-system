package com.campus.study.service.impl;

import com.campus.study.entity.Course;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.CourseRepository.CourseTeacherView;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.CourseService;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程业务层实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final StudentCourseRepository studentCourseRepository;

    @Override
    @Transactional
    public Course createCourse(Course course) {
        ServiceUtils.requireNonNull(course, "课程信息");
        String courseNo = ServiceUtils.requireNonBlank(course.getCourseNo(), "课程编号");
        String name = ServiceUtils.requireNonBlank(course.getName(), "课程名称");

        if (courseRepository.existsByCourseNo(courseNo)) {
            throw new BusinessException("课程编号已存在：" + courseNo);
        }
        validateCreditAndHours(course.getCredit(), course.getHours());
        validateTeacherExists(course.getTeacherId());

        course.setId(null);
        course.setCourseNo(courseNo);
        course.setName(name);
        return courseRepository.save(course);
    }

    @Override
    @Transactional
    public Course updateCourse(Long id, Course updated) {
        ServiceUtils.requireNonNull(updated, "课程信息");
        Course existing = getById(id);

        String courseNo = ServiceUtils.requireNonBlank(updated.getCourseNo(), "课程编号");
        String name = ServiceUtils.requireNonBlank(updated.getName(), "课程名称");

        if (!courseNo.equals(existing.getCourseNo()) && courseRepository.existsByCourseNo(courseNo)) {
            throw new BusinessException("课程编号已被其他课程占用：" + courseNo);
        }
        validateCreditAndHours(updated.getCredit(), updated.getHours());
        validateTeacherExists(updated.getTeacherId());

        existing.setCourseNo(courseNo);
        existing.setName(name);
        existing.setCredit(updated.getCredit());
        existing.setHours(updated.getHours());
        existing.setType(ServiceUtils.trimToNull(updated.getType()));
        existing.setTeacherId(updated.getTeacherId());
        existing.setSemester(ServiceUtils.trimToNull(updated.getSemester()));
        existing.setDescription(ServiceUtils.trimToNull(updated.getDescription()));

        return courseRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course existing = getById(id);
        if (studentCourseRepository.countByCourseId(existing.getId()) > 0) {
            throw new BusinessException("该课程已有学生选课记录，无法直接删除");
        }
        courseRepository.delete(existing);
    }

    @Override
    public Course getById(Long id) {
        ServiceUtils.requireNonNull(id, "课程ID");
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("课程", id));
    }

    @Override
    public Course getByCourseNo(String courseNo) {
        String normalized = ServiceUtils.requireNonBlank(courseNo, "课程编号");
        return courseRepository.findByCourseNo(normalized)
                .orElseThrow(() -> ResourceNotFoundException.of("课程", normalized));
    }

    @Override
    public List<Course> listAll() {
        return courseRepository.findAll();
    }

    @Override
    public Page<Course> searchCourses(String keyword, String type, String semester, Long teacherId,
                                      int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return courseRepository.search(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(type),
                ServiceUtils.trimToNull(semester),
                teacherId,
                pageable
        );
    }

    @Override
    public Page<CourseTeacherView> searchCoursesWithTeacher(String keyword, String type, String semester,
                                                            Long teacherId, int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return courseRepository.searchWithTeacher(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(type),
                ServiceUtils.trimToNull(semester),
                teacherId,
                pageable
        );
    }

    @Override
    public List<Course> listByTeacherId(Long teacherId) {
        ServiceUtils.requireNonNull(teacherId, "教师ID");
        return courseRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Course> listBySemester(String semester) {
        return courseRepository.findBySemester(ServiceUtils.requireNonBlank(semester, "学期"));
    }

    @Override
    public List<Course> listByType(String type) {
        return courseRepository.findByType(ServiceUtils.requireNonBlank(type, "课程类型"));
    }

    private void validateTeacherExists(Long teacherId) {
        if (teacherId != null && !teacherRepository.existsById(teacherId)) {
            throw ResourceNotFoundException.of("授课教师", teacherId);
        }
    }

    private void validateCreditAndHours(Double credit, Integer hours) {
        if (credit != null && credit < 0) {
            throw new BusinessException("课程学分不能为负数");
        }
        if (hours != null && hours < 0) {
            throw new BusinessException("课程学时不能为负数");
        }
    }
}
