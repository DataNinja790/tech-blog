package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.MessageEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageMapper {
    /**
     * 发布留言
     * @param messageEntity -- 留言对象
     */
    @Insert("insert into messages(content, publish_time) values(#{content}, #{publishTime})")
    void insert(MessageEntity messageEntity);

    /**
     * 查询所有留言
     * @return -- 留言列表
     */
    @Select("select * from messages order by publish_time desc")
    List<MessageEntity> selectAllMessage();

    /**
     * 根据留言id删除留言
     * @param id -- 留言id
     */
    @Delete("delete from messages where id = #{id}")
    void deleteById(Long id);
}
