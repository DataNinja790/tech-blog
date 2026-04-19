package cn.gitee.zhousproudphoenix.techblog.common.utils;

import cn.gitee.zhousproudphoenix.techblog.config.properties.CookieProperties;
import cn.gitee.zhousproudphoenix.techblog.config.properties.RefreshTokenProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
public class CookieUtils {
    /**
     * 获取指定名称的cookie
     * @param request
     * @param key
     * @return
     */
    public static String getCookie(HttpServletRequest request, String key) {
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(key)) {
                return cookie.getValue();
            }
        }
        return null;
    }

    /**
     * 设置cookie
     * @param response
     * @param key
     * @param value
     */
    public static void setCookie(HttpServletResponse response,
                                 String key,
                                 String value,
                                 CookieProperties cookieProperties,
                                 int maxAge) {
        ResponseCookie cookie = ResponseCookie.from(key, value)
                // 设置cookie的生效路径
                .path(cookieProperties.getPath())
                // 设置过期时间
                .maxAge(maxAge)
                // 设置是否允许js读取
                .httpOnly(cookieProperties.isHttpOnly())
                // 是否开启https传输
                .secure(cookieProperties.isSecure())
                // 防止CSRF
                .sameSite(cookieProperties.getSameSite())
                .build();
        response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
