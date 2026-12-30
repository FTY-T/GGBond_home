package com.fty.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenUtil {
    // 密钥，自定义修改
    private final String SECRET_KEY = "abc1234567890gamehousefty2026secretjwtkey202607longsecret001";
    // 过期时间 2小时
    private final long EXPIRE_TIME = 2 * 60 * 60 * 1000;

    // 生成token
    public String generateToken(String userId){
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + EXPIRE_TIME);
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // 校验token有效性
    public boolean checkToken(String token){
        try {
            Jws<Claims> claimsJws = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token);
            // 判断是否过期
            Claims claims = claimsJws.getBody();
            return !claims.getExpiration().before(new Date());
        }catch (Exception e){
            return false;
        }
    }

    // 从token获取用户ID
    public String getUserIdByToken(String token){
        Jws<Claims> claimsJws = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token);
        return claimsJws.getBody().getSubject();
    }
}