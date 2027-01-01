package com.example.nutridial.domain.usecase

/** Returns the username in the form it is stored and compared in, or null when it is invalid. */
class NormalizeUsername {
    operator fun invoke(input: String): String? =
        input.trim().takeIf(PATTERN::matches)?.map { it.lowercaseChar() }?.joinToString("")

    private companion object {
        val PATTERN = Regex("[A-Za-z0-9._]{3,30}")
    }
}

/** Length is the only rule; the upper bound just keeps hashing time predictable. */
class IsValidPassword {
    operator fun invoke(password: String): Boolean = password.length in 8..128
}
