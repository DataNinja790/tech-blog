package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagsMapper {
    /**
     * 查询所有标签和文章数量
     * @return -- 标签列表
     */
    @Select("select id, tag_name, article_count from tags")
    List<TagEntity> selectAllTags();

    /**
     * 减少指定标签所对应文章的数量
     * @param tags -- 标签id列表
     */
    void updateDecrementArticleCount(List<Long> tags);

    /**
     * 增加标签所对应文章数量的数量
     * @param tags -- 标签id列表
     */
    void updateIncrementArticleCount(List<Long> tags);

    /**
     * 根据文章id查询文章所有的标签
     * @param articleId -- 文章id
     * @return -- 标签列表
     */
    @Select("select id, tag_name from tags where id in (select tag_id from article_tags where article_id = #{articleId})")
    List<TagEntity> selectByArticleId(Long articleId);
}
