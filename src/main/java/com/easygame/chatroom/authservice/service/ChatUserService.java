package com.easygame.chatroom.authservice.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easygame.chatroom.authservice.enums.ResultCode;
import com.easygame.chatroom.authservice.exception.ServerException;
import com.easygame.chatroom.authservice.model.AuthenticationRequest;
import com.easygame.chatroom.authservice.model.CustomUserDetails;
import com.easygame.chatroom.authservice.storage.entity.User;
import com.easygame.chatroom.authservice.storage.mapper.UserMapper;
import com.easygame.chatroom.authservice.utils.BCryptUtils;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatUserService {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    RedisTokenService redisTokenService;

    @Autowired
    JwtUtils jwtUtils;

    @Resource
    UserMapper userMapper;

    /**
     * 產生token
     * @param userDetails
     * @return
     */
    public JSONObject createToken(UserDetails userDetails) {
        //create claim
        Map<String, Object> claims = generateClaims(userDetails);
        redisTokenService.delTokenByUserId(claims.get("uid").toString());

        String accessToken = jwtUtils.generateToken(userDetails, claims);
        String refreshToken = jwtUtils.generateRefreshToken(userDetails, claims);
        //save redis token service
        redisTokenService.storeAccessToken(
                claims.get("uid").toString(), accessToken, jwtUtils.getAccessTokenExpiration());
        redisTokenService.storeRefreshToken(
                claims.get("uid").toString(), refreshToken, jwtUtils.getRefreshTokenExpiration());

        JSONObject token = new JSONObject();
        token.put("accessToken", accessToken);
        token.put("refreshToken", refreshToken);
        return token;
    }

    /**
     * refreshToken換accessToken
     * @param userDetails
     * @return
     */
    public String refreshTokenChange(UserDetails userDetails) {
        Map<String, Object> claims = generateClaims(userDetails);
        String accessToken = jwtUtils.generateToken(userDetails, claims);
        redisTokenService.storeAccessToken(
                claims.get("uid").toString(), accessToken, jwtUtils.getAccessTokenExpiration());
        return accessToken;
    }

    /**
     * 註冊ChatUser
     * @param customUserDetails
     * @return
     */
    public int registerChatUser(CustomUserDetails customUserDetails) {
        //TODO chatUser注册，后续对接确认是否需要验证使用者
        User user = new User();
        user.setUsername(customUserDetails.getUsername());
        user.setPassword(BCryptUtils.encodePassword(customUserDetails.getPassword()));
        user.setTenant("0000");
        //TODO role角色权限后续确认role如何指定或给预设值
        user.setOauthRoleId("2");
        user.setCreateAt(LocalDateTime.now());

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername())
                .eq("tenant", user.getTenant());
        User dbUser = userMapper.selectOne(queryWrapper);
        if(Optional.ofNullable(dbUser).isPresent()) {
            throw new ServerException(ResultCode.REGISTER_USER_EXIST);
        }
        int id = userMapper.insert(user);
        log.info("registerChatUser id:{}", id);
        return id;
    }

    /**
     * 產生claim
     * @param userDetails
     * @return
     */
    private Map<String, Object> generateClaims(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        User user = userDetailsService.loadAccountByUsername(userDetails.getUsername());
        claims.put("uid", user.getId());
        claims.put("tenant", user.getTenant());

        claims.put("roles", userDetails.getAuthorities().stream()
                .map(r -> new String(String.valueOf(r)))
                .collect(Collectors.toSet()));
        return claims;
    }

}
