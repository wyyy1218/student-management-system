package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/*
 * 学生基础信息传输对象，用于维护学号、个人信息及所属班级要素。
 */
@Data
public class StudentDTO {
    private Integer studentId;
    
    @NotBlank(message = "学号不能为空")
    private String studentNumber;
    
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    @NotBlank(message = "性别不能为空")
    private String gender;
    
    private Integer age;
    
    private Integer classId;
    private String guardianContact;
    private String homeAddress;
    
    // 关联班级与班主任的展示信息
    private String className;
    private String headTeacherName; // 班主任姓名
}

