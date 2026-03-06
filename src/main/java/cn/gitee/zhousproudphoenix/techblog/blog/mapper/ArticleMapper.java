package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.ArticlePageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.ArticleEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.ArticleVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleMapper {

    /**
     * 根据id查询文章状态
     * @param id
     * @return 文章状态
     */
    @Select("select status from article where id = #{id}")
    Integer selectStatusById(Integer id);

    /**
     * 保存文章
     * @param articleEntity
     */
    int insertarticle(ArticleEntity articleEntity);

    /**
     * 修改文章
     * @param articleEntity
     */
    int updatearticle(ArticleEntity articleEntity);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Select("select title, content, original_id from article where id = #{id}")
    ArticleVO getarticle(Integer id);

    /**
     * 删除指定文章
     * @param id
     */
    @Delete("delete from article where id = #{id}")
    void deletearticle(Integer id);

    /**
     * 根据标题和标签查询已发布的文章
     * @param query
     * @return
     */
    List<ArticleVO> selectByTitleAndTags(ArticlePageQuery query);
}
