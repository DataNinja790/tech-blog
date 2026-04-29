package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleCommentEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleCommentsMapper {
    /**
     * 插入评论
     * @param articleCommentEntity 评论对象
     */
    void insertComment(ArticleCommentEntity articleCommentEntity);

    /**
     * 获取所有父评论
     * @return -- 父评论列表
     */
    @Select("select * from article_comments where father_comment_id is null and article_id = #{articleId}")
    List<ArticleCommentEntity> selectFatherComment(Long articleId);

    /**
     * 查询指定父评论下的子评论
     * @param articleChildCommentsQuery -- 子评论查询条件
     * @return -- 子评论列表
     */
    List<ArticleCommentDTO> selectByArticleIdAndFatherCommentIds(ArticleChildCommentsQuery articleChildCommentsQuery);

    /**
     * 根据文章id和发布者的id查询评论id
     * @param articleId -- 文章id
     * @param userId -- 用户id
     * @return -- 评论id列表
     */
    @Select("select id from article_comments where article_id = #{articleId} and user_id = #{userId}")
    List<Long> selectByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);

    /**
     * 根据评论id查询评论详情
     * @param id -- 评论id
     * @return -- 评论详细信息
     */
    @Select("select * from article_comments where id = #{id}")
    ArticleCommentEntity selectById(Long id);

    /**
     * 修改评论内容
     * @param updateArticleCommentEntity -- 评论对象
     */
    void updateComment(ArticleCommentEntity updateArticleCommentEntity);

    /**
     * 删除评论
     * @param id -- 评论id
     */
    @Delete("delete from article_comments where id = #{id}")
    Long deleteById(Long id);

    /**
     * 根据父评论id删除子评论
     * @param fatherCommentId -- 父评论id
     * @return -- 被删除的评论数
     */
    @Delete("delete from article_comments where reply_comment_id = #{fatherCommentId}")
    int deleteByFatherCommentId(Long fatherCommentId);

    /**
     * 设置所有被回复评论id为replyCommentId的评论的回复评论id为null
     * @param replyCommentId -- 被回复评论的id
     */
    @Update("update article_comments set reply_comment_id = null where reply_comment_id = #{replyCommentId}")
    void updateReplyCommentIdToNullByReplyCommentId(Long replyCommentId);
}
