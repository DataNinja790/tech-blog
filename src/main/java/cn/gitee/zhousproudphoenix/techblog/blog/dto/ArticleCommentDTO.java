package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArticleCommentDTO {
    private Long id;                    // 主键
    private Long articleId;             // 所属文章id
    private Long userId;                // 发布人id
    private String commentContent;      // 评论内容
    private Long fatherCommentId;       // 在那个评论之下
    private Long replyUserId;           // 被回复人id
    private Long replyCommentId;        // 被回复评论的id
    private LocalDateTime publishTime;  // 发布时间
}
