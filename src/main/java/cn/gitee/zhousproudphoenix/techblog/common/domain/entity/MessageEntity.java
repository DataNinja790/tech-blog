package cn.gitee.zhousproudphoenix.techblog.common.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 留言表
 */
@Data
public class MessageEntity {
    private Long id;                    // 主键
    private String content;             // 内容
    private LocalDateTime publishTime;  // 发布时间
}
