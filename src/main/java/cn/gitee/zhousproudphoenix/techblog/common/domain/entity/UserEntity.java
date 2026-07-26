package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
public class UserEntity {
    private Long id;                        // 用户id
    private String username;                // 登录名称（管理员用）
    private String nickname;                // 昵称（前端展示）
    private String avatar;                  // 头像
    private String password;                // 密码（管理员登录用）
    private String openId;                    // 第三方登录用户的唯一id
    private String role;                    // 用户身份（admin, user）
    private Integer loginType;              // 登录类型（0为管理员，1为qq登录，2为微博登录）
    private LocalDateTime lastLoginTime;    // 最新登录时间
}
