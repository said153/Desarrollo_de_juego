// game/GameEngine.kt
package com.example.practica4.game

import com.example.practica4.model.*
import com.example.practica4.utils.ScoreManager
import kotlin.random.Random

class GameEngine(
    private val boardWidth: Int,
    private val boardHeight: Int,
    private val scoreManager: ScoreManager
) {
    private val board = GameBoard(boardWidth, boardHeight)
    private val validator = MovementValidator(board)
    private val victoryDetector = VictoryDetector()

    val players = mutableListOf<Player>()
    val powerUps = mutableListOf<PowerUp>()
    private var currentPlayerIndex = 0
    var isGameOver = false
        private set
    private var movesSinceLastPowerUp = 0
    private val powerUpFrequency = 5 // Cada 5 movimientos puede aparecer un power-up
    private val maxPowerUps = 3 // Máximo 3 power-ups en pantalla

    init {
        initializePlayers()
        spawnInitialPowerUps()  // ✅ ACTIVADO - Power-ups iniciales
    }

    private fun initializePlayers() {
        players.add(
            Player(
                id = 1,
                name = "Jugador 1",
                color = android.graphics.Color.CYAN,
                position = Position(boardWidth / 4, boardHeight / 2),
                direction = Direction.RIGHT
            )
        )

        players.add(
            Player(
                id = 2,
                name = "Jugador 2",
                color = android.graphics.Color.MAGENTA,
                position = Position(3 * boardWidth / 4, boardHeight / 2),
                direction = Direction.LEFT
            )
        )

        players.forEach { board.markPosition(it.position, it.id) }
    }

    private fun spawnInitialPowerUps() {
        // Generar 2 power-ups iniciales aleatorios
        repeat(2) {
            spawnRandomPowerUp()
        }
        android.util.Log.d("GameEngine", "✅ Power-ups iniciales generados: ${powerUps.size}")
    }

    private fun spawnRandomPowerUp() {
        if (powerUps.size >= maxPowerUps) return

        var attempts = 0
        while (attempts < 30) { // Intentar hasta 30 veces encontrar posición vacía
            val x = Random.nextInt(2, boardWidth - 2) // Evitar bordes
            val y = Random.nextInt(2, boardHeight - 2)
            val pos = Position(x, y)

            // Verificar que la posición esté vacía y no tenga otro power-up
            if (board.isPositionEmpty(pos) &&
                !powerUps.any { it.position == pos } &&
                !players.any { it.position == pos }) {

                val type = PowerUpType.values().random()
                powerUps.add(PowerUp(pos, type))

                android.util.Log.d("GameEngine", "🎯 Nuevo power-up: ${type.name} en ($x, $y)")
                break
            }
            attempts++
        }
    }

    fun getCurrentPlayer(): Player = players[currentPlayerIndex]

    fun executePlayerTurn(direction: Direction): Boolean {
        if (isGameOver) return false

        val player = getCurrentPlayer()

        // Verificar si el jugador debe saltar su turno
        if (player.skipNextTurn) {
            player.skipNextTurn = false
            switchTurn()
            return true
        }

        player.changeDirection(direction)

        // Intentar movimiento
        val moveResult = performMove(player)

        if (!moveResult) {
            return false
        }

        // Si tiene velocidad, mover dos veces
        if (player.hasSpeed) {
            player.useSpeed()
            val secondMove = performMove(player)
            if (!secondMove) {
                return false
            }
        }

        // ✅ GENERAR POWER-UPS ALEATORIAMENTE después del movimiento
        movesSinceLastPowerUp++
        if (movesSinceLastPowerUp >= powerUpFrequency &&
            powerUps.size < maxPowerUps &&
            Random.nextDouble() < 0.6) { // 60% de probabilidad

            spawnRandomPowerUp()
            movesSinceLastPowerUp = 0
            android.util.Log.d("GameEngine", "🔄 Intentando generar power-up aleatorio...")
        }

        // Cambiar turno
        switchTurn()
        checkGameEnd()

        return true
    }

    private fun performMove(player: Player): Boolean {
        // Validar movimiento
        if (!validator.validateMove(player)) {
            // Si tiene escudo, sobrevive una vez
            if (player.hasShield) {
                player.useShield()
                return true
            }
            player.isAlive = false
            checkGameEnd()
            return false
        }

        // Ejecutar movimiento
        player.move()
        board.markPosition(player.position, player.id)

        // Verificar si recogió un power-up
        checkPowerUpCollection(player)

        return true
    }

    private fun checkPowerUpCollection(player: Player) {
        val collectedPowerUp = powerUps.find {
            it.position == player.position && it.isActive
        }

        collectedPowerUp?.let { powerUp ->
            powerUp.isActive = false

            when (powerUp.type) {
                PowerUpType.SPEED -> {
                    player.activatePowerUp(powerUp)
                    android.util.Log.d("GameEngine", "⚡ ${player.name} recogió VELOCIDAD")
                }
                PowerUpType.SHIELD -> {
                    player.activatePowerUp(powerUp)
                    android.util.Log.d("GameEngine", "🛡 ${player.name} recogió ESCUDO")
                }
                PowerUpType.ERASER -> {
                    player.activatePowerUp(powerUp)
                    eraseEnemyTrail(player)
                    android.util.Log.d("GameEngine", "✏ ${player.name} recogió BORRADOR")
                }
                PowerUpType.SLOW_ENEMY -> {
                    player.activatePowerUp(powerUp)
                    slowDownEnemy(player)
                    android.util.Log.d("GameEngine", "🐌 ${player.name} recogió LENTITUD")
                }
            }

            // Remover el power-up de la lista
            powerUps.remove(powerUp)

            // Generar nuevo power-up después de recoger uno
            if (Random.nextDouble() < 0.8) { // 80% de probabilidad
                spawnRandomPowerUp()
            }
        }
    }

    private fun eraseEnemyTrail(player: Player) {
        val enemy = players.find { it.id != player.id }
        enemy?.let { enemyPlayer ->
            // Borrar los últimos 5 segmentos del rastro enemigo
            val segmentsToRemove = minOf(5, enemyPlayer.trail.size - 1)
            repeat(segmentsToRemove) {
                if (enemyPlayer.trail.size > 1) {
                    val removedPos = enemyPlayer.trail.removeAt(enemyPlayer.trail.size - 1)
                    board.markPosition(removedPos, 0)
                }
            }
        }
    }

    private fun slowDownEnemy(player: Player) {
        val enemy = players.find { it.id != player.id }
        enemy?.skipNextTurn = true
    }

    private fun switchTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size
    }

    private fun checkGameEnd() {
        val result = victoryDetector.checkGameState(players)

        when (result) {
            VictoryDetector.GameResult.PLAYER1_WINS -> {
                isGameOver = true
                players[0].score += 100
                scoreManager.incrementWins(1)
                scoreManager.saveScore(1, players[0].score)
                scoreManager.incrementTotalGames()
            }
            VictoryDetector.GameResult.PLAYER2_WINS -> {
                isGameOver = true
                players[1].score += 100
                scoreManager.incrementWins(2)
                scoreManager.saveScore(2, players[1].score)
                scoreManager.incrementTotalGames()
            }
            VictoryDetector.GameResult.DRAW -> {
                isGameOver = true
                scoreManager.incrementTotalGames()
            }
            VictoryDetector.GameResult.ONGOING -> {
                // El juego continúa
            }
        }
    }

    fun getGameResult(): VictoryDetector.GameResult {
        return victoryDetector.checkGameState(players)
    }

    fun resetGame() {
        board.reset()
        currentPlayerIndex = 0
        isGameOver = false
        movesSinceLastPowerUp = 0
        powerUps.clear()

        players[0].reset(
            Position(boardWidth / 4, boardHeight / 2),
            Direction.RIGHT
        )
        players[1].reset(
            Position(3 * boardWidth / 4, boardHeight / 2),
            Direction.LEFT
        )

        players.forEach { board.markPosition(it.position, it.id) }

        // Generar nuevos power-ups aleatorios al reiniciar
        spawnInitialPowerUps()
    }

    fun getBoard(): GameBoard = board

    // Método de DEBUG para ver power-ups (opcional)
    fun debugSpawnPowerUps() {
        powerUps.clear()
        repeat(3) {
            spawnRandomPowerUp()
        }
    }
}