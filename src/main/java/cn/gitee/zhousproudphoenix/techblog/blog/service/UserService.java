package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;

import java.util.List;

public interface UserService {
    /**
     * 查询所有标签和文章数量
     * @return
     */
    List<TagVO> listAllTags();
}
