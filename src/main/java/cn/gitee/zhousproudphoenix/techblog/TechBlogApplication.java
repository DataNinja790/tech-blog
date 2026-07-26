package cn.gitee.zhousproudphoenix.techblog;

import cn.xuyanwu.spring.file.storage.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableFileStorage
@SpringBootApplication
public class TechBlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(TechBlogApplication.class, args);
    }

}
