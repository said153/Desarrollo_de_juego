// ui/GameActivity.kt
package com.example.practica4.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.practica4.R
import com.example.practica4.game.GameEngine
import com.example.practica4.game.VictoryDetector
import com.example.practica4.model.Direction
import com.example.practica4.model.Position
import com.example.practica4.model.PowerUp
import com.example.practica4.utils.ScoreManager

class GameActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var gameEngine: GameEngine
    private lateinit var scoreManager: ScoreManager

    private lateinit var tvCurrentPlayer: TextView
    private lateinit var tvPlayer1Score: TextView
    private lateinit var tvPlayer2Score: TextView
    private lateinit var btnUp: Button
    private lateinit var btnDown: Button
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button
    private lateinit var btnReset: Button

    private var notifiedPowerUpsPlayer1 = 0
    private var notifiedPowerUpsPlayer2 = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        scoreManager = ScoreManager(this)
        gameEngine = GameEngine(12, 16, scoreManager)  // Tablero más pequeño para mejor visibilidad

        // ✅ ELIMINADO: gameEngine.forceSpawnPowerUps() - Ahora se generan automáticamente

        initializeViews()
        setupControls()
        updateUI()
    }

    private fun initializeViews() {
        gameView = findViewById(R.id.gameView)
        tvCurrentPlayer = findViewById(R.id.tvCurrentPlayer)
        tvPlayer1Score = findViewById(R.id.tvPlayer1Score)
        tvPlayer2Score = findViewById(R.id.tvPlayer2Score)
        btnUp = findViewById(R.id.btnUp)
        btnDown = findViewById(R.id.btnDown)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
        btnReset = findViewById(R.id.btnReset)

        gameView.setGameEngine(gameEngine)
    }

    private fun setupControls() {
        btnUp.setOnClickListener {
            makeMove(Direction.UP)
        }

        btnDown.setOnClickListener {
            makeMove(Direction.DOWN)
        }

        btnLeft.setOnClickListener {
            makeMove(Direction.LEFT)
        }

        btnRight.setOnClickListener {
            makeMove(Direction.RIGHT)
        }

        btnReset.setOnClickListener {
            resetGame()
        }
    }

    private fun makeMove(direction: Direction) {
        if (gameEngine.isGameOver) {
            Toast.makeText(this, "¡El juego ha terminado! Presiona Reiniciar",
                Toast.LENGTH_SHORT).show()
            return
        }

        val currentPlayer = gameEngine.getCurrentPlayer()
        val hadSpeed = currentPlayer.hasSpeed

        val success = gameEngine.executePlayerTurn(direction)

        if (!success) {
            val message = if (currentPlayer.hasShield) {
                "¡Escudo activado! ${currentPlayer.name} sobrevive"
            } else {
                "¡Movimiento inválido! ${currentPlayer.name} pierde"
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        } else if (hadSpeed && !currentPlayer.hasSpeed) {
            Toast.makeText(this, "⚡ ¡VELOCIDAD ACTIVADA! Doble movimiento",
                Toast.LENGTH_SHORT).show()
        }

        checkAndNotifyPowerUps()
        updateUI()
        checkGameEnd()
    }

    private fun checkAndNotifyPowerUps() {
        gameEngine.players.forEach { player ->
            val currentCount = player.collectedPowerUps.size
            val notifiedCount = if (player.id == 1) notifiedPowerUpsPlayer1 else notifiedPowerUpsPlayer2

            if (currentCount > notifiedCount) {
                val lastPowerUp = player.collectedPowerUps.last()
                val powerUp = PowerUp(Position(0, 0), lastPowerUp)
                Toast.makeText(this,
                    "${player.name} recogió: ${powerUp.getDescription()}",
                    Toast.LENGTH_SHORT).show()

                if (player.id == 1) {
                    notifiedPowerUpsPlayer1 = currentCount
                } else {
                    notifiedPowerUpsPlayer2 = currentCount
                }
            }
        }
    }

    private fun updateUI() {
        val currentPlayer = gameEngine.getCurrentPlayer()

        // DEBUG: Mostrar cantidad de power-ups
        android.util.Log.d("GameActivity", "Power-ups activos: ${gameEngine.powerUps.size}")
        gameEngine.powerUps.forEach { powerUp ->
            android.util.Log.d("GameActivity", "PowerUp: ${powerUp.type} en (${powerUp.position.x}, ${powerUp.position.y}) - Activo: ${powerUp.isActive}")
        }

        val powerUpIndicator = buildString {
            if (currentPlayer.hasSpeed) append(" ⚡")
            if (currentPlayer.hasShield) append(" 🛡")
            if (currentPlayer.skipNextTurn) append(" ❄")
        }

        tvCurrentPlayer.text = "Turno: ${currentPlayer.name}$powerUpIndicator"
        tvCurrentPlayer.setTextColor(currentPlayer.color)

        tvPlayer1Score.text = buildString {
            append("J1: ${gameEngine.players[0].score} pts")
            if (gameEngine.players[0].hasSpeed) append(" ⚡")
            if (gameEngine.players[0].hasShield) append(" 🛡")
            append("\n(Victorias: ${scoreManager.getWins(1)})")
        }

        tvPlayer2Score.text = buildString {
            append("J2: ${gameEngine.players[1].score} pts")
            if (gameEngine.players[1].hasSpeed) append(" ⚡")
            if (gameEngine.players[1].hasShield) append(" 🛡")
            append("\n(Victorias: ${scoreManager.getWins(2)})")
        }

        gameView.invalidate()
    }

    private fun checkGameEnd() {
        if (gameEngine.isGameOver) {
            val result = gameEngine.getGameResult()
            val message = when (result) {
                VictoryDetector.GameResult.PLAYER1_WINS ->
                    "🎉 ¡${gameEngine.players[0].name} gana!"
                VictoryDetector.GameResult.PLAYER2_WINS ->
                    "🎉 ¡${gameEngine.players[1].name} gana!"
                VictoryDetector.GameResult.DRAW ->
                    "💥 ¡Empate! Ambos jugadores chocaron"
                else -> "Juego en curso"
            }

            showGameOverDialog(message)
        }
    }

    private fun showGameOverDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Fin del Juego")
            .setMessage("$message\n\nTotal de partidas: ${scoreManager.getTotalGames()}")
            .setPositiveButton("Nueva Partida") { _, _ ->
                resetGame()
            }
            .setNegativeButton("Ver Puntuaciones") { _, _ ->
                showScores()
            }
            .setCancelable(false)
            .show()
    }

    private fun showScores() {
        val scores = """
            === PUNTUACIONES ===
            
            Jugador 1:
            - Puntos: ${gameEngine.players[0].score}
            - Victorias: ${scoreManager.getWins(1)}
            - Puntos totales: ${scoreManager.getScore(1)}
            
            Jugador 2:
            - Puntos: ${gameEngine.players[1].score}
            - Victorias: ${scoreManager.getWins(2)}
            - Puntos totales: ${scoreManager.getScore(2)}
            
            Total de partidas: ${scoreManager.getTotalGames()}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Puntuaciones")
            .setMessage(scores)
            .setPositiveButton("OK", null)
            .setNeutralButton("Reiniciar Puntuaciones") { _, _ ->
                resetScores()
            }
            .show()
    }

    private fun resetGame() {
        gameEngine.resetGame()
        // ✅ ELIMINADO: gameEngine.forceSpawnPowerUps() - Ahora se regeneran automáticamente
        notifiedPowerUpsPlayer1 = 0
        notifiedPowerUpsPlayer2 = 0
        updateUI()
        Toast.makeText(this, "¡Nueva partida iniciada!", Toast.LENGTH_SHORT).show()
    }

    private fun resetScores() {
        AlertDialog.Builder(this)
            .setTitle("Confirmar")
            .setMessage("¿Estás seguro de que quieres reiniciar todas las puntuaciones?")
            .setPositiveButton("Sí") { _, _ ->
                scoreManager.resetScores()
                updateUI()
                Toast.makeText(this, "Puntuaciones reiniciadas", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }
}