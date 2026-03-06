package cn.gitee.zhousproudphoenix.techblog.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant.ARTICLE_STATUS_UNPUBLISHED;

/**
 * 文章表
 */
@Data
public class ArticleEntity {

    Integer id;
    String title;
    String content;
    private Integer originalId;
    Integer status = ARTICLE_STATUS_UNPUBLISHED; // 默认是草稿
    LocalDateTime publishedTime;
    LocalDateTime createTime;
    LocalDateTime updateTime;

}
