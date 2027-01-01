package com.example.nutridial.data

import com.example.nutridial.data.local.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    private val hasher = PasswordHasher(iterations = 1_000)

    @Test
    fun onlyTheSamePasswordMatches() {
        val stored = hasher.hash("rahasia 1")
        assertTrue(hasher.matches("rahasia 1", stored))
        assertFalse(hasher.matches("Rahasia 1", stored))
        // Accounts made before the iteration count is raised must keep working.
        assertTrue(PasswordHasher(iterations = 2_000).matches("rahasia 1", stored))
    }

    @Test
    fun samePasswordGetsADifferentHashEachTime() {
        val first = hasher.hash("rahasia 1")
        val second = hasher.hash("rahasia 1")
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
    }
}
