package ru.ifmo.se.common.security.jwt

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "security.jwt")
data class AccessTokenProperties(
    val secret: String,
)
