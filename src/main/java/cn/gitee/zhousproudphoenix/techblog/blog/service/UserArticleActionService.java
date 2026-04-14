package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;

import java.util.List;

public interface UserArticleActionService {
    /**
     * 用户点赞，收藏
     * @param userArticleActionDTO
     * @return
     */
    void articleAction(UserArticleActionDTO userArticleActionDTO);

    /**
     * 文章评论
     * @param articleCommentDTO
     * @return
     */
    Long comment(ArticleCommentDTO articleCommentDTO);

    /**
     * 获取所有父评论
     * @return
     */
    List<ArticleCommentDTO> listFatherComments(Long articleId);
}
