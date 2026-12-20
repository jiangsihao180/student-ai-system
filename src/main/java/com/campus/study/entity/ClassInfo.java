package com.campus.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 班级实体，对应数据库表 class_info。
 */
@Data
@Entity
@Table(name = "class_info")
public class ClassInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_name", unique = true, length = 50)
    private String className;

    @Column(length = 50)
    private String major;

    @Column(length = 10)
    private String grade;

    private Long advisorId;

    @Column(length = 255)
    private String description;
}
