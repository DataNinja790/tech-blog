package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;

public interface LoginService {
    /**
     * 管理员登录
     * @param adminLoginDTO
     * @return 昵称，头像，权限
     */
    UserBaseDTO adminLogin(AdminLoginDTO adminLoginDTO);
}
