package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.entity.PostEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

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
    int savePost(PostEntity postEntity);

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
    @Select("select title, content, status from post where id = #{id}")
    PostVO getPost(Integer id);
}
