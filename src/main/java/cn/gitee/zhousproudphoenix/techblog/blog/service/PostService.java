package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostPageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PageResult;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;

public interface PostService {
    /**
     * 保存文章
     * @param postDTO
     * @return 文章id
     */
    Integer savePost(PostDTO postDTO);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    PostVO getPost(Integer id);

    /**
     * 发布文章
     * @param postDTO
     */
    void publishPost(PostDTO postDTO);

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    PageResult<PostVO> pageList(PostPageQuery query);
}
