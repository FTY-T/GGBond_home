package com.fty.interceptor;

import com.alibaba.fastjson.JSON;
import com.fty.dto.Result;
import com.fty.util.JwtTokenUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginAuthInterceptor implements org.springframework.web.servlet.HandlerInterceptor {

    @Resource
    private JwtTokenUtil jwtTokenUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 兼容两种写法：token / Authorization: Bearer
        String token = request.getHeader("token");
        if (token == null || token.trim().isEmpty()) {
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                token = auth.substring(7);
            }
        }

        if (token == null || token.trim().isEmpty() || !jwtTokenUtil.checkToken(token)) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write(JSON.toJSONString(Result.error(401, "请先登录")));
            return false;
        }
        return true;
    }
}
