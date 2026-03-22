package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class TagDTO {
    private Long id;                // 标签id
    private String tagName;         // 标签名称
    private Integer articleCount;   // 多少文章有这个标签
}
