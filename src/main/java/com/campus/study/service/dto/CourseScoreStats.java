package com.campus.study.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 课程成绩统计结果 DTO，封装某门课程（可选指定学期）的选课人数与成绩分布指标。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseScoreStats {

    /** 课程主键 ID */
    private Long courseId;

    /** 课程编号 */
    private String courseNo;

    /** 课程名称 */
    private String courseName;

    /** 统计学期（为空表示统计全部学期） */
    private String semester;

    /** 选课总人次 */
    private long totalCount;

    /** 已录入成绩人数 */
    private long gradedCount;

    /** 及格人数（score >= 60） */
    private long passCount;

    /** 及格率（0~1 之间，无已出分记录时为 0.0） */
    private double passRate;

    /** 平均分（无已出分记录时为 null） */
    private Double averageScore;

    /** 最高分（无已出分记录时为 null） */
    private Double maxScore;

    /** 最低分（无已出分记录时为 null） */
    private Double minScore;
}
