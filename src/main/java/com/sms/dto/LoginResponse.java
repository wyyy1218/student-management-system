package com.sms.dto;

import lombok.Data;

/*
 * 登录响应传输对象，返回令牌、角色以及用户标识。
 */
@Data
public class LoginResponse {
    private String token;
    private String username;
    private String role;
    private Integer userId;
}

