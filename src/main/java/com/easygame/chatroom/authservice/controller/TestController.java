package com.easygame.chatroom.authservice.controller;

import com.easygame.chatroom.authservice.common.AuthenticationFacade;
import com.easygame.chatroom.authservice.enums.RespData;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试 PreAuthorize 控制器
 */
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    @Autowired
    AuthenticationFacade authenticationFacade;

    @Autowired
    JwtUtils jwtUtils;

//    @PreAuthorize("hasRole('ROLE_ADMIN') or hasAuthority('SCOPE_user_red')")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/testPreAuthorizeAmin")
    public ResponseEntity<RespData<String>> testPreAuthorizeAmin(@RequestHeader("Authorization") String token) {
        Claims claims = jwtUtils.extractAllClaims(token.replace("Bearer ", ""));
        log.info("claims：{}", claims);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("uid：{}、username：{}、email：{}、momile：{}",
                authenticationFacade.getUid(), authenticationFacade.getUsername(), authenticationFacade.getEmail(), authenticationFacade.getMobile());
        return ResponseEntity.ok(new RespData<>("ADMIN用户可以使用"));

    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @PostMapping("/testPreAuthorizeUser")
    public ResponseEntity<RespData<String>> testPreAuthorizeMer(@RequestHeader("Authorization") String token) {
        Claims claims = jwtUtils.extractAllClaims(token.replace("Bearer ", ""));
        log.info("claims：{}", claims);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Authenticated user:{} User authorities:{}", authentication.getName(), authentication.getAuthorities());
        return ResponseEntity.ok(new RespData<>("User用户可以使用"));
    }

}
