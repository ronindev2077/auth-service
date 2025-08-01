package com.easygame.chatroom.authservice.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptUtils {

    public static String encodePassword(String rawPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 加密main测试
     */
    public static void main(String[] args) {
        String rawPassword = "123456";
        String encodedPassword = encodePassword(rawPassword);
        System.out.println("加密后的密码: " + encodedPassword);

        boolean isMatch = matches(rawPassword, encodedPassword);
        System.out.println("密码验证结果: " + isMatch);
    }
}
