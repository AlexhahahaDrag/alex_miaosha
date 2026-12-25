package com.alex.user.utils.jwt;

import com.alex.base.constants.SysConf;
import com.alex.user.utils.security.SecurityUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * description: jwt工具类
 * author: alex
 * createDate: 2021/7/25 13:46
 * version: 1.0.0
 */
@Component
@Slf4j
public class JwtTokenUtils {

    /**
     * param token
     * 
     * @param base64Security
     *                       description: 解析jwt
     *                       author: alex
     *                       return: io.jsonwebtoken.Claims
     */
    public Claims parseJwt(String token, String base64Security) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(base64Security));
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("解析token异常", e);
            return null;
        }
    }

    /**
     * @param username       用户名
     * @param adminId        用户id
     * @param roleName       角色
     * @param audience       jwt配置
     * @param issuer         发行人
     * @param ttlMillis      过期时间
     * @param base64Security
     *                       description: 生成jwt
     *                       author: alex
     *                       return: java.lang.String
     */
    public String createJwt(String username, Long adminId, String roleName,
            String audience, String issuer, long ttlMillis, String base64Security) {
        // 生成签名密钥
        byte[] base64Binary = Base64.getDecoder().decode(base64Security);
        SecretKey signKey = Keys.hmacShaKeyFor(base64Binary);
        // 添加构成jwt 参数
        JwtBuilder builder = Jwts.builder()
                .header().add("type", "JWT").and()
                .claim(SysConf.ADMIN_ID, adminId)
                .claim(SysConf.ROLE, roleName)
                .claim(SysConf.CREATE_TIME, new Date())
                .subject(username)
                .issuer(issuer)
                .audience().add(audience).and()
                .signWith(signKey);
        long nowMillis = System.currentTimeMillis();
        // 添加过期时间
        if (ttlMillis >= 0) {
            builder.expiration(new Date(nowMillis + ttlMillis));
        }
        // 生成 jwt
        return builder.compact();
    }

    /**
     *
     * param token
     * 
     * @param base64Security
     *                       description: 判断token是否过期
     *                       author: alex
     *                       return: boolean
     */
    public boolean isExpiration(String token, String base64Security) {
        Claims claims = parseJwt(token, base64Security);
        if (claims == null) {
            return true;
        } else {
            return claims.getExpiration().before(new Date());
        }
    }

    /**
     * param token
     * param userDetails
     * 
     * @param base64Security
     *                       description: 校验token是否有效
     *                       author: alex
     *                       return: boolean
     */
    public boolean validateToken(String token, UserDetails userDetails, String base64Security) {
        SecurityUser securityUser = (SecurityUser) userDetails;
        final String username = getUsername(token, base64Security);
        return username != null && username.equals(securityUser.getUsername()) && !isExpiration(token, base64Security);
    }

    /**
     * param token
     * 
     * @param base64Security
     *                       description: 获取用户名
     *                       author: alex
     *                       return: java.lang.String
     */
    public String getUsername(String token, String base64Security) {
        Claims claims = parseJwt(token, base64Security);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 从token 中获取过期时间
     * <p>
     * param token
     * 
     * @param base64Security
     *                       return
     */
    public Date getExpiration(String token, String base64Security) {
        Claims claims = parseJwt(token, base64Security);
        return claims != null ? claims.getExpiration() : null;
    }

    /**
     * param token
     * param base64Security
     * 
     * @param ttlMillis
     *                  description: 刷新token
     *                  author: alex
     *                  return: java.lang.String
     */
    public String refreshToken(String token, String base64Security, long ttlMillis) {
        String refreshedToken = null;
        if (!isExpiration(token, base64Security)) {
            try {
                Claims claims = parseJwt(token, base64Security);
                if (claims != null) {
                    String audience = claims.getAudience() != null
                            ? claims.getAudience().stream().findFirst().orElse(null)
                            : null;
                    refreshedToken = createJwt(claims.getSubject(), claims.get(SysConf.ADMIN_ID, Long.class),
                            claims.get(SysConf.ROLE, String.class),
                            audience, claims.getIssuer(), ttlMillis, base64Security);
                }
            } catch (Exception e) {
                log.error("刷新token报错", e);
                return null;
            }
        }
        return refreshedToken;
    }
}
