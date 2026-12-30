package com.fty.util;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 统一鉴权工具。
 *
 * 背景：原来有两个 JWT 工具类（JwtTokenUtil 和 TokenUtil），
 * 密钥不同、读取的请求头也不同（token / Authorization），
 * 导致登录发的 token 在发帖时解析不出来，永远提示"请先登录"。
 *
 * 现在统一走这里：token 只由 JwtTokenUtil 签发和校验，
 * 请求头优先读 token，兼容 Authorization: Bearer。
 */
@Component
public class AuthUtil {

    @Resource
    private JwtTokenUtil jwtTokenUtil;

    /** 取当前登录用户 id，取不到返回 null（未登录/token 失效） */
    public Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token == null || token.trim().isEmpty()) {
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                token = auth.substring(7);
            }
        }
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        if (!jwtTokenUtil.checkToken(token)) {
            return null;
        }
        try {
            String uid = jwtTokenUtil.getUserIdByToken(token);
            return uid == null ? null : Long.valueOf(uid);
        } catch (Exception e) {
            return null;
        }
    }
}
