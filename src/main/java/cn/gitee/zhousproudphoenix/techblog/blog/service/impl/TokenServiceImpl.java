package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.service.TokenService;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.AccessTokenProperties;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.RefreshTokenProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class TokenServiceImpl implements TokenService {
    @Autowired
    private RedisTemplate<String, Long> tokenToUserIdredisTemplate;

    @Autowired
    private StringRedisTemplate userIdToTokenRedisTemplate;

    @Autowired
    private AccessTokenProperties accessTokenProperties;

    @Autowired
    private RefreshTokenProperties refreshTokenProperties;

    /**
     * 根据用户id生成长期刷新令牌
     * @param userId 用户id
     * @return       长期的刷新令牌
     */
    @Override
    public String createRefreshToken(Long userId) {
        if (userId == null) return null;
        // 使用UUID生成token
        String refreshToken = UUID.randomUUID().toString().replaceAll("-", "");
        // 将token和用户id绑定
        String tokenToUserIdKey = refreshTokenProperties.getTokenToIdPrefix() + refreshToken;
        String userIdToTokenKey = refreshTokenProperties.getIdToTokenPrefix() + userId;
        Long expire = refreshTokenProperties.getExpire();
        tokenToUserIdredisTemplate.opsForValue().set(tokenToUserIdKey, userId, expire, TimeUnit.DAYS);
        userIdToTokenRedisTemplate.opsForValue().set(userIdToTokenKey, refreshToken, expire, TimeUnit.DAYS);
        return refreshToken;
    }

    /**
     * 根据用户id生成临时令牌
     * @param userId    用户id
     * @return          临时令牌
     */
    @Override
    public String createAccessToken(Long userId) {
        if (userId == null) return null;
        // 使用UUID生成token
        String accessToken = UUID.randomUUID().toString().replaceAll("-", "");
        // 将token和用户id绑定
        String tokenToUserIdKey = accessTokenProperties.getTokenToIdPrefix() + accessToken;
        String userIdToTokenKey = accessTokenProperties.getIdToTokenPrefix() + userId;
        Long expire = refreshTokenProperties.getExpire();
        tokenToUserIdredisTemplate.opsForValue().set(tokenToUserIdKey, userId, expire, TimeUnit.MINUTES);
        userIdToTokenRedisTemplate.opsForValue().set(userIdToTokenKey, accessToken, expire, TimeUnit.MINUTES);
        return accessToken;
    }

    /**
     * 根据长期刷新令牌获取用户id
     * @param refreshToken  长期刷新令牌
     * @return              用户id
     */
    @Override
    public Long getUserIdByRefreshToken(String refreshToken) {
        if (refreshToken == null) return null;
        return tokenToUserIdredisTemplate.opsForValue().get(refreshTokenProperties.getTokenToIdPrefix() + refreshToken);
    }

    /**
     * 根据临时令牌获取用户id
     * @param accessToken   临时令牌
     * @return              用户id
     */
    @Override
    public Long getUserIdByAccessToken(String accessToken) {
        if (accessToken == null) return null;
        return tokenToUserIdredisTemplate.opsForValue().get(accessTokenProperties.getTokenToIdPrefix() + accessToken);
    }

    /**
     * 根据用户id删除redis中的refreshToken
     * @param userId 用户id
     */
    @Override
    public void deleteRefreshTokenByUserId(Long userId) {
        if (userId == null) return;
        // 生成用户id对应token的键
        String userIdToTokenKey = refreshTokenProperties.getIdToTokenPrefix() + userId;
        // 生成token对应用户id的键
        String refreshToken = userIdToTokenRedisTemplate.opsForValue().get(userIdToTokenKey);
        if (refreshToken == null) return;
        // 删除该用户的accessToken的记录
        tokenToUserIdredisTemplate.delete(refreshTokenProperties.getTokenToIdPrefix() + refreshToken);
        userIdToTokenRedisTemplate.delete(userIdToTokenKey);
    }

    /**
     * 根据用户id删除redis中的accessToken
     * @param userId 用户id
     */
    @Override
    public void deleteAccessTokenByUserId(Long userId) {
        if (userId == null) return;
        // 生成用户id对应token的键
        String userIdToTokenKey = accessTokenProperties.getIdToTokenPrefix() + userId;
        // 生成token对应用户id的键
        String accessToken = userIdToTokenRedisTemplate.opsForValue().get(userIdToTokenKey);
        if (accessToken == null) return;
        // 删除该用户的accessToken的记录
        tokenToUserIdredisTemplate.delete(accessTokenProperties.getTokenToIdPrefix() + accessToken);
        userIdToTokenRedisTemplate.delete(userIdToTokenKey);
    }
}
