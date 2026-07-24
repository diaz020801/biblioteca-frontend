package com.biblioteca.util

import java.security.MessageDigest

object Crypto {
    /** SHA-256 en hexadecimal, usado para las contraseñas locales. */
    fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
