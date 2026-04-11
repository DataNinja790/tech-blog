package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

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
    void addArticleComment(Long id);

    /**
     * 减一收藏数
     * @param id
     */
    void desArticleComment(Long id);
}
