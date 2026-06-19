package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtTokenInterceptor implements HandlerInterceptor {

    private final JwtProperties jwtProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 判断是否是OPTIONS预检请求，如果是直接放行
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 2. 获取请求URI，判断是管理端还是用户端
        String uri = request.getRequestURI();
        String tokenName;
        String secretKey;

        // 根据URI路径判断使用哪个token配置
        if (uri.startsWith("/admin")) {
            // 管理端请求
            tokenName = jwtProperties.getAdminTokenName();
            secretKey = jwtProperties.getAdminSecretKey();
        } else if (uri.startsWith("/user")) {
            // 用户端请求
            tokenName = jwtProperties.getUserTokenName();
            secretKey = jwtProperties.getUserSecretKey();
        } else {
            // 其他路径不放行
            response.setStatus(401);
            return false;
        }

        // 3. 从请求头获取token
        String token = request.getHeader(tokenName);

        // 4. 判断token是否存在
        if (token == null || token.isEmpty()) {
            log.error("未获取到token，tokenName: {}", tokenName);
            response.setStatus(401);
            return false;
        }

        // 5. 验证token并解析用户ID
        try {
            Claims claims = JwtUtil.parseJWT(secretKey, token);
            
            // 根据不同的端获取不同的用户ID
            Long userId = null;
            if (uri.startsWith("/admin")) {
                // 管理端：获取员工ID
                Object empId = claims.get(JwtClaimsConstant.EMP_ID);
                if (empId != null) {
                    userId = Long.valueOf(empId.toString());
                }
            } else if (uri.startsWith("/user")) {
                // 用户端：获取用户ID
                Object userIdObj = claims.get(JwtClaimsConstant.USER_ID);
                if (userIdObj != null) {
                    userId = Long.valueOf(userIdObj.toString());
                }
            }

            // 6. 将用户ID存储到ThreadLocal中
            if (userId != null) {
                BaseContext.setCurrentId(userId);
                log.info("当前用户ID: {}", userId);
            } else {
                log.error("token中未包含用户ID信息");
                response.setStatus(401);
                return false;
            }

            return true;

        } catch (Exception e) {
            log.error("token验证失败: {}", e.getMessage());
            response.setStatus(401);
            return false;
        }
    }
}
