// game/MovementValidator.kt
package com.example.practica4.game

import com.example.practica4.model.GameBoard
import com.example.practica4.model.Player
import com.example.practica4.model.Position

class MovementValidator(private val board: GameBoard) {

    fun validateMove(player: Player): Boolean {
        val nextPosition = player.position.move(player.direction)

        // Validar que la posición esté dentro del tablero
        if (!board.isPositionValid(nextPosition)) {
            return false
        }

        // Validar que la posición esté vacía (no hay rastro)
        if (!board.isPositionEmpty(nextPosition)) {
            return false
        }

        return true
    }

    fun isCollision(position: Position, players: List<Player>): Boolean {
        // Verificar colisión con bordes
        if (!board.isPositionValid(position)) {
            return true
        }

        // Verificar colisión con cualquier rastro
        for (player in players) {
            if (player.trail.contains(position)) {
                return true
            }
        }

        return false
    }
}