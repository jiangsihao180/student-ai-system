package com.campus.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 教师实体，对应数据库表 teacher。
 */
@Data
@Entity
@Table(name = "teacher")
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "teacher_no", unique = true, length = 20)
    private String teacherNo;

    @Column(length = 50)
    private String name;

    @Column(length = 10)
    private String gender;

    @Column(length = 20)
    private String title;

    @Column(length = 50)
    private String college;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 500)
    private String description;
}
