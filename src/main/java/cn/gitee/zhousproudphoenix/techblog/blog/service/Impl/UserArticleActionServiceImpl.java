package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.CommentMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserArticleActionMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.query.UserArticleActionQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserArticleActionService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.CommentEntity;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserArticleActionEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UserArticleActionServiceImpl implements UserArticleActionService {
    @Autowired
    private UserArticleActionMapper userArticleActionMapper;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CommentMapper commentMapper;

    /**
     * 用户点赞，收藏
     * @param userArticleActionDTO
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void articleAction(UserArticleActionDTO userArticleActionDTO) {
        UserArticleActionQuery userArticleActionQuery = new UserArticleActionQuery();
        BeanUtils.copyProperties(userArticleActionDTO, userArticleActionQuery);
        Long articleId = userArticleActionQuery.getArticleId();
        // 尝试获取当前操作的id
        log.info("userArticleActionQuery:{}", userArticleActionQuery);
        Long id = userArticleActionMapper.selectByUserIdAndArticleIdAndActionType(userArticleActionQuery);
        if (id == null) {
            // 用户没有点赞或收藏，执行点赞或收藏
            UserArticleActionEntity userArticleActionEntity = new UserArticleActionEntity();
            BeanUtils.copyProperties(userArticleActionDTO, userArticleActionEntity);
            log.info("userArticleActionEntity:{}", userArticleActionEntity);
            userArticleActionMapper.insertUserArticleAction(userArticleActionEntity);
            log.info("插入成功");
            //
            if (userArticleActionDTO.getActionType() == 0) {
                articleService.addArticleLike(articleId);
            }
            else {
                articleService.addArticleComment(articleId);
            }
        }
        else {
            // 用户点赞或收藏过了该篇文章，取消点赞或收藏
            userArticleActionMapper.deleteUserArticleAction(id);
            if (userArticleActionDTO.getActionType() == 0) {
                articleService.desArticleLike(articleId);
            }
            else {
                articleService.desArticleComment(articleId);
            }
        }
    }

    /**
     * 文章评论
     * @param articleCommentDTO
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long comment(ArticleCommentDTO articleCommentDTO) {
        log.info("articleCommentDTO:{}", articleCommentDTO);
        CommentEntity commentEntity = new CommentEntity();
        BeanUtils.copyProperties(articleCommentDTO, commentEntity);
        log.info("commentEntity:{}", commentEntity);
        // 设置发布时间
        commentEntity.setPublishTime(LocalDateTime.now());
        // 插入数据库
        commentMapper.insertComment(commentEntity);
        return commentEntity.getId();
    }

    /**
     * 获取所有父评论
     * @return
     */
    @Override
    public List<ArticleCommentDTO> listFatherComments(Long articleId) {
        List<CommentEntity> commentEntityList = commentMapper.selectFatherComment(articleId);
        List<ArticleCommentDTO> articleCommentDTOList = new ArrayList<>();
        for (CommentEntity commentEntity : commentEntityList) {
            ArticleCommentDTO articleCommentDTO = new ArticleCommentDTO();
            BeanUtils.copyProperties(commentEntity, articleCommentDTO);
            articleCommentDTOList.add(articleCommentDTO);
        }
        return articleCommentDTOList;
    }

    /**
     * 查询指定父评论下的子评论
     * @param articleId
     * @param fatherCommentIds
     * @return
     */
    @Override
    public Map<Long, List<ArticleCommentDTO>> listChildComments(Long articleId, List<Long> fatherCommentIds) {
        ArticleChildCommentsQuery articleChildCommentsQuery = new ArticleChildCommentsQuery();
        articleChildCommentsQuery.setArticleId(articleId);
        articleChildCommentsQuery.setFatherCommentIds(fatherCommentIds);
        List<ArticleCommentDTO> articleCommentDTOList = commentMapper.selectByArticleIdAndFatherCommentIds(articleChildCommentsQuery);
        Map<Long, List<ArticleCommentDTO>> articleCommentDTOMap = new HashMap<>();
        for (ArticleCommentDTO articleCommentDTO : articleCommentDTOList) {
            if (!articleCommentDTOMap.containsKey(articleCommentDTO.getFatherCommentId())) {
                articleCommentDTOMap.put(articleCommentDTO.getFatherCommentId(), new ArrayList<>());
            }
            articleCommentDTOMap.get(articleCommentDTO.getFatherCommentId()).add(articleCommentDTO);
        }
        return articleCommentDTOMap;
    }

    /**
     * 查询指定用户的点赞了的文章id列表
     * @param userId
     * @return
     */
    @Override
    public List<Long> listUserLikedArticleIds(Long userId, Integer actionType) {
        UserArticleActionQuery userArticleActionQuery = new UserArticleActionQuery();
        userArticleActionQuery.setUserId(userId);
        userArticleActionQuery.setActionType(actionType);
        return userArticleActionMapper.selectByUserIdAndActionType(userArticleActionQuery);
    }
}
