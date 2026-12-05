package ru.ifmo.se.common.security

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnClass(
    name = [
        "org.springframework.security.core.context.SecurityContextHolder",
        "org.aspectj.lang.annotation.Aspect",
    ],
)
class SecurityAspectAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun securityAspect(): SecurityAspect = SecurityAspect()
}
