package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArticleCommentVO {
    private Long id;                        // 主键id
    private Boolean isCurrentUserComment;   // 是否是当前登录用户发布的评论
    private Boolean isAdminComment;         // 是否是管理员发布的评论
    private String nickname;                // 发布者昵称
    private String avatar;                  // 发布者头像
    private String replyUserNickname;       // 被回复的用户昵称
    private String commentContent;          // 评论内容
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishTime;      // 发布时间
}
