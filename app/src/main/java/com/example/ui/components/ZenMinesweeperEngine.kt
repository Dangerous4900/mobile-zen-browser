package com.example.ui.components

import kotlin.random.Random

enum class MinesweeperToolMode {
    BOMB,
    FLAG
}

enum class MinesweeperStatus {
    READY,
    PLAYING,
    WON,
    LOST
}

data class MinesweeperCell(
    val row: Int,
    val col: Int,
    val isMine: Boolean = false,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false,
    val adjacentMines: Int = 0,
    val isDetonated: Boolean = false
)

data class MinesweeperGameState(
    val rows: Int = 8,
    val cols: Int = 8,
    val mineCount: Int = 10,
    val cells: List<MinesweeperCell> = emptyList(),
    val toolMode: MinesweeperToolMode = MinesweeperToolMode.BOMB,
    val status: MinesweeperStatus = MinesweeperStatus.READY,
    val minesPlaced: Boolean = false,
    val elapsedSeconds: Int = 0
) {
    val flaggedCount: Int
        get() = cells.count { it.isFlagged }

    val remainingMines: Int
        get() = mineCount - flaggedCount

    val revealedSafeCount: Int
        get() = cells.count { it.isRevealed && !it.isMine }

    fun cellAt(row: Int, col: Int): MinesweeperCell? {
        if (row !in 0 until rows || col !in 0 until cols) return null
        return cells[row * cols + col]
    }
}

object ZenMinesweeperEngine {

