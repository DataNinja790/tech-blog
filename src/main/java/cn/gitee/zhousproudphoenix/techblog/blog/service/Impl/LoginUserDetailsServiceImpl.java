package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserAdminDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginUserDetailsService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.ROLE_PREFIX;

@Slf4j
@Service
public class LoginUserDetailsServiceImpl implements LoginUserDetailsService {

    @Autowired
    private UserService userService;

    /**
     * 根据登录名称获取详细的用户信息，并封装成UserDetails的实现类LoginUserDetails
     * 主要用于管理员登录时使用
     * @param username
     * @return
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 根据登录名查询用户信息
        UserAdminDTO user = userService.getUserByUsername(username);

        log.info("获取管理员信息：{}", user);

        if (user == null) {
            // 登录名错误
            throw new UsernameNotFoundException(username);
        }

        // 封装用户权限集合
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + user.getRole()));

        // 封装成UserDetails的实现类LoginUserDetails并返回
        return LoginUserDetails.builder().
                // 用户id
                id(user.getId()).
                // 管理员登录没吃
                username(username).
                // 管理员密码
                password(user.getPassword()).
                // 供security检验权限使用
                authorities(authorities).
                // 前端展示的昵称
                nickname(user.getNickname()).
                // 头像
                avatar(user.getAvatar()).
                // 用户对应的角色
                role(user.getRole()).
                build();
    }

    /**
     * 根据用户id获取详细的用户信息，并封装成UserDetails的实现类LoginUserDetails
     * 主要用于用户访问时获取用户基本信息使用
     * @param id
     * @return
     */
    @Override
    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        // 根据登录名查询用户信息
        UserBaseDTO user = userService.getUserById(id);

        // 封装用户权限集合
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + user.getRole()));

        // 封装成UserDetails的实现类LoginUserDetails并返回
        return LoginUserDetails.builder().
                // 用户id
                id(user.getId()).
                // 供security检验权限使用
                authorities(authorities).
                // 前端展示的昵称
                nickname(user.getNickname()).
                // 头像
                avatar(user.getAvatar()).
                // 用户对应的角色
                role(user.getRole()).
                build();
    }
}
