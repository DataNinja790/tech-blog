package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentUpdateDTO;

import java.util.List;
import java.util.Map;

public interface ArticleCommentService {
    /**
     * 文章评论
     * @param articleCommentDTO 文章评论DTO
     * @return 评论id
     */
    Long comment(ArticleCommentDTO articleCommentDTO);

    /**
     * 用户修改评论内容
     * @param articleCommentUpdateDTO 文章评论DTO
     */
    void updateComment(ArticleCommentUpdateDTO articleCommentUpdateDTO);

    /**
     * 用户删除评论
     * @param id 文章id
     * @param userId 用户id
     */
    void deleteComment(Long id, Long userId);

    /**
     * 获取所有父评论
     * @param articleId 文章id
     * @return 父评论id列表
     */
    List<ArticleCommentDTO> listFatherComments(Long articleId);

    /**
     * 查询指定父评论下的子评论
     * @param articleId 文章id
     * @param fatherCommentIds 父评论id列表
     * @return 键为父评论id，值为子评论详情的哈希表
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
     * @param articleId 文章id
     * @param userId 用户id
     */
    List<Long> listCommentByArticleIdUserId(Long articleId, Long userId);

    /**
     * 根据用户id查询用户评论过的文章id列表
     * @param userId 用户id
     * @return 文章id列表
     */
    List<Long> listCommentByUserId(Long userId);
}
