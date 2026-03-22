package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;

public interface UserService {
    /**
     * 根据登录名查询用户信息
     * @param username
     * @return
     */
    public UserAdminDTO getUserByUsername(String username);

    /**
     * 根据用户id查询用户信息
     * @param id
     * @return
     */
    public UserBaseDTO getUserById(Long id);
}
