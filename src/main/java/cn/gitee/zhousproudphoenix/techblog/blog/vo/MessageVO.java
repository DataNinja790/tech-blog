package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageVO {
    private Long id;                    // 主键
    private String content;             // 内容
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishTime;  // 发布时间
}
