package cn.gitee.zhousproudphoenix.techblog.common.domain.gitee;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
public class GiteeUserInfo {
    private Long id;
    private String name;
    private String avatarUrl;
}
