package com.campus.study.service;

import com.campus.study.entity.ClassInfo;
import com.campus.study.entity.Course;
import com.campus.study.entity.Teacher;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentRepository;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.impl.ClassInfoServiceImpl;
import com.campus.study.service.impl.CourseServiceImpl;
import com.campus.study.service.impl.TeacherServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * {@link TeacherServiceImpl}、{@link ClassInfoServiceImpl}、{@link CourseServiceImpl} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class TeacherAndClassAndCourseServiceTest {

    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private ClassInfoRepository classInfoRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentCourseRepository studentCourseRepository;

    @InjectMocks
    private TeacherServiceImpl teacherService;
    @InjectMocks
    private ClassInfoServiceImpl classInfoService;
    @InjectMocks
    private CourseServiceImpl courseService;

    @Test
    void teacherDelete_throwsWhenTeachingCourses() {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(courseRepository.countByTeacherId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> teacherService.deleteTeacher(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("授课课程");
    }

    @Test
    void classCreate_validatesAdvisorAndSaves() {
        ClassInfo ci = new ClassInfo();
        ci.setClassName(" 计科2301 ");
        ci.setAdvisorId(3L);

        when(classInfoRepository.existsByClassName("计科2301")).thenReturn(false);
        when(teacherRepository.existsById(3L)).thenReturn(true);
        when(classInfoRepository.save(any(ClassInfo.class))).thenAnswer(inv -> inv.getArgument(0));

        ClassInfo saved = classInfoService.createClass(ci);
        assertThat(saved.getClassName()).isEqualTo("计科2301");
    }

    @Test
    void classDelete_throwsWhenHasStudents() {
        ClassInfo ci = new ClassInfo();
        ci.setId(5L);
        when(classInfoRepository.findById(5L)).thenReturn(Optional.of(ci));
        when(studentRepository.countByClassId(5L)).thenReturn(30L);

        assertThatThrownBy(() -> classInfoService.deleteClass(5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仍有学生");
    }

    @Test
    void courseCreate_rejectsNegativeCredit() {
        Course course = new Course();
        course.setCourseNo("C001");
        course.setName("Java程序设计");
        course.setCredit(-1.0);

        when(courseRepository.existsByCourseNo("C001")).thenReturn(false);

        assertThatThrownBy(() -> courseService.createCourse(course))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学分不能为负数");
    }

    @Test
    void courseCreate_throwsWhenTeacherMissing() {
        Course course = new Course();
        course.setCourseNo("C001");
        course.setName("Java程序设计");
        course.setTeacherId(88L);

        when(courseRepository.existsByCourseNo("C001")).thenReturn(false);
        when(teacherRepository.existsById(88L)).thenReturn(false);

        assertThatThrownBy(() -> courseService.createCourse(course))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("授课教师不存在");
    }
}
