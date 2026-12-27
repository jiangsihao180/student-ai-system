package com.campus.study.service;

import com.campus.study.entity.Student;
import com.campus.study.entity.StudentCourse;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentRepository;
import com.campus.study.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link StudentServiceImpl} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ClassInfoRepository classInfoRepository;

    @Mock
    private StudentCourseRepository studentCourseRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void createStudent_setsDefaultStatusAndSaves() {
        Student input = new Student();
        input.setStudentNo(" S001 ");
        input.setName(" 王小明 ");
        input.setClassId(1L);

        when(studentRepository.existsByStudentNo("S001")).thenReturn(false);
        when(classInfoRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        Student result = studentService.createStudent(input);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStudentNo()).isEqualTo("S001");
        assertThat(result.getName()).isEqualTo("王小明");
        assertThat(result.getStatus()).isEqualTo("在读");
    }

    @Test
    void createStudent_throwsWhenDuplicateStudentNo() {
        Student input = new Student();
        input.setStudentNo("S001");
        input.setName("王小明");

        when(studentRepository.existsByStudentNo("S001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("学号已存在");
    }

    @Test
    void createStudent_throwsWhenClassNotFound() {
        Student input = new Student();
        input.setStudentNo("S002");
        input.setName("李小红");
        input.setClassId(999L);

        when(studentRepository.existsByStudentNo("S002")).thenReturn(false);
        when(classInfoRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> studentService.createStudent(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("班级不存在");
    }

    @Test
    void deleteStudent_throwsWhenHasEnrollments() {
        Student existing = new Student();
        existing.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentCourseRepository.findByStudentId(1L)).thenReturn(List.of(new StudentCourse()));

        assertThatThrownBy(() -> studentService.deleteStudent(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("选课/成绩记录");
    }

    @Test
    void searchStudentsWithClass_normalizesBlankFiltersAndBoundsPage() {
        when(studentRepository.searchWithClass(
                eq("张"), isNull(), eq("计算机"), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        Page<StudentRepository.StudentClassView> page = studentService.searchStudentsWithClass(
                " 张 ", "   ", "计算机", "", null, null, -1, 0);

        assertThat(page.getContent()).isEmpty();
        verify(studentRepository).searchWithClass(
                eq("张"), isNull(), eq("计算机"), isNull(), isNull(), isNull(), any(Pageable.class));
    }
}
