package com.campus.study.repository;

import com.campus.study.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 学生数据访问层，对应数据库表 student。
 * <p>
 * 所有带筛选条件的查询中，参数为 {@code null} 或空字符串时表示该条件不参与过滤。
 * 实体之间没有配置关联关系，需要展示班级名称时使用 {@link #searchWithClass} 关联查询。
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * 按学号精确查询学生。
     */
    Optional<Student> findByStudentNo(String studentNo);

    /**
     * 判断学号是否已存在，可用于新增学生前的重复校验。
     */
    boolean existsByStudentNo(String studentNo);

    /**
     * 查询某个班级下的全部学生。
     */
    List<Student> findByClassId(Long classId);

    /**
     * 查询某个专业的全部学生。
     */
    List<Student> findByMajor(String major);

    /**
     * 查询某个年级的全部学生。
     */
    List<Student> findByGrade(String grade);

    /**
     * 查询某个状态（如“在读”“毕业”）的全部学生。
     */
    List<Student> findByStatus(String status);

    /**
     * 统计某个班级的学生人数。
     */
    long countByClassId(Long classId);

    /**
     * 按关键字和条件组合查询学生（分页）。
     * <p>
     * keyword 模糊匹配学号、姓名、手机号、邮箱；其余参数为精确匹配。
     */
    @Query("""
            select s from Student s
            where (:keyword is null or :keyword = ''
                   or s.studentNo like concat('%', :keyword, '%')
                   or s.name like concat('%', :keyword, '%')
                   or s.phone like concat('%', :keyword, '%')
                   or s.email like concat('%', :keyword, '%'))
              and (:gender is null or :gender = '' or s.gender = :gender)
              and (:major is null or :major = '' or s.major = :major)
              and (:grade is null or :grade = '' or s.grade = :grade)
              and (:classId is null or s.classId = :classId)
              and (:status is null or :status = '' or s.status = :status)
            """)
    Page<Student> search(@Param("keyword") String keyword,
                         @Param("gender") String gender,
                         @Param("major") String major,
                         @Param("grade") String grade,
                         @Param("classId") Long classId,
                         @Param("status") String status,
                         Pageable pageable);

    /**
     * 按关键字和条件组合查询学生（分页），并附带班级名称。
     * <p>
     * 用于页面列表展示，避免服务层再根据 classId 逐条查询班级信息。
     */
    @Query(value = """
            select s.id as id, s.studentNo as studentNo, s.name as name, s.gender as gender,
                   s.major as major, s.grade as grade, s.status as status,
                   s.classId as classId, c.className as className
            from Student s
            left join ClassInfo c on c.id = s.classId
            where (:keyword is null or :keyword = ''
                   or s.studentNo like concat('%', :keyword, '%')
                   or s.name like concat('%', :keyword, '%')
                   or s.phone like concat('%', :keyword, '%')
                   or s.email like concat('%', :keyword, '%'))
              and (:gender is null or :gender = '' or s.gender = :gender)
              and (:major is null or :major = '' or s.major = :major)
              and (:grade is null or :grade = '' or s.grade = :grade)
              and (:classId is null or s.classId = :classId)
              and (:status is null or :status = '' or s.status = :status)
            """,
            countQuery = """
            select count(s) from Student s
            where (:keyword is null or :keyword = ''
                   or s.studentNo like concat('%', :keyword, '%')
                   or s.name like concat('%', :keyword, '%')
                   or s.phone like concat('%', :keyword, '%')
                   or s.email like concat('%', :keyword, '%'))
              and (:gender is null or :gender = '' or s.gender = :gender)
              and (:major is null or :major = '' or s.major = :major)
              and (:grade is null or :grade = '' or s.grade = :grade)
              and (:classId is null or s.classId = :classId)
              and (:status is null or :status = '' or s.status = :status)
            """)
    Page<StudentClassView> searchWithClass(@Param("keyword") String keyword,
                                           @Param("gender") String gender,
                                           @Param("major") String major,
                                           @Param("grade") String grade,
                                           @Param("classId") Long classId,
                                           @Param("status") String status,
                                           Pageable pageable);

    /**
     * 学生 + 班级名称的投影视图。
     */
    interface StudentClassView {

        Long getId();

        String getStudentNo();

        String getName();

        String getGender();

        String getMajor();

        String getGrade();

        String getStatus();

        Long getClassId();

        String getClassName();
    }
}
