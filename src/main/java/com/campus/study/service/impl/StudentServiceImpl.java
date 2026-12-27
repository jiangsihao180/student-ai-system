package com.campus.study.service.impl;

import com.campus.study.entity.Student;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.StudentCourseRepository;
import com.campus.study.repository.StudentRepository;
import com.campus.study.repository.StudentRepository.StudentClassView;
import com.campus.study.service.StudentService;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学生业务层实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private static final String DEFAULT_STATUS = "在读";

    private final StudentRepository studentRepository;
    private final ClassInfoRepository classInfoRepository;
    private final StudentCourseRepository studentCourseRepository;

    @Override
    @Transactional
    public Student createStudent(Student student) {
        ServiceUtils.requireNonNull(student, "学生信息");
        String studentNo = ServiceUtils.requireNonBlank(student.getStudentNo(), "学号");
        String name = ServiceUtils.requireNonBlank(student.getName(), "学生姓名");

        if (studentRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException("学号已存在：" + studentNo);
        }
        validateClassExists(student.getClassId());

        student.setId(null);
        student.setStudentNo(studentNo);
        student.setName(name);
        if (ServiceUtils.trimToNull(student.getStatus()) == null) {
            student.setStatus(DEFAULT_STATUS);
        }
        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public Student updateStudent(Long id, Student updated) {
        ServiceUtils.requireNonNull(updated, "学生信息");
        Student existing = getById(id);

        String studentNo = ServiceUtils.requireNonBlank(updated.getStudentNo(), "学号");
        String name = ServiceUtils.requireNonBlank(updated.getName(), "学生姓名");

        if (!studentNo.equals(existing.getStudentNo()) && studentRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException("学号已被其他学生占用：" + studentNo);
        }
        validateClassExists(updated.getClassId());

        existing.setStudentNo(studentNo);
        existing.setName(name);
        existing.setGender(ServiceUtils.trimToNull(updated.getGender()));
        existing.setBirthDate(updated.getBirthDate());
        existing.setPhone(ServiceUtils.trimToNull(updated.getPhone()));
        existing.setEmail(ServiceUtils.trimToNull(updated.getEmail()));
        existing.setClassId(updated.getClassId());
        existing.setMajor(ServiceUtils.trimToNull(updated.getMajor()));
        existing.setGrade(ServiceUtils.trimToNull(updated.getGrade()));
        existing.setEnrollmentDate(updated.getEnrollmentDate());
        String status = ServiceUtils.trimToNull(updated.getStatus());
        existing.setStatus(status != null ? status : DEFAULT_STATUS);
        existing.setRemark(ServiceUtils.trimToNull(updated.getRemark()));

        return studentRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student existing = getById(id);
        if (!studentCourseRepository.findByStudentId(existing.getId()).isEmpty()) {
            throw new BusinessException("该学生存在选课/成绩记录，无法直接删除");
        }
        studentRepository.delete(existing);
    }

    @Override
    public Student getById(Long id) {
        ServiceUtils.requireNonNull(id, "学生ID");
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("学生", id));
    }

    @Override
    public Student getByStudentNo(String studentNo) {
        String normalizedNo = ServiceUtils.requireNonBlank(studentNo, "学号");
        return studentRepository.findByStudentNo(normalizedNo)
                .orElseThrow(() -> ResourceNotFoundException.of("学生", normalizedNo));
    }

    @Override
    public List<Student> listAll() {
        return studentRepository.findAll();
    }

    @Override
    public Page<Student> searchStudents(String keyword, String gender, String major,
                                        String grade, Long classId, String status,
                                        int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return studentRepository.search(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(gender),
                ServiceUtils.trimToNull(major),
                ServiceUtils.trimToNull(grade),
                classId,
                ServiceUtils.trimToNull(status),
                pageable
        );
    }

    @Override
    public Page<StudentClassView> searchStudentsWithClass(String keyword, String gender, String major,
                                                          String grade, Long classId, String status,
                                                          int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return studentRepository.searchWithClass(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(gender),
                ServiceUtils.trimToNull(major),
                ServiceUtils.trimToNull(grade),
                classId,
                ServiceUtils.trimToNull(status),
                pageable
        );
    }

    @Override
    public List<Student> listByClassId(Long classId) {
        ServiceUtils.requireNonNull(classId, "班级ID");
        return studentRepository.findByClassId(classId);
    }

    @Override
    public List<Student> listByMajor(String major) {
        return studentRepository.findByMajor(ServiceUtils.requireNonBlank(major, "专业"));
    }

    @Override
    public List<Student> listByGrade(String grade) {
        return studentRepository.findByGrade(ServiceUtils.requireNonBlank(grade, "年级"));
    }

    @Override
    public List<Student> listByStatus(String status) {
        return studentRepository.findByStatus(ServiceUtils.requireNonBlank(status, "学籍状态"));
    }

    @Override
    public long countByClassId(Long classId) {
        ServiceUtils.requireNonNull(classId, "班级ID");
        return studentRepository.countByClassId(classId);
    }

    private void validateClassExists(Long classId) {
        if (classId != null && !classInfoRepository.existsById(classId)) {
            throw ResourceNotFoundException.of("班级", classId);
        }
    }
}
