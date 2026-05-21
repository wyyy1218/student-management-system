package com.sms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
 * 考勤统计聚合数据，涵盖学生、课程、日期三种维度及总体出勤指标。
 */
@Data
public class AttendanceStatisticsDTO {
    // 按学生聚合的统计结果
    private List<StudentAttendanceStat> studentStats;
    
    // 按课程聚合的统计结果
    private List<CourseAttendanceStat> courseStats;
    
    // 按日期聚合的趋势数据（用于折线图）
    private List<DateAttendanceStat> dateStats;
    
    // 汇总的整体考勤指标
    private BigDecimal overallAttendanceRate; // 总体出勤率
    private Long totalPresentCount; // 总出勤次数
    private Long totalAbsentCount; // 总缺勤次数
    private Long totalLeaveCount; // 总请假次数
    private Long totalLateCount; // 总迟到次数
    private Long totalEarlyLeaveCount; // 总早退次数
    
    /*
     * 学生考勤统计
     */
    @Data
    public static class StudentAttendanceStat {
        private Integer studentId;
        private String studentNumber;
        private String studentName;
        private BigDecimal attendanceRate; // 出勤率
        private Long presentCount; // 出勤次数
        private Long absentCount; // 缺勤次数
        private Long leaveCount; // 请假次数
        private Long lateCount; // 迟到次数
        private Long earlyLeaveCount; // 早退次数
        private Long totalCount; // 总次数
    }
    
    /*
     * 课程考勤统计
     */
    @Data
    public static class CourseAttendanceStat {
        private Integer courseId;
        private String courseName;
        private BigDecimal attendanceRate; // 出勤率
        private Long totalStudents; // 选课学生总数
        private Long presentCount; // 出勤次数
        private Long absentCount; // 缺勤次数
        private Long leaveCount; // 请假次数
        private Long lateCount; // 迟到次数
        private Long earlyLeaveCount; // 早退次数
        private Long totalRecords; // 总记录数
    }
    
    /*
     * 日期考勤统计（用于折线图）
     */
    @Data
    public static class DateAttendanceStat {
        private LocalDate date;
        private Long presentCount; // 出勤次数
        private Long absentCount; // 缺勤次数
        private Long leaveCount; // 请假次数
        private Long lateCount; // 迟到次数
        private Long earlyLeaveCount; // 早退次数
        private Long totalCount; // 总次数
        private BigDecimal attendanceRate; // 当日出勤率
    }
}











