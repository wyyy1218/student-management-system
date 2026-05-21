package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/*
 * 家长信息传输对象，整合家长与学生的关联关系以及账户联系方式。
 */
@Data
public class ParentDTO {
    private Integer parentId;
    
    @NotNull(message = "学生ID不能为空")
    private Integer studentId;
    
    @NotBlank(message = "关系不能为空")
    private String relationship;
    
    private String workplace;
    
    // 关联学生与账号的展示字段
    private String studentName;
    private String studentNumber;
    private String username;
    private String email;
    private String phone;
}

