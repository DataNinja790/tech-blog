package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.PostPageQuery;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.PostEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostMapper {

    /**
     * 根据id查询文章状态
     * @param id
     * @return 文章状态
     */
    @Select("select status from post where id = #{id}")
    Integer selectStatusById(Integer id);

    /**
     * 保存文章
     * @param postEntity
     */
    int insertPost(PostEntity postEntity);

    /**
     * 修改文章
     * @param postEntity
     */
    int updatePost(PostEntity postEntity);

    /**
     * 查询文章内容
     * @param id
     * @return 标题，文章内容
     */
    @Select("select title, content, original_id from post where id = #{id}")
    PostVO getPost(Integer id);

    /**
     * 删除指定文章
     * @param id
     */
    @Delete("delete from post where id = #{id}")
    void deletePost(Integer id);

    /**
     * 根据标题和标签查询已发布的文章
     * @param query
     * @return
     */
    List<PostVO> selectByTitleAndTags(PostPageQuery query);
}
