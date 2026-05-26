package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.MessageService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.MessageVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TextViolationCheckerUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@Slf4j
public class MessageController {
    @Autowired
    private MessageService messageService;

    /**
     * 发布留言
     * @param message
     * @return
     */
    @PostMapping
    public Result publishMessage(@RequestBody String message) {
        log.info("发布留言：{}", message);
        // 检测发言是否违规
        if (TextViolationCheckerUtils.isViolated(message)) {
            throw new BusinessException("检测到评论有敏感字段，请文明发言");
        }
        messageService.publishMessage(message);
        return Result.success();
    }

    /**
     * 查询所有留言
     * @return
     */
    @GetMapping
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
    @DeleteMapping
    public Result deleteMessageById(@RequestParam Long id) {
        log.info("删除id为{}的留言", id);
        messageService.deleteMessageById(id);
        return Result.success();
    }
}
