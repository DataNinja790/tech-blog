package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.ArticleCommentParam;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.UserArticleActionParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserArticleActionService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleCommentVO;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article/action")
@Slf4j
public class UserArticleActionController {
    @Autowired
    private UserArticleActionService userArticleActionService;

    @Autowired
    private UserService userService;

    /**
     * 用户点赞，收藏
     * @param userArticleActionParam
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public Result doArticleAction(@RequestBody UserArticleActionParam userArticleActionParam) {
        log.info("用户操作了文章：{}", userArticleActionParam);
        // 转换为DTO
        UserArticleActionDTO userArticleActionDTO = new UserArticleActionDTO();
        BeanUtils.copyProperties(userArticleActionParam, userArticleActionDTO);
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        userArticleActionDTO.setUserId(loginUserDetails.getId());
        userArticleActionService.articleAction(userArticleActionDTO);
        return Result.success();
    }

    /**
     * 文章评论
     * @param articleCommentParam
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/comment")
    public Result<Long> comment(@RequestBody ArticleCommentParam articleCommentParam) {
        log.info("发布评论：{}", articleCommentParam);
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        ArticleCommentDTO articleCommentDTO = new ArticleCommentDTO();
        BeanUtils.copyProperties(articleCommentParam, articleCommentDTO);
        // 用户id
        articleCommentDTO.setUserId(loginUserDetails.getId());
        return Result.success(userArticleActionService.comment(articleCommentDTO));
    }

    /**
     * 获取所有父评论
     * @return
     */
    @GetMapping("/comments/father/{articleId}")
    public Result<List<ArticleCommentVO>> listFatherComments(@PathVariable Long articleId) {
        // 查询父评论
        List<ArticleCommentDTO> articleCommentDTOList = userArticleActionService.listFatherComments(articleId);
        // 查询每个父评论的用户信息
        List<ArticleCommentVO> articleCommentVOList = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();
        for  (ArticleCommentDTO articleCommentDTO : articleCommentDTOList) {
            userIds.add(articleCommentDTO.getUserId());
        }
        Map<Long, UserBaseDTO> userBaseDTOMap = userService.getUsersById(userIds);
        // 设置返回的信息
        for (ArticleCommentDTO articleCommentDTO : articleCommentDTOList){
            ArticleCommentVO articleCommentVO = new ArticleCommentVO();
            BeanUtils.copyProperties(articleCommentDTO, articleCommentVO);
            // 设置发布者id
            articleCommentVO.setUserId(articleCommentDTO.getUserId());
            // 设置用户昵称
            articleCommentVO.setNickname(userBaseDTOMap.get(articleCommentDTO.getUserId()).getNickname());
            // 设置用户头像
            articleCommentVO.setAvatar(userBaseDTOMap.get(articleCommentDTO.getUserId()).getAvatar());
            articleCommentVOList.add(articleCommentVO);
        }
        return Result.success(articleCommentVOList);
    }
}
