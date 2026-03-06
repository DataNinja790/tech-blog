package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;
import java.util.List;

@Data
public class ArticleResult<T> {

    private Long total;
    private List<T> list;

    public ArticleResult(List<T> articleList, long total) {
        this.list = articleList;
        this.total = total;

    }
}
