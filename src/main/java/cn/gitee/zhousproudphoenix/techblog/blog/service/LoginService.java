package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface LoginService {
    /**
     * 管理员登录
     * @param adminLoginDTO
     * @return 昵称，头像，权限
     */
    UserBaseDTO adminLogin(AdminLoginDTO adminLoginDTO);

    /**
     * gitee第三方登录
     * @param code  gitee给的token
     * @return      用户基本信息
     */
    UserBaseDTO giteeLogin(String code);

    /**
     * github第三方登录
     * @param code  github给的token
     * @return      用户基本信息
     */
    UserBaseDTO githubLogin(String code);

    /**
     * qq第三方登录
     * @param code  qq给的token
     * @return      用户基本信息
     */
    UserBaseDTO qqLogin(String code) throws JsonProcessingException;

    /**
     * 根据refreshToken刷新accessToken
     * @param refreshToken
     * @return
     */
    UserBaseDTO refreshAccessToken(String refreshToken);

    /**
     * 退出登录
     * @param request
     * @param response
     * @return
     */
    void outLogin(HttpServletRequest request,
                  HttpServletResponse response);
}
