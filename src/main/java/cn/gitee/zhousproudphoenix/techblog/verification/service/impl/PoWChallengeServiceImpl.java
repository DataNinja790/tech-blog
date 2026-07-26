package cn.gitee.zhousproudphoenix.techblog.verification.service.impl;

import cn.gitee.zhousproudphoenix.techblog.common.config.properties.ChallengeProperties;
import cn.gitee.zhousproudphoenix.techblog.verification.dto.ChallengeDTO;
import cn.gitee.zhousproudphoenix.techblog.verification.service.PoWChallengeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class PoWChallengeServiceImpl implements PoWChallengeService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ChallengeProperties challengeProperties;

    /**
     * 下发题目
     * @return 题目
     */
    @Override
    public ChallengeDTO generateChallenge() throws JsonProcessingException {
        // 生成题目（uuid）
        String uuid = UUID.randomUUID().toString();
        String seed = uuid.replace("-", "");
        // 设置题目的生成时间，难度
        ChallengeDTO challengeDTO = new ChallengeDTO();
        challengeDTO.setSeed(seed);
        challengeDTO.setDifficulty(challengeProperties.getDifficulty());
        challengeDTO.setStartTime(System.currentTimeMillis());
        challengeDTO.setCount(challengeProperties.getCount());
        // 将题目序列化为json并存入redis
        ObjectMapper mapper = new ObjectMapper();
        stringRedisTemplate.opsForValue().set(
                challengeProperties.getPrefix() + seed,
                mapper.writeValueAsString(challengeDTO),
                challengeProperties.getRedisTimeout(),
                TimeUnit.MILLISECONDS);
        return challengeDTO;
    }

    /**
     * 校验题目是否在规定内回答正确
     * @param seed  题目
     * @return      是否达标
     */
    @Override
    public boolean validateSolution(String seed, int[] nonceX, int[] nonceY, Long tcpRtt) throws JsonProcessingException {
        // 获取保存的题目信息
        String challengeJson = stringRedisTemplate.opsForValue().get(challengeProperties.getPrefix() + seed);
        // 如果没有获取到说明这个题目是伪造的，直接拦截
        if (challengeJson == null) {
            return false;
        }
        // 删除redis中的题目，防止重放
        stringRedisTemplate.delete(challengeProperties.getPrefix() + seed);
        // 还原回ChallengeDTO对象
        ObjectMapper mapper = new ObjectMapper();
        ChallengeDTO challengeDTO = mapper.readValue(challengeJson, ChallengeDTO.class);
        log.info("计算时间：{}", System.currentTimeMillis() - challengeDTO.getStartTime() - tcpRtt);
        // 判断是否超时
        if (System.currentTimeMillis() - challengeDTO.getStartTime() - tcpRtt > challengeProperties.getValidTime()) {
            return false;
        }
        if (nonceX.length != challengeProperties.getCount() || nonceX.length != nonceY.length) {
            return false;
        }
        // 校验答案是否正确
        for (int i = 0; i < nonceX.length; i++) {
            if (!checkSolution(challengeDTO.getSeed(), nonceX[i], nonceY[i], challengeDTO.getDifficulty())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断答案是否正确
     * @param seed          题目
     * @param nonceX        答案x
     * @param nonceY        答案y
     * @param difficulty    难度
     * @return              是否正确
     */
    public boolean checkSolution(String seed, int nonceX, int nonceY, int difficulty) {
        // 基础数据
        long UNSIGNED_INT_MASK = 0xFFFFFFFFL;
        long FNV_OFFSET_BASIS = Integer.parseUnsignedInt("2166136261") & UNSIGNED_INT_MASK;
        int FNV_PRIME = Integer.parseUnsignedInt("16777619");
        // 将seed字符串转换成数字
        long seedNumeric = FNV_OFFSET_BASIS;
        for (int i = 0; i < seed.length(); i++) {
            seedNumeric ^= seed.charAt(i);
            seedNumeric = seedNumeric * FNV_PRIME & UNSIGNED_INT_MASK;
        }
        // 开始哈希
        long hash = FNV_OFFSET_BASIS;
        hash = (hash ^ seedNumeric) * FNV_PRIME & UNSIGNED_INT_MASK;
        hash = (hash ^ nonceX) * FNV_PRIME & UNSIGNED_INT_MASK;
        hash = (hash ^ nonceY) * FNV_PRIME & UNSIGNED_INT_MASK;
        for (int i = 0; i < 10000; i++) {
            hash = (hash ^ i) * FNV_PRIME & UNSIGNED_INT_MASK;
        }
        // 验证结果
        int mask = (1 << difficulty) - 1;
        return (hash & mask) == 0;
    }
}
