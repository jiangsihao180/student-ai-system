package com.campus.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 课程实体，对应数据库表 course。
 */
@Data
@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_no", unique = true, length = 20)
    private String courseNo;

    @Column(length = 100)
    private String name;

    private Double credit;

    private Integer hours;

    @Column(length = 10)
    private String type;

    private Long teacherId;

    @Column(length = 20)
    private String semester;

    @Column(length = 500)
    private String description;
}
