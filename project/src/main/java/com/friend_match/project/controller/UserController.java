package com.friend_match.project.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.friend_match.project.dto.LoginRequest;
import com.friend_match.project.dto.RegisterRequest;
import com.friend_match.project.entity.user;
import com.friend_match.project.service.interface1.userservice;
import com.friend_match.project.utils.JwtUtils;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.friend_match.project.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")

public class UserController {
    @Autowired
    private userservice userservice;

    @PostMapping("/register")
    public Result<Long> userRegister(@RequestBody RegisterRequest request) {
        return Result.success(userservice.userRegister(request.getAccount(), request.getPassword(), request.getCheckpassword()));
    }

    @PostMapping("/login")
    public Result<String> userLogin(@RequestBody LoginRequest request) {
        return Result.success(userservice.userLogin(request.getAccount(), request.getPassword()));
    }

    @GetMapping("/getCurrentUser")
    public Result<user> getCurrentUser(@CookieValue(value = "token", required = false) String token) {
        if (token == null || token.isEmpty()) {
        return Result.error("未登录");
    }
        return Result.success(userservice.getCurrentUser(token));
    }

    @PutMapping("/updateUser")
    public Result<user> updateUser(@CookieValue(value = "token", required = false) String token,@RequestBody user user) {
        // 1. 解析 Token 获取当前用户 ID
        if (token == null) {
        return Result.error("未登录");
    }
        Long currentUserId = JwtUtils.getUserIdFromToken(token);
        user.setId(currentUserId);
        return Result.success(userservice.updateUser(user));
    }

    @GetMapping("/searchByTags")
    public Result<List<user>> searchByTags(@RequestParam List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Result.error("请选择至少一个标签");
        }
        return Result.success(userservice.searchByTags(tags));
    }

    @GetMapping("/match")
    public Result<List<user>> matchUsers(
            @CookieValue(value = "token", required = false) String token,
            @RequestParam(defaultValue = "10") int topN) {

        Long userId = JwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("请先登录");
        }

        List<user> matchedUsers = userservice.matchUsers(userId, topN);
        return Result.success(matchedUsers);
    }
    
    @GetMapping("/get/{id}")
    public Result<user> getUserById(@PathVariable String id) {
        user userInfo = userservice.getById(id);
        if (userInfo == null) {
            return Result.error("用户不存在");
        }
        userInfo.setPassword(null);
        return Result.success(userInfo);
}

}
