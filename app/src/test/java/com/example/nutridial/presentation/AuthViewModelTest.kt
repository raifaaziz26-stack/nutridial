package com.example.nutridial.presentation

import com.example.nutridial.domain.model.Account
import com.example.nutridial.domain.repository.AccountRepository
import com.example.nutridial.presentation.auth.AuthFailure
import com.example.nutridial.presentation.auth.AuthField
import com.example.nutridial.presentation.auth.AuthUiState
import com.example.nutridial.presentation.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private class FakeAccounts : AccountRepository {
        val passwords = mutableMapOf<String, String>()
        override val current = MutableStateFlow<Account?>(null)

        override suspend fun register(name: String, username: String, password: String): Boolean {
            if (username in passwords) return false
            passwords[username] = password
            return signIn(username, password)
        }

        override suspend fun signIn(username: String, password: String): Boolean {
            if (passwords[username] != password) return false
            current.value = Account(1, username, hasFinishedSetup = false)
            return true
        }

        override suspend fun finishSetup() = error("unused")
        override suspend fun signOut() = error("unused")
    }

    private val accounts = FakeAccounts()
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = AuthViewModel(accounts)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun enter(vararg values: Pair<AuthField, String>) =
        values.forEach { (field, value) -> viewModel.onValueChange(field, value) }

    @Test
    fun registeringSignsInAndForgetsThePassword() {
        viewModel.showRegister(true)
        enter(
            AuthField.NAME to "Ani",
            AuthField.USERNAME to " Ani.S ",
            AuthField.PASSWORD to "rahasia 1",
            AuthField.CONFIRMATION to "rahasia 1"
        )
        viewModel.submit()
        assertEquals("ani.s", accounts.current.value?.username)
        assertEquals(AuthUiState(), viewModel.uiState.value)
    }

    @Test
    fun invalidRegistrationIsMarked() {
        viewModel.showRegister(true)
        enter(
            AuthField.USERNAME to "a b",
            AuthField.PASSWORD to "pendek",
            AuthField.CONFIRMATION to "beda"
        )
        viewModel.submit()
        assertEquals(AuthField.entries.toSet(), viewModel.uiState.value.invalidFields)
        assertNull(accounts.current.value)
    }

    @Test
    fun takenUsernameIsReported() {
        accounts.passwords["ani"] = "kata sandi lama"
        viewModel.showRegister(true)
        enter(
            AuthField.NAME to "Ani",
            AuthField.USERNAME to "ANI",
            AuthField.PASSWORD to "rahasia 1",
            AuthField.CONFIRMATION to "rahasia 1"
        )
        viewModel.submit()
        assertEquals(AuthFailure.USERNAME_TAKEN, viewModel.uiState.value.failure)
        assertEquals("kata sandi lama", accounts.passwords["ani"])
    }

    @Test
    fun wrongPasswordAndUnknownUserLookTheSame() {
        accounts.passwords["ani"] = "rahasia 1"
        listOf("ani" to "salah", "budi" to "rahasia 1", "" to "").forEach { (username, password) ->
            enter(AuthField.USERNAME to username, AuthField.PASSWORD to password)
            viewModel.submit()
            assertEquals(AuthFailure.WRONG_CREDENTIALS, viewModel.uiState.value.failure)
        }
        assertNull(accounts.current.value)
    }
}
