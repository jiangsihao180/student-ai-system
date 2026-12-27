package com.campus.study.service;

import com.campus.study.entity.ClassInfo;
import com.campus.study.repository.ClassInfoRepository.ClassInfoAdvisorView;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 班级业务层接口，封装班级管理、班主任关联校验及多条件筛选逻辑。
 */
public interface ClassInfoService {

    /**
     * 新增班级（校验班级名称唯一性及班主任存在性）。
     */
    ClassInfo createClass(ClassInfo classInfo);

    /**
     * 更新班级信息。
     */
    ClassInfo updateClass(Long id, ClassInfo updated);

    /**
     * 删除班级（若班级内仍有学生，则拒绝删除）。
     */
    void deleteClass(Long id);

    /**
     * 按主键查询班级。
     */
    ClassInfo getById(Long id);

    /**
     * 按班级名称精确查询班级。
     */
    ClassInfo getByClassName(String className);

    /**
     * 查询全部班级列表。
     */
    List<ClassInfo> listAll();

    /**
     * 按关键字、专业、年级组合筛选班级（分页）。
     */
    Page<ClassInfo> searchClasses(String keyword, String major, String grade, int page, int size);

    /**
     * 按关键字、专业、年级组合筛选班级（分页，附带班主任姓名视图）。
     */
    Page<ClassInfoAdvisorView> searchClassesWithAdvisor(String keyword, String major, String grade, int page, int size);

    /**
     * 按专业查询班级列表。
     */
    List<ClassInfo> listByMajor(String major);

    /**
     * 按年级查询班级列表。
     */
    List<ClassInfo> listByGrade(String grade);

    /**
     * 查询某位教师担任班主任的班级列表。
     */
    List<ClassInfo> listByAdvisorId(Long advisorId);
}
