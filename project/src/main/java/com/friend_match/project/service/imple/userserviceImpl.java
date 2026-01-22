package com.friend_match.project.service.imple;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.friend_match.project.entity.tag;
import com.friend_match.project.entity.user;
import com.friend_match.project.entity.user_tag;
import com.friend_match.project.mapper.TagMapper;
import com.friend_match.project.mapper.UserMapper;
import com.friend_match.project.mapper.UserTagMapper;
import com.friend_match.project.service.interface1.userservice;
import com.friend_match.project.utils.JwtUtils;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

@Service
public class userserviceImpl implements userservice {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private UserTagMapper userTagMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    // 缓存 Key 前缀
    private static final String USER_CACHE_KEY = "user:login:";
    // 缓存过期时间（秒）
    private static final long CACHE_EXPIRE = 3600; // 1小时

    /**
     * 盐值，用于混淆密码
     */
    private static final String SALT = "smartsite";

    @Override
    public Long userRegister(String account, String password, String checkpassword) {
        // 1. 参数校验
        if (StringUtils.isAnyBlank(account, password, checkpassword)) {
            return null; // 参数为空
        }
        if (password.length() < 6 || checkpassword.length() < 6) {
            return null; // 密码太短
        }
        // 密码和确认密码是否一致
        if (!password.equals(checkpassword)) {
            return null; // 两次密码不一致
        }

        //判断用户类型(手机号/邮箱)
        String phonePattern = "^1[3-9]\\d{9}$"; // 中国手机号
        String emailPattern = "^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"; // 邮箱
        // 用户名不能包含特殊字符（只允许字母数字下划线）
        
        boolean isphone=account.matches(phonePattern);
        boolean isemail=account.matches(emailPattern);

        if (!isphone && !isemail) {
            return null; // 用户名包含特殊字符
        }

        // 2. 用户名是否已存在
        QueryWrapper<user> queryWrapper = new QueryWrapper<>();
        if (isphone) {
            queryWrapper.eq("phone", account);
        } else {
            queryWrapper.eq("email", account);
        }
        long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            return null; // 用户名已存在
        }

        // 3. 密码加密（MD5 + 盐值）
        String encryptedPassword = DigestUtils.md5DigestAsHex((SALT + password).getBytes());

        // 4. 插入数据库
        user newUser = new user();
        if(isphone){
            newUser.setPhone(account);
        }else if(isemail){
            newUser.setEmail(account);
        }
        
        newUser.setUsername(account);
        newUser.setPassword(encryptedPassword);
        newUser.setStatus(0); // 正常状态
        newUser.setRole(0); // 普通用户
        newUser.setDeleted(0); // 未删除

        int saveResult = userMapper.insert(newUser);
        if (saveResult <= 0) {
            return null; // 保存失败
        }

