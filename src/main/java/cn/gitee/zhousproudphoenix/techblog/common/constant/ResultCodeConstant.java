package cn.gitee.zhousproudphoenix.techblog.common.constant;

public final class ResultCodeConstant {
    private ResultCodeConstant() {}
    public static final Integer SUCCESS = 200;      // 成功
    public static final Integer BAD_REQUEST = 400;  // 前端请求有问题
    public static final Integer UNAUTHORIZED = 401; // 登录失败或过期
    public static final Integer FORBIDDEN = 403;    // 权限不足
    public static final Integer ERROR = 500;        // 系统异常
}
