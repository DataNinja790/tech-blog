package cn.gitee.zhousproudphoenix.techblog.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "token.refresh")
public class RefreshTokenProperties {
    private String secret;
    private Long expire;
    private String tokenToIdPrefix;
    private String idToTokenPrefix;
}
