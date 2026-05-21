package com.sms.dto;

import lombok.Data;

import java.util.List;

/*
 * 学生详情视图对象，聚合学生基本信息、班级信息与选课成绩。
 */
@Data
public class StudentDetailDTO {
    private StudentDTO basicInfo;
    private ClassInfoDTO classInfo;
    private List<StudentCourseDTO> courseEnrollments;
}



