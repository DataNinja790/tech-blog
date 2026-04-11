package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserArticleActionMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.query.UserArticleActionQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserArticleActionService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserArticleActionEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserArticleActionServiceImpl implements UserArticleActionService {
    @Autowired
    private UserArticleActionMapper userArticleActionMapper;

    @Autowired
    private ArticleService articleService;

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
}
