package com.campus.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;

/**
 * 学生实体，对应数据库表 student。
 */
@Data
@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_no", unique = true, length = 20)
    private String studentNo;

    @Column(length = 50)
    private String name;

    @Column(length = 10)
    private String gender;

    private LocalDate birthDate;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    private Long classId;

    @Column(length = 50)
    private String major;

    @Column(length = 10)
    private String grade;

    private LocalDate enrollmentDate;

    @Column(length = 10)
    private String status;

    @Column(length = 255)
    private String remark;
}
