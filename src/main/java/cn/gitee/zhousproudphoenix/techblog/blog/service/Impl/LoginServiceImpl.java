package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.config.properties.AccessTokenProperties;
import cn.gitee.zhousproudphoenix.techblog.domain.security.LoginUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.JWT_KEY_USER_ID;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AccessTokenProperties accessTokenProperties;

    /**
     * 管理员登录
     * @param adminLoginDTO
     * @return 昵称，头像，权限
     */
    @Override
    public UserBaseDTO adminLogin(AdminLoginDTO adminLoginDTO) {
        // 构造认证请求
        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                adminLoginDTO.getUsername(),
                adminLoginDTO.getPassword());

        // 认证用户账号密码
        Authentication authentication = authenticationManager.authenticate(authRequest);

        // 获取用户信息
        LoginUserDetails loginUserDetails = (LoginUserDetails) authentication.getPrincipal();

        // 更新最新登录时间
        userMapper.updateLoginTime(loginUserDetails.getId());

        // 封装token要存储的信息
        Map<String, Object> claims = new HashMap<>();
        claims.put(JWT_KEY_USER_ID, loginUserDetails.getId());

        // 生成token
        String secret = accessTokenProperties.getSecret();
        Long expire = accessTokenProperties.getExpire();
        String jwt = JwtUtils.generateJwt(claims, secret, expire);

        // 封装并返回管理员信息
        return UserBaseDTO.builder().
                nickname(loginUserDetails.getNickname()).
                avatar(loginUserDetails.getAvatar()).
                role(loginUserDetails.getRole()).
                jwt(jwt).
                build();
    }
}
