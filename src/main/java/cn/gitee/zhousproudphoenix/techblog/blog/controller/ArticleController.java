package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleResult;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleVO;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article")
@Slf4j
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 保存文章
     * @param articleDTO
     * @return 文章id
     */
    @PostMapping("/save")
    public Result<Integer> saveArticle(@RequestBody ArticleDTO articleDTO) {
        log.info("保存文章：{}", articleDTO);
        return Result.success(articleService.saveArticle(articleDTO));
    }

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @GetMapping("/detail")
    public Result<ArticleVO> getArticle(@RequestParam Integer id) {
        log.info("查询文章id：{}", id);
        return Result.success(articleService.getArticle(id));
    }

    /**
     * 发布文章
     * @param articleDTO
     * @return
     */
    @PostMapping("/publish")
    public Result publishArticle(@RequestBody ArticleDTO articleDTO) {
        log.info("发布文章：{}", articleDTO);
        articleService.publishArticle(articleDTO);
        return Result.success();
    }

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    @GetMapping("/list")
    public Result<ArticleResult<ArticleVO>> pageList(ArticlePageQuery query) {
        log.info("分页条件查询文章：{}", query);
        return Result.success(articleService.pageList(query));
    }
}
