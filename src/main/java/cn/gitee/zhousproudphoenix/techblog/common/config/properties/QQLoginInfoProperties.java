package cn.gitee.zhousproudphoenix.techblog.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * gitee第三方登录需要的信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "login.qq")
public class QQLoginInfoProperties {
    private String authorizeUrl;
    private String tokenUrl;
    private String openIdUrl;
    private String userInfoUrl;
    private String clientId;
    private String clientSecret;
    private String redirectUri;
}
