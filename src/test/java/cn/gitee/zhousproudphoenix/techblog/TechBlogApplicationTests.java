package cn.gitee.zhousproudphoenix.techblog;

import cn.gitee.zhousproudphoenix.techblog.blog.dto.AdminLoginDTO;
import cn.gitee.zhousproudphoenix.techblog.blog.service.UserService;
import cn.gitee.zhousproudphoenix.techblog.domain.entity.ArticleEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TechBlogApplicationTests {

    @Test
    void contextLoads() {
        ArticleEntity articleEntity = new ArticleEntity();
        articleEntity.setContent("<pre class=\"ql-syntax\" spellcheck=\"false\">int main() {\n" +
                "  return 0;\n" +
                "}\n" +
                "</pre><p>上述代码是一段简单的C语音代码</p>");
        String test = articleEntity.generateSummary(100);
        System.out.println(test);
    }

}
