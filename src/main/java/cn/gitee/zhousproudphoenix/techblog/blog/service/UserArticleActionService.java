package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleCommentVO;

import java.util.List;
import java.util.Map;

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

    /**
     * 查询指定父评论下的子评论
     * @param articleId
     * @param fatherCommentIds
     * @return
     */
    Map<Long, List<ArticleCommentDTO>> listChildComments(Long articleId, List<Long> fatherCommentIds);

    /**
     * 查询指定用户的点赞了的文章id列表
     * @param userId
     * @return
     */
    List<Long> listUserLikedArticleIds(Long userId, Integer actionType);
}
