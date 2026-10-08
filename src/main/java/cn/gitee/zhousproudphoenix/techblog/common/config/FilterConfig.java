package cn.gitee.zhousproudphoenix.techblog.common.config;

import cn.gitee.zhousproudphoenix.techblog.common.filter.ChallengeVerificationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    @Bean
    public FilterRegistrationBean<ChallengeVerificationFilter> challengeFilterRegistration(ChallengeVerificationFilter filter) {
        FilterRegistrationBean<ChallengeVerificationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
