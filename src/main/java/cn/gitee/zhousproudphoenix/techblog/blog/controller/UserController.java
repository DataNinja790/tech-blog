package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.MessageService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserLikeCollectMapper;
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
    private UserService userService;

    @Autowired
    private ArticleUserLikeCollectMapper articleUserLikeCollectMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private TextViolationCheckerUtils textViolationCheckerUtils;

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
        List<Long> articleIds = articleUserLikeCollectMapper.listUserLikedArticleIds(userId, actionType);
        log.info("用户操作{}：{}", actionType, articleIds);
        return Result.success(articleIds);
    }

    /**
     * 发布留言
     * @param message
     * @return
     */
    @PostMapping("/message")
    public Result publishMessage(@RequestBody String message) {
        log.info("发布留言：{}", message);
        // 检测发言是否违规
        if (textViolationCheckerUtils.isViolated(message)) {
            throw new BusinessException("检测到评论有敏感字段，请文明发言");
        }
        messageService.publishMessage(message);
        return Result.success();
    }

    /**
     * 查询所有留言
     * @return
     */
    @GetMapping("/message/list")
    public Result<List<MessageVO>> listMessage() {
        log.info("查询所有留言");
        List<MessageDTO> messageDTOList = messageService.listMessage();
        List<MessageVO> messageVOList = messageDTOList.stream()
                .map(messageDTO -> {
                    MessageVO messageVO = new MessageVO();
                    BeanUtils.copyProperties(messageDTO, messageVO);
                    return messageVO;
                })
                .toList();
        return Result.success(messageVOList);
    }

    /**
     * 根据id删除留言
     * @param id
     * @return
     */
    @DeleteMapping("/message")
    public Result deleteMessageById(@RequestParam Long id) {
        log.info("删除id为{}的留言", id);
        messageService.deleteMessageById(id);
        return Result.success();
    }
}
