package com.easygame.chatroom.authservice.common;

import com.easygame.chatroom.authservice.service.RedisTokenService;
import com.easygame.chatroom.authservice.service.UserDetailsServiceImpl;
import com.easygame.chatroom.authservice.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Deprecated
//@Slf4j
//@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtils jwtUtils;
    private final RedisTokenService redisTokenService;

    @Autowired
    public JwtAuthFilter(UserDetailsServiceImpl userDetailsService, JwtUtils jwtUtils, RedisTokenService redisTokenService) {
        this.userDetailsService = userDetailsService;
        this.jwtUtils = jwtUtils;
        this.redisTokenService = redisTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取 HTTP 请求头 Authorization 字段
        final String authHeader = request.getHeader("Authorization");
        final String username;
        final String uid;
        final String token;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        //提取token
        token = authHeader.substring(7);
        //验证token是否有效
        if (!redisTokenService.isTokenValid(token)) {
            //throw new AccessDeniedException("Access Token 无效!!");
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"status\": 1, \"code\": 401, \"message\": \"请求未授权或登录凭证已过期\"}");
            return;
        }
        username = jwtUtils.extractUsername(token);
        uid = jwtUtils.extractUid(token);
        //用户账号不为空且未进行身份验证
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null ) {
            //根据用户账号获取用户信息
            //TODO 后续考虑直接在JWT获取userDetails 跟 Role(或考虑将userDetails 跟 Role，在登录时存到Redis，在Redis获取，减少数据库负担)
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            //log.info("userDetails：{}", userDetails);
            //检查用户Token是否有效
            if (jwtUtils.isTokenValid(token, userDetails)) {
                //将用户和权限信息存入 Authentication
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                //设置 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }
}
