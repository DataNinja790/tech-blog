package cn.gitee.zhousproudphoenix.techblog.common.utils;

import java.time.LocalDate;
import java.util.UUID;
import static cn.gitee.zhousproudphoenix.techblog.common.constant.UploadConstant.PATH_SEPARATOR;

public class FileNamingUtils {

    /**
     * 生成OSS文件存储的文件名
     * @return
     */
    public static String generateUniqueFileName() {
        LocalDate nowData = LocalDate.now();
        return nowData.getYear() + PATH_SEPARATOR +
                nowData.getMonthValue() + PATH_SEPARATOR +
                nowData.getDayOfMonth() + PATH_SEPARATOR +
                UUID.randomUUID().toString().replace("-", "");
    }

}
