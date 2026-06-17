package com.example.mathpuzzlegame

import com.example.mathpuzzlegame.model.Cell
import com.example.mathpuzzlegame.model.CellType
import com.example.mathpuzzlegame.model.HighlightState
import kotlin.random.Random

object PuzzleGenerator {

    fun generateGrid(equationCount: Int): List<List<Cell>> {
        // Getting the size of the grid according to the user input
        // https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.ranges/coerce-in.html
        val targetSize = (11 + (equationCount / 2)).coerceIn(11, 20)
        val rows = targetSize
        val cols = targetSize
        val grid = Array(rows) { Array(cols) { Cell(CellType.BLOCKED) } }

        // makes the equation in the middle
        val startRow = rows / 2
        val startCol = (cols / 2) - 2
        val rootEquation = buildEquationFromAnchor(Random.nextInt(5, 20), 4) // Random result
        if (rootEquation != null) {
            placeEquationCells(grid, startRow, startCol, true, rootEquation)
        }

        var placed = 1
        var attempts = 0

        // Builds connected equations until the user input is satisfied
        while (placed < equationCount && attempts < 3000) {
            attempts++

            // Find all current numbers on the board
            val anchors = mutableListOf<Pair<Int, Int>>()
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (grid[r][c].type == CellType.NUMBER) anchors.add(Pair(r, c))
                }
            }
            if (anchors.isEmpty()) break

            // Pick a random anchor from the list
            val (r, c) = anchors.random()
            //safely converts string to int without crashing
            // https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.text/to-int-or-null.html
            val anchorVal = grid[r][c].value.toIntOrNull() ?: continue

            // Check anchor orientation to place in a crossword style
            val hasLeftRight = (c > 0 && grid[r][c - 1].type != CellType.BLOCKED) ||
                    (c < cols - 1 && grid[r][c + 1].type != CellType.BLOCKED)
            val newIsHoriz = !hasLeftRight

            // Pick position for anchor in new equation
            val posInNewEq = listOf(0, 2, 4).random()

            // Generate math that fits the anchor
            val eq = buildEquationFromAnchor(anchorVal, posInNewEq) ?: continue

