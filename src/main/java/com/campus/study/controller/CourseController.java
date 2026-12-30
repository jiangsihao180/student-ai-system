package com.campus.study.controller;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.controller.common.PageResult;
import com.campus.study.entity.Course;
import com.campus.study.entity.StudentCourse;
import com.campus.study.repository.CourseRepository.CourseTeacherView;
import com.campus.study.service.CourseService;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.dto.CourseScoreStats;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 课程接口控制层，对外提供课程信息的查询、维护与成绩统计接口，供课程列表页调用。
 * <p>
 * 路径约定：统一前缀 {@code /api/courses}；课程编号唯一性、学分学时非负、
 * 授课教师存在性以及已选课时的删除保护均由 {@link CourseService} 完成。
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final StudentCourseService studentCourseService;

    public CourseController(CourseService courseService, StudentCourseService studentCourseService) {
        this.courseService = courseService;
        this.studentCourseService = studentCourseService;
    }

    /**
     * 按关键字、课程类型、学期、授课教师组合筛选课程列表（分页），附带授课教师信息。
     */
    @GetMapping
    public ApiResponse<PageResult<CourseTeacherView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.success(PageResult.of(
                courseService.searchCoursesWithTeacher(keyword, type, semester, teacherId, page, size)));
    }

    /**
     * 查询全部课程（不分页），用于选课页的下拉选择。
     */
    @GetMapping("/all")
    public ApiResponse<List<Course>> listAll() {
        return ApiResponse.success(courseService.listAll());
    }

    /**
     * 按主键查询课程。
     */
    @GetMapping("/{id}")
    public ApiResponse<Course> getById(@PathVariable Long id) {
        return ApiResponse.success(courseService.getById(id));
    }

    /**
     * 按课程编号精确查询课程。
     */
    @GetMapping("/by-no/{courseNo}")
    public ApiResponse<Course> getByCourseNo(@PathVariable String courseNo) {
        return ApiResponse.success(courseService.getByCourseNo(courseNo));
    }

    /**
     * 按学期查询课程列表。
     */
    @GetMapping("/by-semester/{semester}")
    public ApiResponse<List<Course>> listBySemester(@PathVariable String semester) {
        return ApiResponse.success(courseService.listBySemester(semester));
    }

    /**
     * 按课程类型（必修/选修）查询课程列表。
     */
    @GetMapping("/by-type/{type}")
    public ApiResponse<List<Course>> listByType(@PathVariable String type) {
        return ApiResponse.success(courseService.listByType(type));
    }

    /**
     * 某门课程的选课记录列表；orderByScoreDesc=true 时按成绩从高到低排列（成绩排行）。
     */
    @GetMapping("/{id}/enrollments")
    public ApiResponse<List<StudentCourse>> listEnrollments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean orderByScoreDesc) {

        return ApiResponse.success(studentCourseService.listByCourseId(id, orderByScoreDesc));
    }

    /**
     * 某门课程的成绩统计（选课人次、已出分人数、及格率、平均分、最高/最低分）。
     *
     * @param semester 学期，可不传；不传表示统计该课程全部学期
     */
    @GetMapping("/{id}/stats")
    public ApiResponse<CourseScoreStats> scoreStats(
            @PathVariable Long id,
            @RequestParam(required = false) String semester) {

        return ApiResponse.success(studentCourseService.getCourseScoreStats(id, semester));
    }

    /**
     * 新增课程。
     */
    @PostMapping
    public ApiResponse<Course> create(@RequestBody Course course) {
        return ApiResponse.success(courseService.createCourse(course));
    }

    /**
     * 修改课程信息。
     */
    @PutMapping("/{id}")
    public ApiResponse<Course> update(@PathVariable Long id, @RequestBody Course course) {
        return ApiResponse.success(courseService.updateCourse(id, course));
    }

    /**
     * 删除课程；已有学生选课时由 Service 拒绝删除并返回 400。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ApiResponse.success();
    }
}
