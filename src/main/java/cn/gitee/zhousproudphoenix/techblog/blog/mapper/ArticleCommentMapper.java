package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleCommentEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleCommentMapper {
    /**
     * 插入评论
     * @param articleCommentEntity 评论对象
     */
    void insertComment(ArticleCommentEntity articleCommentEntity);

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
     * 获取所有父评论
     * @return -- 父评论列表
     */
    @Select("select * from article_comments where father_comment_id is null and article_id = #{articleId} order by publish_time desc")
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
     * 根据父评论id删除子评论
     * @param fatherCommentId -- 父评论id
     */
    @Delete("delete from article_comments where reply_comment_id = #{fatherCommentId}")
    void deleteByFatherCommentId(Long fatherCommentId);

    /**
     * 设置所有被回复评论id为replyCommentId的评论的回复评论id为null
     * @param replyCommentId -- 被回复评论的id
     */
    @Update("update article_comments set reply_comment_id = null where reply_comment_id = #{replyCommentId}")
    void updateReplyCommentIdToNullByReplyCommentId(Long replyCommentId);

    /**
     * 根据文章id列表，批量查询文章的评论数
     * @param articleIds -- 文章id列表
     * @return -- 文章id为键，每一列数据为值
     */
    @MapKey("articleId")
    List<Map<String, Object>> countByArticleIds(List<Long> articleIds);

    /**
     * 根据用户id查询文章id
     * @param userId 用户id
     * @return 文章id列表
     */
    @Select("SELECT DISTINCT article_id FROM article_comments WHERE user_id = #{userId}")
    List<Long> selectByUserId(Long userId);
}
