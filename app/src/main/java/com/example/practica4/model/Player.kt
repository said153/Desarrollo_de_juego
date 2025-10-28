// model/Player.kt
package com.example.practica4.model

data class Player(
    val id: Int,
    val name: String,
    val color: Int,
    var position: Position,
    var direction: Direction,
    val trail: MutableList<Position> = mutableListOf(),
    var score: Int = 0,
    var isAlive: Boolean = true,
    var hasShield: Boolean = false,
    var hasSpeed: Boolean = false,
    var skipNextTurn: Boolean = false,
    var collectedPowerUps: MutableList<PowerUpType> = mutableListOf()
) {
    init {
        trail.add(position)
    }

    fun move() {
        if (isAlive) {
            position = position.move(direction)
            trail.add(position)
        }
    }

    fun changeDirection(newDirection: Direction) {
        if (!direction.isOpposite(newDirection)) {
            direction = newDirection
        }
    }

    fun activatePowerUp(powerUp: PowerUp) {
        when (powerUp.type) {
            PowerUpType.SPEED -> {
                hasSpeed = true
                score += 10
            }
            PowerUpType.SHIELD -> {
                hasShield = true
                score += 10
            }
            PowerUpType.ERASER -> {
                score += 15
            }
            PowerUpType.SLOW_ENEMY -> {
                score += 10
            }
        }
        collectedPowerUps.add(powerUp.type)
    }

    fun useShield() {
        hasShield = false
    }

    fun useSpeed() {
        hasSpeed = false
    }

    fun reset(startPosition: Position, startDirection: Direction) {
        position = startPosition
        direction = startDirection
        trail.clear()
        trail.add(position)
        isAlive = true
        hasShield = false
        hasSpeed = false
        skipNextTurn = false
        collectedPowerUps.clear()
    }
}