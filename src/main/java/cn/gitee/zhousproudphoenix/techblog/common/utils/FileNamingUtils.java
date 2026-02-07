package cn.gitee.zhousproudphoenix.techblog.common.utils;

import java.time.LocalDate;
import java.util.UUID;

public class FileNamingUtils {

    /**
     * 生成OSS文件存储的文件名
     * @return
     */
    public static String generateUniqueFileName() {
        LocalDate nowData = LocalDate.now();
        return nowData.getYear() + "/" +
                nowData.getMonthValue() + "/" +
                nowData.getDayOfMonth() + '/' +
                UUID.randomUUID().toString().replace("-", "");
    }

}
