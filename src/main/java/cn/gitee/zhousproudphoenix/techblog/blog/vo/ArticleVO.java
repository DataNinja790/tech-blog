package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;

@Data
public class ArticleVO {

    private Integer id;         // 文章id
    private String title;       // 文章标题
    private String content;     // 文章内容
    private Integer originalId; // 如果该文章是已发布文章的副本，则只向已发布文章的id

}
