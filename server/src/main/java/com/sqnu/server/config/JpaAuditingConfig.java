package com.sqnu.server.config;

import com.sqnu.server.security.CustomUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA 审计配置
 * <p>自动填充创建人/修改人字段（@CreatedBy, @LastModifiedBy）</p>
 *
 * @author 商丘市智能农田管理系统
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {

    /**
     * 提供当前登录用户ID给JPA审计
     * <p>从SecurityContext中获取当前用户信息</p>
     */
    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }
            // 匿名用户或未登录
            if ("anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.empty();
            }
            try {
                CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                return Optional.ofNullable(userDetails.getId());
            } catch (Exception e) {
                return Optional.empty();
            }
        };
    }
}
