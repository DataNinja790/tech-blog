package cn.gitee.zhousproudphoenix.techblog.common.domain.github;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
public class GithubUserInfo {
    private Long id;
    private String name;
    private String login;
    private String avatarUrl;
}
