package cn.gitee.zhousproudphoenix.techblog.blog.param.article;

import lombok.Data;

@Data
public class CommentUpdateParam {
    private Long commentId;                 // 已修改评论的id
    private String newCommentContent;       // 修改后的评论内容
}
