package cn.gitee.zhousproudphoenix.techblog.blog.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface LoginUserDetailsService extends UserDetailsService {

    /**
     * 根据用户id获取详细的用户信息，并封装成UserDetails的实现类LoginUserDetails
     * @param id
     * @return
     */
    public UserDetails loadUserById(Long id);

}
