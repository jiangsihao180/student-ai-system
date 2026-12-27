package com.campus.study.service;

import com.campus.study.entity.Student;
import com.campus.study.repository.StudentRepository.StudentClassView;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 学生业务层接口，封装学生档案的增删改查、多条件组合筛选与分页查询逻辑。
 */
public interface StudentService {

    /**
     * 新增学生（校验学号非空与唯一性、班级存在性，默认状态设为“在读”）。
     */
    Student createStudent(Student student);

    /**
     * 更新学生信息（校验记录存在性、学号唯一性及班级存在性）。
     */
    Student updateStudent(Long id, Student updated);

    /**
     * 删除学生（若存在选课记录则拒绝删除并抛出业务异常）。
     */
    void deleteStudent(Long id);

    /**
     * 按主键查询学生，不存在则抛出 {@link com.campus.study.exception.ResourceNotFoundException}。
     */
    Student getById(Long id);

    /**
     * 按学号精确查询学生，不存在则抛出 {@link com.campus.study.exception.ResourceNotFoundException}。
     */
    Student getByStudentNo(String studentNo);

    /**
     * 查询全部学生列表。
     */
    List<Student> listAll();

    /**
     * 多条件组合筛选与关键字模糊搜索（分页，返回学生实体）。
     */
    Page<Student> searchStudents(String keyword, String gender, String major,
                                 String grade, Long classId, String status,
                                 int page, int size);

    /**
     * 多条件组合筛选与关键字模糊搜索（分页，附带班级名称投影视图，供列表展示使用）。
     */
    Page<StudentClassView> searchStudentsWithClass(String keyword, String gender, String major,
                                                   String grade, Long classId, String status,
                                                   int page, int size);

    /**
     * 按班级查询学生列表。
     */
    List<Student> listByClassId(Long classId);

    /**
     * 按专业查询学生列表。
     */
    List<Student> listByMajor(String major);

    /**
     * 按年级查询学生列表。
     */
    List<Student> listByGrade(String grade);

    /**
     * 按学籍状态查询学生列表。
     */
    List<Student> listByStatus(String status);

    /**
     * 统计指定班级的学生人数。
     */
    long countByClassId(Long classId);
}
