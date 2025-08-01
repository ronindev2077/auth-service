package com.easygame.chatroom.authservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class JwtBlacklistService {

    @Autowired
    RedisTokenService redisTokenService;

    /**
     * 將 JWT 的 JTI 加入黑名單。
     * 黑名單的有效期與 JWT 的剩餘有效期相同，避免永久儲存。
     *
     * @param jti JWT 的唯一標識符 (JWT ID)
     * @param expirationSeconds JWT 的剩餘有效時間 (秒)
     */
    public void blacklistJwt(String jti, long expirationSeconds) {
        if (jti == null || jti.isEmpty() || expirationSeconds <= 0) {
            return;
        }
        // 將 JTI 存入 Redis，值可以是任意字串 (例如 "revoked")，並設定過期時間
        redisTokenService.blacklistToken(jti, expirationSeconds);
        log.info("JWT Blacklisted:{} for {}  milliseconds.", jti, expirationSeconds);
    }

    /**
     * 檢查 JWT 的 JTI 是否在黑名單中。
     *
     * @param jti JWT 的唯一標識符 (JWT ID)
     * @return 如果在黑名單中則返回 true，否則返回 false
     */
    public boolean isBlacklisted(String jti) {
        if (jti == null || jti.isEmpty()) {
            return false;
        }
        boolean blacklisted = redisTokenService.isTokenBlacklisted(jti);
        log.info("JWT {} is blacklisted:{}", jti, blacklisted);
        return blacklisted;
    }
}
