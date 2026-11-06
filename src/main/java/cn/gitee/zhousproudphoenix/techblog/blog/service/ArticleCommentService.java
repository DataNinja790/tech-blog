package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentUpdateDTO;
import org.apache.ibatis.annotations.MapKey;

import java.util.List;
import java.util.Map;

public interface ArticleCommentService {
    /**
     * 文章评论
     * @param articleCommentDTO
     * @return
     */
    Long comment(ArticleCommentDTO articleCommentDTO);

    /**
     * 用户修改评论内容
     * @param articleCommentUpdateDTO
     */
    void updateComment(ArticleCommentUpdateDTO articleCommentUpdateDTO);

    /**
     * 用户删除评论
     * @param id
     * @param userId
     */
    void deleteComment(Long id, Long userId);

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
     * 根据文章id列表，批量查询文章的评论数
     * @param articleIds -- 文章id列表
     * @return -- 文章id为键，每一列数据为值
     */
    Map<Long, Long> countByArticleIds(List<Long> articleIds);

    /**
     * 获取指定文章下指定用户的评论列表
     * @param articleId
     * @param userId
     */
    List<Long> listCommentByArticleIdUserId(Long articleId, Long userId);
}
