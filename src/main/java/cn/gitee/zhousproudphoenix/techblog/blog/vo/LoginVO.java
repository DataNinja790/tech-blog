package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String nickname; // 昵称
    private String avatar; // 头像
    private String role; // 权限
    private String jwt; // 令牌


}
