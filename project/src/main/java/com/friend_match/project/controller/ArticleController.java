package com.friend_match.project.controller;

import com.friend_match.project.dto.ArticleRequest;
import com.friend_match.project.entity.article;
import com.friend_match.project.service.interface1.ArticleService;
import com.friend_match.project.utils.JwtUtils;
import com.friend_match.project.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "文章管理")
@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping("/add")
    public Result<Long> addArticle(@CookieValue(value = "token", required = false) String token, @RequestBody ArticleRequest request) {
        if (token == null || token.isEmpty()) {
            return Result.error("未登录");
        }
        Long currentUserId = JwtUtils.getUserIdFromToken(token);
        if (currentUserId == null) {
            return Result.error("未登录");
        }
        return Result.success(articleService.publishArticle(request, currentUserId));
    }

    @GetMapping("/list")
    public Result<List<article>> listArticles(
            @RequestParam(required = false) Integer ownerType, 
            @RequestParam(required = false) Long ownerId) {
        return Result.success(articleService.getArticleList(ownerType, ownerId));
    }
    
    @GetMapping("/detail/{id}")
    public Result<article> getArticleDetail(@PathVariable Long id) {
        return Result.success(articleService.getById(id));
    }

    @PostMapping("/delete")
    public Result<Boolean> deleteArticle(
    @CookieValue(value = "token", required = false) String token,
    @RequestBody Map<String, Long> body
) {
    if (token == null || token.isEmpty()) {
        return Result.error("未登录");
    }
    Long currentUserId = JwtUtils.getUserIdFromToken(token);
    if (currentUserId == null) {
        return Result.error("未登录");
    }
    
    Long articleId = body.get("id");
    if (articleId == null) {
        return Result.error("文章ID不能为空");
    }
    
    // 查询文章，校验权限
    article article = articleService.getById(articleId);
    if (article == null) {
        return Result.error("文章不存在");
    }
    
    // 核心权限校验：只有作者才能删除
    if (!article.getAuthorId().equals(currentUserId)) {
        return Result.error("无权删除此文章");
    }
    
    // 执行删除（逻辑删除）
    boolean success = articleService.removeById(articleId);
    return success ? Result.success(true) : Result.error("删除失败");
}
}
