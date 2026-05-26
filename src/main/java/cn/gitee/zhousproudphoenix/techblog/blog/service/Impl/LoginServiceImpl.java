package cn.gitee.zhousproudphoenix.techblog.blog.service.Impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginUserDetailsService;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.common.domain.gitee.GiteeTokenResponse;
import cn.gitee.zhousproudphoenix.techblog.common.domain.gitee.GiteeUserInfo;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.AccessTokenProperties;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.GiteeLoginInfoProperties;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.RefreshTokenProperties;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.JWT_KEY_USER_ID;

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private LoginUserDetailsService loginUserDetailsService;

    @Autowired
    private AccessTokenProperties accessTokenProperties;

    @Autowired
    private RefreshTokenProperties refreshTokenProperties;

    @Autowired
    private GiteeLoginInfoProperties giteeLoginInfoProperties;

    private RestClient restClient;

    /**
     * 构造器
     * @param restClientBuilder
     */
    public LoginServiceImpl(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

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
        log.info("登录的管理员id：{}", loginUserDetails.getId());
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
                accessToken(jwt).
                build();
    }

    /**
     * 根据refreshToken刷新accessToken
     * @param refreshToken
     * @return
     */
    @Override
    public UserBaseDTO refreshAccessToken(String refreshToken) {
        // 验证刷新refreshToken是否合法，如果不合法，抛出登录失效异常
        Claims claims = JwtUtils.parseJWT(refreshToken, refreshTokenProperties.getSecret());
        log.info("刷新claims: {}", claims);
        if (claims == null) {
            throw new AuthenticationCredentialsNotFoundException(LoginConstant.LOGIN_EXPIRED);
        }
        // 生成新的accessToken
        Long id = claims.get(JWT_KEY_USER_ID, Long.class);
        Map<String, Object> map = new HashMap<>();
        map.put(JWT_KEY_USER_ID, id);
        String accessToken = JwtUtils.generateJwt(map,
                accessTokenProperties.getSecret(),
                accessTokenProperties.getExpire());

        log.info("刷新accessToken成功：{}", accessToken);
        // 获取用户信息
        LoginUserDetails loginUserDetails = (LoginUserDetails) loginUserDetailsService.loadUserById(id);
        // 封装信息并返回
        return UserBaseDTO.builder().
                nickname(loginUserDetails.getNickname()).
                avatar(loginUserDetails.getAvatar()).
                role(loginUserDetails.getRole()).
                accessToken(accessToken).
                build();
    }

    /**
     * gitee第三方登录
     * @param code
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserBaseDTO giteeLogin(String code) {
        // 根据code请求gitee获取用户accessToken
        String tokenUrl = giteeLoginInfoProperties.getTokenUrl() + "&" +
                "code=" + code + "&" +
                "client_id=" + giteeLoginInfoProperties.getClientId() + "&" +
                "client_secret=" + giteeLoginInfoProperties.getClientSecret() + "&" +
                "redirect_uri=" + giteeLoginInfoProperties.getRedirectUri();
        GiteeTokenResponse tokenResponse = restClient.post()
                .uri(tokenUrl)
                .retrieve()
                .body(GiteeTokenResponse.class);
        String giteeAccessToken = tokenResponse.getAccessToken();
        log.info("tokenResponse: {}", tokenResponse);
        // 根据accessToken获取用户信息
        String userInfoUrl = giteeLoginInfoProperties.getUserInfoUrl() + "?" +
                "access_token=" + giteeAccessToken;
        GiteeUserInfo giteeUserInfo = restClient.get()
                .uri(userInfoUrl)
                .retrieve()
                .body(GiteeUserInfo.class);
        log.info("giteeUserInfo: {}", giteeUserInfo);
        // 尝试获取当前用户的id，判断当前用户是否登录过
        Long userId = userMapper.selectByOpenId(giteeUserInfo.getId());
        UserEntity userEntity = new UserEntity();
        // 用户昵称
        userEntity.setNickname(giteeUserInfo.getName());
        // 用户头像
        userEntity.setAvatar(giteeUserInfo.getAvatarUrl());
        // 登录时间
        userEntity.setLastLoginTime(LocalDateTime.now());
        if (userId == null) {
            // 登录类型
            userEntity.setLoginType(LoginConstant.LOGIN_TYPE_GITEE);
            // 用户权限
            userEntity.setRole(LoginConstant.ROLE_USER);
            // 第三方登录的openId
            userEntity.setOpenId(giteeUserInfo.getId());
            log.info("插入新的gitee登录用户，用户信息是：{}", userEntity);
            // 当前用户是第一次登录，记录当前用户信息
            userMapper.insertUser(userEntity);
        }
        else {
            // 更新当前用户信息
            log.info("登录过的gitee用户，用户信息是：{}", userEntity);
            userEntity.setId(userId);
            userMapper.updateUser(userEntity);
        }
        // 生成accessToken
        Map<String, Object> claims = new HashMap<>();
        claims.put(JWT_KEY_USER_ID, userEntity.getId());
        String accessToken = JwtUtils.generateJwt(claims, accessTokenProperties.getSecret(), accessTokenProperties.getExpire());
        // 封装用户信息并返回
        return UserBaseDTO.builder()
                .nickname(giteeUserInfo.getName())
                .avatar(giteeUserInfo.getAvatarUrl())
                .role(LoginConstant.ROLE_USER)
                .accessToken(accessToken)
                .build();
    }
}
