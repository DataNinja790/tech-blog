package cn.gitee.zhousproudphoenix.techblog.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取配置文件内验证题目的信息
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.pow.challenge")
public class ChallengeProperties {
    private Long redisTimeout;
    private Long validTime;
    private String prefix;
    private Integer difficulty;
    private Integer count;
}
