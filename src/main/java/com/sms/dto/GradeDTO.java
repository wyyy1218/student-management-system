package com.sms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * 成绩记录传输对象，包含成绩分项分数以及关联的学生与课程信息。
 */
@Data
public class GradeDTO {
    private Integer gradeId;
    private Integer enrollmentId;
    private BigDecimal examScore;
    private BigDecimal usualScore;
    private BigDecimal totalScore;
    private LocalDate gradeDate;
    
    // 关联学生与课程的展示字段
    private Integer studentId;
    private String studentNumber;
    private String studentName;
    private Integer courseId;
    private String courseName;
    private String courseCode;
    private Integer credits;
    private String gradeLevel;
}

