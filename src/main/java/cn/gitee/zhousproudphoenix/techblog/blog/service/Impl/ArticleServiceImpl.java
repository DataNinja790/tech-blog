package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.TagEntity;
import cn.gitee.zhousproudphoenix.techblog.common.exception.BusinessException;
import cn.gitee.zhousproudphoenix.techblog.common.utils.MarkdownUtils;
import cn.gitee.zhousproudphoenix.techblog.common.utils.TimeUtils;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleTagsMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagsEntity;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant.ARTICLE_STATUS_PUBLISHED;

@Service
@Slf4j
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagsMapper articleTagsMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private MarkdownUtils markdownUtils;

    /**
     * 保存文章
     * @param articleDTO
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
        articleEntity.setSummary(markdownUtils.getHtmlTextPrefix(articleEntity.getContent(), ArticleConstant.ARTICLE_SUMMARY_LENGTH));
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
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Override
    public ArticleDTO getArticle(Long id) {
        ArticleEntity articleEntity = articleMapper.getArticle(id);
        ArticleDTO articleDTO = new ArticleDTO(articleEntity);
        BeanUtils.copyProperties(articleEntity, articleDTO);
        return articleDTO;
    }

    /**
     * 发布文章
     * @param articleDTO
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
            articleTagsMapper.deleteArticleTags(articleDTO.getId());
            // 减少标签所对应文章数量的个数
            tagMapper.updateDecrementArticleCount(articleDTO.getTags());
        }
        // 获取文章封面（即第一张图片）
        articleDTO.setCover(markdownUtils.getFirstAbsoluteImageUrl(articleDTO.getContent()));
        // 设置文章的发布时间
        articleDTO.setPublishedTime(LocalDateTime.now());
        // 保存文章
        long id = saveArticle(articleDTO);
        if (articleDTO.getId() == null) {
            articleDTO.setId(id);
        }

        log.info("文章保存成功");

        // 保存文章的标签
        ArticleTagsEntity articleTagsEntity = new ArticleTagsEntity();
        articleTagsEntity.setArticleId(id);
        articleTagsEntity.setTagIds(articleDTO.getTags());

        log.info("标签数据初始化成功：{}", articleTagsEntity);

        articleTagsMapper.insertArticleTags(articleTagsEntity);

        log.info("标签保存成功");

        // 增加标签所对应文章数量的个数
        tagMapper.updateIncrementArticleCount(articleDTO.getTags());
        // 判断是否是副本，如果是删除副本
        if (copyId != null) {
            articleMapper.deleteArticle(copyId);
        }
    }

    /**
     * 分页查询文章，条件：标题，标签
     * @param query
     * @return
     */
    @Override
    public List<ArticleEntity> pageList(ArticlePageQuery query) {
        if (query.getTitle() == null) {
            query.setTitle("");
        }
        // 设置分页查询
        PageHelper.startPage(query.getPage(), query.getPageSize());

        log.info("开始分页查询文章：{}",  query);

        // 查询指定条件的文章
        List<ArticleEntity> articleEntityList = articleMapper.selectByTitleAndTagsAndStatus(query);
        log.info("文章查询成功：{}", articleEntityList);

        // 封装结果
        return articleEntityList;
    }

    /**
     * 根据文章id删除文章
     * @param id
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
            articleMapper.updateArticleOriginnalId(articleCopyId);
        }
        // 删除文章
        articleMapper.deleteArticle(id);
        List<TagEntity> tags = tagMapper.selectByArticleId(id);
        // 判断该文章是否有标签
        if (tags != null && !tags.isEmpty()) {
            List<Long> tagIdList = tags.stream().map(TagEntity::getId).toList();
            // 减少标签所被使用的数量
            tagMapper.updateDecrementArticleCount(tagIdList);
            // 删除文章的标签
            articleTagsMapper.deleteArticleTags(id);
        }
    }

    /**
     * 加一点赞数
     * @param id
     */
    @Override
    public void addArticleLike(Long id) {
        articleMapper.updateArticleLike(id, 1L);
    }

    /**
     * 减一点赞数
     * @param id
     */
    @Override
    public void desArticleLike(Long id) {
        articleMapper.updateArticleLike(id, -1L);
    }

    /**
     * 加一收藏数
     * @param id
     */
    @Override
    public void addArticleCollect(Long id) {
        articleMapper.updateArticleCollect(id, 1L);
    }

    /**
     * 减一收藏数
     * @param id
     */
    @Override
    public void desArticleCollect(Long id) {
        articleMapper.updateArticleCollect(id, -1L);
    }

    /**
     * 减少文章评论数
     * @param id 文章id
     * @param commentCount 减少的评论数
     */
    @Override
    public void desArticleComment(Long id, Long commentCount) {
        articleMapper.updateDesArticleCommentCount(id, commentCount);
    }

    /**
     * 编辑已发布的文章，核心是生成已发布文章的副本，返回副本id
     * @param id
     * @return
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
        articleEntity.setLikeCount(0);
        articleEntity.setCommentCount(0);
        articleEntity.setCollectCount(0);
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
     * 获取最近发布的5篇文章
     * @return
     */
    @Override
    public List<ArticleDTO> getTop5ArticleList() {
        List<ArticleEntity> articleEntityList = articleMapper.selectArticleTop5OrderByPublishTimeDesc();
        return articleEntityList.stream().map(ArticleDTO::new).toList();
    }

    /**
     * 给对应文章的评论数加一
     * @param articleId 文章id
     */
    @Override
    public void addArticleComment(Long articleId) {
        articleMapper.updateAddArticleCommentCount(articleId, 1L);
    }
}
