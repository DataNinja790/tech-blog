package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleMapper {
    /**
     * 保存文章
     * @param articleEntity
     */
    void insertArticle(ArticleEntity articleEntity);

    /**
     * 修改文章
     * @param articleEntity
     */
    void updateArticle(ArticleEntity articleEntity);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Select("select title, content, original_id from article where id = #{id}")
    ArticleEntity getArticle(Long id);

    /**
     * 删除指定文章
     * @param id
     */
    @Delete("delete from article where id = #{id}")
    void deleteArticle(Long id);

    /**
     * 根据标题，标签，文章状态查询的文章
     * @param query
     * @return
     */
    List<ArticleEntity> selectByTitleAndTagsAndStatus(ArticlePageQuery query);

    /**
     * 点赞
     * @param id
     * @param increment
     */
    @Update("update article set like_count = like_count + #{increment} where id = #{id}")
    void updateArticleLike(@Param("id") Long id, @Param("increment") Long increment);

    /**
     * 收藏
     * @param id
     * @param increment
     */
    @Update("update article set collect_count = collect_count + #{increment} where id = #{id}")
    void updateArticleCollect(@Param("id") Long id, @Param("increment") Long increment);
}
