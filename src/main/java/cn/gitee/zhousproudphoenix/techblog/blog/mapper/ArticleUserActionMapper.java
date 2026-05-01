package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleUserActionQuery;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleUserActionEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleUserActionMapper {
    /**
     * 根据用户id，文章id，操作类型查询操作id
     * @param articleUserActionQuery -- 查询参数
     * @return -- 点赞收藏表的主键id
     */
    Long selectByUserIdAndArticleIdAndActionType(ArticleUserActionQuery articleUserActionQuery);

    /**
     * 查询当前用户指定操作的列表
     * @param articleUserActionQuery -- 文章操作表查询对象
     * @return -- 操作id
     */
    List<Long> selectByUserIdAndActionType(ArticleUserActionQuery articleUserActionQuery);

    /**
     * 添加用户点赞或收藏
     * @param articleUserActionEntity -- 文章操作对象
     */
    void insertUserArticleAction(ArticleUserActionEntity articleUserActionEntity);

    /**
     * 根据主键id删除操作
     * @param id -- 操作id
     */
    @Delete("delete from article_user_actions where id = #{id}")
    void deleteUserArticleAction(Long id);

    /**
     * 根据文章id，操作类型查询指定操作的数量
     * @param articleUserActionQuery -- 操作查询对象
     * @return -- 操作数
     */
    @Select("select count(*) from article_user_actions where article_id = #{articleId} and action_type = #{actionType}")
    Long countByArticleIdAndActionType(ArticleUserActionQuery articleUserActionQuery);

    /**
     * 根据文章id批量查询文章对应的操作数
     * @param articleIds -- 文章id列表
     * @param actionType -- 操作类型
     * @return -- 文章id与对应文章的操作数
     */
    @MapKey("articleId")
    List<Map<String, Object>> countByArticleIdsAndActionType(@Param("articleIds") List<Long> articleIds,
                                                             @Param("actionType") Integer actionType);
}
