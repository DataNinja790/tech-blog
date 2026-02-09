package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @GetMapping("/tag/list")
    public Result<List<TagVO>> listAllTags() {
        log.info("查询所有标签");
        return Result.success(userService.listAllTags());
    }

}
