package com.easygame.chatroom.authservice.common;

import com.easygame.chatroom.authservice.model.CustomUserDetails;
import com.easygame.chatroom.authservice.service.RedisTokenService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 获取用户权限跟相关信息UserDetails
 */
@Slf4j
@Component
public class AuthenticationFacade {

    @Resource
    private RedisTokenService tokenService;

    // 获取当前的 Authentication 对象
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    // 获取当前登录用户的 UserDetails
    public CustomUserDetails getUserDetails() {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            log.info("CustomUserDetails：{}", (CustomUserDetails) authentication.getPrincipal());
            return (CustomUserDetails) authentication.getPrincipal();
        }
        return null;
    }

    // 获取当前登录用户的用户名
    public String getUsername() {
        CustomUserDetails userDetails = getUserDetails();
        return userDetails != null ? userDetails.getUsername() : null;
    }

    // 获取当前登录用户的用户ID
    public String getUid() {
        CustomUserDetails userDetails = getUserDetails();
        return userDetails != null ? userDetails.getUid() : null;
    }

    // 获取当前登录用户的用户信箱
    public String getEmail() {
        CustomUserDetails userDetails = getUserDetails();
        return userDetails != null ? userDetails.getEmail() : null;
    }

    // 获取当前登录用户的用户联络电话
    public String getMobile() {
        CustomUserDetails userDetails = getUserDetails();
        return userDetails != null ? userDetails.getMobile() : null;
    }

    // 获取当前登录用户的所属租户
    public String getTenant() {
        CustomUserDetails userDetails = getUserDetails();
        return userDetails != null ? userDetails.getTenant() : null;
    }

}
