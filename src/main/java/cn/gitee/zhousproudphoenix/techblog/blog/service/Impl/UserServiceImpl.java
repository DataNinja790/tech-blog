package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.domain.security.LoginUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.*;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    /**
     * 根据登录名查询用户信息
     * @param username
     * @return
     */
    @Override
    public UserAdminDTO getUserByUsername(String username) {
        // 根据登录名查询用户信息
        UserEntity user = userMapper.selectByUsername(username);

        // 用户不存在
        if (user == null) return null;

        // 封装用户信息并返回
        return UserAdminDTO.builder().
                id(user.getId()).
                username(username).
                password(user.getPassword()).
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                role(user.getRole()).
                build();
    }

    /**
     * 根据用户id查询用户信息
     * @param id
     * @return
     */
    @Override
    public UserBaseDTO getUserById(Long id) {
        // 根据用户id查询用户信息
        UserEntity user = userMapper.selectById(id);
        // 封装用户信息并返回
        return UserBaseDTO.builder().
                id(user.getId()).
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                role(user.getRole()).
                build();
    }
}
