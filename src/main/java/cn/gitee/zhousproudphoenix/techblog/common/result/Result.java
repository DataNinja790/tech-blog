package cn.gitee.zhousproudphoenix.techblog.common.result;

import lombok.Data;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.ResultCodeConstant.SUCCESS;

@Data
public class Result<T> {
    // 状态码
    private Integer code;
    // 提示信息
    private String msg;
    // 返回的数据
    private T data;

    private Result() {}

    public static <T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.code = SUCCESS;
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.code = SUCCESS;
        result.data = data;
        return result;
    }

    public static Result error(Integer code, String msg) {
        Result result = new Result();
        result.code = code;
        result.msg = msg;
        return result;
    }

    public static Result error(Integer code) {
        Result result = new Result();
        result.code = code;
        return result;
    }


}
