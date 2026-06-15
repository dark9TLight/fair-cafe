package com.faircafe.config

import com.faircafe.repository.UserRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        val users = userRepository.findAll()
        users.forEach { user ->
            val rawPassword = when (user.username) {
                "admin" -> "admin123"
                "cashier1" -> "cashier123"
                "cashier2" -> "cashier123"
                "barista1" -> "barista123"
                "manager" -> "manager123"
                else -> return@forEach
            }
            if (!passwordEncoder.matches(rawPassword, user.passwordHash)) {
                user.passwordHash = passwordEncoder.encode(rawPassword)
                userRepository.save(user)
            }
        }
    }
}
