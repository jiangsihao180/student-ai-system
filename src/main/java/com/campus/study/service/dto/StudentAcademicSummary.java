package com.campus.study.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学生学业概览 DTO，封装学生的修读课程数、已获学分与平均成绩，
 * 方便前端展示及后续 AI/RAG 问答上下文组装。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAcademicSummary {

    /** 学生主键 ID */
    private Long studentId;

    /** 学号 */
    private String studentNo;

    /** 学生姓名 */
    private String studentName;

    /** 专业 */
    private String major;

    /** 年级 */
    private String grade;

    /** 选课总门数 */
    private long totalCourseCount;

    /** 已出分课程门数 */
    private long gradedCourseCount;

    /** 已及格课程门数（score >= 60） */
    private long passedCourseCount;

    /** 累计已获学分（及格课程学分之和） */
    private double totalCreditsEarned;

    /** 已出分课程平均分（无成绩记录时为 null） */
    private Double averageScore;
}
