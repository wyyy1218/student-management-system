package com.sms.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 学生实体类
 */
@Data
@TableName("students")
public class Student {
    @TableId("student_id")
    private Integer studentId;
    private String studentNumber;
    private String name;
    private String gender;
    private Integer age;
    private Integer classId;
    private String guardianContact;
    private String homeAddress;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

