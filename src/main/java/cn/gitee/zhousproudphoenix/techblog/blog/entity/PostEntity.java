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
    private Integer originalId;
    Integer status = 0; // 默认是草稿
    LocalDateTime publishedTime;
    LocalDateTime createTime;
    LocalDateTime updateTime;

}
