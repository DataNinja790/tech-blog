package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UserVO {
    private String nickname;        // 昵称
    private String avatar;          // 头像
    private String role;            // 权限
    private String accessToken;     // 令牌
}
