package com.campus.study.controller;

import com.campus.study.entity.Student;
import com.campus.study.entity.Teacher;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.service.ClassInfoService;
import com.campus.study.service.CourseService;
import com.campus.study.service.StudentCourseService;
import com.campus.study.service.StudentService;
import com.campus.study.service.TeacherService;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller 层接口测试。
 * <p>
 * 使用 {@code @WebMvcTest} 只启动 Web 层（Controller + 全局异常处理器），
 * Service 用 Mockito 打桩，因此不依赖 MySQL 与真实业务数据，可单独快速运行。
 * 覆盖三类关注点：
 * <ul>
 *   <li>接口路径、参数接收与统一响应体结构是否正确</li>
 *   <li>筛选条件、分页参数是否按原样传给 Service</li>
 *   <li>业务异常与参数异常是否被全局异常处理器转换成对应状态码</li>
 * </ul>
 */
@WebMvcTest(controllers = {
        StudentController.class,
        TeacherController.class,
        ClassInfoController.class,
        CourseController.class,
        StudentCourseController.class
})
class ControllerLayerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private TeacherService teacherService;

    @MockBean
    private ClassInfoService classInfoService;

    @MockBean
    private CourseService courseService;

    @MockBean
    private StudentCourseService studentCourseService;

    // ------------------------------------------------------------------
    // 学生接口
    // ------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/students：不传条件时按默认分页查询，返回统一响应体")
    void listStudentsWithDefaultPaging() throws Exception {
        given(studentService.searchStudentsWithClass(null, null, null, null, null, null, 0, 10))
                .willReturn(emptyPage());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("ok"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @DisplayName("GET /api/students：关键字与页码原样传给 Service")
    void listStudentsPassesConditionsToService() throws Exception {
        given(studentService.searchStudentsWithClass("张", "男", "计算机类", "2024", 3L, "在读", 1, 20))
                .willReturn(emptyPage());

        mockMvc.perform(get("/api/students")
                        .param("keyword", "张")
                        .param("gender", "男")
                        .param("major", "计算机类")
                        .param("grade", "2024")
                        .param("classId", "3")
                        .param("status", "在读")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(studentService).searchStudentsWithClass("张", "男", "计算机类", "2024", 3L, "在读", 1, 20);
    }

    @Test
    @DisplayName("GET /api/students/{id}：存在时返回学生档案")
    void getStudentById() throws Exception {
        Student student = new Student();
        student.setId(1L);
        student.setStudentNo("2024001");
        student.setName("张三");
        given(studentService.getById(1L)).willReturn(student);

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentNo").value("2024001"))
                .andExpect(jsonPath("$.data.name").value("张三"));
    }

    @Test
    @DisplayName("GET /api/students/{id}：不存在时由异常处理器返回 404")
    void getStudentByIdNotFound() throws Exception {
        given(studentService.getById(99L))
                .willThrow(ResourceNotFoundException.of("学生", 99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("学生不存在：99"));
    }

    @Test
    @DisplayName("POST /api/students：学号重复等业务异常返回 400")
    void createStudentWithDuplicatedStudentNo() throws Exception {
        given(studentService.createStudent(any(Student.class)))
                .willThrow(new BusinessException("学号已存在：2024001"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"2024001\",\"name\":\"张三\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("学号已存在：2024001"));
    }

    @Test
    @DisplayName("DELETE /api/students/{id}：删除成功后返回空数据")
    void deleteStudent() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    @DisplayName("GET /api/students/{id}/summary：返回学业汇总 DTO")
    void getStudentAcademicSummary() throws Exception {
        given(studentCourseService.getStudentAcademicSummary(1L))
                .willReturn(StudentAcademicSummary.builder()
                        .studentId(1L).studentNo("2024001").studentName("张三")
                        .totalCourseCount(5).passedCourseCount(4)
                        .totalCreditsEarned(12.5).averageScore(78.4).build());

        mockMvc.perform(get("/api/students/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCourseCount").value(5))
                .andExpect(jsonPath("$.data.totalCreditsEarned").value(12.5));
    }

    @Test
    @DisplayName("GET /api/students/abc：路径变量类型不匹配返回 400，不进入 Service")
    void getStudentWithInvalidId() throws Exception {
        mockMvc.perform(get("/api/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数格式错误：id 的取值不合法"));

        verify(studentService, never()).getById(any());
    }

    // ------------------------------------------------------------------
    // 教师 / 班级 / 课程接口
    // ------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/teachers：返回教师分页数据")
    void listTeachers() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setTeacherNo("T001");
        teacher.setName("李老师");
        teacher.setTitle("副教授");
        Page<Teacher> page = new PageImpl<>(List.of(teacher), PageRequest.of(0, 10), 1);
        given(teacherService.searchTeachers(null, null, null, 0, 10)).willReturn(page);

        mockMvc.perform(get("/api/teachers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].teacherNo").value("T001"))
                .andExpect(jsonPath("$.data.content[0].title").value("副教授"));
    }

    @Test
    @DisplayName("GET /api/classes：返回班级分页数据（含班主任姓名）")
    void listClasses() throws Exception {
        given(classInfoService.searchClassesWithAdvisor("计算机", null, null, 0, 10))
                .willReturn(emptyPage());

        mockMvc.perform(get("/api/classes").param("keyword", "计算机"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPages").value(0))
                .andExpect(jsonPath("$.data.hasNext").value(false));

        verify(classInfoService).searchClassesWithAdvisor("计算机", null, null, 0, 10);
    }

    @Test
    @DisplayName("GET /api/courses/{id}/stats：返回课程成绩统计")
    void getCourseScoreStats() throws Exception {
        given(studentCourseService.getCourseScoreStats(2L, "2025-2026-1"))
                .willReturn(CourseScoreStats.builder()
                        .courseId(2L).courseNo("CS101").courseName("数据结构")
                        .semester("2025-2026-1").totalCount(40).gradedCount(38).passCount(35)
                        .passRate(0.921).averageScore(76.5).maxScore(98.0).minScore(41.0).build());

        mockMvc.perform(get("/api/courses/2/stats").param("semester", "2025-2026-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.courseNo").value("CS101"))
                .andExpect(jsonPath("$.data.totalCount").value(40))
                .andExpect(jsonPath("$.data.passRate").value(0.921));
    }

    // ------------------------------------------------------------------
    // 选课与成绩接口
    // ------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/student-courses/details：返回选课明细列表")
    void listEnrollmentDetails() throws Exception {
        given(studentCourseService.searchDetails(1L, null, null, null, null))
                .willReturn(List.of(sampleDetailView()));

        mockMvc.perform(get("/api/student-courses/details").param("studentId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].studentName").value("张三"))
                .andExpect(jsonPath("$.data[0].courseName").value("数据结构"))
                .andExpect(jsonPath("$.data[0].score").value(88.0));
    }

    @Test
    @DisplayName("POST /api/student-courses：缺少 semester 参数返回 400")
    void enrollWithoutSemester() throws Exception {
        mockMvc.perform(post("/api/student-courses")
                        .param("studentId", "1")
                        .param("courseId", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("缺少必要参数：semester"));

        verify(studentCourseService, never()).enroll(any(), any(), any());
    }

    @Test
    @DisplayName("POST /api/student-courses：选课成功后返回选课记录")
    void enrollSuccess() throws Exception {
        com.campus.study.entity.StudentCourse record = new com.campus.study.entity.StudentCourse();
        record.setId(7L);
        record.setStudentId(1L);
        record.setCourseId(2L);
        record.setSemester("2025-2026-1");
        record.setStatus("已选");
        given(studentCourseService.enroll(1L, 2L, "2025-2026-1")).willReturn(record);

        mockMvc.perform(post("/api/student-courses")
                        .param("studentId", "1")
                        .param("courseId", "2")
                        .param("semester", "2025-2026-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("已选"));
    }

    @Test
    @DisplayName("PUT /api/student-courses/{id}/score：成绩超出范围返回 400")
    void updateScoreOutOfRange() throws Exception {
        given(studentCourseService.updateScore(eq(7L), eq(120.0), isNull()))
                .willThrow(new BusinessException("成绩必须在 0 ~ 100 之间"));

        mockMvc.perform(put("/api/student-courses/7/score").param("score", "120"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("成绩必须在 0 ~ 100 之间"));
    }

    @Test
    @DisplayName("PUT /api/student-courses/{id}/score：成绩合法时返回更新后的记录")
    void updateScoreSuccess() throws Exception {
        com.campus.study.entity.StudentCourse record = new com.campus.study.entity.StudentCourse();
        record.setId(7L);
        record.setScore(88.0);
        record.setStatus("已出分");
        given(studentCourseService.updateScore(7L, 88.0, "已出分")).willReturn(record);

        mockMvc.perform(put("/api/student-courses/7/score")
                        .param("score", "88")
                        .param("status", "已出分"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(88.0))
                .andExpect(jsonPath("$.data.status").value("已出分"));
    }

    @Test
    @DisplayName("DELETE /api/student-courses/by-key：按学生 + 课程 + 学期退课")
    void dropCourseByKey() throws Exception {
        mockMvc.perform(delete("/api/student-courses/by-key")
                        .param("studentId", "1")
                        .param("courseId", "2")
                        .param("semester", "2025-2026-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(studentCourseService).dropCourse(1L, 2L, "2025-2026-1");
    }

    @Test
    @DisplayName("未预期异常：返回 500 且不暴露内部堆栈信息")
    void unexpectedExceptionReturnsInternalError() throws Exception {
        given(studentService.listAll()).willThrow(new IllegalStateException("数据库连接中断"));

        mockMvc.perform(get("/api/students/all"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("服务器内部错误，请稍后再试"));
    }

    // ------------------------------------------------------------------
    // 测试辅助方法
    // ------------------------------------------------------------------

    /**
     * 构造一个空的分页结果，避免依赖具体数据库数据。
     */
    private <T> Page<T> emptyPage() {
        return new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
    }

    /**
     * 构造一条选课明细投影视图。
     * <p>
     * 投影视图是 Repository 里的接口，没有实现类，这里用匿名实现类构造测试数据，
     * 序列化时行为与真实 JPQL 投影结果一致。
     */
    private StudentCourseDetailView sampleDetailView() {
        return new StudentCourseDetailView() {
            public Long getId() { return 7L; }
            public Long getStudentId() { return 1L; }
            public String getStudentNo() { return "2024001"; }
            public String getStudentName() { return "张三"; }
            public String getStudentMajor() { return "计算机类"; }
            public String getStudentGrade() { return "2024"; }
            public Long getCourseId() { return 2L; }
            public String getCourseNo() { return "CS101"; }
            public String getCourseName() { return "数据结构"; }
            public Double getCredit() { return 3.0; }
            public Integer getHours() { return 48; }
            public String getCourseType() { return "必修"; }
            public String getSemester() { return "2025-2026-1"; }
            public Double getScore() { return 88.0; }
            public String getStatus() { return "已出分"; }
            public String getTeacherName() { return "李老师"; }
        };
    }
}
