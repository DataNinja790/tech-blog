package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 标签详情DTO
 */
@Builder
@Data
public class TagDTO {
    private Long id;                // 标签id
    private String tagName;         // 标签名称
    private Long articleCount;      // 多少文章有这个标签
}
