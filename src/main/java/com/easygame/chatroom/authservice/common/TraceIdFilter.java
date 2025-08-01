package com.easygame.chatroom.authservice.common;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceIdFilter implements Filter {

    public static final String TRACEID = "traceId";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)  throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uuid = request.getHeader(TRACEID);
        if (uuid == null) {
            uuid = UUID.randomUUID().toString();
        }
        // 放到 MDC，日志可用
        MDC.put(TRACEID, uuid);
        // 响应带回
        response.setHeader(TRACEID, uuid);
        try {
            chain.doFilter(req, res);
        } finally {
            MDC.remove(TRACEID);
        }
    }
}
