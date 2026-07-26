package cn.gitee.zhousproudphoenix.techblog.verification.service;

import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.verification.dto.ChallengeDTO;
import cn.gitee.zhousproudphoenix.techblog.verification.vo.ChallengeVO;
import com.fasterxml.jackson.core.JsonProcessingException;

public interface PoWChallengeService {
    /**
     * 下发题目
     * @return 题目
     */
    ChallengeDTO generateChallenge() throws JsonProcessingException;

    /**
     * 校验题目是否在规定内回答正确
     * @param seed  题目
     * @return      是否达标
     */
    boolean validateSolution(String seed, int[] nonceX, int[] nonceY, Long tcpRtt) throws JsonProcessingException;
}
