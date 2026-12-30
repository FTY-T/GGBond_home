package com.fty.interceptor;

import com.alibaba.fastjson.JSON;
import com.fty.dto.Result;
import com.fty.entity.User;
import com.fty.service.UserService;
import com.fty.util.AuthUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员拦截器：挂在 /admin/** 上。
 * 因为在拦截器链里排在 LoginAuthInterceptor 之后，这里只需判断角色。
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Resource
    private AuthUtil authUtil;
    @Resource
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Long userId = authUtil.getUserId(request);
        if (userId == null) {
            write(response, 401, "请先登录");
            return false;
        }
        User user = userService.getById(userId);
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            write(response, 403, "没有管理员权限");
            return false;
        }
        return true;
    }

    private void write(HttpServletResponse response, int code, String msg) throws Exception {
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(JSON.toJSONString(Result.error(code, msg)));
    }
}
