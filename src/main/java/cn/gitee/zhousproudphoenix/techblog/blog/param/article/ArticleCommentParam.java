package cn.gitee.zhousproudphoenix.techblog.blog.param.article;

import lombok.Data;

@Data
public class ArticleCommentParam {
    private Long articleId;         // 所属文章id
    private String commentContent;  // 评论内容
    private Long fatherCommentId;   // 该评论在那一条评论之下
    private Long replyUserId;       // 回复的哪一位用户的用户id
}
