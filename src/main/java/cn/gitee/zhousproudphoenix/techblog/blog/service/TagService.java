package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import java.util.List;

public interface TagService {
    /**
     * 查询所有标签和所对应的文章数量
     * @return
     */
    List<TagDTO> listAllTags();

    /**
     * 查询指定文章的标签
     * @param id
     * @return
     */
    List<TagDTO> listTagsByArticleId(Long id);
}
