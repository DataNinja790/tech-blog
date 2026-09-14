package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticlePageVO {

    /**
     * 单条文章记录
     */
    @Data
    public static class Item {
        private Long id;                        // 文章id
        private String title;                   // 文章标题
        private String summary;                 // 文章摘要
        private String cover;                   // 文章封面
        private Long viewCount;                 // 浏览数
        private Long likeCount;                 // 点赞数
        private Long commentCount;              // 评论数
        private Long collectCount;              // 收藏数
        private LocalDateTime publishedTime;    // 发布时间

        public Item() {}

        public Item(ArticleDTO articleDTO) {
            this.id = articleDTO.getId();
            this.title = articleDTO.getTitle();
            this.summary = articleDTO.getSummary();
            this.cover = articleDTO.getCover();
            this.viewCount = articleDTO.getViewCount();
            this.likeCount = articleDTO.getLikeCount();
            this.commentCount = articleDTO.getCommentCount();
            this.collectCount = articleDTO.getCollectCount();
            this.publishedTime = articleDTO.getPublishedTime();
        }
    }

    private Long total;             // 总条数
    private List<Item> articleList; // 文章列表

    public ArticlePageVO(List<Item> articleList, long total) {
        this.articleList = articleList;
        this.total = total;
    }
}
