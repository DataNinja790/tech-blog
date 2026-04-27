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
    @Select("select * from article where id = #{id}")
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

    /**
     * 根据originalId查询文章
     * @param originalId
     * @return
     */
    @Select("select id from article where original_id = #{originalId}")
    Long selectByOriginalId(Long originalId);

    /**
     * 查询最近发布的5篇文章
     * @return
     */
    @Select("select id, title from article where status = 1 order by published_time desc limit 5")
    List<ArticleEntity> selectArticleTop5OrderByPublishTimeDesc();

    /**
     * 修改副本文章为不是副本文章
     * @param articleCopyId
     */
    @Update("update article set original_id = null where id = #{articleCopyId}")
    void updateArticleOriginnalId(Long articleCopyId);

    /**
     * 减少文章评论数
     * @param id 文章id
     * @param count 减少的评论数
     */
    @Update("update article set comment_count = comment_count - #{count} where id = #{id}")
    void updateDesArticleCommentCount(@Param("id") Long id, @Param("count") long count);

    /**
     * 增加文章评论数
     * @param id 文章id
     * @param count 增加的评论数
     */
    @Update("update article set comment_count = comment_count + #{count} where id = #{id}")
    void updateAddArticleCommentCount(@Param("id") Long id, @Param("count") long count);
}
