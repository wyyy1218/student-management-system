package com.sms.dto;

import lombok.Data;

/*
 * 学生下拉选项传输对象，提供选择器所需的学生编号与姓名。
 */
@Data
public class StudentSimpleDTO {
    private Integer studentId;
    private String studentNumber;
    private String name;
}













