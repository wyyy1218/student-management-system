package com.sms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * 学生选课及成绩视图对象，联合选课状态与成绩结果用于详情展示。
 */
@Data
public class StudentCourseDTO {
    private Integer enrollmentId;
    private Integer courseId;
    private String courseCode;
    private String courseName;
    private Integer credit;
    private String teacherName;
    private LocalDate enrollmentDate;
    private String status;

    private BigDecimal examScore;
    private BigDecimal usualScore;
    private BigDecimal totalScore;
    private LocalDate gradeDate;
}



