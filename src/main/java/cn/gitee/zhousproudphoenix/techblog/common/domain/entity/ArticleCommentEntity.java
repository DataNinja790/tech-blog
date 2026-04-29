package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论表
 */
@Data
public class ArticleCommentEntity {
    private Long id;                    // 主键
    private Long articleId;             // 所属文章id
    private Long userId;                // 发布人id
    private String commentContent;      // 评论内容
    private Long fatherCommentId;       // 在那个评论之下
    private Long replyUserId;           // 回复人id
    private Long replyCommentId;        // 被回复的评论id
    private LocalDateTime publishTime;  // 发布时间
}
