package com.friend_match.project.utils;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.friend_match.project.utils.Result;

import lombok.extern.slf4j.Slf4j;



@Slf4j
@RestControllerAdvice
public class GlobalExecptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("系统错误：", e.getMessage());
        return Result.error("系统错误：" + e.getMessage());
    }
    
    // 处理所有异常
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("服务器异常：", e.getMessage());
        return Result.error("服务器异常，请稍后重试");
    }
    
    // 处理参数校验异常（可选）
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数错误：", e);
        return Result.error("参数错误：" + e.getMessage());
    }
}
