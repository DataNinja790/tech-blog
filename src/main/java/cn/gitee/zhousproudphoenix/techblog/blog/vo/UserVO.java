package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;


@Data
public class UserVO {

    private String nickname; // 昵称
    private String avatar;   // 头像
    private String role;     // 权限
    private String jwt;      // 令牌

    public UserVO(String nickname, String avatar, String role, String jwt) {
        this.nickname = nickname;
        this.avatar = avatar;
        this.role = role;
        this.jwt = jwt;
    }

}
