package com.easygame.chatroom.authservice.config;

import com.easygame.chatroom.authservice.service.JwtBlacklistService;
import com.easygame.chatroom.authservice.service.RedisTokenService;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Slf4j
@Configuration
public class JwtDecoderConfig {

    private final JwtBlacklistService jwtBlacklistService;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    RedisTokenService redisTokenService;

    @Value("${spring.security.oauth2.resourceserver.jwt.public-key-value:}")
    private String publicKeyPem;

    public JwtDecoderConfig(JwtBlacklistService jwtBlacklistService) {
        this.jwtBlacklistService = jwtBlacklistService;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        RSAPublicKey publicKey = null;
        try {
            String publicKeyContent = publicKeyPem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", ""); // 移除所有空白符
            publicKey = getRSAPublicKeyFromString(publicKeyContent);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get RSA keys", e);
        }
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
        OAuth2TokenValidator<Jwt> defaultValidators = JwtValidators.createDefault();

        OAuth2TokenValidator<Jwt> blacklistValidator = new OAuth2TokenValidator<Jwt>() {
            @Override
            public OAuth2TokenValidatorResult validate(Jwt token) {
                // 驗證JWT是否有效
                String uid = token.getClaims().get("uid").toString();
                log.info("validate uid:{} token:{}", uid, token.getTokenValue());
                if (!redisTokenService.isTokenValid(token.getTokenValue())) {
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "JWT does not contain JTI claim", null));
                }

                if (jwtBlacklistService.isBlacklisted(uid)) {
                    // 如果 JTI 在黑名單中，則驗證失敗
                    log.info("blacklisted uid:{}", uid);
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("blacklist_token", "Token is blacklist", null));
                }
                return OAuth2TokenValidatorResult.success();
            }
        };

        //組合所有驗證器
        jwtDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                defaultValidators, // 先執行標準驗證
                blacklistValidator // 再執行黑名單驗證
        ));

        return jwtDecoder;
    }

    public static RSAPublicKey getRSAPublicKeyFromString(String publicKeyString) throws Exception {
        // 1. Decode the Base64 string
        byte[] decodedPublicKeyBytes = Base64.getDecoder().decode(publicKeyString);
        // 2. Create an X509EncodedKeySpec
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decodedPublicKeyBytes);
        // 3. Obtain a KeyFactory instance for RSA
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        // 4. Generate the PublicKey
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        // 5. Cast to RSAPublicKey
        return (RSAPublicKey) publicKey;
    }

}
