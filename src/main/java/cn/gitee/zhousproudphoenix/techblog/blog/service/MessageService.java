package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.MessageDTO;

import java.util.List;

public interface MessageService {
    /**
     * 发布留言
     * @param message
     */
    void publishMessage(String message);

    /**
     * 查询所有留言
     * @return
     */
    List<MessageDTO> listMessage();

    /**
     * 根据id删除留言
     * @param id
     * @return
     */
    void deleteMessageById(Long id);
}
