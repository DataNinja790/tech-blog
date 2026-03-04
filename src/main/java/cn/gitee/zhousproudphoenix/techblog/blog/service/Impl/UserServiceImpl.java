package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.LoginAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.UserVO;
import cn.gitee.zhousproudphoenix.techblog.common.exception.LoginFailedException;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.*;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 管理员登录
     * @param loginAdminDTO
     * @return 昵称，头像，权限
     * @throws LoginFailedException
     */
    @Override
    public UserVO adminLogin(LoginAdminDTO loginAdminDTO) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        // 根据管理员名称查询管理员相关信息
        UserEntity userEntity =  userMapper.selectByNickname(loginAdminDTO);

        // 判断是否根据管理员名称查询出信息
        if (userEntity == null) {
            // 没有根据这个管理员名称查询出信息，不存在这个管理员，抛登录失败异常（用户名错误）
            throw new LoginFailedException(LOGIN_ERROR_NICKNAME);
        }
        // 判断密码是否正确
        else if (!passwordEncoder.matches(loginAdminDTO.getPassword(), userEntity.getPassword())) {
            // 存在这个管理员名称，但密码错误，抛登录失败异常（密码错误）
            throw new LoginFailedException(LOGIN_ERROR_PASSWORD);
        }

        // 更新最新登录时间
        userMapper.updateLoginTime(userEntity.getId());

        // 生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JWT_KEY_USER_ID, userEntity.getId());
        String jwt = jwtUtils.generateJwt(claims);

        // 封装并返回管理员信息
        return new UserVO(loginAdminDTO.getNickname(), userEntity.getAvatar(), userEntity.getRole(), jwt);
    }
}
