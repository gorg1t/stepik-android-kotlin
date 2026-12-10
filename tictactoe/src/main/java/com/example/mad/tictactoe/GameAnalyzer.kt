package com.example.mad.tictactoe

import kotlin.math.abs

/** Содержимое одной клетки. [symbol] — ровно то, что показывает Spinner. */
enum class Cell(val symbol: String) {
    EMPTY(""),
    O("0"), // по условию это цифра ноль, а не буква «О»
    X("X");

    companion object {
        fun fromSymbol(symbol: String): Cell =
            entries.firstOrNull { it.symbol == symbol }
                ?: throw IllegalArgumentException("Unknown cell symbol: '$symbol'")
    }
}

/** Итог анализа. [label] — текст, который выводится в поле status. */
enum class GameState(val label: String) {
    IN_PROGRESS(""),
    X_WON("X won"),
    O_WON("0 won"),
    DRAW("Draw"),
    INVALID("Invalid"),
}

/**
 * Анализатор позиции в крестиках-ноликах 3x3.
 *
 * Первыми могут ходить и крестики, и нолики, поэтому корректная позиция —
 * это позиция, в которой количества X и 0 отличаются не больше чем на 1,
 * а победитель (если он есть) сделал последний ход.
 */
object GameAnalyzer {

    /** Все 8 выигрышных линий: 3 строки, 3 столбца, 2 диагонали (индексы 0..8 построчно). */
    private val LINES = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6),
    )

    fun analyze(board: List<Cell>): GameState {
        require(board.size == 9) { "Board must contain 9 cells, got ${board.size}" }

        val xCount = board.count { it == Cell.X }
        val oCount = board.count { it == Cell.O }

        // Игроки ходят по очереди: разница больше 1 невозможна.
        if (abs(xCount - oCount) > 1) return GameState.INVALID

        val xWon = hasLine(board, Cell.X)
        val oWon = hasLine(board, Cell.O)

        return when {
            // Партия заканчивается на первой победе — выиграть оба не могут.
            xWon && oWon -> GameState.INVALID
            // Победитель сделал последний ход, значит у проигравшего не больше ходов.
            xWon && oCount > xCount -> GameState.INVALID
            oWon && xCount > oCount -> GameState.INVALID
            xWon -> GameState.X_WON
            oWon -> GameState.O_WON
            board.none { it == Cell.EMPTY } -> GameState.DRAW
            else -> GameState.IN_PROGRESS
        }
    }

    private fun hasLine(board: List<Cell>, player: Cell): Boolean =
        LINES.any { line -> line.all { board[it] == player } }
}
