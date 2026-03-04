package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostPageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.PostService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PageResult;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public")
@Slf4j
public class PublicController {

    @Autowired
    private PostService postService;

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    @GetMapping("/post/page")
    public Result<PageResult<PostVO>> pageList(PostPageQuery query) {
        log.info("分页条件查询文章：{}", query);
        return Result.success(postService.pageList(query));
    }

}
