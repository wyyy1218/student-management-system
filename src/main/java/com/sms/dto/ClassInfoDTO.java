package com.sms.dto;

import lombok.Data;

/*
 * 班级基础信息传输对象，描述班级名称、年级及班主任联系方式。
 */
@Data
public class ClassInfoDTO {
    private Integer classId;
    private String className;
    private String grade;
    private String headTeacherName;
    private String headTeacherContact;
}



