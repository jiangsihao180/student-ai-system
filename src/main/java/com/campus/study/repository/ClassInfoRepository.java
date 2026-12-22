package com.campus.study.repository;

import com.campus.study.entity.ClassInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 班级数据访问层，对应数据库表 class_info。
 */
public interface ClassInfoRepository extends JpaRepository<ClassInfo, Long> {

    /**
     * 按班级名称精确查询班级。
     */
    Optional<ClassInfo> findByClassName(String className);

    /**
     * 判断班级名称是否已存在。
     */
    boolean existsByClassName(String className);

    /**
     * 查询某个专业的全部班级。
     */
    List<ClassInfo> findByMajor(String major);

    /**
     * 查询某个年级的全部班级。
     */
    List<ClassInfo> findByGrade(String grade);

    /**
     * 查询某位教师担任班主任（导师）的全部班级。
     */
    List<ClassInfo> findByAdvisorId(Long advisorId);

    /**
     * 按关键字和条件组合查询班级（分页）。
     * <p>
     * keyword 模糊匹配班级名称、专业、描述；其余参数为精确匹配。
     */
    @Query("""
            select ci from ClassInfo ci
            where (:keyword is null or :keyword = ''
                   or ci.className like concat('%', :keyword, '%')
                   or ci.major like concat('%', :keyword, '%')
                   or ci.description like concat('%', :keyword, '%'))
              and (:major is null or :major = '' or ci.major = :major)
              and (:grade is null or :grade = '' or ci.grade = :grade)
            """)
    Page<ClassInfo> search(@Param("keyword") String keyword,
                           @Param("major") String major,
                           @Param("grade") String grade,
                           Pageable pageable);

    /**
     * 按关键字和条件组合查询班级（分页），并附带班主任（导师）姓名。
     */
    @Query(value = """
            select ci.id as id, ci.className as className, ci.major as major,
                   ci.grade as grade, ci.advisorId as advisorId,
                   t.name as advisorName, ci.description as description
            from ClassInfo ci
            left join Teacher t on t.id = ci.advisorId
            where (:keyword is null or :keyword = ''
                   or ci.className like concat('%', :keyword, '%')
                   or ci.major like concat('%', :keyword, '%')
                   or ci.description like concat('%', :keyword, '%'))
              and (:major is null or :major = '' or ci.major = :major)
              and (:grade is null or :grade = '' or ci.grade = :grade)
            """,
            countQuery = """
            select count(ci) from ClassInfo ci
            where (:keyword is null or :keyword = ''
                   or ci.className like concat('%', :keyword, '%')
                   or ci.major like concat('%', :keyword, '%')
                   or ci.description like concat('%', :keyword, '%'))
              and (:major is null or :major = '' or ci.major = :major)
              and (:grade is null or :grade = '' or ci.grade = :grade)
            """)
    Page<ClassInfoAdvisorView> searchWithAdvisor(@Param("keyword") String keyword,
                                                 @Param("major") String major,
                                                 @Param("grade") String grade,
                                                 Pageable pageable);

    /**
     * 班级 + 班主任（导师）的投影视图。
     */
    interface ClassInfoAdvisorView {

        Long getId();

        String getClassName();

        String getMajor();

        String getGrade();

        Long getAdvisorId();

        String getAdvisorName();

        String getDescription();
    }
}
