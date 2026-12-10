package com.example.mad.tictactoe

import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.CoreMatchers.instanceOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented-тесты (эмулятор/устройство): те же сценарии, что в чекере курса,
 * но через настоящий интерфейс — выбор значений в Spinner и проверка поля status.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private val cellIds = listOf(
        R.id.spinner11, R.id.spinner12, R.id.spinner13,
        R.id.spinner21, R.id.spinner22, R.id.spinner23,
        R.id.spinner31, R.id.spinner32, R.id.spinner33,
    )

    /** Открывает выпадающий список клетки и выбирает в нём значение. */
    private fun select(cellId: Int, value: String) {
        onView(withId(cellId)).perform(click())
        onData(allOf(instanceOf(String::class.java), equalTo(value))).perform(click())
    }

    /** Заполняет поле тремя строками: 'X', '0' или '.' (клетку не трогаем). */
    private fun fill(vararg rows: String) {
        rows.joinToString("").forEachIndexed { index, ch ->
            if (ch != '.') select(cellIds[index], ch.toString())
        }
    }

    private fun assertStatus(expected: String) {
        onView(withId(R.id.status)).check(matches(withText(expected)))
    }

    @Test
    fun initialStatusIsEmpty() = assertStatus("")

    @Test
    fun oneXKeepsStatusEmpty() {
        fill("X..", "...", "...")
        assertStatus("")
    }

    @Test
    fun twoXIsInvalid() {
        fill("XX.", "...", "...")
        assertStatus("Invalid")
    }

    @Test
    fun fullBoardWithoutWinnerIsDraw() {
        fill("00X", "XX0", "0X0")
        assertStatus("Draw")
    }

    @Test
    fun zeroWins() {
        fill("00X", "0X0", "0XX")
        assertStatus("0 won")
    }

    @Test
    fun xWins() {
        fill("X0X", "0X0", "X0X")
        assertStatus("X won")
    }

    @Test
    fun resetClearsBoard() {
        fill("XX.", "...", "...")
        assertStatus("Invalid")
        onView(withId(R.id.reset)).perform(click())
        assertStatus("")
    }
}
