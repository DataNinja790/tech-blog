package cn.gitee.zhousproudphoenix.techblog.blog.dto;

import lombok.Data;

@Data
public class SavePostDTO {

    private Integer id;
    private String title;
    private String content;
    private Integer status;

}
