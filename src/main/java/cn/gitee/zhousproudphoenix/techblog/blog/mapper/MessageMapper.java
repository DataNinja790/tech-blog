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
     * @param message
     */
    @Insert("insert into message(content, publish_time) values(#{content}, #{publishTime})")
    void insert(MessageEntity messageEntity);

    /**
     * 查询所有留言
     * @return
     */
    @Select("select * from message")
    List<MessageEntity> selectAllMessage();

    @Delete("delete from message where id = #{id}")
    void deleteById(Long id);
}
