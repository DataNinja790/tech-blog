package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticleDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.common.constant.ArticleConstant;
import cn.gitee.zhousproudphoenix.techblog.common.utils.HtmlUtils;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleTagsMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.TagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleService;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleTagsEntity;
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
    private HtmlUtils htmlUtils;

    /**
     * 保存文章
     * @param articleDTO
     * @return 文章id
     */
    @Override
    public Long saveArticle(ArticleDTO articleDTO) {
        ArticleEntity articleEntity = new ArticleEntity();
        BeanUtils.copyProperties(articleDTO, articleEntity);
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 如果是发布，则设置发布时间
        if (articleEntity.getStatus().equals(ARTICLE_STATUS_PUBLISHED)) {
            articleEntity.setPublishedTime(now);
        }
        // 设置修改时间
        articleEntity.setUpdateTime(now);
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
        // 生成文章摘要
        articleDTO.setSummary(htmlUtils.getHtmlTextPrefix(articleDTO.getContent(), ArticleConstant.ARTICLE_SUMMARY_LENGTH));
        // 获取文章封面（即第一张图片）
        articleDTO.setCover(htmlUtils.getFirstAbsoluteImageUrl(articleDTO.getContent()));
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
        // 设置分页查询
        PageHelper.startPage(query.getPage(), query.getPageSize());

        // 查询指定条件的文章
        List<ArticleEntity> articleEntityList = articleMapper.selectByTitleAndTags(query);
        log.info("文章查询成功：{}", articleEntityList);

        // 封装结果
        return articleEntityList;
    }

}
