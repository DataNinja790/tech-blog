package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.SavePostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;

public interface AdminService {

    /**
     * 保存文章
     * @param savePostDTO
     * @return 文章id
     */
    Integer savePost(SavePostDTO savePostDTO);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    PostVO getPost(Integer id);
}
