package com.idrsys.ailis.bogateway

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.factory.PasswordEncoderFactories
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

class PasswordEncoderTest {
    @Test
    fun passwordEncoderTest() {
        val passwordEncoder = passwordEncoder()

        val rawPassword = "test1234";
        val encodedPassword = passwordEncoder.encode(rawPassword);

        println("${rawPassword} : ${encodedPassword}");
    }

    @Test
    fun passwordEncoderMatchedTest() {
        val passwordEncoder = passwordEncoder()
        val result = passwordEncoder.matches("test1234", "{bcrypt}\$2a\$10\$hgHWWdz.z/QMGAdFf6WgAOm3YYa5.O9G3MFEkxO3D5d11YM8CXtU.")

        assertThat(result).isTrue()
    }

    fun passwordEncoder(): PasswordEncoder {
        val encodingId = "bcrypt"
        val encoders = mapOf(
            encodingId to BCryptPasswordEncoder()
        )

        return DelegatingPasswordEncoder(encodingId, encoders)
    }
}
