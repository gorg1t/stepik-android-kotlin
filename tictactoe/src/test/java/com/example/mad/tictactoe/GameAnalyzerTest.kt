package com.example.mad.tictactoe

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit-тесты логики (выполняются на JVM, без эмулятора).
 * Первые шесть — позиции из проверки курса (чекер Stepik), остальные — пограничные случаи.
 */
class GameAnalyzerTest {

    /** Поле задаётся тремя строками: 'X', '0' или '.' для пустой клетки. */
    private fun board(vararg rows: String): List<Cell> {
        require(rows.size == 3 && rows.all { it.length == 3 })
        return rows.joinToString("").map { ch ->
            when (ch) {
                'X' -> Cell.X
                '0' -> Cell.O
                '.' -> Cell.EMPTY
                else -> error("Unexpected char '$ch'")
            }
        }
    }

    private fun assertState(expected: GameState, vararg rows: String) =
        assertEquals(expected, GameAnalyzer.analyze(board(*rows)))

    // --- Сценарии из проверки курса ---

    @Test
    fun emptyBoardIsInProgress() = assertState(GameState.IN_PROGRESS, "...", "...", "...")

    @Test
    fun singleMoveIsInProgress() = assertState(GameState.IN_PROGRESS, "X..", "...", "...")

    @Test
    fun twoMovesOfOnePlayerIsInvalid() = assertState(GameState.INVALID, "XX.", "...", "...")

    @Test
    fun fullBoardWithoutLinesIsDraw() = assertState(GameState.DRAW, "00X", "XX0", "0X0")

    @Test
    fun zeroWinsByColumn() = assertState(GameState.O_WON, "00X", "0X0", "0XX")

    @Test
    fun xWinsByBothDiagonals() = assertState(GameState.X_WON, "X0X", "0X0", "X0X")

    // --- Пограничные случаи ---

    @Test
    fun xWinsWhenXStarted() = assertState(GameState.X_WON, "XXX", "00.", "...")

    @Test
    fun xWinsWhenZeroStartedAndCountsAreEqual() = assertState(GameState.X_WON, "XXX", "00.", "..0")

    @Test
    fun zeroMovedAfterXWonIsInvalid() = assertState(GameState.INVALID, "XXX", "00.", "0.0")

    @Test
    fun xMovedAfterZeroWonIsInvalid() = assertState(GameState.INVALID, "000", "XX.", "X.X")

    @Test
    fun bothPlayersWinningIsInvalid() = assertState(GameState.INVALID, "XXX", "000", "...")

    @Test
    fun winOnLastFreeCellIsWinNotDraw() = assertState(GameState.X_WON, "XXX", "00X", "X00")

    @Test
    fun tooManyZerosIsInvalid() = assertState(GameState.INVALID, "000", "...", "...")

    @Test
    fun spinnerSymbolsAreParsed() {
        assertEquals(Cell.EMPTY, Cell.fromSymbol(""))
        assertEquals(Cell.O, Cell.fromSymbol("0"))
        assertEquals(Cell.X, Cell.fromSymbol("X"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun letterOIsNotZero() {
        Cell.fromSymbol("O")
    }

    @Test
    fun labelsMatchTaskStatement() {
        assertEquals("", GameState.IN_PROGRESS.label)
        assertEquals("X won", GameState.X_WON.label)
        assertEquals("0 won", GameState.O_WON.label)
        assertEquals("Draw", GameState.DRAW.label)
        assertEquals("Invalid", GameState.INVALID.label)
    }
}
