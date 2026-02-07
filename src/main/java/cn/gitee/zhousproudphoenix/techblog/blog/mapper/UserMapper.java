package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    /**
     * 根据管理员名查询信息
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     */
    UserEntity selectByNickname(LoginAdminDTO loginAdminDTO);

    /**
     * 修改最新登录时间
     * @return
     */
    @Update("update blog.user set last_login_time = now() where id = #{id}")
    int updateLoginTime(Integer id);

}
