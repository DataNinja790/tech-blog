package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;
import java.util.List;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant.ARTICLE_STATUS_UNPUBLISHED;

@Data
public class ArticleDTO {

    private Integer id;
    private String title;
    private String content;
    private Integer status = ARTICLE_STATUS_UNPUBLISHED;
    private Integer originalId;
    private List<Integer> tags;

}
