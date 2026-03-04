package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.UserVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.LoginFailedException;

public interface UserService {
    /**
     * 管理员登录
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     * @throws LoginFailedException
     */
    UserVO adminLogin(LoginAdminDTO loginAdminDTO) throws LoginFailedException;
}
