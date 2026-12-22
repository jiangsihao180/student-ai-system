package com.campus.study.repository;

import com.campus.study.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 课程数据访问层，对应数据库表 course。
 */
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * 按课程编号精确查询课程。
     */
    Optional<Course> findByCourseNo(String courseNo);

    /**
     * 判断课程编号是否已存在。
     */
    boolean existsByCourseNo(String courseNo);

    /**
     * 查询某位教师开设的全部课程。
     */
    List<Course> findByTeacherId(Long teacherId);

    /**
     * 查询某个学期的全部课程。
     */
    List<Course> findBySemester(String semester);

    /**
     * 查询某个课程类型（如“必修”“选修”）的全部课程。
     */
    List<Course> findByType(String type);

    /**
     * 统计某位教师开设的课程数量。
     */
    long countByTeacherId(Long teacherId);

    /**
     * 按关键字和条件组合查询课程（分页）。
     * <p>
     * keyword 模糊匹配课程编号、课程名称、课程描述；其余参数为精确匹配。
     */
    @Query("""
            select c from Course c
            where (:keyword is null or :keyword = ''
                   or c.courseNo like concat('%', :keyword, '%')
                   or c.name like concat('%', :keyword, '%')
                   or c.description like concat('%', :keyword, '%'))
              and (:type is null or :type = '' or c.type = :type)
              and (:semester is null or :semester = '' or c.semester = :semester)
              and (:teacherId is null or c.teacherId = :teacherId)
            """)
    Page<Course> search(@Param("keyword") String keyword,
                        @Param("type") String type,
                        @Param("semester") String semester,
                        @Param("teacherId") Long teacherId,
                        Pageable pageable);

    /**
     * 按关键字和条件组合查询课程（分页），并附带授课教师信息。
     */
    @Query(value = """
            select c.id as id, c.courseNo as courseNo, c.name as name, c.credit as credit,
                   c.hours as hours, c.type as type, c.semester as semester,
                   c.description as description, c.teacherId as teacherId,
                   t.name as teacherName, t.title as teacherTitle, t.college as teacherCollege
            from Course c
            left join Teacher t on t.id = c.teacherId
            where (:keyword is null or :keyword = ''
                   or c.courseNo like concat('%', :keyword, '%')
                   or c.name like concat('%', :keyword, '%')
                   or c.description like concat('%', :keyword, '%'))
              and (:type is null or :type = '' or c.type = :type)
              and (:semester is null or :semester = '' or c.semester = :semester)
              and (:teacherId is null or c.teacherId = :teacherId)
            """,
            countQuery = """
            select count(c) from Course c
            where (:keyword is null or :keyword = ''
                   or c.courseNo like concat('%', :keyword, '%')
                   or c.name like concat('%', :keyword, '%')
                   or c.description like concat('%', :keyword, '%'))
              and (:type is null or :type = '' or c.type = :type)
              and (:semester is null or :semester = '' or c.semester = :semester)
              and (:teacherId is null or c.teacherId = :teacherId)
            """)
    Page<CourseTeacherView> searchWithTeacher(@Param("keyword") String keyword,
                                              @Param("type") String type,
                                              @Param("semester") String semester,
                                              @Param("teacherId") Long teacherId,
                                              Pageable pageable);

    /**
     * 课程 + 授课教师的投影视图。
     */
    interface CourseTeacherView {

        Long getId();

        String getCourseNo();

        String getName();

        Double getCredit();

        Integer getHours();

        String getType();

        String getSemester();

        String getDescription();

        Long getTeacherId();

        String getTeacherName();

        String getTeacherTitle();

        String getTeacherCollege();
    }
}
