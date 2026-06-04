package cn.gitee.zhousproudphoenix.techblog.verification.controller;

import cn.gitee.zhousproudphoenix.techblog.common.result.Result;
import cn.gitee.zhousproudphoenix.techblog.verification.dto.ChallengeDTO;
import cn.gitee.zhousproudphoenix.techblog.verification.service.PoWChallengeService;
import cn.gitee.zhousproudphoenix.techblog.verification.vo.ChallengeVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security/captcha")
@Slf4j
public class CaptchaController {
    @Autowired
    private PoWChallengeService poWChallengeService;

    /**
     * 下发题目
     * @return 题目
     */
    @GetMapping("/challenge")
    public Result<ChallengeVO> generateChallenge() throws JsonProcessingException {
        ChallengeDTO challengeDTO = poWChallengeService.generateChallenge();
        log.info("challengeDTO = {}", challengeDTO);
        return Result.success(new ChallengeVO(challengeDTO));
    }
}
