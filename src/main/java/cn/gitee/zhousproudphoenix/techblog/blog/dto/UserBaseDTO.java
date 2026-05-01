package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * 用户基本信息DTO
 */
@SuperBuilder
@Data
public class UserBaseDTO {
    protected Long id;
    protected String nickname;
    protected String avatar;
    protected String role;
    protected String accessToken;
}
