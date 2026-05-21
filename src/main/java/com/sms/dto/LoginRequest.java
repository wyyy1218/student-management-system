package com.sms.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/*
 * 登录请求传输对象，封装用户名与密码等认证信息。
 */
@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}

