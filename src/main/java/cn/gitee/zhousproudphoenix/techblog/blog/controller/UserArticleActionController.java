package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleCommentUpdateDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleUserActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.ArticleCommentParam;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.CommentUpdateParam;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.UserArticleActionParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleCommentService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserActionService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleCommentVO;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TextViolationCheckerUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
    private ArticleUserActionService articleUserActionService;

    @Autowired
    private UserService userService;

    @Autowired
    private TextViolationCheckerUtils textViolationCheckerUtils;

    @Autowired
    private ArticleCommentService articleCommentService;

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
     * 文章评论
     * @param articleCommentParam
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/comment")
    public Result<Long> comment(@RequestBody ArticleCommentParam articleCommentParam) {
        log.info("发布评论：{}", articleCommentParam);
        // 检测发言是否违规
        if (textViolationCheckerUtils.isViolated(articleCommentParam.getCommentContent())) {
            throw new BusinessException("检测到评论有敏感字段，请文明发言");
        }
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        ArticleCommentDTO articleCommentDTO = new ArticleCommentDTO();
        BeanUtils.copyProperties(articleCommentParam, articleCommentDTO);
        // 用户id
        articleCommentDTO.setUserId(loginUserDetails.getId());
        return Result.success(articleCommentService.comment(articleCommentDTO));
    }

    /**
     * 获取所有父评论
     * @return
     */
    @GetMapping("/comments/father/{articleId}")
    public Result<List<ArticleCommentVO>> listFatherComments(@PathVariable Long articleId) {
        // 查询父评论
        List<ArticleCommentDTO> articleCommentDTOList = articleCommentService.listFatherComments(articleId);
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
            // 设置用户昵称
            articleCommentVO.setNickname(userBaseDTOMap.get(articleCommentDTO.getUserId()).getNickname());
            // 设置用户头像
            articleCommentVO.setAvatar(userBaseDTOMap.get(articleCommentDTO.getUserId()).getAvatar());
            articleCommentVOList.add(articleCommentVO);
        }
        return Result.success(articleCommentVOList);
    }

    /**
     * 查询指定父评论下的子评论
     * @param articleId
     * @param fatherCommentIds
     * @return
     */
    @GetMapping("/comments/child")
    public Result<Map<Long, List<ArticleCommentVO>>> listChildComments(@RequestParam Long articleId,
                                                                       @RequestParam List<Long> fatherCommentIds) {
        log.info("查询文章{}子评论：{}", articleId, fatherCommentIds);
        // 查询子评论
        Map<Long, List<ArticleCommentDTO>> map = articleCommentService.listChildComments(articleId, fatherCommentIds);
        log.info("map:{}", map);
        if (map == null || map.isEmpty()) {
            return Result.success();
        }
        // 查询每个子评论的用户信息，循环每一个父id，并取出每个子评论列表，再取出发布者id
        List<Long> replyUserIds = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();
        for (Long fatherCommentId : fatherCommentIds) {
            List<ArticleCommentDTO> articleCommentDTOList = map.get(fatherCommentId);
            if (articleCommentDTOList == null || articleCommentDTOList.isEmpty()) {
                continue;
            }
            for (ArticleCommentDTO articleCommentDTO : articleCommentDTOList) {
                userIds.add(articleCommentDTO.getUserId());
                replyUserIds.add(articleCommentDTO.getReplyUserId());
            }
        }
        Map<Long, UserBaseDTO> userBaseDTOMap = userService.getUsersById(userIds);
        Map<Long, UserBaseDTO> replyUserBaseDTOMap = userService.getUsersById(replyUserIds);
        // 循环每一个父id，并取出每个子评论列表，再循环子评论列表，并转换类型和封装数据
        Map<Long, List<ArticleCommentVO>> articleCommentVOMap = new HashMap<>();
        for (Long fatherCommentId : fatherCommentIds) {
            List<ArticleCommentDTO> articleCommentDTOList = map.get(fatherCommentId);
            if (articleCommentDTOList == null || articleCommentDTOList.isEmpty()) {
                continue;
            }
            List<ArticleCommentVO> articleCommentVOList = new ArrayList<>();
            for (ArticleCommentDTO articleCommentDTO : articleCommentDTOList) {
                ArticleCommentVO articleCommentVO = new ArticleCommentVO();
                BeanUtils.copyProperties(articleCommentDTO, articleCommentVO);
                // 设置发布者用户昵称
                articleCommentVO.setNickname(userBaseDTOMap.get(articleCommentDTO.getUserId()).getNickname());
                // 设置发布者用户头像
                articleCommentVO.setAvatar(userBaseDTOMap.get(articleCommentDTO.getUserId()).getAvatar());
                // 设置被回复的用户昵称
                articleCommentVO.setReplyUserNickname(replyUserBaseDTOMap.get(articleCommentDTO.getReplyUserId()).getNickname());
                articleCommentVOList.add(articleCommentVO);
            }
            articleCommentVOMap.put(fatherCommentId, articleCommentVOList);
        }
        return Result.success(articleCommentVOMap);
    }
    /**
     * 获取指定文章下当前用户的评论列表
     * @param articleId
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/comments/user")
    public Result<List<Long>> listCommentByArticleIdUserId(@RequestParam Long articleId) {
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        Long userId = loginUserDetails.getId();
        log.info("用户{}查询文章id为{}", userId, articleId);
        return Result.success(articleUserActionService.listCommentByArticleIdUserId(articleId, userId));
    }

    /**
     * 用户修改评论内容
     * @param commentUpdateParam
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/comment/update")
    public Result updateComment(@RequestBody CommentUpdateParam commentUpdateParam, Authentication authentication) {
        // 检测发言是否违规
        if (textViolationCheckerUtils.isViolated(commentUpdateParam.getNewCommentContent())) {
            throw new BusinessException("检测到评论有敏感字段，请文明发言");
        }
        ArticleCommentUpdateDTO articleCommentUpdateDTO = new ArticleCommentUpdateDTO();
        BeanUtils.copyProperties(commentUpdateParam, articleCommentUpdateDTO);
        Long userId = ((LoginUserDetails) authentication.getPrincipal()).getId();
        log.info("id为{}的用户修改了评论id为{}的内容为{}",
                userId,
                commentUpdateParam.getCommentId(),
                commentUpdateParam.getNewCommentContent());
        articleCommentUpdateDTO.setUserId(userId);
        articleCommentService.updateComment(articleCommentUpdateDTO);
        return Result.success();
    }

    /**
     * 用户删除评论
     * @param id
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/comment/{id}")
    public Result deleteComment(@PathVariable Long id, Authentication authentication) {
        Long userId = ((LoginUserDetails) authentication.getPrincipal()).getId();
        log.info("id为{}的用户删除了id为{}的评论", userId, id);
        articleCommentService.deleteComment(id, userId);
        return Result.success();
    }
}
