package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleTagsEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleTagsMapper {

    /**
     * 保存文章的标签
     * @param articleTagsEntity
     */
    void insertArticleTags(ArticleTagsEntity articleTagsEntity);

    /**
     * 删除指定文章的标签
     * @param id
     */
    @Delete("delete from article_tags where article_id = #{id}")
    void deleteArticleTags(Long id);
}
