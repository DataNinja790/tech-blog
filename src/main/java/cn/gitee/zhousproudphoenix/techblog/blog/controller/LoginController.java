package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class LoginController {
    @Autowired
    private LoginService loginService;


}
