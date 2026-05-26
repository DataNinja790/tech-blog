package cn.gitee.zhousproudphoenix.techblog.common.filter;

import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginUserDetailsService;
import cn.gitee.zhousproudphoenix.techblog.blog.service.TokenService;
import cn.gitee.zhousproudphoenix.techblog.common.config.properties.AccessTokenProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.*;

@Slf4j
@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private TokenService tokenService;

    @Autowired
    private AccessTokenProperties accessTokenProperties;

    @Autowired
    private LoginUserDetailsService loginUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.info("accessToken登录权限校验");
        // 获取请求中的Authorization
        String authorization = request.getHeader(ACCESS_TOKEN_KEY);
        log.info("auto: {}", authorization);
        if (authorization == null || !authorization.startsWith(TOKEN_PREFIX)) {
            log.info("accessToken格式不合法");
            // jwt不存在或格式不正确，直接放行，不记录用户信息，表示未登录
            filterChain.doFilter(request, response);
            return;
        }
        log.info("accessToken格式合法");
        // 获取Authorization中的accessToken
        String accessToken = authorization.substring(TOKEN_PREFIX.length());
        log.info("accessToken获取成功: {}", accessToken);
        // 判断accessToken是否合法
        Long userId = tokenService.getUserIdByAccessToken(accessToken);
        if (userId == null) {
            log.info("accessToken校验不合格");
            // 解析失败，jwt失效，直接放行，不记录用户信息，表示未登录
            filterChain.doFilter(request, response);
            return;
        }
        log.info("accessToken校验合格");
        // 获取用户信息并封装交给security
        UserDetails userDetails = loginUserDetailsService.loadUserById(userId);
        log.info(userDetails.toString());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("检验成功，用户id是{}", userId);
        // 放行
        filterChain.doFilter(request, response);
    }
}
