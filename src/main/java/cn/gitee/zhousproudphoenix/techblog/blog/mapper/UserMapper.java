package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserMapper {
    /**
     * 修改最新登录时间
     * @return
     */
    @Update("update user set last_login_time = now() where id = #{id}")
    void updateLoginTime(Long id);

    /**
     * 根据登录名查询用户信息
     * @param username
     * @return
     */
    @Select("select id, nickname, avatar, password, role from user where username = #{username}")
    UserEntity selectByUsername(String username);

    /**
     * 根据用户id查询用户信息
     * @param id
     */
    @Select("select id, nickname, avatar, password, role from user where id = #{id}")
    UserEntity selectById(Long id);

    /**
     * 插入用户
     * @param userEntity
     */
    void insertUser(UserEntity userEntity);

    /**
     * 修改用户信息
     * @param userEntity
     */
    void updateUser(UserEntity userEntity);

    /**
     * 根据openid获取用户id
     * @param openid
     * @return
     */
    @Select("SELECT id FROM user WHERE openid=#{openid}")
    Long selectByOpenId(Long openid);

    /**
     * 批量查询用户基本信息
     * @param ids
     * @return
     */
    List<UserEntity> selectByIds(List<Long> ids);
}
