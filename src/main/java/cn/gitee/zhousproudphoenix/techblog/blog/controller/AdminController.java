package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.SavePostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.AdminService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.CommonConstant.SYS_EXCEPTION_RETRY_TIP;

@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 保存文章
     * @param savePostDTO
     * @return 文章id
     */
    @PostMapping("/post")
    public Result<Integer> savePost(@RequestBody SavePostDTO savePostDTO) {
        log.info("保存文章：{}", savePostDTO);
        return Result.success(adminService.savePost(savePostDTO));
    }

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @GetMapping("/post")
    public Result<PostVO> getPost(@RequestParam Integer id) {
        log.info("查询文章id：{}", id);
        return Result.success(adminService.getPost(id));
    }

}
