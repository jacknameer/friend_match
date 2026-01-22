package com.friend_match.project.utils;

import lombok.Data;


//结果统一类

@Data
public class Result<T> {
    private int code; // 状态码：0成功，其他失败
    private String message; // 提示信息
    private T data; // 返回数据


    //成功(有数据)
    public static<T> Result<T> success(T data){
        Result<T> result=new Result<>();
        result.setCode(0);
        result.setMessage("成功");
        result.setData(data);
        return result;
    }


    //失败
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(-1);
        result.setMessage(message);
        result.setData(null);
        return result;
    }



    // 成功（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }


    // 自定义错误码
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

}
