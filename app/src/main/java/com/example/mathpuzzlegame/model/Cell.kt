package com.example.mathpuzzlegame.model


enum class CellType {
    NUMBER,
    BLANK,
    OPERATOR,
    EQUALS,
    BLOCKED
}
enum class HighlightState {
    NONE,
    GREEN,
    RED
}
data class Cell(
    val type: CellType,
    val value: String = "",
    val isUserInput: Boolean = false,
    val highlightState: HighlightState = HighlightState.NONE
)
