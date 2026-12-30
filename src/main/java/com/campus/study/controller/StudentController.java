package com.campus.study.controller;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.controller.common.PageResult;
import com.campus.study.entity.Student;
import com.campus.study.repository.StudentRepository.StudentClassView;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.StudentService;
import com.campus.study.service.dto.StudentAcademicSummary;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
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
 * 学生接口控制层，对外提供学生信息的查询、新增、修改、删除接口，供页面展示调用。
 * <p>
 * 路径约定：统一前缀 {@code /api/students}；所有接口返回 {@link ApiResponse} 结构，
 * 分页接口的 data 为 {@link PageResult}。业务校验（学号唯一、班级存在、删除保护等）
 * 全部由 {@link StudentService} 完成，Controller 只负责参数接收与结果包装。
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final StudentCourseService studentCourseService;

    public StudentController(StudentService studentService, StudentCourseService studentCourseService) {
        this.studentService = studentService;
        this.studentCourseService = studentCourseService;
    }

    /**
     * 多条件组合筛选学生列表（分页），附带班级名称，供学生列表页使用。
     *
     * @param keyword 关键字，模糊匹配学号、姓名、手机号、邮箱，可不传
     * @param gender  性别，可不传
     * @param major   专业，可不传
     * @param grade   年级，可不传
     * @param classId 班级 ID，可不传
     * @param status  学籍状态，可不传
     * @param page    页码，从 0 开始，默认第 1 页
     * @param size    每页条数，默认 10，最大 100
     */
    @GetMapping
    public ApiResponse<PageResult<StudentClassView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.success(PageResult.of(
                studentService.searchStudentsWithClass(keyword, gender, major, grade, classId, status, page, size)));
    }

    /**
     * 查询全部学生（不分页），用于下拉选择等场景。
     */
    @GetMapping("/all")
    public ApiResponse<List<Student>> listAll() {
        return ApiResponse.success(studentService.listAll());
    }

    /**
     * 按学生主键查询单条学生档案。
     */
    @GetMapping("/{id}")
    public ApiResponse<Student> getById(@PathVariable Long id) {
        return ApiResponse.success(studentService.getById(id));
    }

    /**
     * 按学号精确查询学生档案。
     * <p>
     * 学号为字符串，无法与 {@code /{id}} 共用路径，因此单独放在 {@code /by-no} 下。
     */
    @GetMapping("/by-no/{studentNo}")
    public ApiResponse<Student> getByStudentNo(@PathVariable String studentNo) {
        return ApiResponse.success(studentService.getByStudentNo(studentNo));
    }

    /**
     * 新增学生。
     *
     * @param student 学生信息，JSON 请求体；status 不传时由 Service 默认设为“在读”
     */
    @PostMapping
    public ApiResponse<Student> create(@RequestBody Student student) {
        return ApiResponse.success(studentService.createStudent(student));
    }

    /**
     * 修改学生信息。
     *
     * @param id      学生主键
     * @param student 修改后的学生信息，JSON 请求体
     */
    @PutMapping("/{id}")
    public ApiResponse<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return ApiResponse.success(studentService.updateStudent(id, student));
    }

    /**
     * 删除学生；存在选课成绩记录时由 Service 拒绝删除并返回 400。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ApiResponse.success();
    }

    /**
     * 按班级查询学生列表。
     */
    @GetMapping("/by-class/{classId}")
    public ApiResponse<List<Student>> listByClassId(@PathVariable Long classId) {
        return ApiResponse.success(studentService.listByClassId(classId));
    }

    /**
     * 统计某个班级的学生人数，供班级详情页展示。
     */
    @GetMapping("/count/by-class/{classId}")
    public ApiResponse<Long> countByClassId(@PathVariable Long classId) {
        return ApiResponse.success(studentService.countByClassId(classId));
    }

    /**
     * 查询某位学生的选课与成绩明细（学生 + 课程 + 授课教师），供学生个人页使用。
     */
    @GetMapping("/{id}/courses")
    public ApiResponse<List<StudentCourseDetailView>> listCourses(@PathVariable Long id) {
        return ApiResponse.success(
                studentCourseService.searchDetails(id, null, null, null, null));
    }

    /**
     * 汇总某位学生的学业情况（选课门数、已及格门数、累计学分、平均分）。
     */
    @GetMapping("/{id}/summary")
    public ApiResponse<StudentAcademicSummary> academicSummary(@PathVariable Long id) {
        return ApiResponse.success(studentCourseService.getStudentAcademicSummary(id));
    }
}
