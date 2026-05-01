package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleUserActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleUserActionQuery;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface ArticleUserActionService {
    /**
     * 用户点赞，收藏
     * @param articleUserActionDTO
     * @return
     */
    void articleAction(ArticleUserActionDTO articleUserActionDTO);

    /**
     * 查询指定用户的点赞了的文章id列表
     * @param userId
     * @return
     */
    List<Long> listUserLikedArticleIds(Long userId, Integer actionType);

    /**
     * 获取指定文章下指定用户的评论列表
     * @param articleId
     * @param userId
     */
    List<Long> listCommentByArticleIdUserId(Long articleId, Long userId);

    /**
     * 根据文章id，操作类型查询指定操作的数量
     * @param articleId -- 文章id
     * @param actionType -- 操作类型
     * @return -- 操作数
     */
    Long countByArticleIdAndActionType(Long articleId, Integer actionType);

    /**
     * 根据文章id批量查询文章对应的操作数
     * @param articleIds -- 文章id列表
     * @param actionType -- 操作类型
     * @return -- 文章id与对应文章的操作数
     */
    Map<Long, Long> countByArticleIdsAndActionType(List<Long> articleIds, Integer actionType);
}
