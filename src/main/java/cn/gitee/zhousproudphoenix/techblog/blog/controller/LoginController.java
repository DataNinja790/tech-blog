package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.login.AdminLoginParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.UserVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
@Slf4j
public class LoginController {
    @Autowired
    private LoginService loginService;

    /**
     * 管理员用户登录
     * @param adminLoginParam
     * @return 昵称，头像，权限
     */
    @PostMapping("/admin")
    public Result<UserVO> adminLogin(@RequestBody AdminLoginParam adminLoginParam) {
        log.info("管理员登录：{}", adminLoginParam);

        // 构造登录DTO
        AdminLoginDTO adminLoginDTO = new AdminLoginDTO();
        BeanUtils.copyProperties(adminLoginParam, adminLoginDTO);

        // 查询用户信息
        UserBaseDTO user = loginService.adminLogin(adminLoginDTO);

        log.info("管理员登录成功，信息是：{}", user);

        // 封装用户信息，并返回前端
        return Result.success(
                UserVO.builder().
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                jwt(user.getJwt()).
                role(user.getRole()).
                build()
        );
    }
}
