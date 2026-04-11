package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.UserArticleActionParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserArticleActionService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/article/action")
@Slf4j
public class UserArticleActionController {
    @Autowired
    private UserArticleActionService userArticleActionService;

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

}
