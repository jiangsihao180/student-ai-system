package com.campus.study.service;

import com.campus.study.entity.Course;
import com.campus.study.entity.Student;
import com.campus.study.entity.StudentCourse;
import com.campus.study.exception.BusinessException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentCourseRepository.StudentCourseDetailView;
import com.campus.study.repository.StudentRepository;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.dto.CourseScoreStats;
import com.campus.study.service.dto.StudentAcademicSummary;
import com.campus.study.service.impl.StudentCourseServiceImpl;
import com.campus.study.service.impl.StudyRagContextServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link StudentCourseServiceImpl} 与 {@link StudyRagContextServiceImpl} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class StudentCourseServiceImplTest {

    @Mock
    private StudentCourseRepository studentCourseRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private ClassInfoRepository classInfoRepository;
    @Mock
    private StudentService studentService;
    @Mock
    private CourseService courseService;

    @InjectMocks
    private StudentCourseServiceImpl studentCourseService;

    @Test
    void enroll_preventsDuplicateEnrollment() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(2L)).thenReturn(true);
        when(studentCourseRepository.existsByStudentIdAndCourseIdAndSemester(1L, 2L, "2025-2026-1"))
                .thenReturn(true);

        assertThatThrownBy(() -> studentCourseService.enroll(1L, 2L, "2025-2026-1"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("重复选课");
    }

    @Test
    void updateScore_validatesScoreRangeAndUpdatesStatus() {
        StudentCourse record = new StudentCourse();
        record.setId(1L);
        record.setStatus("已选");
        when(studentCourseRepository.findById(1L)).thenReturn(Optional.of(record));
        when(studentCourseRepository.save(any(StudentCourse.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentCourse updated = studentCourseService.updateScore(1L, 88.5, null);
        assertThat(updated.getScore()).isEqualTo(88.5);
        assertThat(updated.getStatus()).isEqualTo("已出分");

        assertThatThrownBy(() -> studentCourseService.updateScore(1L, 105.0, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("0 到 100");
    }

    @Test
    void getCourseScoreStats_computesPassRateMaxMin() {
        Course course = new Course();
        course.setId(2L);
        course.setCourseNo("C001");
        course.setName("Java程序设计");

        StudentCourse sc1 = new StudentCourse();
        sc1.setScore(90.0);
        StudentCourse sc2 = new StudentCourse();
        sc2.setScore(50.0);
        StudentCourse sc3 = new StudentCourse(); // 未出分

        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));
        when(studentCourseRepository.findByCourseIdAndSemester(2L, "2025-2026-1"))
                .thenReturn(List.of(sc1, sc2, sc3));
        when(studentCourseRepository.findAverageScore(2L, "2025-2026-1")).thenReturn(70.0);

        CourseScoreStats stats = studentCourseService.getCourseScoreStats(2L, "2025-2026-1");

        assertThat(stats.getTotalCount()).isEqualTo(3);
        assertThat(stats.getGradedCount()).isEqualTo(2);
        assertThat(stats.getPassCount()).isEqualTo(1);
        assertThat(stats.getPassRate()).isCloseTo(0.5, within(0.001));
        assertThat(stats.getAverageScore()).isEqualTo(70.0);
        assertThat(stats.getMaxScore()).isEqualTo(90.0);
        assertThat(stats.getMinScore()).isEqualTo(50.0);
    }

    @Test
    void getStudentAcademicSummary_calculatesEarnedCreditsAndAverage() {
        Student student = new Student();
        student.setId(1L);
        student.setStudentNo("S001");
        student.setName("王小明");

        StudentCourseDetailView d1 = mock(StudentCourseDetailView.class);
        when(d1.getScore()).thenReturn(85.0);
        when(d1.getCredit()).thenReturn(3.0);

        StudentCourseDetailView d2 = mock(StudentCourseDetailView.class);
        when(d2.getScore()).thenReturn(55.0);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentCourseRepository.searchDetails(1L, null, null, null, null))
                .thenReturn(List.of(d1, d2));

        StudentAcademicSummary summary = studentCourseService.getStudentAcademicSummary(1L);

        assertThat(summary.getTotalCourseCount()).isEqualTo(2);
        assertThat(summary.getGradedCourseCount()).isEqualTo(2);
        assertThat(summary.getPassedCourseCount()).isEqualTo(1);
        assertThat(summary.getTotalCreditsEarned()).isCloseTo(3.0, within(0.001));
        assertThat(summary.getAverageScore()).isCloseTo(70.0, within(0.001));
    }

    @Test
    void ragContextService_buildsFormattedStudentContext() {
        StudyRagContextServiceImpl ragService = new StudyRagContextServiceImpl(
                studentRepository, teacherRepository, classInfoRepository,
                courseRepository, studentCourseRepository,
                studentService, courseService, studentCourseService);

        Student student = new Student();
        student.setId(1L);
        student.setStudentNo("S001");
        student.setName("王小明");
        student.setMajor("计算机科学与技术");
        student.setGrade("2023");
        student.setStatus("在读");

        when(studentService.getByStudentNo("S001")).thenReturn(student);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentCourseRepository.searchDetails(1L, null, null, null, null)).thenReturn(List.of());

        String context = ragService.buildStudentContext("S001");
        assertThat(context).contains("S001").contains("王小明").contains("计算机科学与技术");
    }
}
