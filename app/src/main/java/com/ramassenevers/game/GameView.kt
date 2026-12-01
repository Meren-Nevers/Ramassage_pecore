package com.ramassenevers.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private var thread: Thread? = null

    @Volatile
    private var running = false

    private val assets: GameAssets by lazy { AssetGenerator.generate() }
    private val map: MapManager by lazy { MapManager(assets) }

    private var showMap = true

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 42f
        textAlign = Paint.Align.CENTER
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        textSize = 22f
        textAlign = Paint.Align.CENTER
    }

    private val mapLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.YELLOW
        textSize = 20f
        textAlign = Paint.Align.CENTER
    }

    private val cellPaint = Paint().apply { color = Color.rgb(42, 48, 64) }

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        startThread()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopThread()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            showMap = !showMap
        }
        return true
    }

    fun resume() {
        startThread()
    }

    fun pause() {
        stopThread()
    }

    private fun startThread() {
        if (running) return
        running = true
        val t = Thread {
            var lastFrame = 0L
            while (running) {
                val now = System.nanoTime()
                if (now - lastFrame < 16_000_000L) continue
                lastFrame = now
                val canvas = holder.lockCanvas() ?: continue
                try {
                    synchronized(holder) {
                        if (showMap) renderMap(canvas) else renderTestGrid(canvas)
                    }
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
        }
        t.name = "GameThread"
        thread = t
        t.start()
    }

    private fun stopThread() {
        running = false
        val t = thread ?: return
        var retry = true
        while (retry) {
            try {
                t.join()
                retry = false
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        thread = null
    }

    private fun renderMap(canvas: Canvas) {
        canvas.drawColor(Color.rgb(18, 22, 30))
        canvas.drawText("ETAPE 3 - CARTE DE NEVERS 110x75 (tap = assets)", width / 2f, 46f, titlePaint)
        val top = 72
        val scale = minOf(
            width / (MapManager.COLS * AssetGenerator.TILE).toFloat(),
            (height - top) / (MapManager.ROWS * AssetGenerator.TILE).toFloat()
        )
        val offX = (width - MapManager.COLS * AssetGenerator.TILE * scale) / 2f
        map.draw(canvas, -offX / scale, 0f, scale, width, height - top)
        val truckBmp = assets.truck[0]
        val sx = offX + map.spawnX * scale - truckBmp.width * scale / 2f
        val sy = map.spawnY * scale - truckBmp.height * scale / 2f
        canvas.drawBitmap(truckBmp, null, RectF(sx, sy, sx + truckBmp.width * scale, sy + truckBmp.height * scale), null)
        val labels = arrayOf(
            "Cathedrale St-Cyr" to (55 to 8),
            "Pl. de la Republique" to (49 to 23),
            "Cours de la Republique" to (55 to 60),
            "R. Saint-Martin" to (65 to 30),
            "Pl. Carnot (arcades)" to (65 to 44),
            "R. de la Revenderie" to (85 to 41),
            "Pont de Loire" to (55 to 71),
            "La Loire" to (25 to 72)
        )
        for ((text, pos) in labels) {
            val (tx, ty) = pos
            canvas.drawText(text, offX + (tx * AssetGenerator.TILE + 16) * scale, (ty * AssetGenerator.TILE + 20) * scale, mapLabelPaint)
        }
    }

    private fun renderTestGrid(canvas: Canvas) {
        canvas.drawColor(Color.rgb(18, 22, 30))
        canvas.drawText("ETAPE 3 - ASSETS PROCEDURAUX (tap = carte)", width / 2f, 46f, titlePaint)
        val entries = buildAssetList()
        val cols = 8
        val rows = (entries.size + cols - 1) / cols
        val top = 72
        val cellW = width / cols
        val cellH = (height - top) / rows
        val cell = minOf(cellW, cellH)
        val labelH = 26f
        entries.forEachIndexed { i, (label, bmp) ->
            val col = i % cols
            val row = i / cols
            val cx = col * cellW + (cellW - cell) / 2f
            val cy = top + row * cellH + (cellH - cell) / 2f
            canvas.drawRect(cx, cy, cx + cell, cy + cell, cellPaint)
            val area = cell - labelH
            val scale = area / maxOf(bmp.width, bmp.height)
            val dw = bmp.width * scale
            val dh = bmp.height * scale
            val dx = cx + (cell - dw) / 2f
            val dy = cy + (area - dh) / 2f
            canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), null)
            canvas.drawText(label, cx + cell / 2f, cy + cell - 6f, labelPaint)
        }
    }

    private fun buildAssetList(): List<Pair<String, Bitmap>> {
        val a = assets
        val list = mutableListOf<Pair<String, Bitmap>>()
        list += "Herbe" to a.grass
        list += "Route" to a.road
        list += "Marquage" to a.roadMarking
        list += "Passage pieton" to a.crosswalk
        list += "Trottoir" to a.sidewalk
        list += "Paves" to a.pavers
        list += "Quais" to a.quay
        list += "Eau (Loire)" to a.water
        list += "Toit tuiles" to a.roof
        list += "Cathedrale" to a.cathedral
        list += "Arcades" to a.arcade
        list += "Arbre" to a.tree
        list += "Lampadaire" to a.lamp
        list += "Fontaine" to a.fountain
        for (d in 0..7) list += "Camion dir $d" to a.truck[d]
        val binNames = arrayOf("Bac vert", "Bac jaune", "Sac")
        for (t in 0..2) for (f in 0..2) list += "${binNames[t]} pop$f" to a.bins[t][f]
        for (f in 0..2) list += "Eclat pop $f" to a.collectBurst[f]
        list += "Piece HUD" to a.coin
        for (f in 0..2) list += "Piece spin $f" to a.coinSpin[f]
        list += "Joystick base" to a.joystickBase
        list += "Joystick knob" to a.joystickKnob
        return list
    }
}
