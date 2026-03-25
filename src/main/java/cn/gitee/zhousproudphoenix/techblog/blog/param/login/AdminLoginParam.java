package cn.gitee.zhousproudphoenix.techblog.blog.param.login;

import lombok.Data;

/**
 * 管理员登录接口用
 */
@Data
public class AdminLoginParam {
    private String username;   // 登录名称
    private String password;   // 密码
}
