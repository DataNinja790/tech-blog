package cn.gitee.zhousproudphoenix.techblog.common.constant;

public final class LoginConstant {
    private LoginConstant() {}
    public static final String LOGIN_ERROR = "登录失败，用户或密码错误";
    public static final String USER_NOT_LOGIN = "未登录，请先登录";
    public static final String PERMISSION_DENIED = "权限不足，无法访问";
    public static final String LOGIN_EXPIRED = "登录已过期，请重新登录";
    public static final Integer LOGIN_TYPE_QQ = 1;
    public static final Integer LOGIN_TYPE_GITEE = 2;
    public static final Integer LOGIN_TYPE_GITHUB = 3;
    public static final String JWT_KEY_USER_ID = "id";                      // jwt令牌中用户id的key
    public static final String ROLE_PREFIX = "ROLE_";                       // security用户权限前缀
    public static final String ACCESS_TOKEN_KEY = "Authorization";          // 前端请求中存放accessToken的key
    public static final String TOKEN_PREFIX = "Bearer ";                    // 前端请求中accessToken前缀
    public static final String ROLE_ADMIN = "ADMIN";                        // 管理员用户
    public static final String ROLE_USER = "USER";                          // 普通用户
    public static final String REFRESH_TOKEN_KEY = "refresh_token";         // cookie中刷新令牌的key名称
}
