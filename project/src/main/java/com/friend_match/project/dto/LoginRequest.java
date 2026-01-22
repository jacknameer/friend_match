package com.friend_match.project.dto;

import lombok.Data;

/**
 * 登录请求对象
 */
@Data
public class LoginRequest {
    /**
     * 用户名
     */
    private String account;

    /**
     * 密码
     */
    private String password;
}
