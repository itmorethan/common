package ru.ifmo.se.common.security.jwt

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import ru.ifmo.se.common.person.PersonRole
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

class AccessTokenCodec(
    secret: String,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))

    fun issue(
        personId: UUID,
        email: String,
        role: PersonRole,
        issuedAt: Instant,
        expiresAt: Instant,
    ): String =
        Jwts
            .builder()
            .subject(personId.toString())
            .claim(EMAIL_CLAIM, email)
            .claim(ROLE_CLAIM, role.name)
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .signWith(key)
            .compact()

    fun parse(token: String): AccessToken? {
        val claims =
            try {
                Jwts
                    .parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .payload
            } catch (_: JwtException) {
                return null
            } catch (_: IllegalArgumentException) {
                return null
            }

        val personId = claims.subject?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: return null

        return AccessToken(
            personId = personId,
            email = claims.get(EMAIL_CLAIM, String::class.java),
            role = claims.get(ROLE_CLAIM, String::class.java)?.let { name -> PersonRole.entries.find { it.name == name } },
        )
    }

    private companion object {
        const val EMAIL_CLAIM = "email"
        const val ROLE_CLAIM = "role"
    }
}
