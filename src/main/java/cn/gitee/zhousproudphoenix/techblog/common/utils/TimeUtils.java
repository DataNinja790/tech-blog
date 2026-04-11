package cn.gitee.zhousproudphoenix.techblog.common.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 生成yyyyMMddHHmmss格式的当前时间的字符串
 */
public class TimeUtils {
    public static String formatNow() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return sdf.format(new Date());
    }

}
