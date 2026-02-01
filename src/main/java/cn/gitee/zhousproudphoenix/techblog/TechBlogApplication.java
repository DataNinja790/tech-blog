package cn.gitee.zhousproudphoenix.techblog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;

@SpringBootApplication
public class TechBlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(TechBlogApplication.class, args);
    }

}
