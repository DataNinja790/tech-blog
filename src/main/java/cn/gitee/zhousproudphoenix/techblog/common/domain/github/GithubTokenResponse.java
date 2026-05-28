package cn.gitee.zhousproudphoenix.techblog.common.domain.github;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
public class GithubTokenResponse {
    private String accessToken;     // 核心字段：访问令牌
    private String tokenType;       // 通常是 "bearer"
    private String expiresIn;       // 过期时间（秒）
    private String refreshToken;    // 刷新令牌（可选）
    private String scope;           // 权限范围
}
