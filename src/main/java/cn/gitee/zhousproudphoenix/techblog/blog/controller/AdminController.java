package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.SavePostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.AdminService;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.CommonConstant.SYS_EXCEPTION_RETRY_TIP;

@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    public Result savePost(SavePostDTO savePostDTO) {
        if (adminService.savePost(savePostDTO) != 1) {
            throw new BusinessException(SYS_EXCEPTION_RETRY_TIP);
        }
        return Result.success();
    }

}
