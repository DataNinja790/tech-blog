package cn.gitee.zhousproudphoenix.techblog.common.exception;

import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.common.domain.security.LoginUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import java.net.SocketTimeoutException;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.CommonConstant.SYS_EXCEPTION_RETRY_TIP;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.*;

/**
 * 全局异常处理类
 * http状态码返回说明
 * 进入业务代码并且异常是我主动抛出的，统一返回200，如果是未知异常，统一返回500
 * 如果是未进入业务代码的请求，在controller层被拦截了的，如未登录，权限不足，参数错误，返回对应4开头状态码
 * 业务code则按需设置，只在返回200状态码时才设置自定义状态码，其余错误code统一和http状态码一致
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 权限不足时异常处理（403状态码）
     * @return
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public Result accessDeniedException(AccessDeniedException e) {
        // 获取当前登录的用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUserDetails loginUserDetails = (LoginUserDetails) authentication.getPrincipal();
        // 打日志
        log.error("权限不足异常，用户id: {}", loginUserDetails.getId());
        return Result.error(HttpStatus.FORBIDDEN.value(), PERMISSION_DENIED);
    }

    /**
     * 登录失败异常处理（401状态码）
     * @return
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(BadCredentialsException.class)
    public Result badCredentialsException(BadCredentialsException e) {
        log.error("登录失败异常：{}", e.getMessage());
        return Result.error(HttpStatus.UNAUTHORIZED.value(), LOGIN_ERROR);
    }

    /**
     * 未登录或登录失效异常处理（401状态码）
     * @return
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public Result authenticationCredentialsNotFoundException(AuthenticationCredentialsNotFoundException e) {
        log.error("访问需登录资源但未登录异常：{}", e.getMessage());
        return Result.error(HttpStatus.UNAUTHORIZED.value(), USER_NOT_LOGIN);
    }

    @ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
    @ExceptionHandler(ResourceAccessException.class)
    public Result<?> handleResourceAccessException(ResourceAccessException e) {
        if (e.getCause() instanceof SocketTimeoutException) {
            return Result.error(HttpStatus.GATEWAY_TIMEOUT.value(), "登录服务暂时无法连接（超时），请稍后再试！");
        }
        return Result.error(HttpStatus.GATEWAY_TIMEOUT.value(), "网络请求异常：" + e.getMessage());
    }

    /**
     * 捕获业务异常（200状态码）
     * @param e
     * @return
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(BusinessException.class)
    public Result businessException(BusinessException e) {
        log.error("业务异常：{}", e.getMessage());
        // 409状态码，表示前端的数据已存在，冲突
        return Result.error(HttpStatus.CONFLICT.value(), e.getMessage());
    }

    /**
     * 捕获未知的异常（500状态码）
     * @param e
     * @return
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Result exception(Exception e) {
        log.error("未知异常：{}", e.getMessage(), e);
        return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), SYS_EXCEPTION_RETRY_TIP);
    }

}
