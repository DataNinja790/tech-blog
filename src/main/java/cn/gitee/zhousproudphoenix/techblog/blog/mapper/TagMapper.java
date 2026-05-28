package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TagMapper {
    /**
     * 查询所有标签和文章数量
     * @return -- 标签列表
     */
    @Select("select id, tag_name, article_count from tags")
    List<TagEntity> selectAllTags();

    /**
     * 根据文章id查询文章所有的标签
     * @param articleId -- 文章id
     * @return -- 标签列表
     */
    @Select("select id, tag_name from tags where id in (select tag_id from article_tags where article_id = #{articleId})")
    List<TagEntity> selectByArticleId(Long articleId);

    /**
     * 根据标签id删除标签
     * @param id 标签id
     */
    @Delete("delete from tags where id = #{id}")
    void deleteByTagId(Long id);

    /**
     * 根据标签名称查询数量
     * @param tagName 标签名称
     * @return        数量
     */
    @Select("select count(id) from tags where tag_name = #{tagName}")
    Long selectByTagNameCount(String tagName);

    /**
     * 根据标签id修改标签信息
     * @param tagEntity 标签信息
     */
    @Update("update tags set tag_name = #{tagName}, update_time = #{updateTime} where id = #{id}")
    void updateByTagId(TagEntity tagEntity);

    /**
     * 添加标签
     * @param tagEntity 新标签信息
     */
    @Insert("insert into tags(tag_name, create_time, update_time) VALUES(#{tagName}, #{createTime}, #{updateTime})")
    void insertTag(TagEntity tagEntity);
}
