package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.TagEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface TagMapper {

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @Select("select id, tag_name, article_count from tag")
    List<TagEntity> selectAllTags();

    /**
     * 减少指定标签所对应文章的数量
     * @param tags
     */
    void updateDecrementArticleCount(List<Long> tags);

    /**
     * 增加标签所对应文章数量的数量
     * @param tags
     */
    void updateIncrementArticleCount(List<Long> tags);
}
