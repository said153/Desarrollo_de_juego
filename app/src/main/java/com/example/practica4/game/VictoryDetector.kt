// game/VictoryDetector.kt
package com.example.practica4.game

import com.example.practica4.model.Player

class VictoryDetector {

    enum class GameResult {
        PLAYER1_WINS,
        PLAYER2_WINS,
        DRAW,
        ONGOING
    }

    fun checkGameState(players: List<Player>): GameResult {
        val alivePlayers = players.filter { it.isAlive }

        return when (alivePlayers.size) {
            0 -> GameResult.DRAW
            1 -> if (alivePlayers[0].id == 1) {
                GameResult.PLAYER1_WINS
            } else {
                GameResult.PLAYER2_WINS
            }
            else -> GameResult.ONGOING
        }
    }

    fun getWinner(players: List<Player>): Player? {
        val alivePlayers = players.filter { it.isAlive }
        return if (alivePlayers.size == 1) alivePlayers[0] else null
    }

    fun isDraw(players: List<Player>): Boolean {
        return players.all { !it.isAlive }
    }
}