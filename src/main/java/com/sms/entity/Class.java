package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/*
 * 班级实体类
 */
@Data
@EqualsAndHashCode(of = "classId")
@TableName("classes")
public class Class {
    @TableId(type = IdType.AUTO)
    private Integer classId;
    private String className;
    private String grade;
    private Integer headTeacherId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

