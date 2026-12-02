package com.example.mypets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mypets.ui.calendar.MonthCalendar
import com.example.mypets.ui.theme.MyAppProjectTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class MonthCalendarTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun kalendarzPokazujeMiesiacIZglaszaKliknietyDzien() {
        var clicked: LocalDate? = null
        composeRule.setContent {
            MyAppProjectTheme {
                MonthCalendar(
                    month = YearMonth.of(2026, 2),
                    selectedDate = LocalDate.of(2026, 2, 1),
                    daysWithReminders = setOf(LocalDate.of(2026, 2, 14)),
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onDateSelected = { clicked = it },
                    today = LocalDate.of(2026, 2, 10)
                )
            }
        }

        composeRule.onNodeWithText("Luty 2026").assertIsDisplayed()
        composeRule.onNodeWithText("28").performClick()
        assertEquals(LocalDate.of(2026, 2, 28), clicked)
    }

    @Test
    fun strzalkiZmianyMiesiacaMajaOpisyDlaCzytnikaEkranu() {
        var nextClicked = false
        composeRule.setContent {
            MyAppProjectTheme {
                MonthCalendar(
                    month = YearMonth.of(2026, 11),
                    selectedDate = LocalDate.of(2026, 11, 30),
                    daysWithReminders = emptySet(),
                    onPreviousMonth = {},
                    onNextMonth = { nextClicked = true },
                    onDateSelected = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Następny miesiąc").performClick()
        assertTrue(nextClicked)
    }
}
