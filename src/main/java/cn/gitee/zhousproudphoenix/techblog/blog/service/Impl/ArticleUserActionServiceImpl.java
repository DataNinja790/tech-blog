package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleUserActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleCommentMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleUserActionMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleUserActionQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserActionService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleUserActionEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ArticleUserActionServiceImpl implements ArticleUserActionService {
    @Autowired
    private ArticleUserActionMapper articleUserActionMapper;

    @Autowired
    private ArticleCommentMapper articleCommentMapper;

    /**
     * 用户点赞，收藏
     * @param articleUserActionDTO
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void articleAction(ArticleUserActionDTO articleUserActionDTO) {
        ArticleUserActionQuery articleUserActionQuery = new ArticleUserActionQuery();
        BeanUtils.copyProperties(articleUserActionDTO, articleUserActionQuery);
        // 尝试获取当前操作的id
        Long id = articleUserActionMapper.selectByUserIdAndArticleIdAndActionType(articleUserActionQuery);
        if (id == null) {
            // 用户没有点赞或收藏，执行点赞或收藏
            ArticleUserActionEntity articleUserActionEntity = new ArticleUserActionEntity();
            BeanUtils.copyProperties(articleUserActionDTO, articleUserActionEntity);
            // 设置创建时间
            articleUserActionEntity.setCreateTime(LocalDateTime.now());
            articleUserActionMapper.insertUserArticleAction(articleUserActionEntity);
        }
    }

    /**
     * 查询指定用户的点赞了的文章id列表
     * @param userId
     * @return
     */
    @Override
    public List<Long> listUserLikedArticleIds(Long userId, Integer actionType) {
        ArticleUserActionQuery articleUserActionQuery = new ArticleUserActionQuery();
        articleUserActionQuery.setUserId(userId);
        articleUserActionQuery.setActionType(actionType);
        return articleUserActionMapper.selectByUserIdAndActionType(articleUserActionQuery);
    }

    /**
     * 获取指定文章下指定用户的评论列表
     * @param articleId
     * @param userId
     * @return
     */
    @Override
    public List<Long> listCommentByArticleIdUserId(Long articleId, Long userId) {
        return articleCommentMapper.selectByArticleIdAndUserId(articleId, userId);
    }

    /**
     * 根据文章id，操作类型查询指定操作的数量
     * @param articleId -- 文章id
     * @param actionType -- 操作类型
     * @return -- 操作数
     */
    @Override
    public Long countByArticleIdAndActionType(Long articleId, Integer actionType) {
        if (articleId == null || actionType == null) {
            return 0L;
        }
        ArticleUserActionQuery articleUserActionQuery = new ArticleUserActionQuery();
        articleUserActionQuery.setArticleId(articleId);
        articleUserActionQuery.setActionType(actionType);
        return articleUserActionMapper.countByArticleIdAndActionType(articleUserActionQuery);
    }

    /**
     * 根据文章id批量查询文章对应的操作数
     * @param articleIds -- 文章id列表
     * @param actionType -- 操作类型
     * @return -- 文章id与对应文章的操作数
     */
    @Override
    public Map<Long, Long> countByArticleIdsAndActionType(List<Long> articleIds, Integer actionType) {
        if (articleIds == null || actionType == null) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> list = articleUserActionMapper.countByArticleIdsAndActionType(articleIds, actionType);
        return list.stream().collect(
                Collectors.toMap(
                        row -> ((Number) row.get("article_id")).longValue(),
                        row -> ((Number) row.get("count")).longValue()));
    }
}
