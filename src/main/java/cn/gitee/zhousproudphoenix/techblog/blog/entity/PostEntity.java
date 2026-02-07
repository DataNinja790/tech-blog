package cn.gitee.zhousproudphoenix.techblog.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文章表
 */
@Data
public class PostEntity {

    Integer id;
    String title;
    String content;
    Integer status;
    LocalDateTime publishedTime;
    LocalDateTime createTime;
    LocalDateTime updateTime;

}
