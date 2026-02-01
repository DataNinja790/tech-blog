package cn.gitee.zhousproudphoenix.techblog.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogUserEntity {

    private Integer id;
    private String nickname;
    private String avatar;
    private String password;
    private String openid;
    private String role;
    private Integer loginType;
    private LocalDateTime lastLoginTime;

}
