package cn.gitee.zhousproudphoenix.techblog.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "cookie")
public class CookieProperties {
    private boolean secure;
    private String sameSite;
    private String path;
    private boolean httpOnly;
    private int maxAge;
}