        // 5. 返回用户ID (如果ID是Long类型，需要转换为int，或者修改方法返回类型为Long)
        return newUser.getId();
    }

    @Override
    public String userLogin(String username, String password) {
        if (StringUtils.isAnyBlank(username, password)) {
            return "用户名或密码没有填写";
        }
        if (username.length() < 4) {
            return "用户名不正确";
        }
        if (password.length() < 6) {
            return "密码不正确";
        }
        // 2. ⚠️ 加密密码（你漏了这一步！）
        String encryptedPassword = DigestUtils.md5DigestAsHex((SALT + password).getBytes());
        QueryWrapper<user> querMapper = new QueryWrapper<>();
        querMapper.and(wrapper -> wrapper
                .eq("username", username)
                .or()
                .eq("phone", username)
                .or()
                .eq("email", username));
        querMapper.eq("password", encryptedPassword);
        user u = userMapper.selectOne(querMapper);
        if (u == null) {
            return "用户名或密码错误";
        }
        if (u.getStatus() == 1) {
            return "用户已被封禁";
        }
        if (u.getDeleted() == 1) {
            return "用户已被删除";
        }
        String token = JwtUtils.generateToken(u.getId(), u.getUsername());

        // 缓存到redis
        String cacheKey = USER_CACHE_KEY + u.getId();
        redisTemplate.opsForValue().set(cacheKey, u);
        redisTemplate.expire(cacheKey, CACHE_EXPIRE, TimeUnit.SECONDS);

        return token;

    }

    @Override
    public user getCurrentUser(String token) {
        Long userId = JwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return null;
        }
        // 4. 根据用户ID查询用户
        String cacheKey = USER_CACHE_KEY + userId;
        user cacheUser = (user) redisTemplate.opsForValue().get(cacheKey);
        if (cacheUser != null) {
            return cacheUser;
        }
        user currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            return null; // 用户不存在
        }
        if (currentUser != null) {
            redisTemplate.opsForValue().set(cacheKey, currentUser, CACHE_EXPIRE, TimeUnit.SECONDS);
        }
        // 5. 脱敏处理（不要返回密码等敏感信息！）
        currentUser.setPassword(null);
        return currentUser;

    }

    @Override
    public user updateUser(user user) {
        if (user == null || user.getId() == null) {
            return null;
        }
        user existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            return null; // 用户不存在
        }
        // 3. 安全处理：不允许通过此方法修改敏感字段
        user.setPassword(null); // 不允许修改密码（密码修改应该有专门的方法）
        user.setRole(null); // 不允许修改角色
        user.setStatus(null); // 不允许修改状态
        user.setDeleted(null); // 不允许修改删除标记
        user.setCreateTime(null); // 不允许修改创建时间
        // 4. 执行更新（只更新非null字段）
        int result = userMapper.updateById(user);
        if (result > 0) {
            String cacheKey = USER_CACHE_KEY + user.getId();
            redisTemplate.delete(cacheKey);
        }
        if (result <= 0) {

            return null; // 更新失败
        }
        // 5. 查询并返回更新后的用户信息
        user updatedUser = userMapper.selectById(user.getId());
        updatedUser.setPassword(null); // 脱敏
        return updatedUser;
    }

    @Override
    public List<user> searchByTags(List<String> tags) {

        if (tags == null || tags.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<tag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.in("tag_name", tags);
        List<tag> tagList = tagMapper.selectList(tagQueryWrapper);
        if (tagList == null || tagList.isEmpty()) {
            return new ArrayList<>();
        }
        // tagIds = [1, 2]
        List<Long> tagIds = tagList.stream().map(tag::getId).collect(Collectors.toList());

        QueryWrapper<user_tag> userTagQueryWrapper = new QueryWrapper<>();
        userTagQueryWrapper.in("tag_id", tagIds);
        List<user_tag> userTagList = userTagMapper.selectList(userTagQueryWrapper);
        if (userTagList == null || userTagList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> userIds = userTagList.stream()
                .map(user_tag::getUserId)
                .distinct() // 去重！
                .collect(Collectors.toList());
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<user> userlist = userMapper.selectBatchIds(userIds);
        
        // 为每个用户动态组装 tags 字段
        userlist.forEach(u -> {
            u.setPassword(null); // 脱敏
            // 查询该用户的所有标签
            QueryWrapper<user_tag> utQuery = new QueryWrapper<>();
            utQuery.eq("user_id", u.getId());
            List<user_tag> userTags = userTagMapper.selectList(utQuery);
            if (userTags != null && !userTags.isEmpty()) {
                List<Long> userTagIds = userTags.stream()
                        .map(user_tag::getTagId)
                        .collect(Collectors.toList());
                // 查询标签名称
                List<tag> userTagNames = tagMapper.selectBatchIds(userTagIds);
                List<String> tagNames = userTagNames.stream()
                        .map(tag::getTagName)
                        .collect(Collectors.toList());
                // 转成 JSON 字符串
                try {
                    u.setTags(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(tagNames));
                } catch (Exception e) {
                    u.setTags("[]");
                }
            } else {
                u.setTags("[]");
            }
        });
        
        return userlist;
    }

    @Override
    public List<user> matchUsers(Long userId, int topN) {
        // 1. 获取当前用户的标签ID列表
        QueryWrapper<user_tag> myTagQuery = new QueryWrapper<>();
        myTagQuery.eq("user_id", userId);
        List<user_tag> myTagRecords = userTagMapper.selectList(myTagQuery);
        Set<Long> myTagIds = myTagRecords.stream()
                .map(user_tag::getTagId)
                .collect(Collectors.toSet());
        if (myTagIds.isEmpty()) {
            return new ArrayList<>(); // 没有标签，无法匹配
        }
        // 2. 获取所有其他用户
        QueryWrapper<user> userQuery = new QueryWrapper<>();
        userQuery.ne("id", userId); // 排除自己
        userQuery.eq("deleted", 0); // 未删除
        List<user> allUsers = userMapper.selectList(userQuery);
        // 3. 计算相似度并排序
        List<user> matchedUsers = allUsers.stream()
                .map(u -> {
                    // 获取该用户的标签
                    QueryWrapper<user_tag> tagQuery = new QueryWrapper<>();
                    tagQuery.eq("user_id", u.getId());
                    Set<Long> userTagIds = userTagMapper.selectList(tagQuery).stream()
                            .map(user_tag::getTagId)
                            .collect(Collectors.toSet());

                    // 计算 Jaccard 相似度
                    double similarity = calcJaccardSimilarity(myTagIds, userTagIds);
                    u.setPassword(null); // 脱敏
                    return new AbstractMap.SimpleEntry<>(u, similarity);
                })
                .filter(e -> e.getValue() > 0) // 只要有相似度的
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue())) // 降序
                .limit(topN)
                .map(AbstractMap.SimpleEntry::getKey)
                .collect(Collectors.toList());
        return matchedUsers;

    }

    /**
     * 计算 Jaccard 相似度
     */
    private double calcJaccardSimilarity(Set<Long> set1, Set<Long> set2) {
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0;
        }
        // 交集
        Set<Long> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        // 并集
        Set<Long> union = new HashSet<>(set1);
        union.addAll(set2);

        return (double) intersection.size() / union.size();
    }

    @Override
    public user getById(String id) {
        return userMapper.selectById(id);
    }

}
