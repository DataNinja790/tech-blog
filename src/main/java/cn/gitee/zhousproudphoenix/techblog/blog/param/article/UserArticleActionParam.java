package cn.gitee.zhousproudphoenix.techblog.blog.param.article;

import lombok.Data;

@Data
public class UserArticleActionParam {
    private Long articleId;         // 文章id
    private Integer actionType;     // 操作类型
}
