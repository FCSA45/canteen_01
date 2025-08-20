package com.exception;

import com.result.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理器
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理全局异常
     * @param e
     * @return
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result handle(Exception e){
        // 添加详细的错误日志输出
        System.err.println("=== 全局异常处理器捕获到异常 ===");
        System.err.println("异常类型: " + e.getClass().getName());
        System.err.println("异常消息: " + e.getMessage());
        System.err.println("异常堆栈:");
        e.printStackTrace();
        System.err.println("=== 异常处理结束 ===");

        return Result.error("500");
    }

    /**
     * 这里还可以定义其他异常处理的方法
     */
    @ExceptionHandler(StudentException.class)
    @ResponseBody
    public Result handleRunTimeException(StudentException e){
        System.err.println("=== StudentException异常处理 ===");
        System.err.println("异常代码: " + e.getCode());
        System.err.println("异常消息: " + e.getMessage());
        e.printStackTrace();
        System.err.println("=== StudentException异常处理结束 ===");

        Integer code = e.getCode();
        String message = e.getMessage();
        return Result.error(code,message);
    }
}