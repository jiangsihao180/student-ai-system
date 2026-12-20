package com.campus.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

/**
 * 学生选课与成绩实体，对应数据库表 sc。
 * (student_id, course_id, semester) 联合唯一，保证同一学生同一学期同一门课只选一次。
 */
@Data
@Entity
@Table(name = "sc",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id", "semester"}))
public class StudentCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(length = 20)
    private String semester;

    private Double score;

    @Column(length = 10)
    private String status;
}
