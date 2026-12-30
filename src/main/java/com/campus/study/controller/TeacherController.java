package com.campus.study.controller;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.controller.common.PageResult;
import com.campus.study.entity.Course;
import com.campus.study.entity.Teacher;
import com.campus.study.service.CourseService;
import com.campus.study.service.TeacherService;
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
 * 教师接口控制层，对外提供教师信息的查询与维护接口，供教师列表页调用。
 * <p>
 * 路径约定：统一前缀 {@code /api/teachers}；工号唯一性、删除保护（仍授课或任班主任）
 * 等校验由 {@link TeacherService} 完成。
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;
    private final CourseService courseService;

    public TeacherController(TeacherService teacherService, CourseService courseService) {
        this.teacherService = teacherService;
        this.courseService = courseService;
    }

    /**
     * 按关键字（工号/姓名/职称/学院）、职称、学院组合筛选教师列表（分页）。
     */
    @GetMapping
    public ApiResponse<PageResult<Teacher>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String college,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.success(PageResult.of(
                teacherService.searchTeachers(keyword, title, college, page, size)));
    }

    /**
     * 查询全部教师（不分页）。
     */
    @GetMapping("/all")
    public ApiResponse<List<Teacher>> listAll() {
        return ApiResponse.success(teacherService.listAll());
    }

    /**
     * 按主键查询教师。
     */
    @GetMapping("/{id}")
    public ApiResponse<Teacher> getById(@PathVariable Long id) {
        return ApiResponse.success(teacherService.getById(id));
    }

    /**
     * 按工号精确查询教师。
     */
    @GetMapping("/by-no/{teacherNo}")
    public ApiResponse<Teacher> getByTeacherNo(@PathVariable String teacherNo) {
        return ApiResponse.success(teacherService.getByTeacherNo(teacherNo));
    }

    /**
     * 按职称查询教师列表。
     */
    @GetMapping("/by-title/{title}")
    public ApiResponse<List<Teacher>> listByTitle(@PathVariable String title) {
        return ApiResponse.success(teacherService.listByTitle(title));
    }

    /**
     * 按学院查询教师列表。
     */
    @GetMapping("/by-college/{college}")
    public ApiResponse<List<Teacher>> listByCollege(@PathVariable String college) {
        return ApiResponse.success(teacherService.listByCollege(college));
    }

    /**
     * 查询某位教师开设（主讲）的课程列表。
     */
    @GetMapping("/{id}/courses")
    public ApiResponse<List<Course>> listCourses(@PathVariable Long id) {
        return ApiResponse.success(courseService.listByTeacherId(id));
    }

    /**
     * 新增教师。
     */
    @PostMapping
    public ApiResponse<Teacher> create(@RequestBody Teacher teacher) {
        return ApiResponse.success(teacherService.createTeacher(teacher));
    }

    /**
     * 修改教师信息。
     */
    @PutMapping("/{id}")
    public ApiResponse<Teacher> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        return ApiResponse.success(teacherService.updateTeacher(id, teacher));
    }

    /**
     * 删除教师；若仍担任课程主讲或班级班主任，由 Service 拒绝删除并返回 400。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return ApiResponse.success();
    }
}
