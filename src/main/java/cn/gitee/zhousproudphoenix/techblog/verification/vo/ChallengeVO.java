package cn.gitee.zhousproudphoenix.techblog.verification.vo;

import cn.gitee.zhousproudphoenix.techblog.verification.dto.ChallengeDTO;
import lombok.Data;

@Data
public class ChallengeVO {
    private String seed;
    private Integer difficulty;

    public ChallengeVO(ChallengeDTO challengeDTO) {
        this.seed = challengeDTO.getSeed();
        this.difficulty = challengeDTO.getDifficulty();
    }
    public ChallengeVO() {}
}
