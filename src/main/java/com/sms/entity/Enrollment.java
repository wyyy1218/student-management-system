package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 选课实体类
 */
@Data
@TableName("enrollments")
public class Enrollment {
    @TableId(type = IdType.AUTO)
    private Integer enrollmentId;
    private Integer studentId;
    private Integer courseId;
    private LocalDate enrollmentDate;
    private String status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

