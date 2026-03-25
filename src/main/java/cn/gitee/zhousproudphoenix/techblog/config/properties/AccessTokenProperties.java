package cn.gitee.zhousproudphoenix.techblog.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取配置文件内accessToken的信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "token.access")
public class AccessTokenProperties {
    private String secret;
    private Long expire;
}
