package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/*
 * 请假申请传输对象，记录请假时间段、原因、审批状态及关联学生信息。
 */
@Data
public class LeaveApplicationDTO {
    private Integer leaveId;
    
    @NotNull(message = "学生ID不能为空")
    private Integer studentId;
    
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    @NotBlank(message = "请假原因不能为空")
    private String reason;
    
    private String status;
    
    // 审批人信息
    private Integer approvedBy;
    private String approvedByName;
    
    // 关联学生的学籍信息
    private String studentNumber;
    private String studentName;
}

