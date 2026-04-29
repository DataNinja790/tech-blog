package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.UserArticleActionQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleUserActionEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ArticleUserActionsMapper {
    /**
     * 根据用户id，文章id，操作类型查询操作id
     * @param userArticleActionQuery -- 查询参数
     * @return -- 点赞收藏表的主键id
     */
    Long selectByUserIdAndArticleIdAndActionType(UserArticleActionQuery userArticleActionQuery);

    /**
     * 查询当前用户指定操作的列表
     * @param userArticleActionQuery -- 文章操作表查询对象
     * @return -- 操作id
     */
    List<Long> selectByUserIdAndActionType(UserArticleActionQuery userArticleActionQuery);

    /**
     * 添加用户点赞或收藏
     * @param articleUserActionEntity -- 文章操作表查询对象
     */
    void insertUserArticleAction(ArticleUserActionEntity articleUserActionEntity);

    /**
     * 根据主键id删除操作
     * @param id -- 操作id
     */
    @Delete("delete from article_user_actions where id = #{id}")
    void deleteUserArticleAction(Long id);
}
