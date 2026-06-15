package com.faircafe.service

import com.faircafe.config.JwtUtil
import com.faircafe.dto.LoginRequest
import com.faircafe.dto.LoginResponse
import com.faircafe.exception.UnauthorizedException
import com.faircafe.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {
    fun login(request: LoginRequest): LoginResponse {
        val user = userRepository.findByUsername(request.username)
            .orElseThrow { UnauthorizedException("Invalid username or password") }

        if (!user.isActive) {
            throw UnauthorizedException("Account is disabled")
        }

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw UnauthorizedException("Invalid username or password")
        }

        val token = jwtUtil.generateToken(user.id!!, user.username, user.role.name)

        return LoginResponse(
            token = token,
            userId = user.id!!,
            username = user.username,
            fullName = user.fullName,
            role = user.role.name
        )
    }
}
