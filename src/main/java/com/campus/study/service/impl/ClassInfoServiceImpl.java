package com.campus.study.service.impl;

import com.campus.study.entity.ClassInfo;
import com.campus.study.exception.BusinessException;
import com.campus.study.exception.ResourceNotFoundException;
import com.campus.study.repository.ClassInfoRepository;
import com.campus.study.repository.ClassInfoRepository.ClassInfoAdvisorView;
import com.campus.study.repository.StudentRepository;
import com.campus.study.repository.TeacherRepository;
import com.campus.study.service.ClassInfoService;
import com.campus.study.service.util.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班级业务层实现。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassInfoServiceImpl implements ClassInfoService {

    private final ClassInfoRepository classInfoRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public ClassInfo createClass(ClassInfo classInfo) {
        ServiceUtils.requireNonNull(classInfo, "班级信息");
        String className = ServiceUtils.requireNonBlank(classInfo.getClassName(), "班级名称");

        if (classInfoRepository.existsByClassName(className)) {
            throw new BusinessException("班级名称已存在：" + className);
        }
        validateAdvisorExists(classInfo.getAdvisorId());

        classInfo.setId(null);
        classInfo.setClassName(className);
        return classInfoRepository.save(classInfo);
    }

    @Override
    @Transactional
    public ClassInfo updateClass(Long id, ClassInfo updated) {
        ServiceUtils.requireNonNull(updated, "班级信息");
        ClassInfo existing = getById(id);

        String className = ServiceUtils.requireNonBlank(updated.getClassName(), "班级名称");
        if (!className.equals(existing.getClassName()) && classInfoRepository.existsByClassName(className)) {
            throw new BusinessException("班级名称已被占用：" + className);
        }
        validateAdvisorExists(updated.getAdvisorId());

        existing.setClassName(className);
        existing.setMajor(ServiceUtils.trimToNull(updated.getMajor()));
        existing.setGrade(ServiceUtils.trimToNull(updated.getGrade()));
        existing.setAdvisorId(updated.getAdvisorId());
        existing.setDescription(ServiceUtils.trimToNull(updated.getDescription()));

        return classInfoRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteClass(Long id) {
        ClassInfo existing = getById(id);
        if (studentRepository.countByClassId(existing.getId()) > 0) {
            throw new BusinessException("该班级下仍有学生，无法直接删除");
        }
        classInfoRepository.delete(existing);
    }

    @Override
    public ClassInfo getById(Long id) {
        ServiceUtils.requireNonNull(id, "班级ID");
        return classInfoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("班级", id));
    }

    @Override
    public ClassInfo getByClassName(String className) {
        String normalized = ServiceUtils.requireNonBlank(className, "班级名称");
        return classInfoRepository.findByClassName(normalized)
                .orElseThrow(() -> ResourceNotFoundException.of("班级", normalized));
    }

    @Override
    public List<ClassInfo> listAll() {
        return classInfoRepository.findAll();
    }

    @Override
    public Page<ClassInfo> searchClasses(String keyword, String major, String grade, int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return classInfoRepository.search(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(major),
                ServiceUtils.trimToNull(grade),
                pageable
        );
    }

    @Override
    public Page<ClassInfoAdvisorView> searchClassesWithAdvisor(String keyword, String major, String grade,
                                                               int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return classInfoRepository.searchWithAdvisor(
                ServiceUtils.trimToNull(keyword),
                ServiceUtils.trimToNull(major),
                ServiceUtils.trimToNull(grade),
                pageable
        );
    }

    @Override
    public List<ClassInfo> listByMajor(String major) {
        return classInfoRepository.findByMajor(ServiceUtils.requireNonBlank(major, "专业"));
    }

    @Override
    public List<ClassInfo> listByGrade(String grade) {
        return classInfoRepository.findByGrade(ServiceUtils.requireNonBlank(grade, "年级"));
    }

    @Override
    public List<ClassInfo> listByAdvisorId(Long advisorId) {
        ServiceUtils.requireNonNull(advisorId, "班主任ID");
        return classInfoRepository.findByAdvisorId(advisorId);
    }

    private void validateAdvisorExists(Long advisorId) {
        if (advisorId != null && !teacherRepository.existsById(advisorId)) {
            throw ResourceNotFoundException.of("班主任教师", advisorId);
        }
    }
}
