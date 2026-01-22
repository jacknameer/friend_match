package com.friend_match.project.service.interface1;

import java.util.List;

import com.friend_match.project.entity.user;

public interface userservice {
    // 注册
    public Long userRegister(String account, String password, String checkpassword);

    // 登录
    public String userLogin(String account, String password);

    // 根据token查询用户
    public user getCurrentUser(String token);

    // 更新修改用户信息
    public user updateUser(user user);

    // 按照标签搜索用户
    public List<user> searchByTags(List<String> tags);

    /**
     * 匹配用户 - 根据标签相似度推荐
     * 
     * @param userId 当前用户ID
     * @param topN   返回前N个匹配用户
     * @return 匹配的用户列表
     */
    List<user> matchUsers(Long userId, int topN);

    user getById(String id);

}
