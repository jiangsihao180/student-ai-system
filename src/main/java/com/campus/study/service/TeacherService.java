package com.campus.study.service;

import com.campus.study.entity.Teacher;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 教师业务层接口，封装教师信息的增删改查与多条件筛选逻辑。
 */
public interface TeacherService {

    /**
     * 新增教师（校验工号、姓名非空及工号唯一性）。
     */
    Teacher createTeacher(Teacher teacher);

    /**
     * 更新教师信息。
     */
    Teacher updateTeacher(Long id, Teacher updated);

    /**
     * 删除教师（若仍担任课程主讲或班级班主任，则拒绝删除）。
     */
    void deleteTeacher(Long id);

    /**
     * 按主键查询教师。
     */
    Teacher getById(Long id);

    /**
     * 按工号精确查询教师。
     */
    Teacher getByTeacherNo(String teacherNo);

    /**
     * 查询全部教师列表。
     */
    List<Teacher> listAll();

    /**
     * 按关键字（工号/姓名/职称/学院）、职称、学院组合筛选并分页。
     */
    Page<Teacher> searchTeachers(String keyword, String title, String college, int page, int size);

    /**
     * 按职称查询教师列表。
     */
    List<Teacher> listByTitle(String title);

    /**
     * 按学院查询教师列表。
     */
    List<Teacher> listByCollege(String college);
}
