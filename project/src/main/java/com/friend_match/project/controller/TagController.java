package com.friend_match.project.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.friend_match.project.service.interface1.TagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import com.friend_match.project.entity.tag;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import com.friend_match.project.utils.Result;

import com.friend_match.project.utils.JwtUtils;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "标签管理")
@RestController
@RequestMapping("/api/tag")

public class TagController {

    @Autowired
    private TagService tagService;
    
    @GetMapping("/all")
    public Result<List<tag>> getAllTags() {
        return Result.success(tagService.getAllTags());
    }
    @GetMapping("/myUserTags")
    public Result<List<tag>> getCurrentUserTags(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
        Long userid=JwtUtils.getUserIdFromToken(token);
        if(userid==null){
            return Result.error("用户未登录");
        }
        return Result.success(tagService.getCurrentUserTags(userid));
    }
    @PostMapping("/updateUserTags")
    public Result<Boolean> updateUserTags(@RequestHeader("Authorization") String authHeader, @RequestBody List<Long> tagids) {
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
        Long userid=JwtUtils.getUserIdFromToken(token);
        if(userid==null){
            return Result.error("用户未登录");
        }
        return Result.success(tagService.updateUserTags(userid, tagids));
    }
    @GetMapping("/userTags/{userid}")
    public Result<List<tag>> getUserTags(@PathVariable Long userid) {
        if(userid==null){
            return Result.error("输入用户id有误或未输入用户id");
        }
       return Result.success(tagService.getCurrentUserTags(userid));
    }
    
}
