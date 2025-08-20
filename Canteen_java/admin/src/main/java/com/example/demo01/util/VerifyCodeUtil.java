package com.example.demo01.util;

import java.util.Random;

/**
 * 验证码工具类
 */
public class VerifyCodeUtil {

    /**
     * 生成指定长度的数字验证码
     *
     * @param length 验证码长度
     * @return 验证码字符串
     */
    public static String getVerifyCode(int length) {
        StringBuilder builder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }

    /**
     * 生成6位数字验证码
     *
     * @return 6位验证码
     */
    public static String getSixDigitCode() {
        return getVerifyCode(6);
    }

    /**
     * 生成4位数字验证码
     *
     * @return 4位验证码
     */
    public static String getFourDigitCode() {
        return getVerifyCode(4);
    }
} 