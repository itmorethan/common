package ru.ifmo.se.common.security

import org.aspectj.lang.JoinPoint
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import ru.ifmo.se.common.person.PersonRole

@Aspect
class SecurityAspect {
    @Pointcut(
        "@annotation(ru.ifmo.se.common.security.Authenticated) || " +
            "@within(ru.ifmo.se.common.security.Authenticated) || " +
            "@annotation(ru.ifmo.se.common.security.RequiresRole) || " +
            "@within(ru.ifmo.se.common.security.RequiresRole)",
    )
    fun securityScope() {}

    @Before("securityScope()")
    fun checkSecurity(joinPoint: JoinPoint) {
        val method = (joinPoint.signature as? MethodSignature)?.method ?: return
        val targetClass = joinPoint.target.javaClass

        val methodRole = AnnotatedElementUtils.findMergedAnnotation(method, RequiresRole::class.java)
        val classRole = AnnotatedElementUtils.findMergedAnnotation(targetClass, RequiresRole::class.java)
        if (methodRole != null || classRole != null) {
            verifyRole(
                buildSet {
                    methodRole?.let { addAll(it.value) }
                    classRole?.let { addAll(it.value) }
                },
            )
            return
        }

        val methodAuth = AnnotatedElementUtils.findMergedAnnotation(method, Authenticated::class.java)
        val classAuth = AnnotatedElementUtils.findMergedAnnotation(targetClass, Authenticated::class.java)
        if (methodAuth != null || classAuth != null) {
            verifyAuthenticated()
        }
    }

    private fun verifyAuthenticated(): Authentication {
        val auth = SecurityContextHolder.getContext().authentication
        if (auth == null || !auth.isAuthenticated || auth is AnonymousAuthenticationToken) {
            throw InsufficientAuthenticationException("Authentication is required to access this resource.")
        }
        return auth
    }

    private fun verifyRole(allowedRoles: Set<PersonRole>) {
        val auth = verifyAuthenticated()
        if (allowedRoles.isEmpty()) return

        val allowedAuthorities = allowedRoles.mapTo(HashSet()) { authorityOf(it) }
        if (auth.authorities.none { it.authority in allowedAuthorities }) {
            throw AccessDeniedException("Access is denied. User role does not have required permissions.")
        }
    }

    companion object {
        fun authorityOf(role: PersonRole): String = "ROLE_${role.name}"
    }
}
