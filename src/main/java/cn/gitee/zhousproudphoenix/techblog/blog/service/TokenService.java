package cn.gitee.zhousproudphoenix.techblog.blog.service;

public interface TokenService {
    /**
     * 根据用户id生成临时令牌
     * @param userId 用户id
     * @return       临时令牌
     */
    String createRefreshToken(Long userId);

    /**
     * 根据用户id生成长期刷新令牌
     * @param userId    用户id
     * @return          长期的刷新令牌
     */
    String createAccessToken(Long userId);

    /**
     * 根据临时令牌获取用户id
     * @param refreshToken  临时令牌
     * @return              用户id
     */
    Long getUserIdByRefreshToken(String refreshToken);

    /**
     * 根据长期刷新令牌获取用户id
     * @param accessToken   长期刷新令牌
     * @return              用户id
     */
    Long getUserIdByAccessToken(String accessToken);

    /**
     * 根据用户id删除redis中的accessToken
     * @param userId 用户id
     */
    void deleteAccessTokenByUserId(Long userId);

    /**
     * 根据用户id删除redis中的refreshToken
     * @param userId 用户id
     */
    void deleteRefreshTokenByUserId(Long userId);
}
