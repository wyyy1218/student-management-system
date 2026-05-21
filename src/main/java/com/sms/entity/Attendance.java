package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 考勤实体类
 */
@Data
@TableName("attendance")
public class Attendance {
    @TableId(type = IdType.AUTO)
    private Integer attendanceId;
    private Integer studentId;
    private Integer courseId;
    private LocalDate attendanceDate;
    private String status;
    private String notes;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

