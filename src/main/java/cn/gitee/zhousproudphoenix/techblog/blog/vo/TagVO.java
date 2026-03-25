package cn.gitee.zhousproudphoenix.techblog.blog.vo;

import lombok.Data;

@Data
public class TagVO {

    private Long id;
    private String tagName;
    private Integer articleCount;

}
