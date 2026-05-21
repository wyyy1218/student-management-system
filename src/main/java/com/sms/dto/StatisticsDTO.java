package com.sms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/*
 * 仪表盘统计数据传输对象，汇总基础、成绩、考勤及分布类指标。
 */
@Data
public class StatisticsDTO {
    // 基础数量指标
    private Long totalStudents;
    private Long totalCourses;
    private Long totalClasses;
    private Long totalTeachers;
    
    // 成绩概览指标
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;
    private Long passCount; // 及格人数（>=60）
    private Long failCount; // 不及格人数（<60）
    
    // 考勤概览指标
    private BigDecimal attendanceRate; // 出勤率
    private Long presentCount; // 出勤人数
    private Long absentCount; // 缺勤人数
    private Long leaveCount; // 请假人数
    
    // 班级维度统计
    private List<Map<String, Object>> classStatistics;
    
    // 性别维度统计
    private List<Map<String, Object>> genderStatistics;

    // 成绩分布数据
    private List<Map<String, Object>> scoreDistribution;
}

