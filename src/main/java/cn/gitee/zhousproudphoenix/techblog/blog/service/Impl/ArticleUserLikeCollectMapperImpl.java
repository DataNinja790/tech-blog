package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.CommentUpdateDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleCommentsMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleUserActionsMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.query.UserArticleActionQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserLikeCollectMapper;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleUserActionEntity;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleCommentEntity;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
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
public class ArticleUserLikeCollectMapperImpl implements ArticleUserLikeCollectMapper {
    @Autowired
    private ArticleUserActionsMapper articleUserActionsMapper;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleCommentsMapper articleCommentsMapper;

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
        Long id = articleUserActionsMapper.selectByUserIdAndArticleIdAndActionType(userArticleActionQuery);
        if (id == null) {
            // 用户没有点赞或收藏，执行点赞或收藏
            ArticleUserActionEntity articleUserActionEntity = new ArticleUserActionEntity();
            BeanUtils.copyProperties(userArticleActionDTO, articleUserActionEntity);
            // 删除创建时间
            articleUserActionEntity.setCreateTime(LocalDateTime.now());
            articleUserActionsMapper.insertUserArticleAction(articleUserActionEntity);
            // 增加操作数
            if (userArticleActionDTO.getActionType() == 0) {
                articleService.addArticleLike(articleId);
            }
            else {
                articleService.addArticleCollect(articleId);
            }
        }
        else {
            // 用户点赞或收藏过了该篇文章，取消点赞或收藏
            articleUserActionsMapper.deleteUserArticleAction(id);
            if (userArticleActionDTO.getActionType() == 0) {
                articleService.desArticleLike(articleId);
            }
            else {
                articleService.desArticleCollect(articleId);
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
        ArticleCommentEntity articleCommentEntity = new ArticleCommentEntity();
        BeanUtils.copyProperties(articleCommentDTO, articleCommentEntity);
        // 如果当前评论是回复评论，则设置被回复人id
        if (articleCommentEntity.getReplyCommentId() != null) {
            ArticleCommentEntity replyArticleCommentEntity = articleCommentsMapper.selectById(articleCommentEntity.getReplyCommentId());
            articleCommentEntity.setReplyUserId(replyArticleCommentEntity.getUserId());
        }
        // 设置发布时间
        articleCommentEntity.setPublishTime(LocalDateTime.now());
        // 插入数据库
        articleCommentsMapper.insertComment(articleCommentEntity);
        // 给对应文章的评论数加一
        articleService.addArticleComment(articleCommentDTO.getArticleId());
        return articleCommentEntity.getId();
    }

    /**
     * 获取所有父评论
     * @return
     */
    @Override
    public List<ArticleCommentDTO> listFatherComments(Long articleId) {
        List<ArticleCommentEntity> articleCommentEntityList = articleCommentsMapper.selectFatherComment(articleId);
        List<ArticleCommentDTO> articleCommentDTOList = new ArrayList<>();
        // 封装为DTO
        for (ArticleCommentEntity articleCommentEntity : articleCommentEntityList) {
            ArticleCommentDTO articleCommentDTO = new ArticleCommentDTO();
            BeanUtils.copyProperties(articleCommentEntity, articleCommentDTO);
            if ((Long.valueOf(1L)).equals(articleCommentEntity.getUserId())) {
                // 当前评论是管理员发的
                articleCommentDTO.setIsAdminComment(true);
            }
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
        List<ArticleCommentDTO> articleCommentDTOList = articleCommentsMapper.selectByArticleIdAndFatherCommentIds(articleChildCommentsQuery);
        Map<Long, List<ArticleCommentDTO>> articleCommentDTOMap = new HashMap<>();
        for (ArticleCommentDTO articleCommentDTO : articleCommentDTOList) {
            if (!articleCommentDTOMap.containsKey(articleCommentDTO.getFatherCommentId())) {
                articleCommentDTOMap.put(articleCommentDTO.getFatherCommentId(), new ArrayList<>());
            }
            if ((Long.valueOf(1L)).equals(articleCommentDTO.getUserId())) {
                // 当前评论是管理员发的
                articleCommentDTO.setIsAdminComment(true);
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
        return articleUserActionsMapper.selectByUserIdAndActionType(userArticleActionQuery);
    }

    /**
     * 获取指定文章下指定用户的评论列表
     * @param articleId
     * @param userId
     * @return
     */
    @Override
    public List<Long> listCommentByArticleIdUserId(Long articleId, Long userId) {
        return articleCommentsMapper.selectByArticleIdAndUserId(articleId, userId);
    }

    /**
     * 用户修改评论内容
     * @param commentUpdateDTO
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateComment(CommentUpdateDTO commentUpdateDTO) {
        // 先查出这一条评论的信息
        ArticleCommentEntity articleCommentEntity = articleCommentsMapper.selectById(commentUpdateDTO.getCommentId());
        // 修改的评论内容不是当前登录用户评论（防止用户攻击）
        if (!articleCommentEntity.getUserId().equals(commentUpdateDTO.getUserId())) {
            throw new BusinessException("请不要修改非自己评论的评论内容");
        }
        // 先把信息完全复制
        ArticleCommentEntity updateArticleCommentEntity = new ArticleCommentEntity();
        updateArticleCommentEntity.setId(commentUpdateDTO.getCommentId());
        // 设置要修改信息
        updateArticleCommentEntity.setCommentContent(commentUpdateDTO.getNewCommentContent());
        updateArticleCommentEntity.setPublishTime(LocalDateTime.now());
        articleCommentsMapper.updateComment(updateArticleCommentEntity);
    }

    /**
     * 用户删除评论
     * @param id
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteComment(Long id, Long userId) {
        // 先查出这一条评论的信息
        ArticleCommentEntity articleCommentEntity = articleCommentsMapper.selectById(id);
        // 修改的评论内容不是当前登录用户评论（防止用户攻击）
        if (!articleCommentEntity.getUserId().equals(userId)) {
            throw new BusinessException("请不要删除非自己评论");
        }
        Long deleteCommentCount = articleCommentsMapper.deleteById(id);
        // 如果当前评论是父评论，则删除对应的子评论
        if (articleCommentEntity.getFatherCommentId() == null) {
            // 删除所有以当前评论为父评论的子评论
            deleteCommentCount += articleCommentsMapper.deleteByFatherCommentId(articleCommentEntity.getId());
        }
        else {
            // 设置所有回复该评论的回复评论id为null
            articleCommentsMapper.updateReplyCommentIdToNullByReplyCommentId(articleCommentEntity.getId());
        }
        // 减少对应文章的评论数量
        articleService.desArticleComment(articleCommentEntity.getArticleId(), deleteCommentCount);
    }
}
