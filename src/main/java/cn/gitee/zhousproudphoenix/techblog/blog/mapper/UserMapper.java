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
     * @param id -- 用户id
     */
    @Update("update blog.users set last_login_time = now() where id = #{id}")
    void updateLoginTime(Long id);

    /**
     * 根据登录名查询用户信息
     * @param username -- 登录名
     * @return -- 用户对象
     */
    @Select("select id, nickname, avatar, password, role from blog.users where username = #{username}")
    UserEntity selectByUsername(String username);

    /**
     * 根据用户id查询用户信息
     * @param id -- 用户id
     */
    @Select("select id, nickname, avatar, password, role from blog.users where id = #{id}")
    UserEntity selectById(Long id);

    /**
     * 插入用户
     * @param userEntity -- 用户对象
     */
    void insertUser(UserEntity userEntity);

    /**
     * 修改用户信息
     * @param userEntity -- 用户对象
     */
    void updateUser(UserEntity userEntity);

    /**
     * 根据openid获取用户id
     * @param openId -- 用户第三方登录获取的唯一openid
     * @return -- 用户id
     */
    @Select("SELECT id FROM blog.users WHERE open_id=#{openId}")
    Long selectByOpenId(String openId);

    /**
     * 批量查询用户基本信息
     * @param ids -- 用户id列表
     * @return -- 用户对象列表
     */
    List<UserEntity> selectByIds(List<Long> ids);
}
