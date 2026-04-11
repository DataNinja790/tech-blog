package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Data;

/**
 * 用户操作文章表
 */
@Data
public class UserArticleActionEntity {
    private Long userId;        // 用户id
    private Long articleId;     // 文章id
    private Integer actionType; // 操作类型
}
