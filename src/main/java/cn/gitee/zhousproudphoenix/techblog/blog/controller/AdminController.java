package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.PostService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private PostService postService;

    /**
     * 保存文章
     * @param postDTO
     * @return 文章id
     */
    @PostMapping("/post")
    public Result<Integer> savePost(@RequestBody PostDTO postDTO) {
        log.info("保存文章：{}", postDTO);
        return Result.success(postService.savePost(postDTO));
    }

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @GetMapping("/post")
    public Result<PostVO> getPost(@RequestParam Integer id) {
        log.info("查询文章id：{}", id);
        return Result.success(postService.getPost(id));
    }

    /**
     * 发布文章
     * @param postDTO
     * @return
     */
    @PostMapping("/post/publish")
    public Result publishPost(@RequestBody PostDTO postDTO) {
        log.info("发布文章：{}", postDTO);
        postService.publishPost(postDTO);
        return Result.success();
    }

}
