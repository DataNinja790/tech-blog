package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.vo.TagVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper {

    /**
     * 查询所有标签和文章数量
     * @return
     */
    @Select("select id, tag_name, post_count from tag")
    List<TagVO> selectAllTags();
}
