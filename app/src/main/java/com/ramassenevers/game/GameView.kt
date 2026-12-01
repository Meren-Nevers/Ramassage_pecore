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

    private var viewMode = 0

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
            viewMode = (viewMode + 1) % 3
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
                        when (viewMode) {
                            0 -> renderMapView(canvas, 0f, 0f, MapManager.COLS * AssetGenerator.TILE.toFloat(), MapManager.ROWS * AssetGenerator.TILE.toFloat(), "ETAPE 3 - NEVERS 110x75 (tap: zoom centre)")
                            1 -> renderMapView(canvas, 28 * AssetGenerator.TILE.toFloat(), 0f, 92 * AssetGenerator.TILE.toFloat(), 52 * AssetGenerator.TILE.toFloat(), "ZOOM CENTRE-VILLE (tap: assets)")
                            else -> renderTestGrid(canvas)
                        }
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

    private fun renderMapView(canvas: Canvas, wx0: Float, wy0: Float, wx1: Float, wy1: Float, title: String) {
        canvas.drawColor(Color.rgb(18, 22, 30))
        canvas.drawText(title, width / 2f, 46f, titlePaint)
        val top = 72
        val scale = minOf(width / (wx1 - wx0), (height - top) / (wy1 - wy0))
        val offX = (width - (wx1 - wx0) * scale) / 2f
        val offY = (height - top - (wy1 - wy0) * scale) / 2f
        val camX = wx0 - offX / scale
        val camY = wy0 - (top + offY) / scale
        map.draw(canvas, camX, camY, scale, width, height)
        val truckBmp = assets.truck[0]
        val sx = (map.spawnX - truckBmp.width / 2f - camX) * scale
        val sy = (map.spawnY - truckBmp.height / 2f - camY) * scale
        canvas.drawBitmap(truckBmp, null, RectF(sx, sy, sx + truckBmp.width * scale, sy + truckBmp.height * scale), null)
        val labels = arrayOf(
            "Cathedrale St-Cyr" to (55 to 8),
            "Palais ducal" to (43 to 22),
            "Pl. de la Republique" to (56 to 24),
            "Cours de la Republique" to (55 to 60),
            "R. Saint-Martin" to (65 to 30),
            "Pl. Carnot (arcades)" to (65 to 44),
            "R. de la Revenderie" to (85 to 41),
            "Pont de Loire" to (55 to 70),
            "La Loire" to (30 to 72),
            "La Nievre" to (4 to 30)
        )
        for ((text, pos) in labels) {
            val (tx, ty) = pos
            canvas.drawText(text, (tx * AssetGenerator.TILE + 16 - camX) * scale, (ty * AssetGenerator.TILE + 20 - camY) * scale, mapLabelPaint)
        }
    }

    private fun renderTestGrid(canvas: Canvas) {
        canvas.drawColor(Color.rgb(18, 22, 30))
        canvas.drawText("ETAPE 3 - ASSETS PROCEDURAUX (tap: carte)", width / 2f, 46f, titlePaint)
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
        list += "Toit tuiles 2" to a.roof2
        list += "Cathedrale" to a.cathedral
        list += "Palais ducal" to a.palais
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
