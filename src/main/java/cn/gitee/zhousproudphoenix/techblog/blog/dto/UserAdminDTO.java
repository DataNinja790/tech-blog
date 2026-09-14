package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

/**
 * 管理员DTO
 */
@SuperBuilder
@Data
@EqualsAndHashCode(callSuper = true)
public class UserAdminDTO extends UserBaseDTO {
    private String username;   // 登录名称
    private String password;   // 密码
}
