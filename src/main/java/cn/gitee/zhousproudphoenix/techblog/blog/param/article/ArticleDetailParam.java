package cn.gitee.zhousproudphoenix.techblog.blog.param.article;

import lombok.Data;
import java.util.List;

/**
 * 文章保存接口使用
 */
@Data
public class ArticleDetailParam {
    private String id;          // 文章id
    private String title;       // 文章标题
    private String content;     // 文章内容
    private Long originalId;    // 如果该文章是已发布的文章草稿，则指向已发布的文章，否则为空
    private List<Long> tags;    // 文章标签
}
