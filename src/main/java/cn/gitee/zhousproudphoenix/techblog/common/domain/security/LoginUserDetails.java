package cn.gitee.zhousproudphoenix.techblog.common.domain.security;

import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;

@Builder
@Data
public class LoginUserDetails implements UserDetails {
    /**
     * 自带属性
     */
    private String username;                                        // 登录名
    private String password;                                        // 登录密码
    private Collection<? extends GrantedAuthority> authorities;     // 权限集合

    /**
     * 新增属性
     */
    private Long id;                                                // 用户id
    private String nickname;                                        // 昵称
    private String avatar;                                          // 头像
    private String role;                                            // 用户角色

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
