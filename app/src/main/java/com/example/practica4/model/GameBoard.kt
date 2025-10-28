// model/GameBoard.kt
package com.example.practica4.model

class GameBoard(val width: Int, val height: Int) {
    private val grid = Array(height) { IntArray(width) { 0 } }

    fun isPositionValid(position: Position): Boolean {
        return position.x in 0 until width && position.y in 0 until height
    }

    fun isPositionEmpty(position: Position): Boolean {
        if (!isPositionValid(position)) return false
        return grid[position.y][position.x] == 0
    }

    fun markPosition(position: Position, playerId: Int) {
        if (isPositionValid(position)) {
            grid[position.y][position.x] = playerId
        }
    }

    fun getCell(position: Position): Int {
        return if (isPositionValid(position)) {
            grid[position.y][position.x]
        } else {
            -1
        }
    }

    fun reset() {
        for (i in grid.indices) {
            for (j in grid[i].indices) {
                grid[i][j] = 0
            }
        }
    }
}