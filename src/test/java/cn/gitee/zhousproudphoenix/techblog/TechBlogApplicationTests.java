package cn.gitee.zhousproudphoenix.techblog;

import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.config.properties.RefreshTokenProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TechBlogApplicationTests {
    @Autowired
    private RefreshTokenProperties refreshTokenProperties;

    @Test
    void contextLoads() {
        String accessToken = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwiZXhwIjoxNzc0NTQzODE0fQ.ZSN3iMoZojieWZeM5ld_EU-zzRQYRYA17kG9U9kbGPk";
        System.out.println(JwtUtils.parseJWT(accessToken, refreshTokenProperties.getSecret()));
    }


}
