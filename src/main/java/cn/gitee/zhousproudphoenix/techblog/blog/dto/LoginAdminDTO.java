package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

@Data
public class LoginAdminDTO {
    private String nickname; // 昵称
    private String password; // 密码
    private Integer loginType; // 登录类型

}
