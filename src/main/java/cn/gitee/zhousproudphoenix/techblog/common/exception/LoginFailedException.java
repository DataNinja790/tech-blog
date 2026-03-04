package cn.gitee.zhousproudphoenix.techblog.common.exception;

/**
 * 登录异常
 */
public class LoginFailedException extends RuntimeException {
    public LoginFailedException(String message) {
        super(message);
    }
}
