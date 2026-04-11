package cn.gitee.zhousproudphoenix.techblog.blog.query;

import lombok.Data;
import java.util.List;

@Data
public class ArticlePageQuery {

    private Integer page;           // 分页数
    private Integer pageSize;       // 每一页多少条
    private String title;           // 模糊匹配文章标题
    private List<Integer> tagIds;   // 文章标签
    private Integer status;         // 文章状态

}
