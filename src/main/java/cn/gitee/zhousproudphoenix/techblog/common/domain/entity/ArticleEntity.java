package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;
import cn.gitee.zhousproudphoenix.techblog.common.utils.HtmlUtils;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文章表
 */
@Data
public class ArticleEntity {

    private Long id;                         // 文章id
    private String title;                    // 文章标题
    private String content;                  // 文章内容
    private String summary;                  // 文章摘要
    private String cover;                    // 文章封面
    private Integer viewCount;               // 文章浏览数
    private Integer likeCount;               // 文章点赞数
    private Integer commentCount;            // 文章评论数
    private Integer collectCount;            // 文章收藏数
    private Long originalId;              // 如果该文章是已发布的文章草稿，则指向已发布的文章，否则为空
    private Integer status;                  // 当前文章的状态，默认是草稿状态
    private LocalDateTime publishedTime;     // 发布时间
    private LocalDateTime createTime;        // 创建时间
    private LocalDateTime updateTime;        // 修改时间

}
