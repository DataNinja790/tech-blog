package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.LoginVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.LoginFailedException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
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
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     */
    @PostMapping("/admin")
    public Result<LoginVO> loginAdmin(@RequestBody LoginAdminDTO loginAdminDTO) throws LoginFailedException {
        log.info("管理员登录：{}", loginAdminDTO);
        return Result.success(loginService.loginAdmin(loginAdminDTO));
    }
}
