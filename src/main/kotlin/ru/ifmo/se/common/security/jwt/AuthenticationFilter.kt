package ru.ifmo.se.common.security.jwt

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter
import ru.ifmo.se.common.security.SecurityAspect

class AuthenticationFilter(
    private val accessTokenCodec: AccessTokenCodec,
    private val personLoader: AuthenticatedPersonLoader,
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        if (SecurityContextHolder.getContext().authentication == null) {
            val person =
                AccessTokenResolver
                    .resolve(request)
                    ?.let(accessTokenCodec::parse)
                    ?.let(personLoader::load)
            if (person != null) {
                val authentication =
                    UsernamePasswordAuthenticationToken(
                        person.principal,
                        null,
                        listOf(SimpleGrantedAuthority(SecurityAspect.authorityOf(person.role))),
                    )
                authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
                SecurityContextHolder.getContext().authentication = authentication
            }
        }
        filterChain.doFilter(request, response)
    }
}
