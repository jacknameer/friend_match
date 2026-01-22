package com.friend_match.project.service.interface1;

import com.friend_match.project.dto.GithubUserInfo;

public interface GithubOuthService {
     /**
     * 获取 GitHub 授权页面 URL
     * 用户点击"GitHub登录"后，前端跳转到这个 URL
     * @return GitHub 授权页面地址
     */
    String getAuthorizationUrl();
    
    /**
     * 用授权码换取 Access Token
     * GitHub 回调时会带上 code 参数，用它换取 token
     * @param code GitHub 回调带来的授权码
     * @return access_token
     */
    String getAccessToken(String code);
    
    /**
     * 用 Access Token 获取 GitHub 用户信息
     * @param accessToken 访问令牌
     * @return GitHub 用户信息
     */
    GithubUserInfo getUserInfo(String accessToken);
    
    /**
     * GitHub 登录/注册一体化
     * 如果用户不存在则自动注册，存在则直接登录
     * @param githubUserInfo GitHub 用户信息
     * @return JWT Token
     */
    String loginOrRegister(GithubUserInfo githubUserInfo);

}
