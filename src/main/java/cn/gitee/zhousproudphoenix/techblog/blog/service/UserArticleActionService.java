package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserArticleActionDTO;

public interface UserArticleActionService {
    /**
     * 用户点赞，收藏
     * @param userArticleActionDTO
     * @return
     */
    void articleAction(UserArticleActionDTO userArticleActionDTO);
}
