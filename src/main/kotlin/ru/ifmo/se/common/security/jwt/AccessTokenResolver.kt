package ru.ifmo.se.common.security.jwt

import jakarta.servlet.http.HttpServletRequest

object AccessTokenResolver {
    const val ACCESS_TOKEN_COOKIE = "accessToken"

    fun resolve(request: HttpServletRequest): String? = request.cookies?.firstOrNull { it.name == ACCESS_TOKEN_COOKIE }?.value
}
