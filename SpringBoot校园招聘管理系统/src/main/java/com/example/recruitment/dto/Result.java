package com.example.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果封装类
 * 用于封装API返回的数据，提供统一的响应格式
 * 
 * @param <T> 响应数据的类型
 * @author system
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    /** 响应状态码，200表示成功 */
    private Integer code;
    
    /** 响应消息 */
    private String message;
    
    /** 响应数据 */
    private T data;

    /**
     * 成功响应（默认消息）
     * 
     * @param data 响应数据
     * @return 封装后的结果对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息）
     * 
     * @param message 自定义消息
     * @param data 响应数据
     * @return 封装后的结果对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 错误响应（默认状态码500）
     * 
     * @param message 错误消息
     * @return 封装后的结果对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 错误响应（自定义状态码）
     * 
     * @param code 错误状态码
     * @param message 错误消息
     * @return 封装后的结果对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}

