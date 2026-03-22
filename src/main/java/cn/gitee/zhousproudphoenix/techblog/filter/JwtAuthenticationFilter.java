package cn.gitee.zhousproudphoenix.techblog.filter;

import cn.gitee.zhousproudphoenix.techblog.blog.service.LoginUserDetailsService;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import io.jsonwebtoken.Claims;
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
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private LoginUserDetailsService loginUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        log.info("jwt登录权限校验");

        // 获取请求中的Authorization
        String auth = request.getHeader(ACCESS_TOKEN_KEY);
        if (auth == null || !auth.startsWith(TOKEN_PREFIX)) {
            // jwt不存在或格式不正确，直接放行，不记录用户信息，表示未登录
            filterChain.doFilter(request, response);
            return;
        }

        // 获取Authorization中的jwt
        String jwt = auth.substring(TOKEN_PREFIX.length());

        // 判断jwt是否合法
        Claims claims = jwtUtils.parseJWT(jwt);
        if (claims == null) {
            // 解析失败，jwt失效，直接放行，不记录用户信息，表示未登录
            filterChain.doFilter(request, response);
            return;
        }

        // 获取用户id
        Long id = claims.get(JWT_KEY_USER_ID, Long.class);

        // 获取用户信息并封装交给security
        UserDetails userDetails = loginUserDetailsService.loadUserById(id);
        log.info(userDetails.toString());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 放行
        filterChain.doFilter(request, response);
    }
}
