package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.article.ArticleDetailParam;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleCommentService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleUserActionService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TagService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticlePageVO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleVO;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import com.github.pagehelper.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
@Slf4j
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @Autowired
    private TagService tagService;

    @Autowired
    private ArticleUserActionService articleUserActionService;

    @Autowired
    private ArticleCommentService articleCommentService;

    /**
     * 保存文章
     * @param articleDetailParam 文章查询参数
     * @return 文章id
     */
    @PreAuthorize("hasRole(T(cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant).ROLE_ADMIN)")
    @PostMapping("/save")
    public Result<Long> saveArticle(@RequestBody ArticleDetailParam articleDetailParam) {
        log.info("保存文章：{}", articleDetailParam);
        ArticleDTO articleDTO = new ArticleDTO();
        BeanUtils.copyProperties(articleDetailParam, articleDTO);
        // 默认是未发布，草稿状态
        articleDTO.setStatus(ArticleConstant.ARTICLE_STATUS_UNPUBLISHED);
        return Result.success(articleService.saveArticle(articleDTO));
    }

    /**
     * 发布文章
     * @param articleDetailParam 文章查询参数
     * @return 无
     */
    @PreAuthorize("hasRole(T(cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant).ROLE_ADMIN)")
    @PostMapping("/publish")
    public Result<Object> publishArticle(@RequestBody ArticleDetailParam articleDetailParam) {
        log.info("发布文章：{}", articleDetailParam);
        ArticleDTO articleDTO = new ArticleDTO();
        BeanUtils.copyProperties(articleDetailParam, articleDTO);
        articleService.publishArticle(articleDTO);
        return Result.success();
    }

    /**
     * 根据文章id删除文章
     * @param id
     * @return
     */
    @PreAuthorize("hasRole(T(cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant).ROLE_ADMIN)")
    @DeleteMapping("/{id}")
    public Result deleteArticle(@PathVariable Long id) {
        log.info("删除文章：{}", id);
        articleService.deleteArticle(id);
        return Result.success();
    }

    /**
     * 编辑已发布的文章，核心是生成已发布文章的副本，返回副本id
     * @param id
     * @return
     */
    @PreAuthorize("hasRole(T(cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant).ROLE_ADMIN)")
    @PostMapping("/generate/{id}")
    public Result<Long> editArticle(@PathVariable Long id) {
        log.info("生成id为{}已发布文章的副本", id);
        return Result.success(articleService.editArticle(id));
    }

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @GetMapping("/detail/{id}")
    public Result<ArticleVO> getArticle(@PathVariable Long id) {
        log.info("查询文章id：{}", id);
        ArticleDTO articleDTO = articleService.getArticle(id);
        // 查询文章点赞和收藏数，并设置
        Long articleListCount = articleUserActionService.countByArticleIdAndActionType(id, ArticleConstant.ARTICLE_LINK);
        Long articleCollectCount = articleUserActionService.countByArticleIdAndActionType(id, ArticleConstant.ARTICLE_COLLECT);
        articleDTO.setLikeCount(articleListCount);
        articleDTO.setCollectCount(articleCollectCount);
        // 转换成articleVO
        ArticleVO articleVO = new ArticleVO();
        BeanUtils.copyProperties(articleDTO, articleVO);
        List<TagDTO> tagDTOList = tagService.listTagsByArticleId(articleDTO.getId());
        List<TagVO> tagVOList = new ArrayList<>();
        for (TagDTO tagDTO : tagDTOList) {
            TagVO tagVO = new TagVO();
            BeanUtils.copyProperties(tagDTO, tagVO);
            tagVOList.add(tagVO);
        }
        articleVO.setTags(tagVOList);
        return Result.success(articleVO);
    }

    /**
     * 分页查询文章，条件：标题，标签，是否发布
     * @param articlePageQuery
     * @return
     */
    @GetMapping("/list")
    public Result<ArticlePageVO> pageList(ArticlePageQuery articlePageQuery) {
        log.info("分页条件查询文章：{}", articlePageQuery);
        // 如果没有设置要查询的文章状态，默认是查已发布
        if (articlePageQuery.getStatus() == null) {
            articlePageQuery.setStatus(ArticleConstant.ARTICLE_STATUS_PUBLISHED);
        }
        List<ArticleDTO> articleDTOList = articleService.pageList(articlePageQuery);
        // 获取文章的id列表
        List<Long> articleIdList = articleDTOList.stream()
                .map(ArticleDTO::getId)
                .toList();
        // 获取点赞数
        Map<Long, Long> likeCountMap = articleUserActionService.countByArticleIdsAndActionType(articleIdList,
                ArticleConstant.ARTICLE_LINK);
        // 获取收藏数
        Map<Long, Long> collectCountMap = articleUserActionService.countByArticleIdsAndActionType(articleIdList,
                ArticleConstant.ARTICLE_COLLECT);
        // 获取评论数
        Map<Long, Long> commentCountMap = articleCommentService.countByArticleIds(articleIdList);
        // 设置点赞，评论，收藏数
        articleDTOList.forEach(articleDTO -> {
           articleDTO.setLikeCount(likeCountMap.getOrDefault(articleDTO.getId(), 0L));
           articleDTO.setCollectCount(collectCountMap.getOrDefault(articleDTO.getId(), 0L));
           articleDTO.setCommentCount(commentCountMap.getOrDefault(articleDTO.getId(), 0L));
        });
        // 转换数据为分页数据
        Page<ArticleDTO> page = (Page<ArticleDTO>) articleDTOList;
        // 转换成ArticlePageVO.Item的集合
        List<ArticlePageVO.Item> articlePageVOItemList = new ArrayList<>();
        for (ArticleDTO articleDTO : articleDTOList) {
            ArticlePageVO.Item item = new ArticlePageVO.Item();
            BeanUtils.copyProperties(articleDTO, item);
            articlePageVOItemList.add(item);
        }
        ArticlePageVO articlePageVO = new ArticlePageVO(articlePageVOItemList, page.getTotal());
        log.info(articlePageVO.toString());
        // 封装返回的数据
        return Result.success(articlePageVO);
    }

    /**
     * 获取最近发布的5篇文章
     * @return
     */
    @GetMapping("/Top5")
    public Result<List<ArticleVO>> getTop5ArticleList() {
        log.info("查询最近发布的5篇文章");
        List<ArticleDTO> articleDTOList = articleService.getTop5ArticleList();
        List<ArticleVO> articleVOList = articleDTOList.stream().map(articleDTO -> {
            ArticleVO articleVO = new ArticleVO();
            BeanUtils.copyProperties(articleDTO, articleVO);
            return articleVO;
        }).toList();
        return Result.success(articleVOList);
    }

    /**
     * 获取当前用户的点赞或收藏的文章简介列表
     * @param actionType 需要查询的操作
     * @return 文章简介列表
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/current/operated")
    public Result<ArticlePageVO> listCurrentUserOperatedArticles(
            @RequestParam(name = "actionType") Integer actionType
    ) {
        // 获取当前登录的用户id
        LoginUserDetails loginUserDetails = (LoginUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        Long userId = loginUserDetails.getId();
        log.info("用户id为 {} 的用户要查询操作为 {} 的文章简介列表", userId, actionType);
        List<Long> articleIdList = articleUserActionService.listUserLikedArticleIds(userId, actionType);
        List<ArticleDTO> articleDTOList = articleService.listArticleBriefByIds(articleIdList);
        List<ArticlePageVO.Item> articlePageVOItemList = articleDTOList.stream().map(ArticlePageVO.Item::new).toList();
        return Result.success(new ArticlePageVO(articlePageVOItemList, -1));
    }
}
