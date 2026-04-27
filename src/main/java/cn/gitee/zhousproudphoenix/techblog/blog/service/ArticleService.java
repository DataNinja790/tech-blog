package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;

import java.util.List;

public interface ArticleService {
    /**
     * 保存文章
     * @param articleDTO
     * @return 文章id
     */
    Long saveArticle(ArticleDTO articleDTO);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    ArticleDTO getArticle(Long id);

    /**
     * 发布文章
     * @param articleDTO
     */
    void publishArticle(ArticleDTO articleDTO);

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    List<ArticleEntity> pageList(ArticlePageQuery query);

    /**
     * 根据文章id删除文章
     * @param id
     */
    void deleteArticle(Long id);

    /**
     * 加一点赞数
     * @param id
     */
    void addArticleLike(Long id);

    /**
     * 减一点赞数
     * @param id
     */
    void desArticleLike(Long id);

    /**
     * 加一收藏数
     * @param id
     */
    void addArticleCollect(Long id);

    /**
     * 减一收藏数
     * @param id
     */
    void desArticleCollect(Long id);

    /**
     * 减少文章评论数
     * @param id 文章id
     * @param commentCount 减少的评论数
     */
    void desArticleComment(Long id, Long commentCount);

    /**
     * 编辑已发布的文章，核心是生成已发布文章的副本，返回副本id
     * @param id
     * @return
     */
    Long editArticle(Long id);

    /**
     * 获取最近发布的5篇文章
     * @return
     */
    List<ArticleDTO> getTop5ArticleList();

    /**
     * 给对应文章的评论数加一
     * @param articleId 文章id
     */
    void addArticleComment(Long articleId);
}
