package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.MessageService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserActionService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.MessageVO;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TextViolationCheckerUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {
    @Autowired
    private ArticleUserActionService articleUserActionService;

    /**
     * 获取指定用户的点赞了的文章id列表
     * @return
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/article/action")
    public Result<List<Long>> listUserActionTypeArticleIds(@RequestParam(name = "actionType") Integer actionType) {
        // 获取用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        Long userId = loginUserDetails.getId();
        log.info("查询{}用户的actionType:{}", userId, actionType);
        List<Long> articleIds = articleUserActionService.listUserLikedArticleIds(userId, actionType);
        log.info("用户操作{}：{}", actionType, articleIds);
        return Result.success(articleIds);
    }
}
