package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 奖励处分实体类
 */
@Data
@TableName("reward_punishments")
public class RewardPunishment {
    @TableId(type = IdType.AUTO)
    private Integer rpId;
    private Integer studentId;
    private String type;
    private String title;
    private String description;
    private LocalDate issueDate;
    private Integer issuedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

