package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.query.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleMapper {
    /**
     * 保存文章
     * @param articleEntity
     */
    void insertArticle(ArticleEntity articleEntity);

    /**
     * 修改文章
     * @param articleEntity
     */
    void updateArticle(ArticleEntity articleEntity);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Select("select title, content, original_id from article where id = #{id}")
    ArticleEntity getArticle(Long id);

    /**
     * 删除指定文章
     * @param id
     */
    @Delete("delete from article where id = #{id}")
    void deleteArticle(Long id);

    /**
     * 根据标题和标签查询已发布的文章
     * @param query
     * @return
     */
    List<ArticleEntity> selectByTitleAndTags(ArticlePageQuery query);
}
