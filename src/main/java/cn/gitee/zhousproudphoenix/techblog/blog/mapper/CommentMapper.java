package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.CommentEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {
    /**
     * 插入评论
     * @param commentEntity
     */
    void insertComment(CommentEntity commentEntity);

    /**
     * 获取所有父评论
     * @return
     */
    @Select("select * from comment where father_comment_id is null and article_id = #{articleId}")
    List<CommentEntity> selectFatherComment(Long articleId);

    /**
     * 查询指定父评论下的子评论
     * @param articleChildCommentsQuery
     * @return
     */
    List<ArticleCommentDTO> selectByArticleIdAndFatherCommentIds(ArticleChildCommentsQuery articleChildCommentsQuery);

    /**
     * 根据文章id和发布者的id查询评论id
     * @param articleId
     * @param userId
     * @return
     */
    @Select("select id from comment where article_id = #{articleId} and user_id = #{userId}")
    List<Long> selectByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);

    /**
     * 根据评论id查询评论详情
     * @param id
     * @return
     */
    @Select("select * from comment where id = #{id}")
    CommentEntity selectById(Long id);

    /**
     * 修改评论内容
     * @param updateCommentEntity
     */
    void updateComment(CommentEntity updateCommentEntity);

    /**
     * 删除评论
     * @param id 评论id
     */
    @Delete("delete from comment where id = #{id}")
    Long deleteById(Long id);

    /**
     * 根据父评论id删除子评论
     * @param fatherCommentId 父评论id
     * @return 被删除的评论数
     */
    @Delete("delete from comment where reply_comment_id = #{fatherCommentId}")
    int deleteByFatherCommentId(Long fatherCommentId);

    /**
     * 设置所有被回复评论id为replyCommentId的评论的回复评论id为null
     * @param replyCommentId 被回复评论的id
     */
    @Update("update comment set reply_comment_id = null where reply_comment_id = #{replyCommentId}")
    void updateReplyCommentIdToNullByReplyCommentId(Long replyCommentId);
}
