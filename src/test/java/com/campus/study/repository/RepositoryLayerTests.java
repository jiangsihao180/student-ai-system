package com.campus.study.repository;

import com.campus.study.entity.ClassInfo;
import com.campus.study.entity.Course;
import com.campus.study.entity.Student;
import com.campus.study.entity.StudentCourse;
import com.campus.study.entity.Teacher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Repository 层整合测试：连接本地 MySQL 的独立测试库 student_manager_test，
 * 覆盖增删改查、条件筛选、模糊搜索、分页、联表查询和成绩统计。
 */
@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class RepositoryLayerTests {

    private static final String SEMESTER = "2025-2026-1";

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private StudentCourseRepository studentCourseRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Teacher teacher1;
    private Teacher teacher2;
    private ClassInfo class1;
    private ClassInfo class2;
    private Student student1;
    private Student student2;
    private Student student3;
    private Course course1;
    private Course course2;
    private Course course3;

    @BeforeEach
    void setUp() {
        teacher1 = saveTeacher("T001", "张伟", "男", "教授", "计算机学院");
        teacher2 = saveTeacher("T002", "李娜", "女", "副教授", "软件学院");

        class1 = saveClass("计算机2301", "计算机科学与技术", "2023", teacher1.getId());
        class2 = saveClass("软件2301", "软件工程", "2023", teacher2.getId());

        student1 = saveStudent("S001", "王小明", "男", class1.getId(),
                "计算机科学与技术", "2023", "13800000001", "wang@campus.edu");
        student2 = saveStudent("S002", "李小红", "女", class1.getId(),
                "计算机科学与技术", "2023", "13800000002", "li@campus.edu");
        student3 = saveStudent("S003", "张三", "男", class2.getId(),
                "软件工程", "2023", "13800000003", "zhang@campus.edu");

        course1 = saveCourse("C001", "Java程序设计", 3.0, 48, "必修", teacher1.getId(), "面向对象程序设计");
        course2 = saveCourse("C002", "数据库原理", 2.5, 40, "必修", teacher1.getId(), "数据库基础");
        course3 = saveCourse("C003", "软件工程", 2.0, 32, "选修", teacher2.getId(), "软件工程方法");

        saveStudentCourse(student1.getId(), course1.getId(), 92.5);
        saveStudentCourse(student1.getId(), course2.getId(), 85.0);
        saveStudentCourse(student2.getId(), course1.getId(), 78.0);
        saveStudentCourse(student3.getId(), course3.getId(), 88.0);

        // 把数据刷入数据库并清空持久化上下文，确保后续查询走真实 SQL 而不是一级缓存。
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void studentRepositorySupportsBasicQueries() {
        assertThat(studentRepository.findByStudentNo("S001"))
                .isPresent()
                .get()
                .extracting(Student::getName)
                .isEqualTo("王小明");
        assertThat(studentRepository.existsByStudentNo("S001")).isTrue();
        assertThat(studentRepository.existsByStudentNo("S999")).isFalse();
        assertThat(studentRepository.findByClassId(class1.getId())).hasSize(2);
        assertThat(studentRepository.findByMajor("软件工程"))
                .extracting(Student::getName)
                .containsExactly("张三");
        assertThat(studentRepository.findByGrade("2023")).hasSize(3);
        assertThat(studentRepository.findByStatus("在读")).hasSize(3);
        assertThat(studentRepository.countByClassId(class1.getId())).isEqualTo(2);
    }

    @Test
    void studentRepositorySupportsCombinedSearchAndPaging() {
        Page<Student> page = studentRepository.search("王", null, null, null, null, null,
                PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getStudentNo()).isEqualTo("S001");

        Page<Student> femalePage = studentRepository.search(null, "女", null, null, null, null,
                PageRequest.of(0, 10));
        assertThat(femalePage.getTotalElements()).isEqualTo(1);
        assertThat(femalePage.getContent().get(0).getName()).isEqualTo("李小红");

        Page<Student> byClass = studentRepository.search(null, null, null, null, class1.getId(), "在读",
                PageRequest.of(0, 1));
        assertThat(byClass.getTotalElements()).isEqualTo(2);
        assertThat(byClass.getContent()).hasSize(1);

        Page<Student> byEmail = studentRepository.search("zhang@campus", null, null, null, null, null,
                PageRequest.of(0, 10));
        assertThat(byEmail.getTotalElements()).isEqualTo(1);
        assertThat(byEmail.getContent().get(0).getName()).isEqualTo("张三");
    }

    @Test
    void studentRepositoryReturnsClassNameInView() {
        Page<StudentRepository.StudentClassView> page = studentRepository.searchWithClass(
                null, null, null, null, class1.getId(), null, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).allSatisfy(view -> assertThat(view.getClassName()).isEqualTo("计算机2301"));
        assertThat(page.getContent()).extracting(StudentRepository.StudentClassView::getStudentNo)
                .containsExactlyInAnyOrder("S001", "S002");
    }

    @Test
    void teacherRepositorySupportsQueries() {
        assertThat(teacherRepository.findByTeacherNo("T001"))
                .isPresent()
                .get()
                .extracting(Teacher::getName)
                .isEqualTo("张伟");
        assertThat(teacherRepository.existsByTeacherNo("T001")).isTrue();
        assertThat(teacherRepository.findByCollege("计算机学院")).hasSize(1);
        assertThat(teacherRepository.findByTitle("教授")).hasSize(1);

        Page<Teacher> page = teacherRepository.search("计算机", null, null, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTeacherNo()).isEqualTo("T001");
    }

    @Test
    void courseRepositorySupportsQueries() {
        assertThat(courseRepository.findByCourseNo("C001"))
                .isPresent()
                .get()
                .extracting(Course::getName)
                .isEqualTo("Java程序设计");
        assertThat(courseRepository.existsByCourseNo("C001")).isTrue();
        assertThat(courseRepository.findByTeacherId(teacher1.getId())).hasSize(2);
        assertThat(courseRepository.findBySemester(SEMESTER)).hasSize(3);
        assertThat(courseRepository.findByType("必修")).hasSize(2);
        assertThat(courseRepository.countByTeacherId(teacher1.getId())).isEqualTo(2);

        Page<Course> page = courseRepository.search("Java", "必修", SEMESTER, teacher1.getId(),
                PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getCourseNo()).isEqualTo("C001");
    }

    @Test
    void courseRepositoryReturnsTeacherInView() {
        Page<CourseRepository.CourseTeacherView> page = courseRepository.searchWithTeacher(
                null, null, null, teacher1.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).allSatisfy(view -> {
            assertThat(view.getTeacherName()).isEqualTo("张伟");
            assertThat(view.getTeacherTitle()).isEqualTo("教授");
            assertThat(view.getTeacherCollege()).isEqualTo("计算机学院");
        });
        assertThat(page.getContent()).extracting(CourseRepository.CourseTeacherView::getCourseNo)
                .containsExactlyInAnyOrder("C001", "C002");
    }

    @Test
    void classInfoRepositorySupportsQueries() {
        assertThat(classInfoRepository.findByClassName("计算机2301"))
                .isPresent()
                .get()
                .extracting(ClassInfo::getMajor)
                .isEqualTo("计算机科学与技术");
        assertThat(classInfoRepository.existsByClassName("计算机2301")).isTrue();
        assertThat(classInfoRepository.findByMajor("软件工程")).hasSize(1);
        assertThat(classInfoRepository.findByGrade("2023")).hasSize(2);
        assertThat(classInfoRepository.findByAdvisorId(teacher1.getId())).hasSize(1);

        Page<ClassInfo> page = classInfoRepository.search("软件", null, null, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getClassName()).isEqualTo("软件2301");
    }

    @Test
    void classInfoRepositoryReturnsAdvisorInView() {
        Page<ClassInfoRepository.ClassInfoAdvisorView> page = classInfoRepository.searchWithAdvisor(
                null, "计算机科学与技术", "2023", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        ClassInfoRepository.ClassInfoAdvisorView view = page.getContent().get(0);
        assertThat(view.getClassName()).isEqualTo("计算机2301");
        assertThat(view.getAdvisorName()).isEqualTo("张伟");
    }

    @Test
    void studentCourseRepositorySupportsQueries() {
        assertThat(studentCourseRepository.findByStudentId(student1.getId())).hasSize(2);
        assertThat(studentCourseRepository.findByStudentIdOrderBySemesterDesc(student1.getId())).hasSize(2);
        assertThat(studentCourseRepository.findByCourseId(course1.getId())).hasSize(2);
        assertThat(studentCourseRepository.findByCourseIdOrderByScoreDesc(course1.getId()))
                .extracting(StudentCourse::getScore)
                .containsExactly(92.5, 78.0);
        assertThat(studentCourseRepository.findByStudentIdAndSemester(student1.getId(), SEMESTER)).hasSize(2);
        assertThat(studentCourseRepository.findByCourseIdAndSemester(course1.getId(), SEMESTER)).hasSize(2);
        assertThat(studentCourseRepository.findByStudentIdAndCourseIdAndSemester(
                student1.getId(), course1.getId(), SEMESTER)).isPresent();
        assertThat(studentCourseRepository.existsByStudentIdAndCourseIdAndSemester(
                student1.getId(), course1.getId(), SEMESTER)).isTrue();
        assertThat(studentCourseRepository.existsByStudentIdAndCourseIdAndSemester(
                student2.getId(), course2.getId(), SEMESTER)).isFalse();
        assertThat(studentCourseRepository.countByCourseId(course1.getId())).isEqualTo(2);
        assertThat(studentCourseRepository.countByStudentIdAndSemester(student1.getId(), SEMESTER)).isEqualTo(2);
    }

    @Test
    void studentCourseRepositoryCalculatesAverageScore() {
        assertThat(studentCourseRepository.findAverageScore(course1.getId(), SEMESTER))
                .isNotNull()
                .isCloseTo(85.25, within(0.001));
        assertThat(studentCourseRepository.findAverageScore(course1.getId(), "2099-2100-1")).isNull();
        assertThat(studentCourseRepository.findAverageScore(course1.getId(), null))
                .isNotNull()
                .isCloseTo(85.25, within(0.001));
    }

    @Test
    void studentCourseRepositoryReturnsJoinedDetails() {
        List<StudentCourseRepository.StudentCourseDetailView> details =
                studentCourseRepository.searchDetails(student1.getId(), null, SEMESTER, null, null);

        assertThat(details).hasSize(2);
        assertThat(details).extracting(StudentCourseRepository.StudentCourseDetailView::getStudentName)
                .containsOnly("王小明");
        assertThat(details).extracting(StudentCourseRepository.StudentCourseDetailView::getTeacherName)
                .containsOnly("张伟");
        assertThat(details).extracting(StudentCourseRepository.StudentCourseDetailView::getCourseName)
                .containsExactly("Java程序设计", "数据库原理");
        assertThat(details.get(0))
                .satisfies(view -> {
                    assertThat(view.getStudentNo()).isEqualTo("S001");
                    assertThat(view.getStudentMajor()).isEqualTo("计算机科学与技术");
                    assertThat(view.getCourseNo()).isEqualTo("C001");
                    assertThat(view.getCredit()).isEqualTo(3.0);
                    assertThat(view.getScore()).isEqualTo(92.5);
                    assertThat(view.getSemester()).isEqualTo(SEMESTER);
                });

        List<StudentCourseRepository.StudentCourseDetailView> javaDetails =
                studentCourseRepository.searchDetails(null, null, null, null, "Java");
        assertThat(javaDetails).hasSize(2);
        assertThat(javaDetails).extracting(StudentCourseRepository.StudentCourseDetailView::getStudentName)
                .containsExactlyInAnyOrder("王小明", "李小红");

        List<StudentCourseRepository.StudentCourseDetailView> liDetails =
                studentCourseRepository.searchDetails(null, null, SEMESTER, "李", null);
        assertThat(liDetails).hasSize(1);
        assertThat(liDetails.get(0).getStudentName()).isEqualTo("李小红");
        assertThat(liDetails.get(0).getScore()).isEqualTo(78.0);
    }

    private Teacher saveTeacher(String teacherNo, String name, String gender, String title, String college) {
        Teacher teacher = new Teacher();
        teacher.setTeacherNo(teacherNo);
        teacher.setName(name);
        teacher.setGender(gender);
        teacher.setTitle(title);
        teacher.setCollege(college);
        teacher.setPhone("13900000000");
        teacher.setEmail(teacherNo.toLowerCase() + "@campus.edu");
        teacher.setDescription(name + "老师");
        return teacherRepository.save(teacher);
    }

    private ClassInfo saveClass(String className, String major, String grade, Long advisorId) {
        ClassInfo classInfo = new ClassInfo();
        classInfo.setClassName(className);
        classInfo.setMajor(major);
        classInfo.setGrade(grade);
        classInfo.setAdvisorId(advisorId);
        classInfo.setDescription(className + "班级");
        return classInfoRepository.save(classInfo);
    }

    private Student saveStudent(String studentNo, String name, String gender, Long classId,
                                String major, String grade, String phone, String email) {
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setName(name);
        student.setGender(gender);
        student.setBirthDate(LocalDate.of(2005, 9, 1));
        student.setPhone(phone);
        student.setEmail(email);
        student.setClassId(classId);
        student.setMajor(major);
        student.setGrade(grade);
        student.setEnrollmentDate(LocalDate.of(2023, 9, 1));
        student.setStatus("在读");
        student.setRemark("测试数据");
        return studentRepository.save(student);
    }

    private Course saveCourse(String courseNo, String name, double credit, int hours,
                              String type, Long teacherId, String description) {
        Course course = new Course();
        course.setCourseNo(courseNo);
        course.setName(name);
        course.setCredit(credit);
        course.setHours(hours);
        course.setType(type);
        course.setTeacherId(teacherId);
        course.setSemester(SEMESTER);
        course.setDescription(description);
        return courseRepository.save(course);
    }

    private void saveStudentCourse(Long studentId, Long courseId, double score) {
        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudentId(studentId);
        studentCourse.setCourseId(courseId);
        studentCourse.setSemester(SEMESTER);
        studentCourse.setScore(score);
        studentCourse.setStatus("正常");
        studentCourseRepository.save(studentCourse);
    }
}
