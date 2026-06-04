package cn.gitee.zhousproudphoenix.techblog;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TechBlogApplicationTests {
    @Test
    void contextLoads() throws Exception {
        Long startTime = System.currentTimeMillis();
        // 入参数据
        int nonceX = 161;
        int nonceY = 175;
        String seed = "55ad92fa4a60480d8a085b1201f663d5";
        int difficulty = 16;

        // 基础数据
        long t = 0xFFFFFFFFL;
        long FNV_offset_basis = Integer.parseUnsignedInt("2166136261") & t;
        int FNV_prime = Integer.parseUnsignedInt("16777619");

        // 将seed字符串转换成数字
        long seedNumeric = FNV_offset_basis;
        for (int i = 0; i < seed.length(); i++) {
            seedNumeric ^= seed.charAt(i);
            seedNumeric = seedNumeric * FNV_prime & t;
        }

        // 开始哈希
        long hash = FNV_offset_basis;
        System.out.println("初始哈希：" + hash);
        hash = (hash ^ seedNumeric) * FNV_prime & t;
        hash = (hash ^ nonceX) * FNV_prime & t;
        hash = (hash ^ nonceY) * FNV_prime & t;
        for (int i = 0; i < 10000; i++) {
            hash = (hash ^ i) * FNV_prime & t;
        }

        // 验证结果
        int mask = (1 << difficulty) - 1;
        boolean isPass = (hash & mask) == 0;
        System.out.println("时间：" + (System.currentTimeMillis() - startTime));
        System.out.println("isPass:" + isPass);
    }
}
