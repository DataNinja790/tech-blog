package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleMapper {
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
     * 获取指定文章id列表的文章简介
     * @param articleIds 文章id列表
     * @return 文章简介列表
     */
    List<ArticleEntity> selectArticleBriefListByIds(List<Long> articleIds);
}
