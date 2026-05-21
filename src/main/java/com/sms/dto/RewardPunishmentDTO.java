package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/*
 * 奖励与处分记录传输对象，记录事件类型、内容及相关人员信息。
 */
@Data
public class RewardPunishmentDTO {
    private Integer rpId;
    
    @NotNull(message = "学生ID不能为空")
    private Integer studentId;
    
    @NotBlank(message = "类型不能为空")
    private String type;
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "描述不能为空")
    private String description;
    
    @NotNull(message = "日期不能为空")
    private LocalDate issueDate;
    
    @NotNull(message = "颁发人不能为空")
    private Integer issuedBy;
    
    // 关联学生与颁发人的展示字段
    private String studentNumber;
    private String studentName;
    private String issuedByName;
}

