package com.example.mypets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.ui.contact.ContactScreen
import com.example.mypets.ui.contact.ContactViewModel
import com.example.mypets.ui.theme.MyAppProjectTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Atrapa logowania – test UI nie łączy się z Firebase. */
private class TestAuthRepository : AuthRepository {
    override val currentUserId: String = "test-user"
    override val currentUserEmail: String = "test@example.com"
    override suspend fun login(email: String, password: String) = Unit
    override suspend fun register(email: String, password: String) = Unit
    override fun logout() = Unit
}

@RunWith(AndroidJUnit4::class)
class ContactScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setScreen() {
        composeRule.setContent {
            MyAppProjectTheme {
                ContactScreen(viewModel = ContactViewModel(TestAuthRepository()))
            }
        }
    }

    @Test
    fun przyciskPolaczeniaZRejestracjaJestWidoczny() {
        setScreen()
        composeRule.onNodeWithText("Zadzwoń do rejestracji").assertIsDisplayed()
    }

    @Test
    fun wyslaniePustegoFormularzaPokazujeBledy() {
        setScreen()

        composeRule.onNodeWithText("Wyślij wiadomość").performScrollTo().performClick()

        composeRule.onAllNodesWithText("Podaj imię").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Podaj temat wiadomości").onFirst().performScrollTo().assertIsDisplayed()
    }

    @Test
    fun bladZnikaPoPoprawieniuPola() {
        setScreen()
        composeRule.onNodeWithText("Wyślij wiadomość").performScrollTo().performClick()

        composeRule.onNodeWithText("Imię i nazwisko *").performScrollTo().performTextInput("Jan Kowalski")

        composeRule.onNodeWithText("Podaj imię").assertDoesNotExist()
    }
}
