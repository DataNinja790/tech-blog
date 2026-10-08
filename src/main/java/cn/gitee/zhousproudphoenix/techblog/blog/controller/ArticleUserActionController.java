package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleUserActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.UserArticleActionParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleCommentService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserActionService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticlePageVO;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article/action")
@Slf4j
public class ArticleUserActionController {
    @Autowired
    private ArticleUserActionService articleUserActionService;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleCommentService articleCommentService;

    /**
     * 用户点赞，收藏
     * @param userArticleActionParam 用户操作文章的类
     * @return 无
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public Result<Object> doArticleAction(@RequestBody UserArticleActionParam userArticleActionParam) {
        log.info("用户操作了文章：{}", userArticleActionParam);
        // 转换为DTO
        ArticleUserActionDTO articleUserActionDTO = new ArticleUserActionDTO();
        BeanUtils.copyProperties(userArticleActionParam, articleUserActionDTO);
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        articleUserActionDTO.setUserId(loginUserDetails.getId());
        articleUserActionService.articleAction(articleUserActionDTO);
        return Result.success();
    }

    /**
     * 获取当前用户的点赞或收藏的文章简介列表
     * @param actionType 需要查询的操作
     * @return 文章简介列表
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/current/operated")
    public Result<ArticlePageVO> listCurrentUserOperatedArticles(
            @RequestParam(name = "actionType") Integer actionType
    ) {
        // 获取当前登录的用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        Long userId = loginUserDetails.getId();
        log.info("用户id为 {} 的用户要查询操作为 {} 的文章简介列表", userId, actionType);
        // 查询出当前登录用户操作过的文章id列表
        List<Long> articleIdList = articleUserActionService.listUserLikedArticleIds(userId, actionType);
        // 根据文章id查询文章的简介列表
        List<ArticleDTO> articleDTOList = articleService.listArticleBriefByIds(articleIdList);
        // 获取点赞数
        Map<Long, Long> likeCountMap = articleUserActionService.countByArticleIdsAndActionType(articleIdList,
                ArticleConstant.ARTICLE_LINK);
        // 获取收藏数
        Map<Long, Long> collectCountMap = articleUserActionService.countByArticleIdsAndActionType(articleIdList,
                ArticleConstant.ARTICLE_COLLECT);
        // 获取评论数
        Map<Long, Long> commentCountMap = articleCommentService.countByArticleIds(articleIdList);
        // 设置点赞，收藏，点赞数
        articleDTOList.forEach(articleDTO -> {
            articleDTO.setLikeCount(likeCountMap.getOrDefault(articleDTO.getId(), 0L));
            articleDTO.setCollectCount(collectCountMap.getOrDefault(articleDTO.getId(), 0L));
            articleDTO.setCommentCount(commentCountMap.getOrDefault(articleDTO.getId(), 0L));
        });
        // 将文章DTO转换成分页的item
        List<ArticlePageVO.Item> articlePageVOItemList = articleDTOList.stream().map(ArticlePageVO.Item::new).toList();
        return Result.success(new ArticlePageVO(articlePageVOItemList, -1));
    }
}
