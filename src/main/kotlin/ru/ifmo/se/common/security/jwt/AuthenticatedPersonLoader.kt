package ru.ifmo.se.common.security.jwt

import ru.ifmo.se.common.person.PersonRole

fun interface AuthenticatedPersonLoader {
    fun load(token: AccessToken): AuthenticatedPerson?
}

data class AuthenticatedPerson(
    val principal: Any,
    val role: PersonRole,
)
