package cn.gitee.zhousproudphoenix.techblog;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.common.utils.JwtUtils;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleEntity;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static cn.gitee.zhousproudphoenix.techblog.common.constant.LoginConstant.JWT_KEY_USER_ID;

@SpringBootTest
class TechBlogApplicationTests {


    @Test
    void contextLoads() {
        System.out.println(UUID.randomUUID().toString().replace("-",""));
    }


}
