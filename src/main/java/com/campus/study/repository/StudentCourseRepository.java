package com.campus.study.repository;

import com.campus.study.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 学生选课与成绩数据访问层，对应数据库表 sc。
 * <p>
 * 表 sc 中的 student_id、course_id、semester 组合唯一，表示同一学生同一学期只能选同一门课一次。
 */
public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    /**
     * 查询某位学生的全部选课记录。
     */
    List<StudentCourse> findByStudentId(Long studentId);

    /**
     * 查询某位学生的全部选课记录，按学期倒序排列（最新学期在前）。
     */
    List<StudentCourse> findByStudentIdOrderBySemesterDesc(Long studentId);

    /**
     * 查询某门课程的全部选课记录。
     */
    List<StudentCourse> findByCourseId(Long courseId);

    /**
     * 查询某门课程的全部选课记录，按成绩从高到低排列。
     */
    List<StudentCourse> findByCourseIdOrderByScoreDesc(Long courseId);

    /**
     * 查询某位学生在指定学期的全部选课记录。
     */
    List<StudentCourse> findByStudentIdAndSemester(Long studentId, String semester);

    /**
     * 查询某门课程在指定学期的全部选课记录。
     */
    List<StudentCourse> findByCourseIdAndSemester(Long courseId, String semester);

    /**
     * 按“学生 + 课程 + 学期”唯一键查询选课记录。
     */
    Optional<StudentCourse> findByStudentIdAndCourseIdAndSemester(Long studentId, Long courseId, String semester);

    /**
     * 判断某位学生是否已经在指定学期选过某门课程。
     */
    boolean existsByStudentIdAndCourseIdAndSemester(Long studentId, Long courseId, String semester);

    /**
     * 统计某门课程的选课人数。
     */
    long countByCourseId(Long courseId);

    /**
     * 统计某位学生在指定学期的选课数量。
     */
    long countByStudentIdAndSemester(Long studentId, String semester);

    /**
     * 计算某门课程的平均成绩。
     * <p>
     * semester 为空时统计该课程所有学期的成绩；没有成绩记录时返回 {@code null}。
     */
    @Query("""
            select avg(sc.score) from StudentCourse sc
            where sc.courseId = :courseId
              and (:semester is null or :semester = '' or sc.semester = :semester)
            """)
    Double findAverageScore(@Param("courseId") Long courseId, @Param("semester") String semester);

    /**
     * 查询选课明细（学生 + 课程 + 授课教师）。
     * <p>
     * 各筛选参数为 {@code null} 或空字符串时表示不参与过滤：
     * studentKeyword 模糊匹配学号/姓名，courseKeyword 模糊匹配课程编号/课程名称。
     * 结果按学期倒序、学号升序、课程编号升序排列。
     */
    @Query("""
            select sc.id as id, sc.studentId as studentId, s.studentNo as studentNo,
                   s.name as studentName, s.major as studentMajor, s.grade as studentGrade,
                   sc.courseId as courseId, c.courseNo as courseNo, c.name as courseName,
                   c.credit as credit, c.hours as hours, c.type as courseType,
                   sc.semester as semester, sc.score as score, sc.status as status,
                   t.name as teacherName
            from StudentCourse sc
            left join Student s on s.id = sc.studentId
            left join Course c on c.id = sc.courseId
            left join Teacher t on t.id = c.teacherId
            where (:studentId is null or sc.studentId = :studentId)
              and (:courseId is null or sc.courseId = :courseId)
              and (:semester is null or :semester = '' or sc.semester = :semester)
              and (:studentKeyword is null or :studentKeyword = ''
                   or s.studentNo like concat('%', :studentKeyword, '%')
                   or s.name like concat('%', :studentKeyword, '%'))
              and (:courseKeyword is null or :courseKeyword = ''
                   or c.courseNo like concat('%', :courseKeyword, '%')
                   or c.name like concat('%', :courseKeyword, '%'))
            order by sc.semester desc, s.studentNo asc, c.courseNo asc
            """)
    List<StudentCourseDetailView> searchDetails(@Param("studentId") Long studentId,
                                                @Param("courseId") Long courseId,
                                                @Param("semester") String semester,
                                                @Param("studentKeyword") String studentKeyword,
                                                @Param("courseKeyword") String courseKeyword);

    /**
     * 选课明细投影视图，包含学生、课程、授课教师及成绩信息。
     */
    interface StudentCourseDetailView {

        Long getId();

        Long getStudentId();

        String getStudentNo();

        String getStudentName();

        String getStudentMajor();

        String getStudentGrade();

        Long getCourseId();

        String getCourseNo();

        String getCourseName();

        Double getCredit();

        Integer getHours();

        String getCourseType();

        String getSemester();

        Double getScore();

        String getStatus();

        String getTeacherName();
    }
}
