package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleEntity;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant.ARTICLE_STATUS_UNPUBLISHED;

/**
 * 文章DTO
 */
@Data
public class ArticleDTO {
    private Long id;                         // 文章id
    private String title;                    // 文章标题
    private String content;                  // 文章内容
    private String summary;                  // 文章摘要
    private String cover;                    // 文章封面
    private Integer viewCount;               // 文章浏览数
    private Integer likeCount;               // 文章点赞数
    private Integer commentCount;            // 文章评论数
    private Integer collectCount;            // 文章收藏数
    private Long originalId;                 // 如果该文章是已发布的文章草稿，则指向已发布的文章，否则为空
    private Integer status;                  // 文章状态
    private LocalDateTime publishedTime;     // 发布时间
    private LocalDateTime updateTime;        // 修改时间
    private List<Long> tags;                 // 文章标签

    public ArticleDTO(ArticleEntity articleEntity) {
        BeanUtils.copyProperties(articleEntity, this);
    }

    public ArticleDTO() {}

}
