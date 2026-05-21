package com.sms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 成绩实体类
 */
@Data
@TableName("grades")
public class Grade {
    @TableId(type = IdType.AUTO)
    private Integer gradeId;
    private Integer enrollmentId;
    private BigDecimal examScore;
    private BigDecimal usualScore;
    private BigDecimal totalScore;
    private LocalDate gradeDate;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}

