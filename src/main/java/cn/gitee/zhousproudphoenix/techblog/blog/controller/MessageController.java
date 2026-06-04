package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.repository.AuditRedisRepository;
import cn.gitee.zhousproudphoenix.techblog.blog.service.MessageService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.MessageVO;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.AuditProperties;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TextViolationCheckerUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/message")
@Slf4j
public class MessageController {
    @Autowired
    private MessageService messageService;

    @Autowired
    private AuditRedisRepository auditRedisRepository;

    @Autowired
    private AuditProperties auditProperties;

    /**
     * 发布留言
     * @param message 留言内容
     * @return        无
     */
    @PostMapping
    public Result<Object> publishMessage(@RequestBody String message) {
        log.info("发布留言：{}", message);
        // 今日零点时的时间戳
        long nextZero = LocalDateTime.now()
                .toLocalDate()
                .plusDays(1)
                .atStartOfDay()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        // 计算距离零点差多少
        long expireSeconds = nextZero - System.currentTimeMillis();
        // 判断每日评论数是否到上限
        if (auditRedisRepository.checkAndIncrAuditCount(
                auditProperties.getPrefix(),
                auditProperties.getLimit(),
                expireSeconds)) {
            throw new BusinessException("抱歉啦，本站每日发言有上限，欢迎明天再来评论！感谢支持！");
        }
        // 检测发言是否违规
        if (TextViolationCheckerUtils.isViolated(message)) {
            throw new BusinessException("检测到评论有敏感字段，请文明发言");
        }
        messageService.publishMessage(message);
        log.info("留言发布成功");
        return Result.success();
    }

    /**
     * 查询所有留言
     * @return 留言内容列表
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
     * @param id 留言id
     * @return   无
     */
    @DeleteMapping
    public Result<Object> deleteMessageById(@RequestParam Long id) {
        log.info("删除id为{}的留言", id);
        messageService.deleteMessageById(id);
        return Result.success();
    }
}
