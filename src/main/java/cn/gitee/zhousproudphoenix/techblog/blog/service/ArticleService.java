package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleResult;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleVO;

public interface ArticleService {
    /**
     * 保存文章
     * @param articleDTO
     * @return 文章id
     */
    Integer saveArticle(ArticleDTO articleDTO);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    ArticleVO getArticle(Integer id);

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
    ArticleResult<ArticleVO> pageList(ArticlePageQuery query);
}
