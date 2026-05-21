package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/*
 * 用户账户传输对象，包含登录凭据、角色及联系方式等基础信息。
 */
@Data
public class UserDTO {
    private Integer userId;
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password;
    
    @NotBlank(message = "角色不能为空")
    private String role;
    
    private String email;
    private String phone;
    private Boolean isActive;
}

