package cn.gitee.zhousproudphoenix.techblog.blog.controller;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.dto.UserBaseDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.param.login.AdminLoginParam;
import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginService;
import cn.gitee.zhousproudphoenix.techblog.blog.vo.UserVO;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.GithubLoginInfoProperties;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.QQLoginInfoProperties;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.CookieUtils;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.GiteeLoginInfoProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@Slf4j
public class LoginController {
    @Autowired
    private LoginService loginService;

    @Autowired
    private GiteeLoginInfoProperties giteeLoginInfoProperties;

    @Autowired
    private GithubLoginInfoProperties githubLoginInfoProperties;

    @Autowired
    private QQLoginInfoProperties qqLoginInfoProperties;

    /**
     * 管理员用户登录
     * @param adminLoginParam
     * @return 昵称，头像，权限
     */
    @PostMapping("/login/admin")
    public Result<UserVO> adminLogin(@RequestBody AdminLoginParam adminLoginParam) {
        log.info("管理员登录：{}", adminLoginParam);

        // 构造登录DTO
        AdminLoginDTO adminLoginDTO = new AdminLoginDTO();
        BeanUtils.copyProperties(adminLoginParam, adminLoginDTO);

        // 查询用户信息
        UserBaseDTO user = loginService.adminLogin(adminLoginDTO);

        log.info("管理员登录成功，信息是：{}", user);

        // 封装用户信息，并返回前端
        return Result.success(
                UserVO.builder().
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                accessToken(user.getAccessToken()).
                role(user.getRole()).
                build()
        );
    }

    /**
     * gitee第三方登录
     * @param code  gitee给的token
     * @return      用户基本信息
     */
    @PostMapping("/login/gitee")
    public Result<UserVO> giteeLogin(@RequestParam String code) {
        log.info("gitee第三方用户登录：{}", code);
        // 查询用户信息
        UserBaseDTO user = loginService.giteeLogin(code);
        log.info("gitee用户登录成功，信息是：{}", user);
        // 封装用户信息，并返回前端
        UserVO userVO = UserVO.builder().
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                accessToken(user.getAccessToken()).
                role(user.getRole()).
                build();
        return Result.success(userVO);
    }

    /**
     * github第三方登录
     * @param code  github给的token
     * @return      用户基本信息
     */
    @PostMapping("/login/github")
    public Result<UserVO> githubLogin(@RequestParam String code) {
        log.info("github第三方登录");
        UserBaseDTO user = loginService.githubLogin(code);
        log.info("github用户登录成功，信息是：{}", user);
        // 封装用户信息，并返回前端
        UserVO userVO = UserVO.builder().
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                accessToken(user.getAccessToken()).
                role(user.getRole()).
                build();
        return Result.success(userVO);
    }

    /**
     * qq第三方登录
     * @param code  qq给的token
     * @return      用户基本信息
     */
    @PostMapping("/login/qq")
    public Result<UserVO> qqLogin(@RequestParam String code) throws JsonProcessingException {
        log.info("qq第三方登录");
        UserBaseDTO user = loginService.qqLogin(code);
        log.info("qq用户登录成功，信息是：{}", user);
        // 封装用户信息，并返回前端
        UserVO userVO = UserVO.builder().
                nickname(user.getNickname()).
                avatar(user.getAvatar()).
                accessToken(user.getAccessToken()).
                role(user.getRole()).
                build();
        return Result.success(userVO);
    }

    /**
     * 根据refreshToken刷新accessToken
     * @param request
     * @return
     */
    @GetMapping("/login/refresh")
    public Result<UserVO> refresh(HttpServletRequest request) {
        log.info("刷新token");
        // 获取刷新token
        String refreshToken = CookieUtils.getCookie(request, LoginConstant.REFRESH_TOKEN_KEY);
        if (refreshToken == null) {
            log.info("refreshToken不存在");
            throw new AuthenticationCredentialsNotFoundException(LoginConstant.LOGIN_EXPIRED);
        }
        log.info("refreshToken：{}", refreshToken);
        // 刷新accessToken，如果刷新失败，则抛登录失效异常
        UserBaseDTO user = loginService.refreshAccessToken(refreshToken);
        // 封装用户信息，并返回前端
        return Result.success(
                UserVO.builder().
                        nickname(user.getNickname()).
                        avatar(user.getAvatar()).
                        accessToken(user.getAccessToken()).
                        role(user.getRole()).
                        build()
        );
    }

    /**
     * 获取gitee第三方登录地址
     * @return gitee的第三方登录地址
     */
    @GetMapping("/gitee")
    public Result<String> toGiteeLogin() {
        log.info("跳转到gitee登录");
        String giteeUrl = giteeLoginInfoProperties.getAuthorizeUrl() +
                "&client_id=" +  giteeLoginInfoProperties.getClientId() +
                "&redirect_uri=" +  giteeLoginInfoProperties.getRedirectUri() +
                "&state=gitee";
        return Result.success(giteeUrl);
    }

    /**
     * 获取github第三方地址
     * @return github的第三方登录地址
     */
    @GetMapping("/github")
    public Result<String> toGithubLogin() {
        log.info("跳转到github登录");
        String githubUrl = githubLoginInfoProperties.getAuthorizeUrl() +
                "redirect_url=" + githubLoginInfoProperties.getRedirectUri() +
                "&client_id=" +  githubLoginInfoProperties.getClientId() +
                "&prompt=consent" +
                "&state=github";
        return Result.success(githubUrl);
    }

    /**
     * 获取qq登录地址
     * @return qq第三方登录地址
     */
    @GetMapping("/qq")
    public Result<String> toQQLogin() {
        log.info("跳转到qq登录");
        String qqUrl = qqLoginInfoProperties.getAuthorizeUrl() +
                "&client_id=" +  qqLoginInfoProperties.getClientId() +
                "&redirect_uri=" + qqLoginInfoProperties.getRedirectUri() +
                "&scope=get_user_info" +
                "&state=qq";
        return Result.success(qqUrl);
    }

    /**
     * 退出登录
     * @param request
     * @param response
     * @return
     */
    @PostMapping("/logout")
    public Result<Object> outLogin(HttpServletRequest request,
                                   HttpServletResponse response) {
        log.info("用户退出登录");
        loginService.outLogin(request, response);
        return Result.success();
    }
}
