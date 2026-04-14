package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.CommentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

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
}
