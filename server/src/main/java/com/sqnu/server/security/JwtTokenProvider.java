package com.sqnu.server.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Set;

/**
 * JWT Token 工具类
 * <p>负责JWT的生成、解析、验证</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    private SecretKey secretKey;

    /**
     * 初始化密钥
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
            secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }

    /**
     * 生成JWT Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param roles    角色列表
     * @return JWT Token 字符串
     */
    public String generateToken(Long userId, String username, Set<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(username)                          // 用户名作为主题
                .claim("userId", userId)                    // 用户ID
                .claim("roles", String.join(",", roles))    // 角色列表
                .issuedAt(now)                              // 签发时间
                .expiration(expiryDate)                     // 过期时间
                .signWith(getSecretKey())                   // 签名
                .compact();
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        return parseClaims(token).get("userId", Long.class);
    }

    /**
     * 从 Token 中获取角色列表
     */
    public String getRolesFromToken(String token) {
        return parseClaims(token).get("roles", String.class);
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token JWT Token
     * @return true=有效, false=无效
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token已过期: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT Token格式错误: {}", e.getMessage());
        } catch (SignatureException e) {
            log.warn("JWT Token签名错误: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT Token不支持: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token为空: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 解析 Token Claims
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
