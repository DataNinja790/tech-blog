package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {

    private Long total;
    private List<T> list;

    public PageResult(List<T> postList, long total) {
        this.list = postList;
        this.total = total;

    }
}
