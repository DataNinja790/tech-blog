package cn.gitee.zhousproudphoenix.techblog.blog.query;

import lombok.Data;
import java.util.List;

@Data
public class ArticleChildCommentsQuery {
    private Long articleId;
    private List<Long> fatherCommentIds;
}
