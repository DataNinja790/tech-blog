package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentUpdateDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleCommentMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticleChildCommentsQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.repository.AuditRedisRepository;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleCommentService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleCommentConstant;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleCommentEntity;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TextViolationCheckerUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleCommentServiceImpl implements ArticleCommentService {
    @Autowired
    private ArticleCommentMapper articleCommentMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private AuditRedisRepository auditRedisRepository;

    /**
     * 文章评论
     * @param articleCommentDTO 评论DTO
     * @return                  新评论的id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long comment(ArticleCommentDTO articleCommentDTO) {
        ArticleCommentEntity articleCommentEntity = new ArticleCommentEntity();
        BeanUtils.copyProperties(articleCommentDTO, articleCommentEntity);
        // 如果当前评论是回复评论，则设置被回复人id
        if (articleCommentEntity.getReplyCommentId() != null) {
            // 先查出被回复评论的信息
            Long replyCommentId = articleCommentEntity.getReplyCommentId();
            ArticleCommentEntity replyArticleCommentEntity = articleCommentMapper.selectById(replyCommentId);
            // 设置被回复用户id
            articleCommentEntity.setReplyUserId(replyArticleCommentEntity.getUserId());
        }
        // 设置发布时间
        articleCommentEntity.setPublishTime(LocalDateTime.now());
        // 插入数据库
        articleCommentMapper.insertComment(articleCommentEntity);
        return articleCommentEntity.getId();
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
        ArticleCommentEntity articleCommentEntity = articleCommentMapper.selectById(id);
        // 再查询当前用户是不是管理员
        UserBaseDTO userBaseDTO = userService.getUserById(userId);
        // 修改的评论内容不是当前登录用户评论（防止用户攻击）
        if (!articleCommentEntity.getUserId().equals(userId) && !userBaseDTO.getRole().equals(LoginConstant.ROLE_ADMIN)) {
            throw new BusinessException("你不是管理员，请不要删除非自己评论");
        }
        articleCommentMapper.deleteById(id);
        // 如果当前评论是父评论，则删除对应的子评论
        if (articleCommentEntity.getFatherCommentId() == null) {
            // 删除所有以当前评论为父评论的子评论
            articleCommentMapper.deleteByFatherCommentId(articleCommentEntity.getId());
        }
        else {
            // 设置所有回复该评论的回复评论id为null
            articleCommentMapper.updateReplyCommentIdToNullByReplyCommentId(articleCommentEntity.getId());
        }
    }

    /**
     * 获取所有父评论
     * @return
     */
    @Override
    public List<ArticleCommentDTO> listFatherComments(Long articleId) {
        List<ArticleCommentEntity> articleCommentEntityList = articleCommentMapper.selectFatherComment(articleId);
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
        List<ArticleCommentDTO> articleCommentDTOList = articleCommentMapper.selectByArticleIdAndFatherCommentIds(articleChildCommentsQuery);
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
     * 用户修改评论内容
     * @param articleCommentUpdateDTO
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateComment(ArticleCommentUpdateDTO articleCommentUpdateDTO) {
        // 先查出这一条评论的信息
        ArticleCommentEntity articleCommentEntity = articleCommentMapper.selectById(articleCommentUpdateDTO.getCommentId());
        // 修改的评论内容不是当前登录用户评论（防止用户攻击）
        if (!articleCommentEntity.getUserId().equals(articleCommentUpdateDTO.getUserId())) {
            throw new BusinessException("请不要修改非自己评论的评论内容");
        }
        // 先把信息完全复制
        ArticleCommentEntity updateArticleCommentEntity = new ArticleCommentEntity();
        updateArticleCommentEntity.setId(articleCommentUpdateDTO.getCommentId());
        // 设置要修改信息
        updateArticleCommentEntity.setCommentContent(articleCommentUpdateDTO.getNewCommentContent());
        updateArticleCommentEntity.setPublishTime(LocalDateTime.now());
        articleCommentMapper.updateComment(updateArticleCommentEntity);
    }

    /**
     * 根据文章id列表，批量查询文章的评论数
     * @param articleIds -- 文章id列表
     * @return -- 文章id为键，每一列数据为值
     */
    @Override
    public Map<Long, Long> countByArticleIds(List<Long> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> mapList = articleCommentMapper.countByArticleIds(articleIds);
        return mapList.stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("article_id")).longValue(),
                        row -> ((Number) row.get("count")).longValue()));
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
     * 根据用户id查询用户评论过的文章id列表
     * @param userId 用户id
     * @return 文章id列表
     */
    @Override
    public List<Long> listCommentByUserId(Long userId) {
        return articleCommentMapper.selectByUserId(userId);
    }
}
