package com.example.practica4.utils

import android.content.Context
import android.content.SharedPreferences

class ScoreManager(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("game_scores", Context.MODE_PRIVATE)

    // Métodos existentes
    fun saveScore(playerId: Int, score: Int) {
        val editor = sharedPreferences.edit()
        editor.putInt("player_${playerId}_score", score)
        editor.apply()
    }

    fun getScore(playerId: Int): Int {
        return sharedPreferences.getInt("player_${playerId}_score", 0)
    }

    // NUEVOS MÉTODOS que necesita GameEngine
    fun incrementWins(playerId: Int) {
        val currentWins = getWins(playerId)
        saveWins(playerId, currentWins + 1)
    }

    fun incrementTotalGames() {
        val currentTotal = getTotalGames()
        saveTotalGames(currentTotal + 1)
    }

    // CAMBIA ESTOS MÉTODOS A PÚBLICOS:
    fun getWins(playerId: Int): Int {  // ← Quita 'private'
        return sharedPreferences.getInt("player_${playerId}_wins", 0)
    }

    private fun saveWins(playerId: Int, wins: Int) {  // Este puede seguir siendo privado
        val editor = sharedPreferences.edit()
        editor.putInt("player_${playerId}_wins", wins)
        editor.apply()
    }

    fun getTotalGames(): Int {  // ← Quita 'private'
        return sharedPreferences.getInt("total_games", 0)
    }

    private fun saveTotalGames(total: Int) {  // Este puede seguir siendo privado
        val editor = sharedPreferences.edit()
        editor.putInt("total_games", total)
        editor.apply()
    }

    fun getHighScore(): Int {
        val player1Score = getScore(1)
        val player2Score = getScore(2)
        return maxOf(player1Score, player2Score)
    }

    fun resetScores() {
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }
}