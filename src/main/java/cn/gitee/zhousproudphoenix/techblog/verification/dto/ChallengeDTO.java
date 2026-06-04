package cn.gitee.zhousproudphoenix.techblog.verification.dto;

import lombok.Data;

@Data
public class ChallengeDTO {
    private String seed;
    private Integer difficulty;
    private Long startTime;

    public ChallengeDTO() {}
}
