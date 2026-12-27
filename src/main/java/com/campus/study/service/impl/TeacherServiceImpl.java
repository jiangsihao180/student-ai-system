package com.campus.study.service.impl;

import com.campus.study.entity.Teacher;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.CourseRepository;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.TeacherService;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 教师业务层实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final ClassInfoRepository classInfoRepository;

    @Override
    @Transactional
    public Teacher createTeacher(Teacher teacher) {
        ServiceUtils.requireNonNull(teacher, "教师信息");
        String teacherNo = ServiceUtils.requireNonBlank(teacher.getTeacherNo(), "工号");
        String name = ServiceUtils.requireNonBlank(teacher.getName(), "教师姓名");

        if (teacherRepository.existsByTeacherNo(teacherNo)) {
            throw new BusinessException("工号已存在：" + teacherNo);
        }

        teacher.setId(null);
        teacher.setTeacherNo(teacherNo);
        teacher.setName(name);
        return teacherRepository.save(teacher);
    }

    @Override
    @Transactional
    public Teacher updateTeacher(Long id, Teacher updated) {
        ServiceUtils.requireNonNull(updated, "教师信息");
        Teacher existing = getById(id);

        String teacherNo = ServiceUtils.requireNonBlank(updated.getTeacherNo(), "工号");
        String name = ServiceUtils.requireNonBlank(updated.getName(), "教师姓名");

        if (!teacherNo.equals(existing.getTeacherNo()) && teacherRepository.existsByTeacherNo(teacherNo)) {
            throw new BusinessException("工号已被其他教师占用：" + teacherNo);
        }

        existing.setTeacherNo(teacherNo);
        existing.setName(name);
        existing.setGender(ServiceUtils.trimToNull(updated.getGender()));
        existing.setTitle(ServiceUtils.trimToNull(updated.getTitle()));
        existing.setCollege(ServiceUtils.trimToNull(updated.getCollege()));
        existing.setPhone(ServiceUtils.trimToNull(updated.getPhone()));
        existing.setEmail(ServiceUtils.trimToNull(updated.getEmail()));
        existing.setDescription(ServiceUtils.trimToNull(updated.getDescription()));

        return teacherRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        Teacher existing = getById(id);
        if (courseRepository.countByTeacherId(existing.getId()) > 0) {
            throw new BusinessException("该教师仍有关联授课课程，无法直接删除");
        }
        if (!classInfoRepository.findByAdvisorId(existing.getId()).isEmpty()) {
            throw new BusinessException("该教师仍担任班级班主任，无法直接删除");
        }
        teacherRepository.delete(existing);
    }

    @Override
    public Teacher getById(Long id) {
        ServiceUtils.requireNonNull(id, "教师ID");
        return teacherRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("教师", id));
    }

    @Override
    public Teacher getByTeacherNo(String teacherNo) {
        String normalizedNo = ServiceUtils.requireNonBlank(teacherNo, "工号");
        return teacherRepository.findByTeacherNo(normalizedNo)
                .orElseThrow(() -> ResourceNotFoundException.of("教师", normalizedNo));
    }

    @Override
    public List<Teacher> listAll() {
        return teacherRepository.findAll();
    }

    @Override
    public Page<Teacher> searchTeachers(String keyword, String title, String college, int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return teacherRepository.search(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(title),
                ServiceUtils.trimToNull(college),
                pageable
        );
    }

    @Override
    public List<Teacher> listByTitle(String title) {
        return teacherRepository.findByTitle(ServiceUtils.requireNonBlank(title, "职称"));
    }

    @Override
    public List<Teacher> listByCollege(String college) {
        return teacherRepository.findByCollege(ServiceUtils.requireNonBlank(college, "学院"));
    }
}
