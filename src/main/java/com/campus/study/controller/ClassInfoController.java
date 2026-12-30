package com.campus.study.controller;

import com.campus.study.controller.common.ApiResponse;
import com.campus.study.controller.common.PageResult;
import com.campus.study.entity.ClassInfo;
import com.campus.study.entity.Student;
import com.campus.study.repository.ClassInfoRepository.ClassInfoAdvisorView;
import com.campus.study.service.ClassInfoService;
import com.campus.study.service.StudentService;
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
 * 班级接口控制层，对外提供班级信息的查询与维护接口，供班级列表页、学生档案页调用。
 * <p>
 * 路径约定：统一前缀 {@code /api/classes}；班级名称唯一性、班主任存在性、
 * 班内有学生时的删除保护均由 {@link ClassInfoService} 完成。
 */
@RestController
@RequestMapping("/api/classes")
public class ClassInfoController {

    private final ClassInfoService classInfoService;
    private final StudentService studentService;

    public ClassInfoController(ClassInfoService classInfoService, StudentService studentService) {
        this.classInfoService = classInfoService;
        this.studentService = studentService;
    }

    /**
     * 按关键字、专业、年级组合筛选班级列表（分页），附带班主任姓名。
     */
    @GetMapping
    public ApiResponse<PageResult<ClassInfoAdvisorView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String grade,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.success(PageResult.of(
                classInfoService.searchClassesWithAdvisor(keyword, major, grade, page, size)));
    }

    /**
     * 查询全部班级（不分页）。
     */
    @GetMapping("/all")
    public ApiResponse<List<ClassInfo>> listAll() {
        return ApiResponse.success(classInfoService.listAll());
    }

    /**
     * 按主键查询班级。
     */
    @GetMapping("/{id}")
    public ApiResponse<ClassInfo> getById(@PathVariable Long id) {
        return ApiResponse.success(classInfoService.getById(id));
    }

    /**
     * 按班级名称精确查询班级。
     */
    @GetMapping("/by-name/{className}")
    public ApiResponse<ClassInfo> getByClassName(@PathVariable String className) {
        return ApiResponse.success(classInfoService.getByClassName(className));
    }

    /**
     * 按专业查询班级列表。
     */
    @GetMapping("/by-major/{major}")
    public ApiResponse<List<ClassInfo>> listByMajor(@PathVariable String major) {
        return ApiResponse.success(classInfoService.listByMajor(major));
    }

    /**
     * 按年级查询班级列表。
     */
    @GetMapping("/by-grade/{grade}")
    public ApiResponse<List<ClassInfo>> listByGrade(@PathVariable String grade) {
        return ApiResponse.success(classInfoService.listByGrade(grade));
    }

    /**
     * 查询某位教师担任班主任的全部班级。
     */
    @GetMapping("/by-advisor/{advisorId}")
    public ApiResponse<List<ClassInfo>> listByAdvisorId(@PathVariable Long advisorId) {
        return ApiResponse.success(classInfoService.listByAdvisorId(advisorId));
    }

    /**
     * 查询某个班级下的全部学生。
     */
    @GetMapping("/{id}/students")
    public ApiResponse<List<Student>> listStudents(@PathVariable Long id) {
        return ApiResponse.success(studentService.listByClassId(id));
    }

    /**
     * 新增班级。
     */
    @PostMapping
    public ApiResponse<ClassInfo> create(@RequestBody ClassInfo classInfo) {
        return ApiResponse.success(classInfoService.createClass(classInfo));
    }

    /**
     * 修改班级信息。
     */
    @PutMapping("/{id}")
    public ApiResponse<ClassInfo> update(@PathVariable Long id, @RequestBody ClassInfo classInfo) {
        return ApiResponse.success(classInfoService.updateClass(id, classInfo));
    }

    /**
     * 删除班级；班级内仍有学生时由 Service 拒绝删除并返回 400。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        classInfoService.deleteClass(id);
        return ApiResponse.success();
    }
}
