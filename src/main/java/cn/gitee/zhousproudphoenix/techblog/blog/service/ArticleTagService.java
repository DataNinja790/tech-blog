package cn.gitee.zhousproudphoenix.techblog.blog.service;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagEntity;
import java.util.List;

public interface ArticleTagService {
    /**
     * 保存文章的标签
     * @param articleTagEntityList -- 文章对应标签对象列表
     */
    void saveArticleTags(List<ArticleTagEntity> articleTagEntityList);

    /**
     * 删除指定文章的标签
     * @param articleId -- 文章id
     */
    void deleteArticleTags(Long articleId);
}
