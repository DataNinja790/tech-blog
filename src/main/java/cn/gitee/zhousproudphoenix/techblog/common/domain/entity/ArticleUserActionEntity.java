package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户操作文章表
 */
@Data
public class ArticleUserActionEntity {
    private Long userId;                // 用户id
    private Long articleId;             // 文章id
    private Integer actionType;         // 操作类型
    private LocalDateTime createTime;   // 创建时间
}
