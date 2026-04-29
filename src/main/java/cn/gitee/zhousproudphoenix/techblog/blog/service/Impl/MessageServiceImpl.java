package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.MessagesMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.MessageService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.MessageEntity;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    @Autowired
    private MessagesMapper messagesMapper;

    /**
     * 发布留言
     * @param message
     */
    @Override
    public void publishMessage(String message) {
        MessageEntity messageEntity = new MessageEntity();
        messageEntity.setContent(message);
        messageEntity.setPublishTime(LocalDateTime.now());
        messagesMapper.insert(messageEntity);
    }

    /**
     * 查询所有留言
     * @return
     */
    @Override
    public List<MessageDTO> listMessage() {
        List<MessageEntity> messageEntityList = messagesMapper.selectAllMessage();
        List<MessageDTO> messageDTOList = messageEntityList.stream()
                .map(messageEntity -> {
                    MessageDTO messageDTO = new MessageDTO();
                    BeanUtils.copyProperties(messageEntity, messageDTO);
                    return messageDTO;
                })
                .toList();
        return messageDTOList;
    }

    /**
     * 根据id删除留言
     * @param id
     * @return
     */
    @Override
    public void deleteMessageById(Long id) {
        messagesMapper.deleteById(id);
    }
}
