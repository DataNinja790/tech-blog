package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper {
    /**
     * 查询所有标签和文章数量
     * @return
     */
    @Select("select id, tag_name, article_count from tag")
    List<TagEntity> selectAllTags();

    /**
     * 减少指定标签所对应文章的数量
     * @param tags
     */
    void updateDecrementArticleCount(List<Long> tags);

    /**
     * 增加标签所对应文章数量的数量
     * @param tags
     */
    void updateIncrementArticleCount(List<Long> tags);

    /**
     * 根据文章id查询文章所有的标签
     * @param id
     * @return
     */
    @Select("select id, tag_name from tag where id in (select tag_id from article_tags where article_id = #{id})")
    List<TagEntity> selectByArticleId(Long id);
}