    fun createInitialState(
        rows: Int = 8,
        cols: Int = 8,
        mineCount: Int = 10
    ): MinesweeperGameState {
        val safeMineCount = mineCount.coerceIn(1, (rows * cols - 9).coerceAtLeast(1))
        val cells = ArrayList<MinesweeperCell>(rows * cols)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                cells.add(MinesweeperCell(row = r, col = c))
            }
        }
        return MinesweeperGameState(
            rows = rows,
            cols = cols,
            mineCount = safeMineCount,
            cells = cells,
            toolMode = MinesweeperToolMode.BOMB,
            status = MinesweeperStatus.READY,
            minesPlaced = false,
            elapsedSeconds = 0
        )
    }

    fun setToolMode(state: MinesweeperGameState, mode: MinesweeperToolMode): MinesweeperGameState {
        return if (state.toolMode == mode) state else state.copy(toolMode = mode)
    }

    fun toggleFlag(state: MinesweeperGameState, row: Int, col: Int): MinesweeperGameState {
        if (state.status == MinesweeperStatus.WON || state.status == MinesweeperStatus.LOST) return state
        val idx = indexOf(state, row, col) ?: return state
        val cell = state.cells[idx]
        if (cell.isRevealed) return state
        val mutable = state.cells.toMutableList()
        mutable[idx] = cell.copy(isFlagged = !cell.isFlagged)
        return state.copy(cells = mutable)
    }

    fun onCellTap(
        state: MinesweeperGameState,
        row: Int,
        col: Int,
        seed: Long = System.nanoTime()
    ): MinesweeperGameState {
        if (state.status == MinesweeperStatus.WON || state.status == MinesweeperStatus.LOST) {
            return state
        }
        val idx = indexOf(state, row, col) ?: return state
        val target = state.cells[idx]

        return when (state.toolMode) {
            MinesweeperToolMode.FLAG -> {
                if (!target.isRevealed) {
                    toggleFlag(state, row, col)
                } else {
                    state
                }
            }
            MinesweeperToolMode.BOMB -> {
                if (target.isFlagged) return state
                if (target.isRevealed) {
                    chordReveal(state, row, col)
                } else {
                    revealCell(state, row, col, seed)
                }
            }
        }
    }

    fun revealCell(
        state: MinesweeperGameState,
        row: Int,
        col: Int,
        seed: Long = System.nanoTime()
    ): MinesweeperGameState {
        if (state.status == MinesweeperStatus.WON || state.status == MinesweeperStatus.LOST) {
            return state
        }
        val idx = indexOf(state, row, col) ?: return state
        val prepared = if (!state.minesPlaced) {
            placeMinesSafeFirstClick(state, row, col, seed)
        } else {
            state
        }

        val grid = prepared.cells.toMutableList()
        val clicked = grid[idx]
        if (clicked.isRevealed || clicked.isFlagged) return prepared

        if (clicked.isMine) {
            return detonateBoard(prepared, grid, idx)
        }

        floodFillReveal(prepared.rows, prepared.cols, grid, row, col)
        return finalizeAfterSafeReveal(prepared, grid)
    }

    private fun chordReveal(state: MinesweeperGameState, row: Int, col: Int): MinesweeperGameState {
        val center = state.cellAt(row, col) ?: return state
        if (!center.isRevealed || center.adjacentMines <= 0) return state

        val neighbors = neighborCoords(state.rows, state.cols, row, col)
        val flaggedNeighbors = neighbors.count { (nr, nc) ->
            state.cells[nr * state.cols + nc].isFlagged
        }
        if (flaggedNeighbors != center.adjacentMines) return state

        val grid = state.cells.toMutableList()
        for ((nr, nc) in neighbors) {
            val nIdx = nr * state.cols + nc
            val nCell = grid[nIdx]
            if (!nCell.isRevealed && !nCell.isFlagged) {
                if (nCell.isMine) {
                    return detonateBoard(state, grid, nIdx)
                }
                floodFillReveal(state.rows, state.cols, grid, nr, nc)
            }
        }
        return finalizeAfterSafeReveal(state, grid)
    }

    private fun placeMinesSafeFirstClick(
        state: MinesweeperGameState,
        safeRow: Int,
        safeCol: Int,
        seed: Long
    ): MinesweeperGameState {
        val candidates = ArrayList<Int>(state.rows * state.cols)
        val fallback = ArrayList<Int>(state.rows * state.cols)
        for (r in 0 until state.rows) {
            for (c in 0 until state.cols) {
                val idx = r * state.cols + c
                if (kotlin.math.abs(r - safeRow) <= 1 && kotlin.math.abs(c - safeCol) <= 1) {
                    if (r != safeRow || c != safeCol) {
                        fallback.add(idx)
                    }
                } else {
                    candidates.add(idx)
                }
            }
        }
        val rng = Random(seed)
        candidates.shuffle(rng)
        fallback.shuffle(rng)

        val mineIndices = HashSet<Int>(state.mineCount)
        for (idx in candidates) {
            if (mineIndices.size >= state.mineCount) break
            mineIndices.add(idx)
        }
        for (idx in fallback) {
            if (mineIndices.size >= state.mineCount) break
            mineIndices.add(idx)
        }

        val updated = state.cells.mapIndexed { idx, cell ->
            cell.copy(isMine = idx in mineIndices)
        }.toMutableList()

        for (r in 0 until state.rows) {
            for (c in 0 until state.cols) {
                val idx = r * state.cols + c
                if (!updated[idx].isMine) {
                    val adj = neighborCoords(state.rows, state.cols, r, c).count { (nr, nc) ->
                        updated[nr * state.cols + nc].isMine
                    }
                    updated[idx] = updated[idx].copy(adjacentMines = adj)
                }
            }
        }

        return state.copy(
            cells = updated,
            minesPlaced = true,
            status = MinesweeperStatus.PLAYING
        )
    }

    private fun floodFillReveal(
        rows: Int,
        cols: Int,
        grid: MutableList<MinesweeperCell>,
        startRow: Int,
        startCol: Int
    ) {
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.addLast(startRow to startCol)
        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            val idx = r * cols + c
            val current = grid[idx]
            if (current.isRevealed || current.isFlagged || current.isMine) continue
            grid[idx] = current.copy(isRevealed = true)
            if (current.adjacentMines == 0) {
                for ((nr, nc) in neighborCoords(rows, cols, r, c)) {
                    val nCell = grid[nr * cols + nc]
                    if (!nCell.isRevealed && !nCell.isFlagged && !nCell.isMine) {
                        queue.addLast(nr to nc)
                    }
                }
            }
        }
    }

    private fun detonateBoard(
        state: MinesweeperGameState,
        grid: MutableList<MinesweeperCell>,
        detonatedIdx: Int
    ): MinesweeperGameState {
        for (i in grid.indices) {
            val cell = grid[i]
            if (cell.isMine) {
                grid[i] = cell.copy(
                    isRevealed = true,
                    isDetonated = (i == detonatedIdx)
                )
            }
        }
        return state.copy(
            cells = grid,
            status = MinesweeperStatus.LOST
        )
    }

    private fun finalizeAfterSafeReveal(
        state: MinesweeperGameState,
        grid: MutableList<MinesweeperCell>
    ): MinesweeperGameState {
        val hasHiddenSafeCell = grid.any { !it.isMine && !it.isRevealed }
        return if (!hasHiddenSafeCell) {
            for (i in grid.indices) {
                if (grid[i].isMine && !grid[i].isFlagged) {
                    grid[i] = grid[i].copy(isFlagged = true)
                }
            }
            state.copy(
                cells = grid,
                status = MinesweeperStatus.WON
            )
        } else {
            state.copy(
                cells = grid,
                status = MinesweeperStatus.PLAYING
            )
        }
    }

    private fun neighborCoords(rows: Int, cols: Int, row: Int, col: Int): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>(8)
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr
                val nc = col + dc
                if (nr in 0 until rows && nc in 0 until cols) {
                    out.add(nr to nc)
                }
            }
        }
        return out
    }

    private fun indexOf(state: MinesweeperGameState, row: Int, col: Int): Int? {
        if (row !in 0 until state.rows || col !in 0 until state.cols) return null
        return row * state.cols + col
    }
}
