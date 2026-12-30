# Controller 接口层说明（D 任务）

本模块负责对外暴露 HTTP 接口，把 C 层（Service）的业务能力对接给页面展示。整体约定：

- 统一前缀 `/api`，按业务资源划分：`/api/students`、`/api/teachers`、`/api/classes`、`/api/courses`、`/api/student-courses`。
- 统一响应体 `ApiResponse`：`{ "code": 200, "message": "ok", "data": ... }`，失败时 `data` 为 `null`、`message` 为可直接展示的提示。
- 分页接口的 `data` 为 `PageResult`：`content / page / size / totalElements / totalPages / hasNext`。
- HTTP 状态码与业务 `code` 一致：200 成功、400 参数或业务校验失败、404 资源不存在、405 请求方法不支持、409 数据库约束冲突、500 未预期异常。
- 参数：分页 `page` 从 0 开始、`size` 默认 10（最大 100 由 Service 层限制）；筛选参数为空或空串表示不参与过滤。
- 业务校验（唯一性、关联存在性、删除保护、成绩范围）全部留在 Service 层，Controller 只做参数接收与结果包装，不重复写规则。

## 一、包结构

```text
com.campus.study.controller
├── StudentController          # 学生：列表筛选、档案 CRUD、按班级查询、学业汇总
├── TeacherController          # 教师：列表筛选、档案 CRUD、按职称/学院查询、所授课程
├── ClassInfoController        # 班级：列表筛选、班级 CRUD、按专业/年级/班主任查询、班内学生
├── CourseController           # 课程：列表筛选、课程 CRUD、选课记录、成绩统计
├── StudentCourseController    # 选课与成绩：选课、录入成绩、退课、明细、统计、学业汇总
├── common
│   ├── ApiResponse            # 统一响应体
│   └── PageResult             # 分页结果封装（替代直接返回 Spring Data Page）
└── advice
    └── GlobalExceptionHandler # 全局异常处理器
```

## 二、接口清单

### 学生 `/api/students`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/students` | 多条件筛选 + 关键字搜索（分页，带班级名称） |
| GET | `/api/students/all` | 全部学生（不分页） |
| GET | `/api/students/{id}` | 按主键查询 |
| GET | `/api/students/by-no/{studentNo}` | 按学号查询 |
| POST | `/api/students` | 新增学生（JSON 请求体） |
| PUT | `/api/students/{id}` | 修改学生 |
| DELETE | `/api/students/{id}` | 删除学生（有选课记录时 400） |
| GET | `/api/students/by-class/{classId}` | 按班级查询学生列表 |
| GET | `/api/students/count/by-class/{classId}` | 统计班级人数 |
| GET | `/api/students/{id}/courses` | 学生选课与成绩明细 |
| GET | `/api/students/{id}/summary` | 学生学业汇总 |

学生列表查询参数：`keyword`（学号/姓名/手机/邮箱模糊）、`gender`、`major`、`grade`、`classId`、`status`、`page`、`size`。

### 教师 `/api/teachers`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/teachers` | 关键字 + 职称 + 学院筛选（分页） |
| GET | `/api/teachers/all` | 全部教师 |
| GET | `/api/teachers/{id}` | 按主键查询 |
| GET | `/api/teachers/by-no/{teacherNo}` | 按工号查询 |
| GET | `/api/teachers/by-title/{title}` | 按职称查询 |
| GET | `/api/teachers/by-college/{college}` | 按学院查询 |
| GET | `/api/teachers/{id}/courses` | 该教师主讲的课程 |
| POST / PUT / DELETE | `/api/teachers`、`/api/teachers/{id}` | 新增 / 修改 / 删除（仍授课或任班主任时 400） |

### 班级 `/api/classes`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/classes` | 关键字 + 专业 + 年级筛选（分页，带班主任姓名） |
| GET | `/api/classes/all` | 全部班级 |
| GET | `/api/classes/{id}` | 按主键查询 |
| GET | `/api/classes/by-name/{className}` | 按班级名称查询 |
| GET | `/api/classes/by-major/{major}` | 按专业查询 |
| GET | `/api/classes/by-grade/{grade}` | 按年级查询 |
| GET | `/api/classes/by-advisor/{advisorId}` | 某教师担任班主任的班级 |
| GET | `/api/classes/{id}/students` | 班内学生列表 |
| POST / PUT / DELETE | `/api/classes`、`/api/classes/{id}` | 新增 / 修改 / 删除（班内有学生时 400） |

