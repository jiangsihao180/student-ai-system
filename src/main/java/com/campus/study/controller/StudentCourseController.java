package com.campus.study.controller;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.entity.StudentCourse;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 选课与成绩接口控制层，对外提供选课、成绩录入、退课、明细查询与成绩统计接口。
 * <p>
 * 路径约定：统一前缀 {@code /api/student-courses}；选课防重、(studentId, courseId, semester)
 * 联合唯一校验、成绩 0~100 范围校验均由 {@link StudentCourseService} 完成。
 */
@RestController
@RequestMapping("/api/student-courses")
public class StudentCourseController {

    private final StudentCourseService studentCourseService;

    public StudentCourseController(StudentCourseService studentCourseService) {
        this.studentCourseService = studentCourseService;
    }

    /**
     * 查询选课与成绩明细（学生 + 课程 + 授课教师），支持多条件组合筛选。
     * <p>
     * 传 studentId / courseId 时按主键精确过滤；studentKeyword、courseKeyword 为模糊匹配，
     * 参数为空或空串表示该条件不过滤。
     *
     * @param studentId      学生 ID，可不传
     * @param courseId       课程 ID，可不传
     * @param semester       学期，可不传
     * @param studentKeyword 学生关键字（学号/姓名），可不传
     * @param courseKeyword  课程关键字（课程编号/课程名称），可不传
     */
    @GetMapping("/details")
    public ApiResponse<List<StudentCourseDetailView>> details(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String studentKeyword,
            @RequestParam(required = false) String courseKeyword) {

        return ApiResponse.success(studentCourseService.searchDetails(
                studentId, courseId, semester, studentKeyword, courseKeyword));
    }

    /**
     * 按选课记录 ID 查询单条明细。
     */
    @GetMapping("/{id}")
    public ApiResponse<StudentCourse> getById(@PathVariable Long id) {
        return ApiResponse.success(studentCourseService.getById(id));
    }

    /**
     * 查询某位学生的全部选课记录。
     *
     * @param orderBySemesterDesc 是否按学期倒序（最新学期在前），默认 true
     */
    @GetMapping("/by-student/{studentId}")
    public ApiResponse<List<StudentCourse>> listByStudent(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "true") boolean orderBySemesterDesc) {

        return ApiResponse.success(studentCourseService.listByStudentId(studentId, orderBySemesterDesc));
    }

    /**
     * 查询某位学生在指定学期的选课记录。
     */
    @GetMapping("/by-student/{studentId}/semester/{semester}")
    public ApiResponse<List<StudentCourse>> listByStudentAndSemester(
            @PathVariable Long studentId,
            @PathVariable String semester) {

        return ApiResponse.success(studentCourseService.listByStudentAndSemester(studentId, semester));
    }

    /**
     * 查询某门课程在指定学期的选课记录。
     */
    @GetMapping("/by-course/{courseId}/semester/{semester}")
    public ApiResponse<List<StudentCourse>> listByCourseAndSemester(
            @PathVariable Long courseId,
            @PathVariable String semester) {

        return ApiResponse.success(studentCourseService.listByCourseAndSemester(courseId, semester));
    }

    /**
     * 学生选课。
     *
     * @param studentId 学生 ID
     * @param courseId  课程 ID
     * @param semester  学期，如 2025-2026-1
     */
    @PostMapping
    public ApiResponse<StudentCourse> enroll(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam String semester) {

        return ApiResponse.success(studentCourseService.enroll(studentId, courseId, semester));
    }

    /**
     * 录入或更新成绩。
     *
     * @param id     选课记录 ID
     * @param score  成绩，范围 0~100，超出范围由 Service 返回 400
     * @param status 成绩状态，可不传；不传时由 Service 按规则维护（首次出分自动转为“已出分”）
     */
    @PutMapping("/{id}/score")
    public ApiResponse<StudentCourse> updateScore(
            @PathVariable Long id,
            @RequestParam Double score,
            @RequestParam(required = false) String status) {

        return ApiResponse.success(studentCourseService.updateScore(id, score, status));
    }

    /**
     * 按选课记录 ID 退课。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> dropCourse(@PathVariable Long id) {
        studentCourseService.dropCourse(id);
        return ApiResponse.success();
    }

    /**
     * 按“学生 + 课程 + 学期”唯一键退课。
     */
    @DeleteMapping("/by-key")
    public ApiResponse<Void> dropCourseByKey(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam String semester) {

        studentCourseService.dropCourse(studentId, courseId, semester);
        return ApiResponse.success();
    }

    /**
     * 课程成绩统计（选课人次、已出分人数、及格率、平均分、最高/最低分）。
     *
     * @param courseId 课程 ID
     * @param semester 学期，可不传；不传表示统计全部学期
     */
    @GetMapping("/course-stats/{courseId}")
    public ApiResponse<CourseScoreStats> courseStats(
            @PathVariable Long courseId,
            @RequestParam(required = false) String semester) {

        return ApiResponse.success(studentCourseService.getCourseScoreStats(courseId, semester));
    }

    /**
     * 学生学业汇总（选课门数、已及格门数、累计学分、平均分）。
     */
    @GetMapping("/student-summary/{studentId}")
    public ApiResponse<StudentAcademicSummary> studentSummary(@PathVariable Long studentId) {
        return ApiResponse.success(studentCourseService.getStudentAcademicSummary(studentId));
    }
}
