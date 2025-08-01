package com.easygame.chatroom.authservice.config;

import com.easygame.chatroom.authservice.enums.BaseEnum;
import com.easygame.chatroom.authservice.enums.RespData;
import com.easygame.chatroom.authservice.enums.ResultCode;
import com.easygame.chatroom.authservice.service.UserDetailsServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 允许 @PreAuthorize 生效
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    @Autowired
    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        // 配置 HTTP 安全性，定义 OAuth2 授权路径的权限
        http
                .csrf(csfr -> csfr.disable())
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/auth/**", "/oauth2/**")
                                .permitAll()
                                .anyRequest()
                                .authenticated()
                )
                //设置为无状态会话
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //设置自定义的 AuthenticationProvider
                .authenticationProvider(authenticationProvider())
                //添加 JWT 过滤器
                .oauth2ResourceServer(oauth2 -> oauth2
                        //啟用JWT資源伺服器，Spring Boot會自動創建並注入JwtDecoder來驗證傳入的JWT
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(customAuthenticationEntryPoint())
                );
        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint customAuthenticationEntryPoint() {
        /**
         * AuthenticationException會被ExceptionTranslationFilter捕獲,因為在DispatcherServlet之前的filter抛出異常,
         * 所以@ControllerAdvice無法捕獲,如需客製exception只能籨OAuth2Error裡的description去拆分
         */
        return (request, response, authException) -> {
            // 預設的 OAuth2 錯誤訊息
            OAuth2Error oauth2Error = null;
            BaseEnum customErrorResult = ResultCode.UNAUTHORIZED;

            if (authException instanceof OAuth2AuthenticationException oauth2AuthException) {
                oauth2Error = oauth2AuthException.getError();
                String description = oauth2Error.getDescription();
                log.info("description:{}", description);
                if(StringUtils.contains(description, "JWT does not contain JTI claim")) {
                    customErrorResult = ResultCode.UNAUTHORIZED;
                } else if(StringUtils.contains(description, "Token is blacklist")) {
                    customErrorResult = ResultCode.BLACKLIST_TOKEN;
                }
            }
            response.setStatus(ResultCode.UNAUTHORIZED.getCode());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            new ObjectMapper().writeValue(response.getOutputStream(), new RespData<>(customErrorResult));
        };
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        // Step 1: 創建 JwtGrantedAuthoritiesConverter 來處理標準 'scope' 或 'scp' claim
        JwtGrantedAuthoritiesConverter basicAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        // 如果你的 JWT 中的 scope 不需要 'SCOPE_' 前綴，可以設定為空字串：
        // basicAuthoritiesConverter.setAuthorityPrefix("");
        // basicAuthoritiesConverter.setAuthoritiesClaimName("scope"); // 預設值，可省略

        // Step 2: 客制化customAuthoritiesConverter提取claims裡的roles
        Converter<Jwt, Collection<GrantedAuthority>> customAuthoritiesConverter = jwt -> {
            // 從 JWT 的 'claims' 中獲取 'roles' 陣列 (假設你的 JWT 有一個叫 'roles' 的 claim)
            List<String> roles = jwt.getClaimAsStringList("roles");

            // 將提取出的角色字串轉換為 SimpleGrantedAuthority 物件，並添加 "ROLE_" 前綴
            // 確保角色名稱大寫，以符合 Spring Security 預設的 hasRole() 檢查
            if (roles != null) {
                return roles.stream()
                        .map(role -> new SimpleGrantedAuthority("" + role.toUpperCase()))
                        .collect(Collectors.toList());
            }
            return List.of(); // 如果沒有找到任何角色，返回空列表
        };

        // Step 3: 組合預設和客製化的權限提取邏輯
        // JwtAuthenticationConverter 預設會使用 JwtGrantedAuthoritiesConverter。
        // 你可以將兩者組合起來，讓它既能處理 'scope'，也能處理你的自定義 'roles'。
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<GrantedAuthority> authorities = basicAuthoritiesConverter.convert(jwt); // 獲取預設的 scope 權限
            Collection<GrantedAuthority> customAuthorities = customAuthoritiesConverter.convert(jwt); // 獲取客製化角色權限

            return Stream.concat(authorities.stream(), customAuthorities.stream())
                    .collect(Collectors.toSet()); // 使用 Set 防止重複權限
        });

        return converter;
    }

    //配置 AuthenticationProvider
    @Bean
    public AuthenticationProvider authenticationProvider() {
        final DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    //配置 AuthenticationManager
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    }

    //配置密码编码器
    @Bean
    public PasswordEncoder passwordEncoder() {
        //使用 BCrypt 哈希演算法
        return new BCryptPasswordEncoder();
    }

    //配置 UserDetailsService
    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                return userDetailsService.loadUserByUsername(username);
            }
        };
    }

}
