package com.friend_match.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.http.Cookie;

import com.friend_match.project.dto.GithubUserInfo;
import com.friend_match.project.service.interface1.GithubOuthService;

@Tag(name = "第三方登录")
@RestController
@RequestMapping("/api/oauth/github")
public class GithubOuthController {
    @Autowired
    private GithubOuthService githubOuthService;
    @GetMapping("/login")
     public void authorize(HttpServletResponse response) throws IOException {
        String authUrl = githubOuthService.getAuthorizationUrl();
        response.sendRedirect(authUrl);  // 重定向到 GitHub
    }
    // **
    //  * 第二步：GitHub 授权后的回调接口
    //  * GitHub 会重定向到这里，并带上 code 参数
    //  */
    @GetMapping("/callback")
    public void callback(
            @RequestParam("code") String code,
            HttpServletResponse response
    ) throws IOException {
        // 1. 用 code 换取 access_token
        String accessToken = githubOuthService.getAccessToken(code);
        
        // 2. 用 token 获取用户信息
        GithubUserInfo userInfo = githubOuthService.getUserInfo(accessToken);
        
        // 3. 登录或注册，获取 JWT
        String jwtToken = githubOuthService.loginOrRegister(userInfo);
        
         // 4. 设置 Cookie（新增这部分）
        Cookie cookie = new Cookie("token", jwtToken);
        cookie.setPath("/");                 // 所有路径可访问
        cookie.setMaxAge(7 * 24 * 60 * 60);  // 7天有效期
        // cookie.setHttpOnly(true);         // 可选：防止 JS 读取
        response.addCookie(cookie);
    
    // 5. 重定向回前端首页（不需要带 token 参数了）
        response.sendRedirect("http://localhost:5173/#/pages/index/index");
    }
    

}
