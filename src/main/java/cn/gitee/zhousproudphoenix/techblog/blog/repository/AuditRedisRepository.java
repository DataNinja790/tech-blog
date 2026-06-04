package cn.gitee.zhousproudphoenix.techblog.blog.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class AuditRedisRepository {
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final RedisScript<Long> CHECK_LIMIT_SCRIPT;

    static {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        // 设置加载的Lua脚本
        script.setLocation(new ClassPathResource("scripts/check_and_incr_audit.lua"));
        // 设置返回类型
        script.setResultType(Long.class);
        CHECK_LIMIT_SCRIPT = script;
    }

    /**
     * 判断当天阿里云的评论内容审核是否超出限制，如果没有就加1
     * @param key               键名
     * @param limit             审核上限
     * @param expireSeconds     过期时间
     * @return                  是否达到上限，到达了返回true，没有返回false
     */
    public boolean checkAndIncrAuditCount(String key, int limit, long expireSeconds) {
        // 如果超出了返回1，没有超出返回0
        Long result = redisTemplate.execute(
                CHECK_LIMIT_SCRIPT,
                Collections.singletonList(key),
                String.valueOf(limit),
                String.valueOf(expireSeconds)
        );
        return result == 1;
    }
}
