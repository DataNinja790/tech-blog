package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

@Data
public class CommentUpdateDTO {
    private Long commentId;                 // 已修改评论的id
    private String newCommentContent;       // 修改后的评论内容
    private Long userId;                    // 修改的用户id
}
