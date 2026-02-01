package cn.gitee.zhousproudphoenix.techblog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许你的前端域名访问
        config.addAllowedOrigin("http://localhost:5173");
        // 允许携带所有请求头（包括 Token）
        config.addAllowedHeader("*");
        // 允许所有请求方法（包括 OPTIONS）
        config.addAllowedMethod("*");
        // 允许跨域携带 Cookie（登录场景需要）
        config.setAllowCredentials(true);
        // 预检请求的缓存时间，避免频繁发送 OPTIONS
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有接口生效
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}