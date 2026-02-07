package cn.gitee.zhousproudphoenix.techblog.common.exception;

import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.ResultCodeConstant.ERROR;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.ResultCodeConstant.UNAUTHORIZED;

/**
 * 全局异常处理类
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获登录失败异常
     * @param e
     * @return
     */
    @ExceptionHandler(LoginFailedException.class)
    public Result loginFailedException(LoginFailedException e) {
        return Result.error(UNAUTHORIZED, e.getMessage());
    }

    /**
     * 捕获业务异常
     * @param e
     * @return
     */
    @ExceptionHandler(BusinessException.class)
    public Result businessException(BusinessException e) {
        return Result.error(ERROR, e.getMessage());
    }


}
