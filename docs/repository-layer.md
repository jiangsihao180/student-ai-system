# Repository 数据访问层说明

该模块对应任务分工中的 **B：Repository 层**，位于 `com.campus.study.repository` 包。
项目基于 Spring Boot 3.3.5，全部使用现有 `spring-boot-starter-data-jpa` 依赖提供的 Spring Data JPA，不新增任何第三方依赖。

## 类与职责

| 接口 | 对应表 | 主要能力 |
| --- | --- | --- |
| `StudentRepository` | `student` | 学号/班级/专业/年级/状态查询，关键字 + 多条件分页搜索，带班级名称的分页视图 |
| `TeacherRepository` | `teacher` | 工号/职称/学院查询，关键字 + 多条件分页搜索 |
| `CourseRepository` | `course` | 课程编号/教师/学期/类型查询，关键字 + 多条件分页搜索，带授课教师信息的分页视图 |
| `ClassInfoRepository` | `class_info` | 班级名称/专业/年级/班主任查询，关键字分页搜索，带班主任姓名的分页视图 |
| `StudentCourseRepository` | `sc` | 按学生/课程/学期查询选课与成绩，唯一键校验，平均成绩统计，学生 + 课程 + 教师联表明细 |

所有接口均继承 `JpaRepository`，因此基础的增删改查（`findById`、`save`、`deleteById` 等）自动可用。

## 约定

- 实体之间没有配置 `@ManyToOne` / 数据库外键，跨表展示通过 JPQL 的 `left join ... on` 关联 ID 字段完成。
- 组合查询方法（`search`、`searchWithClass` 等）中，参数为 `null` 或空字符串时表示该条件不参与过滤。
- `keyword` 为模糊查询关键字，不同实体的匹配字段见各接口注释。
- 分页搜索返回 `Page<T>`，调用方传入 `PageRequest` 即可。

## 本地测试

测试类：`src/test/java/com/campus/study/repository/RepositoryLayerTests.java`，
使用 `@DataJpaTest` 连接独立的测试库 `student_manager_test`（配置见 `src/test/resources/application-test.yaml`），
测试结束后自动回滚数据并删除表结构，不会影响开发库 `student_manager`。

运行前确保本机 MySQL 已启动；如果 root 密码不是默认的 `root`，先设置环境变量 `DB_PASSWORD`。

```bash
mvnw.cmd test
```

测试覆盖：基础查询、多条件组合筛选、模糊搜索、分页、联表投影视图、成绩排序与平均分统计。
