package cn.gitee.zhousproudphoenix.techblog.blog.mapper;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.BlogUserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LoginMapper {
    /**
     * 根据管理员名查询信息
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     */
    BlogUserEntity selectByNickname(LoginAdminDTO loginAdminDTO);

}
