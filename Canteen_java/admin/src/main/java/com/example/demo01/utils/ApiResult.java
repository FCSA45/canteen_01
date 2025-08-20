package com.example.demo01.utils;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 通用API响应结果类
 * 
 * @param <T> 响应数据类型
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@NoArgsConstructor
public class ApiResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    // 响应状态码常量
    public static final Integer SUCCESS_CODE = 200;
    public static final Integer ERROR_CODE = 500;
    public static final Integer PARAM_ERROR_CODE = 400;
    public static final Integer AUTH_ERROR_CODE = 401;
    public static final Integer PERMISSION_ERROR_CODE = 403;
    public static final Integer NOT_FOUND_CODE = 404;

    /**
     * 带参数构造函数
     */
    public ApiResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（有数据）
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(SUCCESS_CODE, "操作成功", data);
    }

    /**
     * 成功响应（有数据和自定义消息）
     */
    public static <T> ApiResult<T> success(T data, String message) {
        return new ApiResult<>(SUCCESS_CODE, message, data);
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<>(SUCCESS_CODE, "操作成功", null);
    }

    /**
     * 成功响应（无数据，自定义消息）
     */
    public static <T> ApiResult<T> success(String message) {
        return new ApiResult<>(SUCCESS_CODE, message, null);
    }

    /**
     * 失败响应（默认错误码）
     */
    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(ERROR_CODE, message, null);
    }

    /**
     * 失败响应（自定义错误码）
     */
    public static <T> ApiResult<T> error(Integer code, String message) {
        return new ApiResult<>(code, message, null);
    }

    /**
     * 失败响应（自定义错误码和数据）
     */
    public static <T> ApiResult<T> error(Integer code, String message, T data) {
        return new ApiResult<>(code, message, data);
    }

    /**
     * 参数错误响应
     */
    public static <T> ApiResult<T> paramError(String message) {
        return new ApiResult<>(PARAM_ERROR_CODE, message, null);
    }

    /**
     * 认证错误响应
     */
    public static <T> ApiResult<T> authError(String message) {
        return new ApiResult<>(AUTH_ERROR_CODE, message, null);
    }

    /**
     * 权限错误响应
     */
    public static <T> ApiResult<T> permissionError(String message) {
        return new ApiResult<>(PERMISSION_ERROR_CODE, message, null);
    }

    /**
     * 资源不存在响应
     */
    public static <T> ApiResult<T> notFound(String message) {
        return new ApiResult<>(NOT_FOUND_CODE, message, null);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return SUCCESS_CODE.equals(this.code);
    }

    /**
     * 判断是否失败
     */
    public boolean isError() {
        return !isSuccess();
    }

    /**
     * 根据条件创建结果
     */
    public static <T> ApiResult<T> result(boolean success, T data, String message) {
        return success ? success(data, message) : error(message);
    }

    /**
     * 根据条件创建结果（无数据）
     */
    public static <T> ApiResult<T> result(boolean success, String successMsg, String errorMsg) {
        return success ? success(successMsg) : error(errorMsg);
    }

    /**
     * 复制结果状态但替换数据
     */
    public <R> ApiResult<R> withData(R newData) {
        return new ApiResult<>(this.code, this.message, newData);
    }

    /**
     * 复制结果状态但替换消息
     */
    public ApiResult<T> withMessage(String newMessage) {
        return new ApiResult<>(this.code, newMessage, this.data);
    }

    @Override
    public String toString() {
        return "ApiResult{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                '}';
    }
} 