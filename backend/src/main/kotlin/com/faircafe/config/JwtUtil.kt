package com.faircafe.config

import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import javax.crypto.SecretKey
import java.util.*

@Component
class JwtUtil(
    @Value("\${app.jwt.secret}") private val jwtSecret: String,
    @Value("\${app.jwt.expiration-ms}") private val jwtExpirationMs: Long
) {
    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    }

    fun generateToken(userId: Long, username: String, role: String): String {
        val now = Date()
        return Jwts.builder()
            .subject(username)
            .claim("userId", userId)
            .claim("role", role)
            .issuedAt(now)
            .expiration(Date(now.time + jwtExpirationMs))
            .signWith(key)
            .compact()
    }

    fun extractUsername(token: String): String =
        parseClaims(token).subject

    fun extractUserId(token: String): Long =
        parseClaims(token).get("userId", Long::class.java)

    fun extractRole(token: String): String =
        parseClaims(token).get("role", String::class.java)

    fun validateToken(token: String): Boolean = try {
        parseClaims(token)
        true
    } catch (_: Exception) {
        false
    }

    private fun parseClaims(token: String): Claims =
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
}
