package com.result;

import lombok.Getter;

/**
 * 结果码枚举
 */
@Getter  // 自动为枚举类里的非静态字段生成 getter 方法
public enum ResultCodeEnum {

    SUCCESS(200, "成功"),

    // 通用错误
    FAIL(500, "失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    // APP登录相关
    APP_LOGIN_PHONE_EMPTY(1001, "手机号码为空"),
    APP_LOGIN_CODE_EMPTY(1002, "验证码为空"),
    APP_LOGIN_CODE_EXPIRED(1003, "验证码已过期"),
    APP_LOGIN_CODE_ERROR(1004, "验证码错误"),
    APP_SEND_SMS_TOO_OFTEN(1005, "发送验证码过于频繁"),
    APP_ACCOUNT_DISABLED_ERROR(1006, "账号被禁用"),
    APP_ACCOUNT_NOT_EXIST_ERROR(1007, "账号不存在"),
    APP_ACCOUNT_PASSWORD_ERROR(1008,"账号或密码错误"),
    APP_SEND_SMS_ERROR(1009,"验证码发送失败" ),
    STUDENT_LOGIN_AUTH(305, "未登陆"),

    // 注册相关
    APP_REGISTER_PHONE_EXIST(2001, "手机号已注册"),
    APP_REGISTER_USERNAME_EXIST(2002, "用户名已存在"),
    APP_REGISTER_CODE_ERROR(2003, "注册验证码错误"),


    TOKEN_EXPIRED(601, "token过期"),
    TOKEN_INVALID(602, "token非法");




    private final Integer code;
    private final String message;

    ResultCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}