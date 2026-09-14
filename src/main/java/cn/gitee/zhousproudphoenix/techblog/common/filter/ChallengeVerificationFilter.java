package cn.gitee.zhousproudphoenix.techblog.common.filter;

import cn.gitee.zhousproudphoenix.techblog.verification.dto.ChallengeDTO;
import cn.gitee.zhousproudphoenix.techblog.verification.service.PoWChallengeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Enumeration;

@Slf4j
//@Component
public class ChallengeVerificationFilter extends OncePerRequestFilter {
//    @Autowired
//    private PoWChallengeService poWChallengeService;
//
//    @Autowired
//    private StringRedisTemplate stringRedisTemplate;

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
                                    @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) throws ServletException, IOException {
//        log.info("url: {}", request.getRequestURI());
//        // 判断是不是获取题目的接口，如果是则直接放行
//        if (request.getRequestURI().startsWith("/api/security/captcha")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//        String seed = request.getHeader("x-seed");
//        int[] nonceX = Arrays.stream(request.getHeader("x-nonce-x").split(","))
//                .mapToInt(Integer::parseInt)
//                .toArray();
//        int[] nonceY = Arrays.stream(request.getHeader("x-nonce-y").split(","))
//                .mapToInt(Integer::parseInt)
//                .toArray();
//        // 这个是微妙，所以要除1000转换成毫秒
//        Long tcpRtt = Long.parseLong(request.getHeader("x-tcpinfo-rtt")) / 1000L;
//        // 获取保存的题目信息
//        String challengeJson = stringRedisTemplate.opsForValue().get("blog:challenge:" + seed);
//        if (challengeJson != null) {
//            ObjectMapper mapper = new ObjectMapper();
//            ChallengeDTO challengeDTO = mapper.readValue(challengeJson, ChallengeDTO.class);
//            log.info("来回时间差：{}", System.currentTimeMillis() - challengeDTO.getStartTime());
//            log.info("seed: {}, nonceX: {}, nonceY: {}, tcpRtt: {}", seed, nonceX, nonceY, tcpRtt);
//        }
//        if (!poWChallengeService.validateSolution(seed, nonceX, nonceY, tcpRtt)) {
//            log.error("题目回答错误或超时");
//            throw new AccessDeniedException("无权限访问");
//        }
//        filterChain.doFilter(request, response);
    }
}
