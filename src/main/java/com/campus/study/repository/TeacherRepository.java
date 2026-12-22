package com.campus.study.repository;

import com.campus.study.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 教师数据访问层，对应数据库表 teacher。
 */
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    /**
     * 按工号精确查询教师。
     */
    Optional<Teacher> findByTeacherNo(String teacherNo);

    /**
     * 判断工号是否已存在。
     */
    boolean existsByTeacherNo(String teacherNo);

    /**
     * 按职称查询教师。
     */
    List<Teacher> findByTitle(String title);

    /**
     * 按学院查询教师。
     */
    List<Teacher> findByCollege(String college);

    /**
     * 按关键字和条件组合查询教师（分页）。
     * <p>
     * keyword 模糊匹配工号、姓名、职称、学院；其余参数为精确匹配。
     */
    @Query("""
            select t from Teacher t
            where (:keyword is null or :keyword = ''
                   or t.teacherNo like concat('%', :keyword, '%')
                   or t.name like concat('%', :keyword, '%')
                   or t.title like concat('%', :keyword, '%')
                   or t.college like concat('%', :keyword, '%'))
              and (:title is null or :title = '' or t.title = :title)
              and (:college is null or :college = '' or t.college = :college)
            """)
    Page<Teacher> search(@Param("keyword") String keyword,
                         @Param("title") String title,
                         @Param("college") String college,
                         Pageable pageable);
}
