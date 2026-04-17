package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.UserArticleActionQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserArticleActionEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserArticleActionMapper {
    /**
     * 根据用户id，文章id，操作类型查询id
     * @param userArticleActionQuery
     * @return
     */
    Long selectByUserIdAndArticleIdAndActionType(UserArticleActionQuery userArticleActionQuery);

    /**
     * 查询当前用户指定操作的列表
     * @param userArticleActionQuery
     * @return
     */
    List<Long> selectByUserIdAndActionType(UserArticleActionQuery userArticleActionQuery);

    /**
     * 添加用户点赞或收藏
     * @param userArticleActionEntity
     */
    void insertUserArticleAction(UserArticleActionEntity userArticleActionEntity);

    /**
     * 根据主键id删除操作
     * @param id
     */
    @Delete("delete from user_article_action where id = #{id}")
    void deleteUserArticleAction(Long id);
}
