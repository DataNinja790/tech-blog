package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

/**
 * 文章操作DTO
 */
@Data
public class ArticleUserActionDTO {
    private Long userId;                // 用户id
    private Long articleId;             // 文章id
    private Integer actionType;         // 操作类型
}
