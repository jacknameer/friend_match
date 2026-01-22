package com.friend_match.project.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

public class JwtUtils {

    // 密钥（至少32字符，用于HS256算法）
    private static final String SECRET = "smartconstructionsite123456789012";
    private static final Key KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    // Token 有效期：24小时（毫秒）
    private static final long EXPIRATION = 24 * 60 * 60 * 1000;

    /**
     * 生成 Token
     * 
     * @param userId   用户ID
     * @param username 用户名
     * @return JWT Token
     */
    public static String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION);

        return Jwts.builder()
                .setSubject(String.valueOf(userId)) // 主题：用户ID
                .claim("username", username) // 自定义声明：用户名
                .setIssuedAt(now) // 签发时间
                .setExpiration(expiration) // 过期时间
                .signWith(KEY, SignatureAlgorithm.HS256) // 签名
                .compact();
    }

    /**
     * 解析 Token，获取用户ID
     * 
     * @param token JWT Token
     * @return 用户ID，解析失败返回 null
     */
    public static Long getUserIdFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }
}