package com.easygame.chatroom.authservice.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT RSA256加密
 */
@Slf4j
@Component
public class JwtUtils {

    @Value("${oauth2.private-key}")
    private String privateKeyBase64;

    @Value("${oauth2.public-key}")
    private String publicKeyBase64;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    @Value("${auth.token-expiration.access}")
    private String accessTokenExpiration;
    @Value("${auth.token-expiration.refresh}")
    private String refreshTokenExpiration;

    @PostConstruct
    public void init() {
        try {
            byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyBase64);
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            privateKey = keyFactory.generatePrivate(privateKeySpec);

            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBase64);
            X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
            publicKey = keyFactory.generatePublic(publicKeySpec);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load RSA keys", e);
        }
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 取得uid
     * @param token
     * @return
     */
    public String extractUid(String token) {
        try {
            final Claims claims = extractAllClaims(token);
            log.info("extractUid Claims: " + claims);
            return String.valueOf(claims.get("uid"));
        } catch (Exception e) {
            log.info("Claims Is Null. token: " + token);
        }
        return null;
    }


    /**
     * 从JWT获取过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 检查JWT是否包含指定声明
     */
    public boolean hasClaim(String token, String claimName) {
        final Claims claims = extractAllClaims(token);
        return claims != null && claims.get(claimName) != null;
    }

    /**
     * 从JWT获取指定声明
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claims != null ? claimsResolver.apply(claims) : null;
    }

    /**
     * 从JWT提取所有声明
     */
    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(publicKey) // 使用 PublicKey 对象
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.info("extractAllClaims 发生异常: " + e.getMessage());
            return null;
        }
    }

    /**
     * 检查JWT是否已经过期
     */
    public Boolean isTokenExpired(String token) {
        Date expirationDate = extractExpiration(token);
        if (expirationDate == null) {
            return true;
        }
        return expirationDate.before(new Date());
    }

    /**
     * 生成带有声明的JWT
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(userDetails, claims);
    }

    /**
     * 生成带有声明的JWT
     */
    public String generateToken(UserDetails userDetails, Map<String, Object> claims) {
        return createToken(userDetails, claims);
    }

    public long getAccessTokenExpiration() {
        return Long.valueOf(accessTokenExpiration) * 1000;
    }

    public long getRefreshTokenExpiration() {
        return Long.valueOf(refreshTokenExpiration) * 1000;
    }

    /**
     * 创建JWT
     */
    public String createToken(UserDetails userDetails, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + getAccessTokenExpiration());
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    /**
     * 生成带有声明的Refresh  JWT
     */
    public String generateRefreshToken(UserDetails userDetails, Map<String, Object> claims) {
        return createRefreshToken(userDetails, claims);
    }

    /**
     * 创建Refresh JWT
     */
    public String createRefreshToken(UserDetails userDetails, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + getRefreshTokenExpiration());
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    public Boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username != null && username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public Boolean isTokenValid(String token) {
        try {
            final String username = extractUsername(token);
            return username != null && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

//    public static void main(String[] args) {
//        try {
//            KeyPair keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
//            PrivateKey privateKey = keyPair.getPrivate();
//            PublicKey publicKey = keyPair.getPublic();
//            String privateKeyBase64 = Base64.getEncoder().encodeToString(privateKey.getEncoded());
//            String publicKeyBase64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
//            System.out.println("RSA PrivateKey (Base64): " + privateKeyBase64);
//            System.out.println("RSA PublicKey (Base64): " + publicKeyBase64);
//        } catch (NoSuchAlgorithmException e) {
//            e.printStackTrace();
//        }
//    }
}