### 课程 `/api/courses`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/courses` | 关键字 + 类型 + 学期 + 授课教师筛选（分页，带教师信息） |
| GET | `/api/courses/all` | 全部课程 |
| GET | `/api/courses/{id}` | 按主键查询 |
| GET | `/api/courses/by-no/{courseNo}` | 按课程编号查询 |
| GET | `/api/courses/by-semester/{semester}` | 按学期查询 |
| GET | `/api/courses/by-type/{type}` | 按课程类型查询 |
| GET | `/api/courses/{id}/enrollments` | 选课记录（`orderByScoreDesc=true` 按成绩排行） |
| GET | `/api/courses/{id}/stats` | 成绩统计（可选 `semester`） |
| POST / PUT / DELETE | `/api/courses`、`/api/courses/{id}` | 新增 / 修改 / 删除（已有选课时 400） |

### 选课与成绩 `/api/student-courses`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/student-courses/details` | 选课明细（学生+课程+教师），支持 `studentId` / `courseId` / `semester` / `studentKeyword` / `courseKeyword` |
| GET | `/api/student-courses/{id}` | 按选课记录 ID 查询 |
| GET | `/api/student-courses/by-student/{studentId}` | 学生选课记录（`orderBySemesterDesc` 默认 true） |
| GET | `/api/student-courses/by-student/{studentId}/semester/{semester}` | 学生在指定学期的选课 |
| GET | `/api/student-courses/by-course/{courseId}/semester/{semester}` | 课程在指定学期的选课 |
| POST | `/api/student-courses` | 选课：`studentId` + `courseId` + `semester` |
| PUT | `/api/student-courses/{id}/score` | 录入成绩：`score`（0~100）+ 可选 `status` |
| DELETE | `/api/student-courses/{id}` | 按记录 ID 退课 |
| DELETE | `/api/student-courses/by-key` | 按学生+课程+学期退课 |
| GET | `/api/student-courses/course-stats/{courseId}` | 课程成绩统计（可选 `semester`） |
| GET | `/api/student-courses/student-summary/{studentId}` | 学生学业汇总 |

## 三、调用示例

```bash
# 学生列表：关键字 + 状态筛选，第 2 页每页 5 条
curl "http://localhost:8080/api/students?keyword=张&status=在读&page=1&size=5"

# 新增学生
curl -X POST http://localhost:8080/api/students -H "Content-Type: application/json" \
  -d '{"studentNo":"2024001","name":"张三","gender":"男","major":"计算机类","grade":"2024","classId":1}'

# 学生选课
curl -X POST "http://localhost:8080/api/student-courses?studentId=1&courseId=2&semester=2025-2026-1"

# 录入成绩
curl -X PUT "http://localhost:8080/api/student-courses/7/score?score=88"

# 课程成绩统计
curl "http://localhost:8080/api/courses/2/stats?semester=2025-2026-1"
```

成功响应：

```json
{ "code": 200, "message": "ok", "data": { "content": [], "page": 0, "size": 10, "totalElements": 0, "totalPages": 0, "hasNext": false } }
```

失败响应（学号重复）：

```json
{ "code": 400, "message": "学号已存在：2024001", "data": null }
```

## 四、页面展示

`src/main/resources/static/index.html` 是随应用一起发布的演示页面，启动后访问 `http://localhost:8080/` 即可，
不需要另起前端工程，也不需要 Node 环境。页面包含：

- 学生 / 班级 / 课程 / 教师 / 选课成绩五个标签页，分别是列表 + 条件筛选 + 分页；
- 学生行的“学业汇总”、课程行的“成绩统计”按钮，直接调用统计接口并在卡片中展示指标；
- 选课成绩页支持按课程 ID 查成绩统计、按学生 ID 查学业汇总。

页面统一用 `fetch` 调用 `/api` 接口，并按 `code !== 200` 把后端 `message` 以提示条形式展示，
与全局异常处理器的返回结构一一对应。

## 五、异常处理

`GlobalExceptionHandler` 把各类异常转换成统一响应：

| 异常 | HTTP 状态 | 说明 |
| --- | --- | --- |
| `BusinessException`（含 `ResourceNotFoundException`） | 400 / 404 | 直接展示 Service 给出的中文提示 |
| `MissingServletRequestParameterException` | 400 | “缺少必要参数：xxx” |
| `MethodArgumentTypeMismatchException` | 400 | “参数格式错误：xxx 的取值不合法” |
| `HttpMessageNotReadableException` | 400 | 请求体 JSON 格式或字段类型错误 |
| `HttpRequestMethodNotSupportedException` | 405 | 请求方法不支持 |
| `DataIntegrityViolationException` | 409 | 唯一键 / 约束冲突（并发下学号重复等） |
| 其他 `Exception` | 500 | 日志记录完整堆栈，对外只返回简要提示 |

## 六、测试

`src/test/java/com/campus/study/controller/ControllerLayerTests.java` 使用 `@WebMvcTest` + Mockito
只启动 Web 层，不依赖 MySQL，覆盖接口路径、参数透传、统一响应体、404/400/405/500 各类异常与分页结构。
