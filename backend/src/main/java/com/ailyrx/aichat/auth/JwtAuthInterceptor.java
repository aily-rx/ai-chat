package com.ailyrx.aichat.auth;

import com.ailyrx.aichat.common.ApiResponse;
import com.ailyrx.aichat.common.ErrorCodes;
import com.ailyrx.aichat.config.TraceIdFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "authUserId";
    public static final String ATTR_USERNAME = "authUsername";
    public static final String ATTR_ROLE = "authRole";

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtAuthInterceptor(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(request, response, "未登录或登录已过期");
        }
        try {
            Claims claims = jwtService.parse(header.substring(7));
            Object uid = claims.get("uid");
            Long userId = uid instanceof Number number
                    ? number.longValue()
                    : Long.valueOf(String.valueOf(uid));
            request.setAttribute(ATTR_USER_ID, userId);
            request.setAttribute(ATTR_USERNAME, claims.getSubject());
            request.setAttribute(ATTR_ROLE, claims.get("role", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return unauthorized(request, response, "登录已过期，请重新登录");
        }
    }

    private boolean unauthorized(
            HttpServletRequest request,
            HttpServletResponse response,
            String message) throws IOException {
        String traceId = (String) request.getAttribute(TraceIdFilter.TRACE_ID_ATTRIBUTE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(
                response.getWriter(),
                ApiResponse.error(ErrorCodes.AUTH_UNAUTHORIZED, message, traceId));
        return false;
    }
}
