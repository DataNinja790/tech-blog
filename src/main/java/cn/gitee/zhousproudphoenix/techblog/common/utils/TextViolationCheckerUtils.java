package cn.gitee.zhousproudphoenix.techblog.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.green20220302.Client;
import com.aliyun.green20220302.models.TextModerationPlusRequest;
import com.aliyun.green20220302.models.TextModerationPlusResponse;
import com.aliyun.green20220302.models.TextModerationPlusResponseBody;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TextViolationCheckerUtils {
    @Value("${spring.file-storage.aliyun-oss[0].access-key}")
    private String accessKey;

    @Value("${spring.file-storage.aliyun-oss[0].secret-key}")
    private String accessKeySecret;

    private static String accessKeyStatic;
    private static String accessKeySecretStatic;

    public void init() {
        accessKeyStatic = accessKey;
        accessKeySecretStatic = accessKeySecret;
    }

    // 检测是否违规
    public static boolean isViolated(String text) {
        log.error(text);
        Config config = new Config();
        config.setAccessKeyId(accessKeyStatic);
        config.setAccessKeySecret(accessKeySecretStatic);
        //接入区域和地址请根据实际情况修改
        config.setRegionId("cn-shanghai");
        config.setEndpoint("green-cip.cn-shanghai.aliyuncs.com");
        //读取时超时时间，单位毫秒（ms）。
        config.setReadTimeout(6000);
        //连接时超时时间，单位毫秒（ms）。
        config.setConnectTimeout(3000);
        Client client = null;
        try {
            client = new Client(config);
        } catch(Exception e) {
            log.error(e.getMessage());
        }

        JSONObject serviceParameters = new JSONObject();
        serviceParameters.put("content", text);

        TextModerationPlusRequest textModerationPlusRequest = new TextModerationPlusRequest();
        // 检测类型
        textModerationPlusRequest.setService("comment_detection_pro");
        textModerationPlusRequest.setServiceParameters(serviceParameters.toJSONString());

        try {
            TextModerationPlusResponse response = null;
            if (client != null) {
                response = client.textModerationPlus(textModerationPlusRequest);
            }
            if (response != null && response.getStatusCode() == 200) {
                TextModerationPlusResponseBody result = response.getBody();
                System.out.println(JSON.toJSONString(result));
                System.out.println("requestId = " + result.getRequestId());
                System.out.println("code = " + result.getCode());
                System.out.println("msg = " + result.getMessage());
                Integer code = result.getCode();
                if (200 == code) {
                    TextModerationPlusResponseBody.TextModerationPlusResponseBodyData data = result.getData();
                    // 1. 如果 riskLevel 是 high 或 risk，直接判定违规
                    if ("high".equalsIgnoreCase(data.riskLevel) || "risk".equalsIgnoreCase(data.riskLevel)) {
                        return true;
                    }

                    // 2. 如果 riskLevel 是 suspicious，检查置信度
                    if ("suspicious".equalsIgnoreCase(data.riskLevel)) {
                        for (TextModerationPlusResponseBody.TextModerationPlusResponseBodyDataResult item : data.getResult()) {
                            if (item.getConfidence() >= 60) { // 置信度 ≥ 90% 视为违规
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return false;
    }
}
