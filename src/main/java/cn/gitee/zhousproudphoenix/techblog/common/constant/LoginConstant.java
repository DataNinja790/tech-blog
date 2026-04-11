package cn.gitee.zhousproudphoenix.techblog.common.constant;

public final class LoginConstant {
    private LoginConstant() {}

    public static final String LOGIN_ERROR = "登录失败，用户或密码错误";
    public static final String USER_NOT_LOGIN = "未登录，请先登录";
    public static final String PERMISSION_DENIED = "权限不足，无法访问";
    public static final String LOGIN_EXPIRED = "登录已过期，请重新登录";
    public static final Integer LOGIN_TYPE_QQ = 1;
    public static final Integer LOGIN_TYPE_GITEE = 2;
    public static final String JWT_KEY_USER_ID = "id";
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String ACCESS_TOKEN_KEY = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";
    public static final String REFRESH_TOKEN_KEY = "refresh_token";

}
