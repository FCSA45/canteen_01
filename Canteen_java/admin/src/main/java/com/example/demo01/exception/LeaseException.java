package com.example.demo01.exception;


import com.result.ResultCodeEnum;

/**
 * 自定义业务异常类
 */
public class LeaseException extends RuntimeException {

    private Integer code;

    public LeaseException(String message) {
        super(message);
        this.code = 500;
    }

    public LeaseException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public LeaseException(ResultCodeEnum resultCodeEnum) {
        super(resultCodeEnum.getMessage());
        this.code = resultCodeEnum.getCode();
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
} 