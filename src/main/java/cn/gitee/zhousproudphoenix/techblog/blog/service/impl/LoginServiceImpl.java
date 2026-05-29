package cn.gitee.zhousproudphoenix.techblog.blog.service.impl;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.mapper.UserMapper;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginUserDetailsService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TokenService;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.CookieProperties;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.GithubLoginInfoProperties;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.domain.entity.UserEntity;
import cn.gitee.zhousproudphoenix.techblog.common.domain.gitee.GiteeTokenResponse;
import cn.gitee.zhousproudphoenix.techblog.common.domain.gitee.GiteeUserInfo;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.GiteeLoginInfoProperties;
import cn.gitee.zhousproudphoenix.techblog.common.domain.github.GithubTokenResponse;
import cn.gitee.zhousproudphoenix.techblog.common.domain.github.GithubUserInfo;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import cn.gitee.zhousproudphoenix.techblog.common.utils.CookieUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.LocalDateTime;

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginUserDetailsService loginUserDetailsService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private GiteeLoginInfoProperties giteeLoginInfoProperties;

    @Autowired
    private GithubLoginInfoProperties githubLoginInfoProperties;

    @Autowired
    private CookieProperties cookieProperties;

    private final RestClient restClient;

    private final RestClient githubRestClient;

    /**
     * 构造器
     * @param restClientBuilder
     */
    public LoginServiceImpl(RestClient.Builder restClientBuilder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 设置连接超时 (毫秒)
        factory.setConnectTimeout(5000);
        // 设置读取超时 (毫秒)
        factory.setReadTimeout(10000);
        this.restClient = restClientBuilder
                .requestFactory(factory)
                .build();

        SimpleClientHttpRequestFactory githubFactory = new SimpleClientHttpRequestFactory();
        // 设置连接超时 (毫秒)
        githubFactory.setConnectTimeout(5000);
        // 设置读取超时 (毫秒)
        githubFactory.setReadTimeout(10000);
        // 设置出口
        Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("blog-server-sing-box", 1080));
        githubFactory.setProxy(proxy);
        this.githubRestClient = restClientBuilder
                .clone()
                .requestFactory(githubFactory)
                .build();
    }

    /**
     * 根据refreshToken刷新accessToken
     * @param refreshToken
     * @return
     */
    @Override
    public UserBaseDTO refreshAccessToken(String refreshToken) {
        // 验证刷新refreshToken是否合法，如果不合法，抛出登录失效异常
        Long userId = tokenService.getUserIdByRefreshToken(refreshToken);
        if (userId == null) {
            throw new AuthenticationCredentialsNotFoundException(LoginConstant.LOGIN_EXPIRED);
        }
        // 删除旧的accessToken和refreshToken
        tokenService.deleteRefreshTokenByUserId(userId);
        tokenService.deleteAccessTokenByUserId(userId);
        // 生成新的accessToken
        String accessToken = tokenService.createAccessToken(userId);
        log.info("刷新accessToken成功：{}", accessToken);
        // 根据用户id获取用户信息
        LoginUserDetails loginUserDetails = (LoginUserDetails) loginUserDetailsService.loadUserById(userId);
        // 封装信息并返回
        return UserBaseDTO.builder().
                nickname(loginUserDetails.getNickname()).
                avatar(loginUserDetails.getAvatar()).
                role(loginUserDetails.getRole()).
                accessToken(accessToken).
                build();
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
        // 先删除旧的登录状态
        tokenService.deleteAccessTokenByUserId(loginUserDetails.getId());
        tokenService.deleteRefreshTokenByUserId(loginUserDetails.getId());
        // 根据用户id生成accessToken
        String accessToken = tokenService.createAccessToken(loginUserDetails.getId());
        // 封装并返回管理员信息
        return UserBaseDTO.builder().
                nickname(loginUserDetails.getNickname()).
                avatar(loginUserDetails.getAvatar()).
                role(loginUserDetails.getRole()).
                accessToken(accessToken).
                build();
    }

    /**
     * gitee第三方登录
     * @param code  gitee给的token
     * @return      用户基本信息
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
        Long userId = null;
        if (giteeUserInfo != null) {
            userId = userMapper.selectByOpenId(giteeUserInfo.getId());
        }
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
            userId = userEntity.getId();
        }
        else {
            // 更新当前用户信息
            log.info("登录过的gitee用户，用户信息是：{}", userEntity);
            userEntity.setId(userId);
            userMapper.updateUser(userEntity);
        }
        // 生成accessToken
        String accessToken = tokenService.createAccessToken(userId);
        // 封装用户信息并返回
        return UserBaseDTO.builder()
                .nickname(giteeUserInfo.getName())
                .avatar(giteeUserInfo.getAvatarUrl())
                .role(LoginConstant.ROLE_USER)
                .accessToken(accessToken)
                .build();
    }

    /**
     * github第三方登录
     * @param code  github给的token
     * @return      用户基本信息
     */
    @Override
    public UserBaseDTO githubLogin(String code) {
        // 根据code请求gitee获取用户accessToken
        String tokenUrl = githubLoginInfoProperties.getTokenUrl();
        // 构造body参数
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", githubLoginInfoProperties.getClientId());
        params.add("client_secret", githubLoginInfoProperties.getClientSecret());
        params.add("redirect_uri", githubLoginInfoProperties.getRedirectUri());
        params.add("code", code);
        GithubTokenResponse tokenResponse = restClient.post()
                .uri(tokenUrl)
                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(params)
                .retrieve()
                .body(GithubTokenResponse.class);
        System.out.println(tokenResponse);
        String githubAccessToken = null;
        if (tokenResponse != null) {
            githubAccessToken = tokenResponse.getAccessToken();
        }
        log.info("tokenResponse: {}", tokenResponse);
        // 根据accessToken获取用户信息
        GithubUserInfo githubUserInfo = restClient.get()
                .uri(githubLoginInfoProperties.getUserInfoUrl())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + githubAccessToken)
                .retrieve()
                .body(GithubUserInfo.class);
        log.info("githubUserInfo: {}", githubUserInfo);
        // 尝试获取当前用户的id，判断当前用户是否登录过
        Long userId = null;
        if (githubUserInfo != null) {
            userId = userMapper.selectByOpenId(githubUserInfo.getId());
        }
        UserEntity userEntity = new UserEntity();
        // 用户昵称
        userEntity.setNickname(githubUserInfo.getName() == null ? githubUserInfo.getLogin() : githubUserInfo.getName());
        // 用户头像
        userEntity.setAvatar(githubUserInfo.getAvatarUrl());
        // 登录时间
        userEntity.setLastLoginTime(LocalDateTime.now());
        if (userId == null) {
            // 登录类型
            userEntity.setLoginType(LoginConstant.LOGIN_TYPE_GITHUB);
            // 用户权限
            userEntity.setRole(LoginConstant.ROLE_USER);
            // 第三方登录的openId
            userEntity.setOpenId(githubUserInfo.getId());
            log.info("插入新的github登录用户，用户信息是：{}", userEntity);
            // 当前用户是第一次登录，记录当前用户信息
            userMapper.insertUser(userEntity);
            userId = userEntity.getId();
        }
        else {
            // 更新当前用户信息
            log.info("登录过的github用户，用户信息是：{}", userEntity);
            userEntity.setId(userId);
            userMapper.updateUser(userEntity);
        }
        // 生成accessToken
        String accessToken = tokenService.createAccessToken(userId);
        // 封装用户信息并返回
        return UserBaseDTO.builder()
                .nickname(githubUserInfo.getName())
                .avatar(githubUserInfo.getAvatarUrl())
                .role(LoginConstant.ROLE_USER)
                .accessToken(accessToken)
                .build();
    }

    /**
     * 退出登录
     * @param request
     * @param response
     */
    @Override
    public void outLogin(HttpServletRequest request,
                  HttpServletResponse response) {
        // 获取原来的刷新令牌的内容
        String refreshToken = CookieUtils.getCookie(request, LoginConstant.REFRESH_TOKEN_KEY);
        if (refreshToken == null) {
            return;
        }
        // 设置新cookie，让cookie立马过期
        CookieUtils.setCookie(response,
                LoginConstant.REFRESH_TOKEN_KEY,
                refreshToken,
                cookieProperties,
                0);
        // 删除redis中的token记录
        Long userId = tokenService.getUserIdByRefreshToken(refreshToken);
        tokenService.deleteAccessTokenByUserId(userId);
        tokenService.deleteRefreshTokenByUserId(userId);
    }
}
