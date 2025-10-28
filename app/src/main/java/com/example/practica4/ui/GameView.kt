package com.example.practica4.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.example.practica4.game.GameEngine
import com.example.practica4.model.Direction
import com.example.practica4.model.Position
import com.example.practica4.model.PowerUpType

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var gameEngine: GameEngine? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val powerUpPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    // Colores TRON
    private val player1Color = Color.CYAN
    private val player2Color = Color.MAGENTA
    private val gridColor = Color.argb(150, 0, 255, 255)

    fun setGameEngine(engine: GameEngine) {
        gameEngine = engine
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        gameEngine?.let { engine ->
            val board = engine.getBoard()

            // Calcular tamaño para que el tablero ocupe el 90% de la pantalla
            val availableWidth = w * 0.9f
            val availableHeight = h * 0.9f

            cellSize = minOf(
                availableWidth / board.width,
                availableHeight / board.height
            )

            // Centrar el tablero
            offsetX = (w - board.width * cellSize) / 2
            offsetY = (h - board.height * cellSize) / 2

            android.util.Log.d("GameView", "Tablero: ${board.width}x${board.height}")
            android.util.Log.d("GameView", "CellSize: $cellSize")
            android.util.Log.d("GameView", "Offset: ($offsetX, $offsetY)")
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val engine = gameEngine ?: return
        val board = engine.getBoard()

        // Fondo negro
        canvas.drawColor(Color.BLACK)

        // Dibujar grid
        drawTronGrid(canvas, board.width, board.height)

        // Dibujar power-ups PRIMERO (para que estén debajo)
        drawPowerUps(canvas, engine.powerUps)

        // Dibujar trails
        engine.players.forEach { player ->
            drawTronTrail(canvas, player.trail, player.color)
        }

        // Dibujar motos (ÚLTIMAS para que estén encima)
        engine.players.forEach { player ->
            if (player.isAlive) {
                drawTronLightCycle(canvas, player.position, player.direction, player.color)
            }
        }
    }

    private fun drawTronGrid(canvas: Canvas, gridWidth: Int, gridHeight: Int) {
        gridPaint.color = gridColor
        gridPaint.strokeWidth = 1.5f
        gridPaint.style = Paint.Style.STROKE

        // Líneas verticales
        for (i in 0..gridWidth) {
            val x = offsetX + i * cellSize
            canvas.drawLine(x, offsetY, x, offsetY + gridHeight * cellSize, gridPaint)
        }

        // Líneas horizontales
        for (i in 0..gridHeight) {
            val y = offsetY + i * cellSize
            canvas.drawLine(offsetX, y, offsetX + gridWidth * cellSize, y, gridPaint)
        }
    }

    private fun drawTronTrail(canvas: Canvas, trail: List<Position>, color: Int) {
        if (trail.size < 2) return

        paint.color = color
        paint.strokeWidth = cellSize * 0.6f
        paint.style = Paint.Style.STROKE

        val path = Path()
        val first = trail.first()
        path.moveTo(
            offsetX + first.x * cellSize + cellSize / 2,
            offsetY + first.y * cellSize + cellSize / 2
        )

        for (i in 1 until trail.size) {
            val pos = trail[i]
            path.lineTo(
                offsetX + pos.x * cellSize + cellSize / 2,
                offsetY + pos.y * cellSize + cellSize / 2
            )
        }

        canvas.drawPath(path, paint)
    }

    private fun drawTronLightCycle(canvas: Canvas, position: Position, direction: Direction, color: Int) {
        val centerX = offsetX + position.x * cellSize + cellSize / 2
        val centerY = offsetY + position.y * cellSize + cellSize / 2

        canvas.save()
        canvas.translate(centerX, centerY)

        // Rotar según dirección
        when (direction) {
            Direction.RIGHT -> canvas.rotate(0f)
            Direction.DOWN -> canvas.rotate(90f)
            Direction.LEFT -> canvas.rotate(180f)
            Direction.UP -> canvas.rotate(270f)
        }

        // **MOTO GRANDE Y VISIBLE**
        val bikeLength = cellSize * 1.0f
        val bikeWidth = cellSize * 0.7f

        // Glow exterior
        glowPaint.color = Color.argb(100, Color.red(color), Color.green(color), Color.blue(color))
        glowPaint.style = Paint.Style.FILL
        glowPaint.maskFilter = BlurMaskFilter(cellSize * 0.3f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawRect(-bikeLength/2 - 3, -bikeWidth/2 - 3, bikeLength/2 + 3, bikeWidth/2 + 3, glowPaint)

        // Cuerpo principal
        paint.color = color
        paint.style = Paint.Style.FILL
        paint.maskFilter = null
        canvas.drawRect(-bikeLength/2, -bikeWidth/2, bikeLength/2, bikeWidth/2, paint)

        // Parte delantera (cabina)
        val frontPath = Path()
        frontPath.moveTo(bikeLength/2, -bikeWidth/2)
        frontPath.quadTo(bikeLength/2 + cellSize * 0.2f, 0f, bikeLength/2, bikeWidth/2)
        frontPath.close()

        paint.color = Color.argb(255,
            (Color.red(color) + 50).coerceAtMost(255),
            (Color.green(color) + 50).coerceAtMost(255),
            (Color.blue(color) + 50).coerceAtMost(255)
        )
        canvas.drawPath(frontPath, paint)

        // Detalles internos
        paint.color = Color.WHITE
        paint.strokeWidth = 2f
        paint.style = Paint.Style.STROKE
        canvas.drawLine(-bikeLength/4, 0f, bikeLength/3, 0f, paint)

        paint.style = Paint.Style.FILL
        canvas.drawCircle(-bikeLength/3, -bikeWidth/4, cellSize * 0.06f, paint)
        canvas.drawCircle(-bikeLength/3, bikeWidth/4, cellSize * 0.06f, paint)

        canvas.restore()
    }

    private fun drawPowerUps(canvas: Canvas, powerUps: List<com.example.practica4.model.PowerUp>) {
        powerUps.forEach { powerUp ->
            if (powerUp.isActive) {
                val centerX = offsetX + powerUp.position.x * cellSize + cellSize / 2
                val centerY = offsetY + powerUp.position.y * cellSize + cellSize / 2

                // Glow del power-up
                glowPaint.color = getPowerUpColor(powerUp.type)
                glowPaint.style = Paint.Style.FILL
                glowPaint.maskFilter = BlurMaskFilter(cellSize * 0.4f, BlurMaskFilter.Blur.NORMAL)
                canvas.drawCircle(centerX, centerY, cellSize * 0.4f, glowPaint)

                // Cuerpo del power-up
                powerUpPaint.color = getPowerUpColor(powerUp.type)
                powerUpPaint.style = Paint.Style.FILL
                powerUpPaint.maskFilter = null
                canvas.drawCircle(centerX, centerY, cellSize * 0.25f, powerUpPaint)

                // Borde blanco
                powerUpPaint.color = Color.WHITE
                powerUpPaint.style = Paint.Style.STROKE
                powerUpPaint.strokeWidth = 2f
                canvas.drawCircle(centerX, centerY, cellSize * 0.25f, powerUpPaint)

                // Símbolo del power-up
                powerUpPaint.color = Color.WHITE
                powerUpPaint.textSize = cellSize * 0.3f
                powerUpPaint.textAlign = Paint.Align.CENTER
                val symbol = getPowerUpSymbol(powerUp.type)
                canvas.drawText(symbol, centerX, centerY + cellSize * 0.1f, powerUpPaint)
            }
        }
    }

    private fun getPowerUpColor(type: PowerUpType): Int {
        return when (type) {
            PowerUpType.SPEED -> Color.YELLOW
            PowerUpType.SHIELD -> Color.BLUE
            PowerUpType.ERASER -> Color.GREEN
            PowerUpType.SLOW_ENEMY -> Color.RED
        }
    }

    private fun getPowerUpSymbol(type: PowerUpType): String {
        return when (type) {
            PowerUpType.SPEED -> "⚡"
            PowerUpType.SHIELD -> "🛡"
            PowerUpType.ERASER -> "✏"
            PowerUpType.SLOW_ENEMY -> "🐌"
        }
    }

    private fun getCellRect(position: Position): RectF {
        val left = offsetX + position.x * cellSize
        val top = offsetY + position.y * cellSize
        val right = left + cellSize
        val bottom = top + cellSize
        return RectF(left, top, right, bottom)
    }
}