package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticlesMapper {
    /**
     * 保存文章
     * @param articleEntity -- 文章对象
     */
    void insertArticle(ArticleEntity articleEntity);

    /**
     * 修改文章
     * @param articleEntity -- 文章对象
     */
    void updateArticle(ArticleEntity articleEntity);

    /**
     * 查询文章内容
     * @param id -- 文章id
     * @return 标题，文章内容
     */
    @Select("select * from articles where id = #{id}")
    ArticleEntity getArticle(Long id);

    /**
     * 删除指定文章
     * @param id -- 文章id
     */
    @Delete("delete from articles where id = #{id}")
    void deleteArticle(Long id);

    /**
     * 根据标题，标签，文章状态查询的文章
     * @param query -- 文章查询条件
     * @return -- 文章对象列表
     */
    List<ArticleEntity> selectByTitleAndTagsAndStatus(ArticlePageQuery query);

    /**
     * 根据originalId查询文章
     * @param originalId -- 被拷贝的文章id
     * @return -- 拷贝文章id
     */
    @Select("select id from articles where original_id = #{originalId}")
    Long selectByOriginalId(Long originalId);

    /**
     * 查询最近发布的5篇文章
     * @return -- 文章详情列表
     */
    @Select("select id, title from articles where status = 1 order by published_time desc limit 5")
    List<ArticleEntity> selectArticleTop5OrderByPublishTimeDesc();

    /**
     * 修改副本文章为不是副本文章
     * @param articleCopyId -- 拷贝文章id
     */
    @Update("update articles set original_id = null where id = #{articleCopyId}")
    void updateArticleOriginalId(Long articleCopyId);

    /**
     * 文章点赞数修改
     * @param id -- 文章id
     * @param increment -- 增量，如果是点赞则传1，取消传-1
     */
    @Update("update articles set like_count = like_count + #{increment} where id = #{id}")
    void updateArticleLike(@Param("id") Long id, @Param("increment") Long increment);

    /**
     * 文章收藏数修改
     * @param id -- 文章id
     * @param increment -- 增量，如果是收藏则传1，取消传-1
     */
    @Update("update articles set collect_count = collect_count + #{increment} where id = #{id}")
    void updateArticleCollect(@Param("id") Long id, @Param("increment") Long increment);

    /**
     * 减少文章评论数
     * @param id -- 文章id
     * @param count -- 减少的评论数
     */
    @Update("update articles set comment_count = comment_count - #{count} where id = #{id}")
    void updateDesArticleCommentCount(@Param("id") Long id, @Param("count") long count);

    /**
     * 增加文章评论数
     * @param id -- 文章id
     * @param count -- 增加的评论数
     */
    @Update("update articles set comment_count = comment_count + #{count} where id = #{id}")
    void updateAddArticleCommentCount(@Param("id") Long id, @Param("count") long count);
}
