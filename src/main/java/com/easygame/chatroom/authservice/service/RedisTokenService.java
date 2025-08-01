package com.easygame.chatroom.authservice.service;


import com.easygame.chatroom.authservice.constant.RedisConstant;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Data
@Service
public class RedisTokenService {

    private final StringRedisTemplate redisTemplate;

    @Resource
    private JwtUtils jwtUtils;

    /**
     * 缓存保存Access Token
     */
    public void storeAccessToken(String userId, String token, long expiration) {
        redisTemplate.opsForValue().set(String.format(RedisConstant.REDIS_KEY_ACCESS_TOKEN, userId), token, expiration, TimeUnit.MILLISECONDS);
    }

    /**
     * 缓存Refresh Token
     */
    public void storeRefreshToken(String userId, String token, long expiration) {
        redisTemplate.opsForValue().set(String.format(RedisConstant.REDIS_KEY_REFRESH_TOKEN, userId), token, expiration, TimeUnit.MILLISECONDS);
    }

    /**
     * 删除access token 及 refresh token
     */
    public void delTokenByUserId(String userId) {
        redisTemplate.delete(String.format(RedisConstant.REDIS_KEY_ACCESS_TOKEN, userId));
        redisTemplate.delete(String.format(RedisConstant.REDIS_KEY_REFRESH_TOKEN, userId));
    }

    /**
     * 检查是否为失效的Token
     */
    public boolean isTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(String.format(RedisConstant.REDIS_KEY_BLACKLIST_TOKEN, token)));
    }

    /**
     * 检查是否为失效的Token
     */
    public boolean isAccessTokenValid(String userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(String.format(RedisConstant.REDIS_KEY_ACCESS_TOKEN, userId)));
    }

    /**
     * 暂时保存已失效的Token
     */
    public void blacklistToken(String token, long expiration) {
        redisTemplate.opsForValue().set(String.format(RedisConstant.REDIS_KEY_BLACKLIST_TOKEN, token), "true", expiration, TimeUnit.MILLISECONDS);
    }

    /**
     * 获取Access Token
     */
    public String getAccessToken(String userId) {
        return  redisTemplate.opsForValue().get(String.format(RedisConstant.REDIS_KEY_ACCESS_TOKEN, userId));
    }

    /**
     * 验证Access Token是否有效
     * 比对条件：
     * 1.Redis是否存在该用户令台
     * 2.发送的令牌与Redis的令牌是否一致
     * 3.Redis获取的令牌是否在有效期限
     */
    public Boolean isTokenValid(String token) {
        try {
            final  String uId = jwtUtils.extractUid(token);
            if(uId != null && isAccessTokenValid(uId)) {
                //获取Redis上的token，做验证比对
                String accessToken = getAccessToken(uId);
                return uId !=null && accessToken.equals(token) && !jwtUtils.isTokenExpired(accessToken);
            }
            return false;
        }catch (ExpiredJwtException | MalformedJwtException e) {
            return false;
        }
    }
}
