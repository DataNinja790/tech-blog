package cn.gitee.zhousproudphoenix.techblog.blog.query;

import lombok.Data;

@Data
public class ArticleUserActionQuery {
    private Long userId;            // 用户id
    private Long articleId;         // 文章id
    private Integer actionType;     // 操作类型
}
