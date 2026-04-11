package cn.gitee.zhousproudphoenix.techblog.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

public class JwtUtils {
    /**
     * 生成JWT令牌
     * expire单位是毫秒
     * @return
     */
    public static String generateJwt(Map<String,Object> claims, String secret, Long expire) {
        byte[] secretBytes = Base64.getEncoder().encode(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .addClaims(claims)
                .signWith(SignatureAlgorithm.HS256, secretBytes)
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                .compact();
    }

    /**
     * 解析JWT令牌，如果解析失败，返回null
     * @param jwt JWT令牌
     * @return JWT第二部分负载 payload 中存储的内容
     */
    public static Claims parseJWT(String jwt, String secret) {
        try {
            byte[] secretBytes = Base64.getEncoder().encode(secret.getBytes(StandardCharsets.UTF_8));
            return Jwts.parser()
                    .setSigningKey(secretBytes)
                    .parseClaimsJws(jwt)
                    .getBody();
        } catch (Exception e) {
            return null;
        }

    }
}
