package cn.gitee.zhousproudphoenix.techblog.common.exception;

public class LoginFailedException extends Exception {
    public LoginFailedException() {
    }
    public LoginFailedException(String message) {
        super(message);
    }
}
