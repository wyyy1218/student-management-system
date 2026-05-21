package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 请假申请实体类
 */
@Data
@TableName("leave_applications")
public class LeaveApplication {
    @TableId(type = IdType.AUTO)
    private Integer leaveId;
    private Integer studentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private Integer approvedBy;
    private LocalDateTime approvedTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

