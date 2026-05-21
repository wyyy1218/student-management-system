package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 通知实体类
 */
@Data
@TableName("notifications")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Integer notificationId;
    private String title;
    private String content;
    private Integer senderId;
    private String targetType; // 全体、班级、学生、家长
    private String targetIds; // JSON格式的ID列表
    private LocalDateTime sendTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

