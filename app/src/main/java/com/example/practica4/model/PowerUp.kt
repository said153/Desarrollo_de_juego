// model/PowerUp.kt
package com.example.practica4.model

enum class PowerUpType {
    SPEED,      // Velocidad: 2 movimientos seguidos
    SHIELD,     // Escudo: Protección temporal contra colisión
    ERASER,     // Borrador: Elimina parte del rastro enemigo
    SLOW_ENEMY  // Ralentizar: El enemigo pierde un turno
}

data class PowerUp(
    val position: Position,
    val type: PowerUpType,
    var isActive: Boolean = true
) {
    fun getColor(): Int {
        return when (type) {
            PowerUpType.SPEED -> android.graphics.Color.parseColor("#FFD700") // Dorado
            PowerUpType.SHIELD -> android.graphics.Color.parseColor("#00FF00") // Verde
            PowerUpType.ERASER -> android.graphics.Color.parseColor("#FF6B6B") // Rojo
            PowerUpType.SLOW_ENEMY -> android.graphics.Color.parseColor("#9B59B6") // Púrpura
        }
    }

    fun getSymbol(): String {
        return when (type) {
            PowerUpType.SPEED -> "⚡"
            PowerUpType.SHIELD -> "🛡"
            PowerUpType.ERASER -> "✂"
            PowerUpType.SLOW_ENEMY -> "❄"
        }
    }

    fun getDescription(): String {
        return when (type) {
            PowerUpType.SPEED -> "VELOCIDAD: 2 movimientos seguidos"
            PowerUpType.SHIELD -> "ESCUDO: Protección temporal"
            PowerUpType.ERASER -> "BORRADOR: Elimina rastro enemigo"
            PowerUpType.SLOW_ENEMY -> "RALENTIZAR: Enemigo pierde turno"
        }
    }
}