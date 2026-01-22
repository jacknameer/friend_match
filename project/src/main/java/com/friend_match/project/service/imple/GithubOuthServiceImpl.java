package com.friend_match.project.service.imple;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.friend_match.project.config.GithubConfig;
import com.friend_match.project.service.interface1.GithubOuthService;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.friend_match.project.mapper.UserMapper;

import com.friend_match.project.utils.JwtUtils;
import com.friend_match.project.dto.GithubUserInfo;
import com.friend_match.project.entity.user;

import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Service
public class GithubOuthServiceImpl implements GithubOuthService {
    @Autowired
    private GithubConfig githubConfig;
    @Autowired
    private UserMapper userMapper;

    // OkHttp 客户端，用于发 HTTP 请求
    private final OkHttpClient httpClient = new OkHttpClient();
    // JSON 解析器
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getAuthorizationUrl() {
        return "https://github.com/login/oauth/authorize" +
                "?client_id=" + githubConfig.getClientId() +
                "&redirect_uri=" + githubConfig.getRedirectUri() +
                "&scope=user:email";
    }

    @Override
    public String getAccessToken(String code) {
        // 构建请求体
        RequestBody body = new FormBody.Builder()
                .add("client_id", githubConfig.getClientId())
                .add("client_secret", githubConfig.getClientSecret())
                .add("code", code)
                .build();
        // 构建请求
        Request request = new Request.Builder()
                .url("https://github.com/login/oauth/access_token")
                .addHeader("Accept", "application/json") // 要求返回 JSON
                .post(body)
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("=== GitHub Token 响应 ===");
            System.out.println(responseBody);
            // 解析 JSON，提取 access_token
            var jsonNode = objectMapper.readTree(responseBody);
            if (jsonNode.has("error")) {
                throw new RuntimeException("GitHub 返回错误: " + jsonNode.get("error_description").asText());
            }
            String token = jsonNode.get("access_token").asText();
            System.out.println("=== Access Token: " + token);
            return token;
        } catch (IOException e) {
            throw new RuntimeException("获取 GitHub Token 失败", e);
        }
    }

    @Override
    public GithubUserInfo getUserInfo(String accessToken) {
        Request request = new Request.Builder()
                .url("https://api.github.com/user")
                .addHeader("Authorization", "Bearer " + accessToken)
                .get()
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("=== GitHub 用户信息响应 ===");
            System.out.println(responseBody);
            // 解析 JSON 为 GithubUserInfo 对象
            return objectMapper.readValue(responseBody, GithubUserInfo.class);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("获取 GitHub 用户信息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 4. 登录或注册
     */
    @Override
    public String loginOrRegister(GithubUserInfo githubUserInfo) {
        // 根据 GitHub ID 查找用户
        QueryWrapper<user> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("github_id", githubUserInfo.getId());
        user existingUser = userMapper.selectOne(queryWrapper);

        if (existingUser != null) {
            // 用户已存在，直接登录，返回 JWT
            return JwtUtils.generateToken(existingUser.getId(), existingUser.getUsername());
        }

        // 用户不存在，自动注册
        user newUser = new user();
        newUser.setGithubId(githubUserInfo.getId());
        newUser.setUsername(githubUserInfo.getLogin()); // GitHub 用户名
        newUser.setNickname(githubUserInfo.getName()); // 昵称
        newUser.setAvatarUrl(githubUserInfo.getAvatar_url()); // 头像
        newUser.setEmail(githubUserInfo.getEmail()); // 邮箱
        // GitHub 登录不需要密码，设置一个随机占位密码
        newUser.setPassword("GITHUB_USER_" + System.currentTimeMillis());
        newUser.setStatus(0);
        newUser.setRole(0);
        newUser.setDeleted(0);

        userMapper.insert(newUser);

        // 返回 JWT
        return JwtUtils.generateToken(newUser.getId(), newUser.getUsername());
    }

}
