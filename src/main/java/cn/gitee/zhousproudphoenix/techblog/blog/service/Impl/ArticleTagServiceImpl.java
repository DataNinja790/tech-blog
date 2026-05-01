package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.mapper.ArticleTagMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.ArticleTagService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleTagServiceImpl implements ArticleTagService {
    @Autowired
    private ArticleTagMapper articleTagMapper;

    /**
     * 保存文章的标签
     * @param articleTagEntityList -- 文章对应标签对象列表
     */
    @Override
    public void saveArticleTags(List<ArticleTagEntity> articleTagEntityList) {
        if (articleTagEntityList==null || articleTagEntityList.isEmpty()){
            return;
        }
        articleTagMapper.insertArticleTags(articleTagEntityList);
    }

    /**
     * 删除指定文章的标签
     * @param articleId -- 文章id
     */
    @Override
    public void deleteArticleTags(Long articleId) {
        if (articleId == null) {
            return;
        }
        articleTagMapper.deleteArticleTags(articleId);
    }
}
