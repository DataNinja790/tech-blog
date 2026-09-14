package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.TagDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.service.*;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.utils.MarkdownUtils;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TimeUtils;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleMapper;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagEntity;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant.ARTICLE_STATUS_PUBLISHED;

@Service
@Slf4j
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagService articleTagService;

    @Autowired
    private TagService tagService;

    /**
     * 保存文章
     * @param articleDTO 文章详情
     * @return 文章id
     */
    @Override
    public Long saveArticle(ArticleDTO articleDTO) {
        log.info("saveArticle articleDTO={}", articleDTO);
        ArticleEntity articleEntity = new ArticleEntity();
        BeanUtils.copyProperties(articleDTO, articleEntity);
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 设置文章摘要
        articleEntity.setSummary(MarkdownUtils.getHtmlTextPrefix(articleEntity.getContent(), ArticleConstant.ARTICLE_SUMMARY_LENGTH));
        // 设置修改时间
        articleEntity.setUpdateTime(now);
        // 未命名文章，设置一个默认名称
        if (articleEntity.getTitle() == null || articleEntity.getTitle().isEmpty()) {
            articleEntity.setTitle(TimeUtils.formatNow() + "_未命名文章");
        }
        // 返回的修改
        Long id = 0L;
        if (articleEntity.getId() == null) {
            // 设置创建时间
            articleEntity.setCreateTime(now);
            // 新增文章
            articleMapper.insertArticle(articleEntity);
        } else {
            // 修改文章信息
            articleMapper.updateArticle(articleEntity);
        }
        id = articleEntity.getId();
        return id;
    }

    /**
     * 发布文章
     * @param articleDTO 文章详情
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void publishArticle(ArticleDTO articleDTO) {
        log.info("发布文章publishArticle articleDTO={}", articleDTO);
        Long copyId = null;
        // 设置为发布状态
        articleDTO.setStatus(ARTICLE_STATUS_PUBLISHED);
        if (articleDTO.getOriginalId() != null) {
            copyId = articleDTO.getId();
            // 当前发布的是已发布文章的副本，则将副本的内容覆盖原来已发布的文章
            articleDTO.setId(articleDTO.getOriginalId());
            // 删除原来已发布文章的标签
            articleTagService.deleteArticleTags(articleDTO.getId());
        }
        // 获取文章封面（即第一张图片）
        articleDTO.setCover(MarkdownUtils.getFirstAbsoluteImageUrl(articleDTO.getContent()));
        // 设置文章的发布时间
        articleDTO.setPublishedTime(LocalDateTime.now());
        // 保存文章
        long id = saveArticle(articleDTO);
        if (articleDTO.getId() == null) {
            articleDTO.setId(id);
        }
        // 保存文章的标签
        List<ArticleTagEntity> articleTagEntityList = new ArrayList<>();
        for (Long tagId : articleDTO.getTags()) {
            ArticleTagEntity articleTagEntity = new ArticleTagEntity();
            articleTagEntity.setArticleId(id);
            articleTagEntity.setTagId(tagId);
            articleTagEntityList.add(articleTagEntity);
        }
        articleTagService.saveArticleTags(articleTagEntityList);
        // 判断是否是副本，如果是删除副本
        if (copyId != null) {
            articleMapper.deleteArticle(copyId);
        }
    }

    /**
     * 根据文章id删除文章
     * @param id 文章id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteArticle(Long id) {
        // 根据文章id查询出文章信息
        ArticleEntity articleEntity = articleMapper.getArticle(id);
        if (articleEntity == null) {
            throw new BusinessException("删除的文章不存在");
        }
        // 判断删除的文章有没有副本，如果有，则把副本取消，修改状态成不是副本
        Long articleCopyId = articleMapper.selectByOriginalId(id);
        if (articleCopyId != null) {
            articleMapper.updateArticleOriginalId(articleCopyId);
        }
        // 删除文章
        articleMapper.deleteArticle(id);
        List<TagDTO> tags = tagService.listTagsByArticleId(id);
        // 判断该文章是否有标签
        if (tags != null && !tags.isEmpty()) {
            // 删除文章的标签
            articleTagService.deleteArticleTags(id);
        }
    }

    /**
     * 编辑已发布的文章，核心是生成已发布文章的副本，返回副本id
     * @param id 文章id
     * @return 文章副本id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long editArticle(Long id) {
        Long originalId = articleMapper.selectByOriginalId(id);
        // 如果已经生成过副本了，就直接返回
        if (originalId != null) {
            return originalId;
        }
        // 先查询出来已发布文章的信息
        ArticleEntity articleEntity = articleMapper.getArticle(id);
        // 设置副本的信息
        articleEntity.setId(null);
        articleEntity.setLikeCount(0L);
        articleEntity.setCommentCount(0L);
        articleEntity.setCollectCount(0L);
        articleEntity.setOriginalId(id);
        articleEntity.setStatus(ArticleConstant.ARTICLE_STATUS_UNPUBLISHED);
        articleEntity.setPublishedTime(null);
        articleEntity.setCreateTime(LocalDateTime.now());
        articleEntity.setUpdateTime(LocalDateTime.now());
        // 生成副本
        articleMapper.insertArticle(articleEntity);
        return articleEntity.getId();
    }

    /**
     * 查询文章内容
     * @param id 文章id
     * @return 标题，文章内容
     */
    @Override
    public ArticleDTO getArticle(Long id) {
        // 先查询文章信息
        ArticleEntity articleEntity = articleMapper.getArticle(id);
        ArticleDTO articleDTO = new ArticleDTO(articleEntity);
        BeanUtils.copyProperties(articleEntity, articleDTO);
        return articleDTO;
    }

    /**
     * 分页查询文章，条件：标题，标签
     * @param articlePageQuery 文章查询条件对象
     * @return 文章DTO对象列表
     */
    @Override
    public List<ArticleDTO> pageList(ArticlePageQuery articlePageQuery) {
        if (articlePageQuery.getTitle() == null) {
            articlePageQuery.setTitle("");
        }
        // 设置分页查询
        PageHelper.startPage(articlePageQuery.getPage(), articlePageQuery.getPageSize());
        // 查询指定条件的文章，这里的返回值类型本质是Page对象，所以要改变返回的数据，要重新拷贝一份
        List<ArticleEntity> articleEntityList = articleMapper.selectByTitleAndTagsAndStatus(articlePageQuery);
        log.info("原始Page：{}", articleEntityList);
        // 转换成articleDTO类型
        List<ArticleDTO> articleDTOList =  articleEntityList.stream()
                .map(ArticleDTO::new)
                .toList();
        // 要手动重新设置一个Page，外部才可以用这个对象转成Page对象
        Page<ArticleDTO> articleDTOPage = new Page<>();
        BeanUtils.copyProperties(articleEntityList, articleDTOPage);
        articleDTOPage.clear();
        articleDTOPage.addAll(articleDTOList);
        log.info("修改后的Page：{}", articleDTOPage);
        return articleDTOPage;
    }

    /**
     * 获取最近发布的5篇文章
     * @return 文章简介
     */
    @Override
    public List<ArticleDTO> getTop5ArticleList() {
        List<ArticleEntity> articleEntityList = articleMapper.selectArticleTop5OrderByPublishTimeDesc();
        return articleEntityList.stream().map(ArticleDTO::new).toList();
    }

    /**
     * 根据文章id列表批量查询文章简介
     * @param articleIds 文章id列表
     * @return 文章简介列表
     */
    @Override
    public List<ArticleDTO> listArticleBriefByIds(List<Long> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            log.info("listArticleBriefByIds，id列表为空，直接返回空集合");
            return new ArrayList<>();
        }
        List<ArticleEntity> articleEntityList = articleMapper.selectArticleBriefListByIds(articleIds);
        return articleEntityList.stream().map(ArticleDTO::new).toList();
    }
}
