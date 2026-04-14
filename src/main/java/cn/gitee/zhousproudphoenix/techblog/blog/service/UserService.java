package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;

import java.util.List;
import java.util.Map;

public interface UserService {
    /**
     * 根据登录名查询用户信息
     * @param username
     * @return
     */
    UserAdminDTO getUserByUsername(String username);

    /**
     * 根据用户id查询用户信息
     * @param id
     * @return
     */
    UserBaseDTO getUserById(Long id);

    /**
     * 批量查询用户的基础信息
     * @param ids
     * @return
     */
    Map<Long, UserBaseDTO> getUsersById(List<Long> ids);
}
