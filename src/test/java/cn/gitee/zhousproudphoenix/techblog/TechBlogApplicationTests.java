package cn.gitee.zhousproudphoenix.techblog;

import cn.gitee.zhousproudphoenix.techblog.blog.service.TokenService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.green20220302.Client;
import com.aliyun.green20220302.models.TextModerationPlusRequest;
import com.aliyun.green20220302.models.TextModerationPlusResponse;
import com.aliyun.green20220302.models.TextModerationPlusResponseBody;
import com.aliyun.teaopenapi.models.Config;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TechBlogApplicationTests {
    @Autowired
    private TokenService tokenService;

    @Test
    void contextLoads() throws Exception {
        String refreshToken = tokenService.createRefreshToken(10L);
        System.out.println("refreshToken：" + refreshToken);
        String accessToken = tokenService.createAccessToken(10L);
        System.out.println("accessToken：" + accessToken);
        Long userId = tokenService.getUserIdByRefreshToken(refreshToken);
        Long userId1 = tokenService.getUserIdByAccessToken(accessToken);
        System.out.println("userId：" + userId);
        System.out.println("userId1：" + userId1);
    }
}
