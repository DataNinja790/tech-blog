package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 标签表
 */
@Data
public class TagEntity {
    private Long id;                    // 标签id
    private String tagName;             // 标签名称
    private Integer articleCount;       // 有几个文章有这个标签
    private LocalDateTime createTime;   // 创建时间
    private LocalDateTime updateTime;   // 修改时间
}
