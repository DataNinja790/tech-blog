package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagsEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleTagsMapper {

    /**
     * 保存文章的标签
     * @param articleTagsEntity -- 文章对应标签对象
     */
    void insertArticleTags(ArticleTagsEntity articleTagsEntity);

    /**
     * 删除指定文章的标签
     * @param articleId -- 文章id
     */
    @Delete("delete from article_tags where article_id = #{articleId}")
    void deleteArticleTags(Long articleId);
}
