package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.LoginVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.LoginFailedException;

public interface LoginService {

    /**
     * 管理员登录
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     * @throws LoginFailedException
     */
    LoginVO loginAdmin(LoginAdminDTO loginAdminDTO) throws LoginFailedException;

}
