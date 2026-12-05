package ru.ifmo.se.common.security.jwt

import ru.ifmo.se.common.person.PersonRole
import java.util.UUID

data class AccessToken(
    val personId: UUID,
    val email: String?,
    val role: PersonRole?,
)
