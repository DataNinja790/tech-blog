package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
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

    /**
     * 删除指定标签
     * @param id 标签id
     */
    void deleteTag(Long id);

    /**
     * 根据标签id修改标签名称
     * @param tagDTO 原来标签的信息
     */
    void updateTag(TagDTO tagDTO);

    /**
     * 添加标签
     * @param tagName 标签名称
     */
    void addTag(String tagName);
}