            // Check if it fits nicely without crashing into other equations
            if (canPlace(grid, r, c, newIsHoriz, posInNewEq)) {
                val startR = if (newIsHoriz) r else r - posInNewEq
                val startC = if (newIsHoriz) c - posInNewEq else c
                placeEquationCells(grid, startR, startC, newIsHoriz, eq)
                placed++ //increments
            }
        }

        //turn random numbers into blanks by erasing
        assignBlanks(grid)
        // Convert our Array into a standard List for Jetpack Compose
        return grid.map { row -> row.toList() }
    }

    // Generates valid math where anchor sits at a specific position
    private fun buildEquationFromAnchor(anchor: Int, position: Int): List<String>? {
        val operator = listOf("+", "-", "x", "/").random()
        var n1 = 0; var n2 = 0; var result = 0

        try {
            when (position) {
                //if anchor is the 1st number
                0 -> {
                    n1 = anchor
                    when (operator) {
                        "+" -> { n2 = Random.nextInt(1, 20); result = n1 + n2 }
                        "-" -> { n2 = Random.nextInt(1, n1); result = n1 - n2; if(result <= 0) return null }
                        "x" -> { n2 = Random.nextInt(1, 10); result = n1 * n2 }
                        "/" -> {
                            val factors = (1..n1).filter { n1 % it == 0 }
                            if (factors.isEmpty()) return null
                            //randomly picks a factor
                            // https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.collections/random.html
                            n2 = factors.random()
                            result = n1 / n2
                        }
                    }
                }
                //if anchor is the 2nd number
                2 -> {
                    n2 = anchor
                    when (operator) {
                        "+" -> { n1 = Random.nextInt(1, 20); result = n1 + n2 }
                        "-" -> { n1 = n2 + Random.nextInt(1, 20); result = n1 - n2 }
                        "x" -> { n1 = Random.nextInt(1, 10); result = n1 * n2 }
                        "/" -> { result = Random.nextInt(1, 10); n1 = result * n2 }
                    }
                }
                //if anchor is the answer
                4 -> {
                    result = anchor
                    when (operator) {
                        "+" -> {
                            if (result <= 1) return null
                            n1 = Random.nextInt(1, result)
                            n2 = result - n1
                        }
                        "-" -> { n2 = Random.nextInt(1, 20); n1 = result + n2 }
                        "x" -> {
                            val factors = (1..result).filter { result % it == 0 }
                            if (factors.isEmpty()) return null
                            n1 = factors.random()
                            n2 = result / n1
                        }
                        "/" -> { n2 = Random.nextInt(1, 10); n1 = result * n2 }
                    }
                }
                else -> return null
            }
        } catch (e: Exception) { return null }
        //ensures no number ges above 50 and no zero or negative numbers
        if (n1 <= 0 || n2 <= 0 || result <= 0 || n1 > 50 || n2 > 50 || result > 50) return null
        //returns the full equation
        return listOf(n1.toString(), operator, n2.toString(), "=", result.toString())
    }
    // Checks if the new equation will fit without hitting borders or sitting parallel to another equation
    private fun canPlace(
        grid: Array<Array<Cell>>,
        r: Int,
        c: Int,
        isHoriz: Boolean,
        pos: Int
    ): Boolean {
        val startR = if (isHoriz) r else r - pos
        val startC = if (isHoriz) c - pos else c

        // Check grid bounds
        if (startR < 0 || startR + (if (!isHoriz) 4 else 0) >= grid.size) return false
        if (startC < 0 || startC + (if (isHoriz) 4 else 0) >= grid[0].size) return false

        for (i in 0..4) {
            if (i == pos) continue // Skip the anchor itself
            val currR = if (isHoriz) startR else startR + i
            val currC = if (isHoriz) startC + i else startC

            // cell Must be empty
            if (grid[currR][currC].type != CellType.BLOCKED) return false

            // Prevent side by side touching to keep the crossword look clean
            if (isHoriz) {
                if (currR > 0 && grid[currR - 1][currC].type != CellType.BLOCKED) return false
                if (currR < grid.size - 1 && grid[currR + 1][currC].type != CellType.BLOCKED) return false
            } else {
                if (currC > 0 && grid[currR][currC - 1].type != CellType.BLOCKED) return false
                if (currC < grid[0].size - 1 && grid[currR][currC + 1].type != CellType.BLOCKED) return false
            }
        }
        return true
    }
    // Actually writes the 5 parts of the equation into the grid
    private fun placeEquationCells(
        grid: Array<Array<Cell>>,
        r: Int,
        c: Int,
        isHoriz: Boolean,
        eq: List<String>
    ) {
        for (i in 0..4) {
            val currR = if (isHoriz) r else r + i
            val currC = if (isHoriz) c + i else c
            val type = when (i) {
                1 -> CellType.OPERATOR
                3 -> CellType.EQUALS
                else -> CellType.NUMBER
            }
            grid[currR][currC] = Cell(type, eq[i])
        }
    }


    // Scans every equation on the board and ensures it has at least one blank
    private fun assignBlanks(grid: Array<Array<Cell>>) {
        val rows = grid.size
        val cols = grid[0].size

        // Scans all Horizontal Equations
        for (r in 0 until rows) {
            var c = 0
            while (c + 4 < cols) {
                if (isEquation(
                        grid[r][c],
                        grid[r][c + 1],
                        grid[r][c + 2],
                        grid[r][c + 3],
                        grid[r][c + 4]
                    )
                ) {
                    val numPositions = listOf(0, 2, 4)
                    // Check if this equation already has a blank
                    // https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.collections/any.html
                    val hasBlank = numPositions.any { grid[r][c + it].type == CellType.BLANK }
                    if (!hasBlank) {
                        // picks which number position to make blank
                        // https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.collections/random.html
                        val punch = numPositions.random()
                        grid[r][c + punch] = Cell(CellType.BLANK, "")
                    }
                    c += 5
                } else {
                    c++
                }
            }
        }

        // Scans all Vertical Equations
        for (c in 0 until cols) {
            var r = 0
            while (r + 4 < rows) {
                if (isEquation(
                        grid[r][c],
                        grid[r + 1][c],
                        grid[r + 2][c],
                        grid[r + 3][c],
                        grid[r + 4][c]
                    )
                ) {
                    val numPositions = listOf(0, 2, 4)
                    val hasBlank = numPositions.any { grid[r + it][c].type == CellType.BLANK }
                    if (!hasBlank) {
                        val punch = numPositions.random()
                        grid[r + punch][c] = Cell(CellType.BLANK, "")
                    }
                    r += 5
                } else {
                    r++
                }
            }
        }
    }
    // Scans the board and calculates the math and highlights correct or incorrect answers.
    fun checkEquations(grid: List<List<Cell>>): List<List<Cell>> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        // Create a deep carbon copy of the grid to safely update Jetpack Compose state
        val updated = grid.map { row -> row.map { cell -> cell }.toMutableList() }.toMutableList()

        //scans horizontal equations
        for (row in 0 until rows) {
            var col = 0
            while (col + 4 < cols) {
                // Do the math
                if (isEquation(grid[row][col],
                        grid[row][col + 1],
                        grid[row][col + 2],
                        grid[row][col + 3],
                        grid[row][col + 4]
                    )
                ) {
                    val highlight = evaluate(
                        grid[row][col],
                        grid[row][col + 1],
                        grid[row][col + 2],
                        grid[row][col + 3],
                        grid[row][col + 4]
                    )
                    // Paint the cells Green or Red based on the math result
                    if (highlight != HighlightState.NONE) {
                        for (i in 0..4) updated[row][col + i] =
                            updated[row][col + i].copy(highlightState = highlight)
                    }
                    col += 5
                } else col++
            }
        }

        //scans vertical equations
        for (col in 0 until cols) {
            var row = 0
            while (row + 4 < rows) {
                if (isEquation(
                        grid[row][col],
                        grid[row + 1][col],
                        grid[row + 2][col],
                        grid[row + 3][col],
                        grid[row + 4][col]
                    )
                ) {
                    val highlight = evaluate(
                        grid[row][col],
                        grid[row + 1][col],
                        grid[row + 2][col],
                        grid[row + 3][col],
                        grid[row + 4][col]
                    )
                    if (highlight != HighlightState.NONE) {
                        for (i in 0..4) updated[row + i][col] =
                            updated[row + i][col].copy(highlightState = highlight)
                    }
                    row += 5
                } else row++
            }
        }
        return updated
    }
    // Checks that 5 cells in a row form a valid equation shape
    fun isEquation(c0: Cell, c1: Cell, c2: Cell, c3: Cell, c4: Cell): Boolean {
        return (c0.type == CellType.NUMBER || c0.type == CellType.BLANK) &&
                c1.type == CellType.OPERATOR &&
                (c2.type == CellType.NUMBER || c2.type == CellType.BLANK) &&
                c3.type == CellType.EQUALS &&
                (c4.type == CellType.NUMBER || c4.type == CellType.BLANK)
    }
    //Actually calculates the player's inputs to see if they are correct.
    fun evaluate(c0: Cell, c1: Cell, c2: Cell, c3: Cell, c4: Cell): HighlightState {
        if (c0.value.isBlank() || c2.value.isBlank() || c4.value.isBlank()) return HighlightState.NONE
        // Safely extract the numbers. If any fail stop calculating.
        val n1 = c0.value.toIntOrNull() ?: return HighlightState.NONE
        val n2 = c2.value.toIntOrNull() ?: return HighlightState.NONE
        val result = c4.value.toIntOrNull() ?: return HighlightState.NONE

        val calc = when (c1.value) {
            "+" -> n1 + n2
            "-" -> n1 - n2
            "x" -> n1 * n2
            "/" -> {
                if (n2 == 0) return HighlightState.RED // Prevent dividing by zero error
                if (n1 % n2 != 0) return HighlightState.RED
                n1 / n2
            }

            else -> return HighlightState.NONE
        }
        return if (calc == result) HighlightState.GREEN else HighlightState.RED
    }

    // update the total count to update the live Score on the screen
    fun countEquations(grid: List<List<Cell>>): Pair<Int, Int> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        var correct = 0
        var total = 0

        // Count horizontal equations
        for (row in 0 until rows) {
            var col = 0
            while (col + 4 < cols) {
                val c0 = grid[row][col]
                val c1 = grid[row][col + 1]
                val c2 = grid[row][col + 2]
                val c3 = grid[row][col + 3]
                val c4 = grid[row][col + 4]

                if (isEquation(c0, c1, c2, c3, c4)) {
                    total++
                    // mathematically evaluates the equation instead of just checking cell color
                    if (evaluate(c0, c1, c2, c3, c4) == HighlightState.GREEN) {
                        correct++
                    }
                    col += 5
                } else col++
            }
        }

        // Count vertical equations
        for (col in 0 until cols) {
            var row = 0
            while (row + 4 < rows) {
                val c0 = grid[row][col]
                val c1 = grid[row + 1][col]
                val c2 = grid[row + 2][col]
                val c3 = grid[row + 3][col]
                val c4 = grid[row + 4][col]

                if (isEquation(c0, c1, c2, c3, c4)) {
                    total++
                    // mathematically evaluates the equation instead of just checking cell color
                    if (evaluate(c0, c1, c2, c3, c4) == HighlightState.GREEN) {
                        correct++
                    }
                    row += 5
                } else row++
            }
        }

        return Pair(correct, total)
    }
}