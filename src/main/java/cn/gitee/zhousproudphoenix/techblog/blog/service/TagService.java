package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import java.util.List;

public interface TagService {
    /**
     * 查询所有标签和所对应的文章数量
     * @return
     */
    List<TagVO> listAllTags();
}
