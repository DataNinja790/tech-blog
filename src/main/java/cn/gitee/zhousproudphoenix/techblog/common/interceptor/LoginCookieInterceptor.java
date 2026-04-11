package cn.gitee.zhousproudphoenix.techblog.common.interceptor;

import cn.gitee.zhousproudphoenix.techblog.blog.vo.UserVO;
import cn.gitee.zhousproudphoenix.techblog.common.constant.CommonConstant;
import cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant;
import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.utils.CookieUtils;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.config.properties.AccessTokenProperties;
import cn.gitee.zhousproudphoenix.techblog.config.properties.CookieProperties;
import cn.gitee.zhousproudphoenix.techblog.config.properties.RefreshTokenProperties;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.StreamingHttpOutputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 拦截login响应，添加cookie
 */
@Slf4j
@ControllerAdvice
public class LoginCookieInterceptor implements ResponseBodyAdvice<Object> {
    @Autowired
    private RefreshTokenProperties refreshTokenProperties;

    @Autowired
    private AccessTokenProperties accessTokenProperties;

    @Autowired
    private CookieProperties cookieProperties;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    /**
     * 拦截所有登录接口，放置刷新token
     * @param body
     * @param returnType
     * @param selectedContentType
     * @param selectedConverterType
     * @param request
     * @param response
     * @return
     */
    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        // 获取响应url
        String path = request.getURI().getPath();
        // 判断是否是/login开头的响应
        if (!path.startsWith("/api/login")) {
            return body;
        }
        log.info("放置refreshToken");

        // 强转为Result<UserVO>，获取其中的accessToken
        Result<UserVO> user = null;
        if (body instanceof Result) {
            user = (Result) body;
            // 判断是不是登录接口，而不是跳转接口
            if (user.getData() instanceof UserVO) {
                user = (Result<UserVO>) body;
            }
            else {
                log.info("不是登录接口");
                return body;
            }
        }
        else {
            return body;
        }
        String accessToken = user.getData().getAccessToken();

        // 解析accessToken，获取用户id
        Claims claims = JwtUtils.parseJWT(accessToken, accessTokenProperties.getSecret());
        Long id = claims.get(LoginConstant.JWT_KEY_USER_ID, Long.class);
        log.info("放置refreshToken用户id：{}", id);

        // 生成refreshToken
        Map<String, Object> map = new HashMap<>();
        map.put(LoginConstant.JWT_KEY_USER_ID, id);
        String refreshToken = JwtUtils.generateJwt(map,
                refreshTokenProperties.getSecret(),
                refreshTokenProperties.getExpire());

        // 判断类型是否是ServletServerHttpResponse对象
        if (response instanceof ServletServerHttpResponse servletResponse) {
            // 调用 getServletResponse() 获取原生对象
            HttpServletResponse httpServletResponse = servletResponse.getServletResponse();
            // 放置refreshToken到cookie
            CookieUtils.setCookie(httpServletResponse,
                    LoginConstant.REFRESH_TOKEN_KEY,
                    refreshToken,
                    cookieProperties);
            log.info("放置成功：{}", response.toString());
        }
        return body;
    }
}
