package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Builder;
import lombok.Data;
import java.util.List;

/**
 * 文章标签中间表
 */
@Data
public class ArticleTagsEntity {
    private Long articleId;         // 文章id
    private List<Long> tagIds;      // 标签id集合
}
