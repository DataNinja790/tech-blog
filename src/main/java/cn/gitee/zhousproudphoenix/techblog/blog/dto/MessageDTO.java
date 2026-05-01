package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言详情DTO
 */
@Data
public class MessageDTO {
    private Long id;                    // 主键
    private String content;             // 内容
    private LocalDateTime publishTime;  // 发布时间
}
