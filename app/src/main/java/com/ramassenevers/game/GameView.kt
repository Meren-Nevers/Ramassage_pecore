package com.ramassenevers.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private var gameThread: GameThread? = null
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 48f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        resume()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pause()
    }

    fun resume() {
        if (gameThread == null) {
            val thread = GameThread(holder)
            gameThread = thread
            thread.start()
        }
    }

    fun pause() {
        val thread = gameThread ?: return
        thread.running = false
        var retry = true
        while (retry) {
            try {
                thread.join()
                retry = false
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        gameThread = null
    }

    private inner class GameThread(private val holder: SurfaceHolder) : Thread("GameThread") {

        var running = false

        override fun run() {
            running = true
            while (running) {
                val canvas: Canvas = holder.lockCanvas() ?: continue
                try {
                    synchronized(holder) {
                        canvas.drawColor(Color.rgb(24, 48, 24))
                        canvas.drawText(
                            "Ramasse-Nevers - etape 1 OK",
                            width / 2f,
                            height / 2f,
                            textPaint
                        )
                    }
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
        }
    }
}
