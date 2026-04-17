package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleVO {
    private Integer id;                     // 文章id
    private String title;                   // 文章标题
    private String content;                 // 文章内容
    private Integer originalId;             // 如果该文章是已发布文章的副本，则只向已发布文章的id
    private Integer viewCount;              // 浏览数
    private Integer likeCount;              // 点赞数
    private Integer commentCount;           // 评论数
    private Integer collectCount;           // 收藏数
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishedTime;    // 发布时间
    private List<TagVO> tags;               // 标签列表
}
