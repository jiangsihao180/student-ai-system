package com.campus.study.service;

import com.campus.study.entity.StudentCourse;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;

import java.util.List;

/**
 * 选课与成绩业务层接口，封装选课唯一性校验、成绩录入与校验、退课、联表明细筛选与成绩统计。
 */
public interface StudentCourseService {

    /**
     * 学生选课（校验学生与课程存在性，防止同一学期重复选同一门课）。
     */
    StudentCourse enroll(Long studentId, Long courseId, String semester);

    /**
     * 录入或更新课程成绩及状态（校验成绩范围 0~100）。
     */
    StudentCourse updateScore(Long id, Double score, String status);

    /**
     * 按选课记录 ID 退课。
     */
    void dropCourse(Long id);

    /**
     * 按“学生 + 课程 + 学期”唯一键退课。
     */
    void dropCourse(Long studentId, Long courseId, String semester);

    /**
     * 按主键查询选课记录。
     */
    StudentCourse getById(Long id);

    /**
     * 查询学生的选课记录，可选是否按学期倒序。
     */
    List<StudentCourse> listByStudentId(Long studentId, boolean orderBySemesterDesc);

    /**
     * 查询课程的选课记录，可选是否按成绩从高到低排序。
     */
    List<StudentCourse> listByCourseId(Long courseId, boolean orderByScoreDesc);

    /**
     * 查询学生在指定学期的选课记录。
     */
    List<StudentCourse> listByStudentAndSemester(Long studentId, String semester);

    /**
     * 查询课程在指定学期的选课记录。
     */
    List<StudentCourse> listByCourseAndSemester(Long courseId, String semester);

    /**
     * 多条件组合查询选课与成绩明细（包含学生、课程、授课教师信息）。
     */
    List<StudentCourseDetailView> searchDetails(Long studentId, Long courseId, String semester,
                                                String studentKeyword, String courseKeyword);

    /**
     * 统计某门课程的成绩分布（选课人数、已出分人数、及格率、平均分、最高分、最低分）。
     */
    CourseScoreStats getCourseScoreStats(Long courseId, String semester);

    /**
     * 汇总某位学生的学业情况（选课门数、已及格门数、累计学分、平均分）。
     */
    StudentAcademicSummary getStudentAcademicSummary(Long studentId);
}
