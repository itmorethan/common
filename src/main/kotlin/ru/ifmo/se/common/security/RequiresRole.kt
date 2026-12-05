package ru.ifmo.se.common.security

import ru.ifmo.se.common.person.PersonRole

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresRole(
    vararg val value: PersonRole,
)
