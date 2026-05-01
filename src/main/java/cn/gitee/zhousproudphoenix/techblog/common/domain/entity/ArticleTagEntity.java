package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Data;
import java.util.List;

/**
 * 文章标签中间表
 */
@Data
public class ArticleTagEntity {
    private Long articleId;         // 文章id
    private Long tagId;             // 标签id
}
