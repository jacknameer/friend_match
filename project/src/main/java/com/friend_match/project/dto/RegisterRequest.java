package com.friend_match.project.dto;

import lombok.Data;

/**
 * 注册请求对象
 */
@Data
public class RegisterRequest {
    /**
     * 用户名
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 确认密码
     */
    private String checkpassword;
}
