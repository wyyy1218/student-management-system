package com.sms.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 家长实体类
 */
@Data
@TableName("parents")
public class Parent {
    @TableId("parent_id")
    private Integer parentId;
    private Integer studentId;
    private String relationship;
    private String workplace;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

