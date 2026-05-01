package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

/**
 * 管理员登录DTO
 */
@Data
public class AdminLoginDTO {
    private String username;   // 登录名称
    private String password;   // 密码
}
