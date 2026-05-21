package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/*
 * 通知发送传输对象，承载通知正文、收件范围与统计数据。
 */
@Data
public class NotificationDTO {
    private Integer notificationId;
    
    @NotBlank(message = "通知标题不能为空")
    private String title;
    
    @NotBlank(message = "通知内容不能为空")
    private String content;
    
    private Integer senderId;
    private String senderName;
    
    @NotBlank(message = "接收对象类型不能为空")
    private String targetType; // 全体、班级、学生、家长等类型
    
    private List<Integer> targetIds; // 接收对象ID列表，用于精准推送
    
    private String sendTime;
    
    // 派发统计信息
    private Integer targetCount; // 实际接收人数
}

