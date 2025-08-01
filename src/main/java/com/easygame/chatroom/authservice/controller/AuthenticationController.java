package com.easygame.chatroom.authservice.controller;

import com.alibaba.fastjson.JSONObject;
import com.easygame.chatroom.authservice.enums.RespData;
import com.easygame.chatroom.authservice.enums.ResultCode;
import com.easygame.chatroom.authservice.model.AuthenticationRequest;
import com.easygame.chatroom.authservice.model.CustomUserDetails;
import com.easygame.chatroom.authservice.model.RefreshTokenRequest;
import com.easygame.chatroom.authservice.service.ChatUserService;
import com.easygame.chatroom.authservice.service.JwtBlacklistService;
import com.easygame.chatroom.authservice.service.RedisTokenService;
import com.easygame.chatroom.authservice.service.UserDetailsServiceImpl;
import com.easygame.chatroom.authservice.utils.BCryptUtils;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Resource
    RedisTokenService redisTokenService;

    @Resource
    JwtUtils jwtUtils;

    @Resource
    JwtBlacklistService jwtBlacklistService;

    @Resource
    ChatUserService chatUserService;

    @PostMapping("/token")
    public ResponseEntity<RespData<JSONObject>> createToken(@RequestBody AuthenticationRequest request) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        if (userDetails != null && BCryptUtils.matches(request.getPassword(), userDetails.getPassword())) {
            return ResponseEntity.ok(new RespData<>(chatUserService.createToken(userDetails)));
        }
        log.info("账号或密码错误：{}", request.getUsername());
        return ResponseEntity.status(400).body(new RespData<>(ResultCode.INVALID_ACCOUNT));
    }

    @PostMapping("/refresh")
    public ResponseEntity<RespData<String>> refresh(@RequestBody RefreshTokenRequest request) {
        //检查Refresh Token是否有效
        if (!jwtUtils.isTokenValid(request.getRefreshToken())) {
            throw new RuntimeException("Invalid refresh token");
        }
        String username = jwtUtils.extractUsername(request.getRefreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (userDetails != null) {
            String accessToken = chatUserService.refreshTokenChange(userDetails);
            return ResponseEntity.ok(new RespData<>(accessToken));
        }
        log.info("无效的令牌及用户：{}", userDetailsService);
        return ResponseEntity.status(400).body(new RespData<>(ResultCode.ILLEGAL_TOKEN));
    }

    @PostMapping("/logout")
    public ResponseEntity<RespData<String>> logout(@RequestHeader("Authorization") String token) {
        String uid = jwtUtils.extractUid(token.replace("Bearer ", ""));
        delRedisToken(uid);
        return ResponseEntity.ok(new RespData<>(ResultCode.SUCCESS, "success"));
    }

    @PostMapping("/checkAccessToken")
    public ResponseEntity<RespData<String>> checkAccessToken(@RequestHeader("Authorization") String token) {
        //比对发送的令牌与redis令牌是有效
        if (redisTokenService.isTokenValid(token.replace("Bearer ", ""))) {
            return ResponseEntity.ok(new RespData<>("令牌有效"));
        }
        return ResponseEntity.ok(new RespData<>("令牌无效"));
    }

    @PostMapping("/testBlackUser")
    public ResponseEntity<RespData<String>> testBlackUser(@RequestParam("uid") String uid) {
        jwtBlacklistService.blacklistJwt(uid, 600*1000);
        return ResponseEntity.ok(new RespData<>("test black user ok"));
    }

    @PostMapping("/registerChatUser")
    public ResponseEntity<RespData<String>> registerChatUser(@RequestBody CustomUserDetails customUserDetails) {
        int id = chatUserService.registerChatUser(customUserDetails);
        if(id > 0) {
            return ResponseEntity.ok(new RespData<>("register user ok"));
        }
        return ResponseEntity.ok(new RespData<>("register user failure"));
    }

    private void delRedisToken(String userId) {
        redisTokenService.delTokenByUserId(userId);
    }

}
