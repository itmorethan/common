package ru.ifmo.se.common.security.jwt

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnClass(name = ["io.jsonwebtoken.Jwts"])
@ConditionalOnProperty(prefix = "security.jwt", name = ["secret"])
@EnableConfigurationProperties(AccessTokenProperties::class)
class AccessTokenAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun accessTokenCodec(properties: AccessTokenProperties): AccessTokenCodec = AccessTokenCodec(properties.secret)

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(AuthenticatedPersonLoader::class)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = ["org.springframework.security.web.SecurityFilterChain"])
    fun jwtAuthenticationFilter(
        accessTokenCodec: AccessTokenCodec,
        personLoader: AuthenticatedPersonLoader,
    ): AuthenticationFilter = AuthenticationFilter(accessTokenCodec, personLoader)
}
