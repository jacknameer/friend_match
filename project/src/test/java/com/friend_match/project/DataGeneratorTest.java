package com.friend_match.project;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.friend_match.project.entity.tag;
import com.friend_match.project.entity.user;
import com.friend_match.project.mapper.TagMapper;
import com.friend_match.project.service.interface1.TagService;
import com.friend_match.project.service.interface1.userservice;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

@SpringBootTest
public class DataGeneratorTest {

    @Autowired
    private userservice userService;

    @Autowired
    private TagService tagService;

    @Autowired
    private TagMapper tagMapper;

    @Test
    @org.springframework.test.annotation.Rollback(false)
    public void generateData() {
        // 1. 定义标签列表
        List<String> tagNames = Arrays.asList(
            "Java", "Python", "C++", "C#", "Go", "JavaScript", "TypeScript",
            "Vue", "React", "Angular", "Spring Boot", "MySQL", "Redis",
            "算法", "数据结构", "机器学习", "深度学习", "人工智能",
            "考研", "面试", "后端开发", "前端开发", "全栈开发",
            "篮球", "足球", "音乐", "电影", "阅读"
        );

        // 2. 确保标签存在
        List<Long> allTagIds = new ArrayList<>();
        for (String tagName : tagNames) {
            QueryWrapper<tag> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("tag_name", tagName);
            tag existTag = tagMapper.selectOne(queryWrapper);
            
            if (existTag == null) {
                tag newTag = new tag();
                newTag.setTagName(tagName);
                // newTag.setUserId(0L); // 标签表中没有 userId 字段
                newTag.setCreateTime(java.time.LocalDateTime.now());
                // newTag.setUpdateTime(java.time.LocalDateTime.now()); // tag 实体类没有 updateTime 字段
                newTag.setDeleted(0); // 字段名为 deleted
                tagMapper.insert(newTag);
                allTagIds.add(newTag.getId());
                System.out.println("Created tag: " + tagName);
            } else {
                allTagIds.add(existTag.getId());
            }
        }

        // 3. 生成用户
        int usersToGenerate = 100;
        Random random = new Random();

        for (int i = 0; i < usersToGenerate; i++) {
            // 生成虚拟手机号 13800000000 + i
            String account = "138" + String.format("%08d", i + 10000000); 
            String username = "测试用户_" + i;
            String password = "12345678";
            
            try {
                // 注册用户
                Long userId = userService.userRegister(account, password, password);
                
                if (userId != null) {
                    // 更新用户昵称等信息
                    user u = userService.getById(String.valueOf(userId));
                    if (u != null) {
                        u.setUsername(username);
                        u.setNickname(username); // 设置昵称
                        u.setAvatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=" + account); // 修正拼写 setAvatarUrl
                        u.setGender(random.nextBoolean() ? 1 : 0);
                        u.setProfile("这是一个自动生成的测试用户，致力于学习编程技术。");
                        userService.updateUser(u);
                    }

                    // 随机关联标签
                    int tagCount = random.nextInt(5) + 1; // 1-5个标签
                    Set<Long> selectedTagIds = new HashSet<>();
                    while (selectedTagIds.size() < tagCount) {
                        selectedTagIds.add(allTagIds.get(random.nextInt(allTagIds.size())));
                    }
                    
                    tagService.updateUserTags(userId, new ArrayList<>(selectedTagIds));
                    
                    System.out.println("Generated user: " + username + " with " + tagCount + " tags.");
                }

            } catch (Exception e) {
                System.err.println("Failed to generate user " + i + ": " + e.getMessage());
            }
        }
        
        System.out.println("Data generation completed!");
    }
}
