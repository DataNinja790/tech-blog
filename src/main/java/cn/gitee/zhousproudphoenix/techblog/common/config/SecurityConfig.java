package cn.gitee.zhousproudphoenix.techblog.common.config;

import cn.gitee.zhousproudphoenix.techblog.common.filter.ChallengeVerificationFilter;
import cn.gitee.zhousproudphoenix.techblog.common.filter.TokenAuthenticationFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
public class SecurityConfig {
    @Autowired
    private TokenAuthenticationFilter tokenAuthenticationFilter;

    @Autowired
    private ChallengeVerificationFilter challengeVerificationFilter;

    /**
     * 核心配置
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用默认的 HTTP Basic 认证
                .httpBasic(AbstractHttpConfigurer::disable)
                // 禁用 CSRF（前后端分离项目必须）
                .csrf(AbstractHttpConfigurer::disable)
                // 禁用禁用匿名访问
                .anonymous(AbstractHttpConfigurer::disable)
                // 放行所有请求
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // 添加Pow验证过滤器
                .addFilterBefore(challengeVerificationFilter, UsernamePasswordAuthenticationFilter.class)
                // 添加token过滤器
                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * 配置security的密码编码器
     * @return
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 暴露 AuthenticationManagerBean
     * @param configuration
     * @return
     * @throws Exception
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
