package com.campus.study.service;

import com.campus.study.entity.Course;
import com.campus.study.repository.CourseRepository.CourseTeacherView;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 课程业务层接口，封装课程管理、授课教师校验及多条件筛选逻辑。
 */
public interface CourseService {

    /**
     * 新增课程（校验课程编号唯一性、学分学时合法性及授课教师存在性）。
     */
    Course createCourse(Course course);

    /**
     * 更新课程信息。
     */
    Course updateCourse(Long id, Course updated);

    /**
     * 删除课程（若已有学生选课记录，则拒绝删除）。
     */
    void deleteCourse(Long id);

    /**
     * 按主键查询课程。
     */
    Course getById(Long id);

    /**
     * 按课程编号精确查询课程。
     */
    Course getByCourseNo(String courseNo);

    /**
     * 查询全部课程列表。
     */
    List<Course> listAll();

    /**
     * 按关键字、课程类型、学期、授课教师组合筛选课程（分页）。
     */
    Page<Course> searchCourses(String keyword, String type, String semester, Long teacherId, int page, int size);

    /**
     * 按关键字、课程类型、学期、授课教师组合筛选课程（分页，附带授课教师信息视图）。
     */
    Page<CourseTeacherView> searchCoursesWithTeacher(String keyword, String type, String semester, Long teacherId, int page, int size);

    /**
     * 查询指定教师开设的课程列表。
     */
    List<Course> listByTeacherId(Long teacherId);

    /**
     * 查询指定学期的课程列表。
     */
    List<Course> listBySemester(String semester);

    /**
     * 按课程类型（如必修/选修）查询课程列表。
     */
    List<Course> listByType(String type);
}
