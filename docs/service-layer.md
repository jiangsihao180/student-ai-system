# Service 业务层说明

该模块对应任务分工中的 **C：Service 业务层**，位于 `com.campus.study.service` 及其子包中。
严格沿用 A 层的实体类与 B 层的 Repository 接口，不修改 `pom.xml` 和现有数据层代码。

## 包结构与核心类

| 包名 | 类 / 接口 | 职责 |
| --- | --- | --- |
| `com.campus.study.exception` | `BusinessException`、`ResourceNotFoundException` | 统一业务异常与资源不存在异常，供 Controller 全局异常处理 |
| `com.campus.study.service` | `StudentService`、`TeacherService`、`ClassInfoService`、`CourseService`、`StudentCourseService` | 5 个核心业务接口，封装增删改查、多条件筛选、分页与业务校验 |
| `com.campus.study.service` | `StudyRagContextService` | AI/RAG 业务数据检索上下文服务，为后续 Spring AI + Ollama (Qwen) 提供真实业务数据上下文 |
| `com.campus.study.service.impl` | `*ServiceImpl` | 对应业务实现类，使用 `@Transactional` 管理事务 |
| `com.campus.study.service.dto` | `CourseScoreStats`、`StudentAcademicSummary` | 课程成绩统计与学生学业汇总 DTO |
| `com.campus.study.service.util` | `ServiceUtils` | 统一字符串去空白、非空校验与分页参数边界控制 |

## 核心业务规则

- **唯一性校验**：新增或修改学号（`studentNo`）、工号（`teacherNo`）、班级名（`className`）、课程号（`courseNo`）时自动校验重复；选课校验 `(studentId, courseId, semester)` 联合唯一，防止重复选课。
- **关联存在性与删除保护**：设置 `classId`、`advisorId`、`teacherId`、`studentId`、`courseId` 时校验目标记录存在；删除班级/教师/课程/学生前检查是否仍被引用，避免产生孤立数据。
- **成绩与参数校验**：课程学分、学时不可为负数；成绩范围为 `0 ~ 100`，首次录入成绩时若状态仍为“已选”，自动更新为“已出分”。
- **查询与分页规范**：筛选参数自动去除首尾空白，空字符串转为 `null`（不参与过滤）；分页 `page` 最小为 0，`size` 限制在 `[1, 100]`。

## Controller 层（D）调用示例

```java
// 1. 分页多条件筛选学生（带班级名称）
Page<StudentRepository.StudentClassView> page = studentService.searchStudentsWithClass(
        keyword, gender, major, grade, classId, status, 0, 10);

// 2. 学生选课与成绩统计
studentCourseService.enroll(studentId, courseId, "2025-2026-1");
CourseScoreStats stats = studentCourseService.getCourseScoreStats(courseId, "2025-2026-1");

// 3. 获取 AI/RAG 业务上下文（注入 Spring AI Prompt）
String ragContext = studyRagContextService.buildContextForQuery(userQuestion, 10);
```

## 单元测试

测试类位于 `src/test/java/com/campus/study/service/`（使用 Mockito，不依赖本地 MySQL 即可运行）：
- `StudentServiceImplTest`
- `TeacherAndClassAndCourseServiceTest`
- `StudentCourseServiceImplTest`
