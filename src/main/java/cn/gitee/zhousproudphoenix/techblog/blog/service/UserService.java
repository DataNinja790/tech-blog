package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;

import java.util.List;
import java.util.Map;

public interface UserService {
    /**
     * 根据登录名查询用户信息
     * @param username  用户登录名称（管理员）
     * @return          用户信息
     */
    UserAdminDTO getUserByUsername(String username);

    /**
     * 根据用户id查询用户信息
     * @param id 用户id
     * @return   用户信息
     */
    UserBaseDTO getUserById(Long id);

    /**
     * 批量查询用户的基础信息
     * @param ids   用户id列表
     * @return      用户信息
     */
    Map<Long, UserBaseDTO> getUsersById(List<Long> ids);

    /**
     * 根据第三方登录获取的用户信息保存数据
     * @param openId    用户的第三方id
     * @param nickname  用户昵称
     * @param avatar    用户头像
     * @param loginType 登录类型
     * @return          保存成功后的用户主键id
     */
    public Long saveUserInfo(String openId, String nickname, String avatar, Integer loginType);
}
