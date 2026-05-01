package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.ArticleTagEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ArticleTagMapper {
    /**
     * 保存文章的标签
     * @param articleTagEntityList -- 文章对应标签对象列表
     */
    void insertArticleTags(List<ArticleTagEntity> articleTagEntityList);

    /**
     * 删除指定文章的标签
     * @param articleId -- 文章id
     */
    @Delete("delete from article_tags where article_id = #{articleId}")
    void deleteArticleTags(Long articleId);
}
