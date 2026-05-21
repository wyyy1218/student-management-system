package com.sms.dto;

import lombok.Data;

import java.time.LocalDate;

/*
 * 考勤记录传输对象，封装考勤日期、状态及关联的学生与课程信息。
 */
@Data
public class AttendanceDTO {
    private Integer attendanceId;
    private Integer studentId;
    private Integer courseId;
    private LocalDate attendanceDate;
    private String status;
    private String notes;
    
    // 关联学生与课程的展示字段，便于前端直接使用
    private String studentNumber;
    private String studentName;
    private String courseName;
}

