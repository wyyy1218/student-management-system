package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 课程实体类
 */
@Data
@TableName("courses")
public class Course {
    @TableId(type = IdType.AUTO)
    private Integer courseId;
    private String courseCode;
    private String courseName;
    private Integer credit;
    private Integer teacherId;
    private String description;
    private Integer capacity;
    private Integer enrolledCount;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

