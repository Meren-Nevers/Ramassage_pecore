package com.ramassenevers.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import java.util.Random

class GameAssets {
    lateinit var grass: Bitmap
    lateinit var road: Bitmap
    lateinit var roadMarking: Bitmap
    lateinit var crosswalk: Bitmap
    lateinit var sidewalk: Bitmap
    lateinit var pavers: Bitmap
    lateinit var quay: Bitmap
    lateinit var water: Bitmap
    lateinit var roof: Bitmap
    lateinit var roof2: Bitmap
    lateinit var cathedral: Bitmap
    lateinit var palais: Bitmap
    lateinit var arcade: Bitmap
    lateinit var tree: Bitmap
    lateinit var lamp: Bitmap
    lateinit var fountain: Bitmap
    lateinit var truck: Array<Bitmap>
    lateinit var bins: Array<Array<Bitmap>>
    lateinit var collectBurst: Array<Bitmap>
    lateinit var coin: Bitmap
    lateinit var coinSpin: Array<Bitmap>
    lateinit var joystickBase: Bitmap
    lateinit var joystickKnob: Bitmap
}

object AssetGenerator {

    const val TILE = 32
    private const val TRUCK_SIZE = 48

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun generate(): GameAssets {
        val a = GameAssets()
        a.grass = makeGrass()
        a.road = makeRoad()
        a.roadMarking = makeRoadMarking()
        a.crosswalk = makeCrosswalk()
        a.sidewalk = makeSidewalk()
        a.pavers = makePavers()
        a.quay = makeQuay()
        a.water = makeWater()
        a.roof = makeRoof()
        a.roof2 = makeRoof2()
        a.cathedral = makeCathedral()
        a.palais = makePalais()
        a.arcade = makeArcade()
        a.tree = makeTree()
        a.lamp = makeLamp()
        a.fountain = makeFountain()
        a.truck = makeTruck()
        a.bins = makeBins()
        a.collectBurst = makeCollectBurst()
        a.coin = makeCoin()
        a.coinSpin = makeCoinSpin()
        a.joystickBase = makeJoystickBase()
        a.joystickKnob = makeJoystickKnob()
        return a
    }

    private fun newBitmap(w: Int, h: Int): Pair<Bitmap, Canvas> {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        return b to Canvas(b)
    }

    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Long) {
        fill.color = color.toInt()
        c.drawRect(x, y, x + w, y + h, fill)
    }

    private fun rectOutline(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Long, strokeW: Float) {
        stroke.color = color.toInt()
        stroke.strokeWidth = strokeW
        c.drawRect(x, y, x + w, y + h, stroke)
    }

    private fun roundRect(c: Canvas, x: Float, y: Float, w: Float, h: Float, r: Float, color: Long, outline: Long, outlineW: Float) {
        fill.color = color.toInt()
        c.drawRoundRect(RectF(x, y, x + w, y + h), r, r, fill)
        stroke.color = outline.toInt()
        stroke.strokeWidth = outlineW
        c.drawRoundRect(RectF(x, y, x + w, y + h), r, r, stroke)
    }

    private fun circle(c: Canvas, cx: Float, cy: Float, r: Float, color: Long) {
        fill.color = color.toInt()
        c.drawCircle(cx, cy, r, fill)
    }

    private fun circleOutline(c: Canvas, cx: Float, cy: Float, r: Float, color: Long, w: Float) {
        stroke.color = color.toInt()
        stroke.strokeWidth = w
        c.drawCircle(cx, cy, r, stroke)
    }

    private fun makeGrass(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        val rnd = Random(7)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFF7CCB50)
        for (i in 0 until 7) rect(c, rnd.nextInt(26).toFloat(), rnd.nextInt(26).toFloat(), 5f, 4f, 0xFF58A838)
        for (i in 0 until 9) rect(c, rnd.nextInt(30).toFloat(), rnd.nextInt(30).toFloat(), 2f, 3f, 0xFFA8E878)
        return b
    }

    private fun makeRoad(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        val rnd = Random(13)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFF55555E)
        for (i in 0 until 10) rect(c, rnd.nextInt(30).toFloat(), rnd.nextInt(30).toFloat(), 3f, 2f, 0xFF4A4A52)
        for (i in 0 until 8) rect(c, rnd.nextInt(30).toFloat(), rnd.nextInt(30).toFloat(), 2f, 2f, 0xFF63636E)
        return b
    }

    private fun makeRoadMarking(): Bitmap {
        val b = makeRoad()
        val c = Canvas(b)
        for (y in intArrayOf(2, 13, 24)) rect(c, 14f, y.toFloat(), 4f, 7f, 0xFFF0F0F0)
        return b
    }

    private fun makeCrosswalk(): Bitmap {
        val b = makeRoad()
        val c = Canvas(b)
        for (y in intArrayOf(4, 12, 20, 28)) rect(c, 2f, y.toFloat(), 28f, 4f, 0xFFF0F0F0)
        return b
    }

    private fun makeSidewalk(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        val rnd = Random(21)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFFC4C4BC)
        for (i in 0 until 8) rect(c, rnd.nextInt(28).toFloat(), rnd.nextInt(28).toFloat(), 4f, 3f, 0xFFB0B0A8)
        for (p in intArrayOf(0, 16, 30)) {
            rect(c, 0f, p.toFloat(), TILE.toFloat(), 2f, 0xFF9A9A92)
            rect(c, p.toFloat(), 0f, 2f, TILE.toFloat(), 0xFF9A9A92)
        }
        return b
    }

    private fun makePavers(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFF8F6B3A)
        for (row in 0..3) {
            val y = row * 8f
            val offset = if (row % 2 == 0) 0f else 8f
            var x = -8f + offset
            while (x < TILE) {
                rect(c, x + 1f, y + 1f, 14f, 6f, 0xFFD4B57A)
                rect(c, x + 3f, y + 2f, 4f, 2f, 0xFFE0C48C)
                x += 16f
            }
        }
        return b
    }

    private fun makeQuay(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        rect(c, 0f, 0f, TILE.toFloat(), 26f, 0xFFBDB49A)
        rect(c, 0f, 8f, TILE.toFloat(), 2f, 0xFF9A9078)
        rect(c, 0f, 17f, TILE.toFloat(), 2f, 0xFF9A9078)
        for (x in intArrayOf(8, 24)) rect(c, x.toFloat(), 0f, 2f, 8f, 0xFF9A9078)
        for (x in intArrayOf(0, 16)) rect(c, x.toFloat(), 9f, 2f, 8f, 0xFF9A9078)
        rect(c, 0f, 26f, TILE.toFloat(), 6f, 0xFF3E7BC4)
        rect(c, 0f, 26f, TILE.toFloat(), 2f, 0xFF7FB8F0)
        rect(c, 6f, 28f, 5f, 1.5f, 0xFFD6ECFF)
        rect(c, 21f, 29f, 5f, 1.5f, 0xFFD6ECFF)
        return b
    }

    private fun makeWater(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        val rnd = Random(99)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFF3E7BC4)
        for (i in 0 until 5) rect(c, rnd.nextInt(22).toFloat(), rnd.nextInt(28).toFloat(), 9f, 3f, 0xFF2E5EA8)
        for (i in 0 until 6) rect(c, rnd.nextInt(26).toFloat(), rnd.nextInt(29).toFloat(), 6f, 2f, 0xFF7FB8F0)
        for (i in 0 until 4) rect(c, rnd.nextInt(30).toFloat(), rnd.nextInt(30).toFloat(), 2f, 2f, 0xFFD6ECFF)
        return b
    }

    private fun makeRoof(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFFD96A2B)
        for (row in 0..3) {
            val y = row * 8f
            rect(c, 0f, y, TILE.toFloat(), 2f, 0xFFF49B5C)
            rect(c, 0f, y + 6f, TILE.toFloat(), 2f, 0xFFA84718)
            val offset = if (row % 2 == 0) 8f else 0f
            var x = offset
            while (x < TILE) {
                rect(c, x, y + 2f, 2f, 4f, 0xFFB04E1E)
                x += 16f
            }
        }
        return b
    }

    private fun makeRoof2(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFFB5542A)
        for (row in 0..3) {
            val y = row * 8f
            rect(c, 0f, y, TILE.toFloat(), 2f, 0xFFD97B4A)
            rect(c, 0f, y + 6f, TILE.toFloat(), 2f, 0xFF8A3A1A)
            val offset = if (row % 2 == 0) 8f else 0f
            var x = offset
            while (x < TILE) {
                rect(c, x, y + 2f, 2f, 4f, 0xFF9A4522)
                x += 16f
            }
        }
        return b
    }

    private fun makePalais(): Bitmap {
        val (b, c) = newBitmap(128, 80)
        rect(c, 0f, 0f, 128f, 80f, 0xFFC9622F)
        for (row in 0..9) {
            val y = row * 8f
            if (y >= 80f) break
            rect(c, 0f, y, 128f, 2f, 0xFFE08A50)
            if (y + 6f < 80f) rect(c, 0f, y + 6f, 128f, 2f, 0xFF9A4522)
            val offset = if (row % 2 == 0) 8f else 0f
            var x = offset
            while (x < 128) {
                rect(c, x, y + 2f, 2f, 4f, 0xFFA84E28)
                x += 16f
            }
        }
        rect(c, 0f, 68f, 128f, 12f, 0xFFD8D2C0)
        rect(c, 0f, 68f, 128f, 2f, 0xFF8F8672)
        roundRect(c, 8f, 8f, 20f, 20f, 2f, 0xFFB5542A, 0xFF6E3418, 2f)
        circle(c, 18f, 18f, 4f, 0xFF6E3418)
        rectOutline(c, 1.5f, 1.5f, 125f, 77f, 0xFF6E3418, 3f)
        return b
    }

    private fun makeCathedral(): Bitmap {
        val (b, c) = newBitmap(96, 96)
        rect(c, 0f, 0f, 96f, 96f, 0xFFD8D2C0)
        rectOutline(c, 1.5f, 1.5f, 93f, 93f, 0xFF6E6852, 3f)
        roundRect(c, 40f, 8f, 16f, 80f, 4f, 0xFF7A8699, 0xFF4A5262, 2f)
        roundRect(c, 8f, 40f, 80f, 16f, 4f, 0xFF7A8699, 0xFF4A5262, 2f)
        circle(c, 48f, 86f, 9f, 0xFF7A8699)
        circleOutline(c, 48f, 86f, 9f, 0xFF4A5262, 2f)
        roundRect(c, 16f, 8f, 16f, 16f, 3f, 0xFF8A94A6, 0xFF4A5262, 2f)
        roundRect(c, 64f, 8f, 16f, 16f, 3f, 0xFF8A94A6, 0xFF4A5262, 2f)
        circle(c, 24f, 16f, 3f, 0xFF4A5262)
        circle(c, 72f, 16f, 3f, 0xFF4A5262)
        for (i in 0 until 9) {
            rect(c, 43f, 14f + i * 8f, 3f, 4f, 0xFF5E6878)
            rect(c, 50f, 14f + i * 8f, 3f, 4f, 0xFF5E6878)
        }
        return b
    }

    private fun makeArcade(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        rect(c, 0f, 0f, TILE.toFloat(), TILE.toFloat(), 0xFFC4B490)
        rect(c, 0f, 20f, TILE.toFloat(), 2f, 0xFFA89878)
        rect(c, 0f, 28f, TILE.toFloat(), 2f, 0xFFA89878)
        rect(c, 10f, 12f, 2f, 8f, 0xFFA89878)
        rect(c, 24f, 12f, 2f, 8f, 0xFFA89878)
        rect(c, 0f, 0f, TILE.toFloat(), 12f, 0xFFE8E0CC)
        rect(c, 0f, 10f, TILE.toFloat(), 2f, 0xFF8F6B3A)
        for (x in intArrayOf(3, 11, 19, 27)) rect(c, x.toFloat(), 2f, 4f, 8f, 0xFF6E6852)
        return b
    }

    private fun makeTree(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        circle(c, 16f, 15f, 10f, 0xFF2E8B2E)
        circleOutline(c, 16f, 15f, 10f, 0xFF1E5E1E, 2f)
        circle(c, 9f, 19f, 5f, 0xFF2E8B2E)
        circleOutline(c, 9f, 19f, 5f, 0xFF1E5E1E, 2f)
        circle(c, 23f, 19f, 5f, 0xFF2E8B2E)
        circleOutline(c, 23f, 19f, 5f, 0xFF1E5E1E, 2f)
        circle(c, 13f, 11f, 4f, 0xFF58C24A)
        circle(c, 20f, 12f, 2.5f, 0xFF58C24A)
        return b
    }

    private fun makeLamp(): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        circle(c, 16f, 12f, 8f, Color.argb(110, 0xFF, 0xE0, 0x66).toLong())
        circle(c, 16f, 12f, 5f, 0xFFFFE066)
        circleOutline(c, 16f, 12f, 5f, 0xFF7A5200, 2f)
        rect(c, 15f, 16f, 2f, 12f, 0xFF555555)
        circle(c, 16f, 28f, 3f, 0xFF333333)
        return b
    }

    private fun makeFountain(): Bitmap {
        val (b, c) = newBitmap(48, 48)
        circle(c, 24f, 24f, 22f, 0xFFB8B8B0)
        circleOutline(c, 24f, 24f, 22f, 0xFF6E6E66, 3f)
        circle(c, 24f, 24f, 16f, 0xFF4A90D9)
        circleOutline(c, 24f, 24f, 16f, 0xFF2E5EA8, 2f)
        circle(c, 24f, 24f, 5f, 0xFFBFE3FF)
        circleOutline(c, 24f, 24f, 5f, 0xFF2E5EA8, 1.5f)
        circle(c, 18f, 18f, 2f, 0xFFD6ECFF)
        circle(c, 30f, 29f, 2f, 0xFFD6ECFF)
        circle(c, 29f, 17f, 1.5f, 0xFFD6ECFF)
        return b
    }

    private fun wheel(c: Canvas, cx: Float, cy: Float, angleDeg: Float) {
        c.save()
        c.rotate(angleDeg, cx, cy)
        roundRect(c, cx - 3f, cy - 6f, 6f, 12f, 2f, 0xFF1A1A1A, 0xFF000000, 1.5f)
        rect(c, cx - 1f, cy - 2f, 2f, 4f, 0xFF777777)
        c.restore()
    }

    private fun makeTruckBase(): Bitmap {
        val (b, c) = newBitmap(TRUCK_SIZE, TRUCK_SIZE)
        roundRect(c, 8f, 3f, 32f, 42f, 4f, 0xFF3A3A3A, 0xFF111111, 2f)
        roundRect(c, 10f, 24f, 28f, 19f, 3f, 0xFF4CAF50, 0xFF1B5E20, 2f)
        rect(c, 10f, 24f, 28f, 3f, 0xFF81C784)
        for (x in intArrayOf(16, 22, 28, 34)) rect(c, x.toFloat(), 28f, 2f, 12f, 0xFF2E7D32)
        roundRect(c, 10f, 5f, 28f, 17f, 3f, 0xFFF2F2F2, 0xFF111111, 2f)
        roundRect(c, 13f, 7f, 22f, 6f, 2f, 0xFF7FB8F0, 0xFF2E5EA8, 1.5f)
        rect(c, 15f, 8f, 9f, 2f, 0xFFFFFFFF)
        rect(c, 11f, 3.5f, 5f, 3f, 0xFFFFF9C4)
        rect(c, 32f, 3.5f, 5f, 3f, 0xFFFFF9C4)
        rect(c, 8f, 2f, 32f, 2f, 0xFF888888)
        wheel(c, 5f, 12f, -18f)
        wheel(c, 43f, 12f, 18f)
        wheel(c, 5f, 36f, 0f)
        wheel(c, 43f, 36f, 0f)
        return b
    }

    private fun makeTruck(): Array<Bitmap> {
        val base = makeTruckBase()
        return Array(8) { d ->
            val (b, c) = newBitmap(TRUCK_SIZE, TRUCK_SIZE)
            c.rotate(d * 45f, TRUCK_SIZE / 2f, TRUCK_SIZE / 2f)
            c.drawBitmap(base, 0f, 0f, null)
            b
        }
    }

    private fun makeBin(type: Int): Bitmap {
        val (b, c) = newBitmap(TILE, TILE)
        when (type) {
            0 -> {
                roundRect(c, 8f, 12f, 16f, 16f, 2f, 0xFF4CAF50, 0xFF1B5E20, 2f)
                roundRect(c, 6f, 8f, 20f, 6f, 2f, 0xFF2E7D32, 0xFF1B5E20, 2f)
                rect(c, 13f, 5f, 6f, 4f, 0xFF1B5E20)
                rect(c, 12f, 16f, 2f, 9f, 0xFF2E7D32)
                rect(c, 18f, 16f, 2f, 9f, 0xFF2E7D32)
                rect(c, 10f, 28f, 4f, 3f, 0xFF222222)
                rect(c, 18f, 28f, 4f, 3f, 0xFF222222)
                rect(c, 10f, 14f, 4f, 2f, 0xFF81C784)
            }
            1 -> {
                roundRect(c, 8f, 12f, 16f, 16f, 2f, 0xFFF2C230, 0xFF8A6A10, 2f)
                roundRect(c, 6f, 8f, 20f, 6f, 2f, 0xFFC89A1E, 0xFF8A6A10, 2f)
                rect(c, 13f, 5f, 6f, 4f, 0xFF8A6A10)
                rect(c, 12f, 16f, 2f, 9f, 0xFFC89A1E)
                rect(c, 18f, 16f, 2f, 9f, 0xFFC89A1E)
                rect(c, 10f, 28f, 4f, 3f, 0xFF222222)
                rect(c, 18f, 28f, 4f, 3f, 0xFF222222)
                rect(c, 10f, 14f, 4f, 2f, 0xFFFFE082)
            }
            else -> {
                roundRect(c, 8f, 13f, 16f, 15f, 5f, 0xFFA9743B, 0xFF5E3A16, 2f)
                circle(c, 16f, 10f, 4f, 0xFF7A4E24)
                circleOutline(c, 16f, 10f, 4f, 0xFF5E3A16, 1.5f)
                rect(c, 13f, 12f, 6f, 3f, 0xFF7A4E24)
                rect(c, 11f, 17f, 10f, 2f, 0xFFC89A6A)
            }
        }
        return b
    }

    private fun makeBins(): Array<Array<Bitmap>> {
        return Array(3) { t ->
            val base = makeBin(t)
            Array(3) { f ->
                if (f == 0) {
                    base
                } else {
                    val (b, c) = newBitmap(TILE, TILE)
                    val scale = 1f + f * 0.35f
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 255 - f * 100 }
                    c.save()
                    c.scale(scale, scale, TILE / 2f, TILE / 2f)
                    c.drawBitmap(base, 0f, 0f, p)
                    c.restore()
                    b
                }
            }
        }
    }

    private fun makeCollectBurst(): Array<Bitmap> {
        return Array(3) { f ->
            val (b, c) = newBitmap(TILE, TILE)
            val r = 5f + f * 5f
            val alpha = 255 - f * 70
            circle(c, 16f, 16f, r, Color.argb(alpha, 0xFF, 0xD5, 0x4A).toLong())
            circleOutline(c, 16f, 16f, r, Color.argb(alpha, 0xB8, 0x86, 0x0B).toLong(), 2f)
            stroke.color = Color.argb(alpha, 0xFF, 0xEC, 0xB3)
            stroke.strokeWidth = 2f
            for (k in 0..3) {
                c.save()
                c.rotate(k * 45f + f * 12f, 16f, 16f)
                c.drawRect(15f, 16f - r - 6f, 2f, 6f, stroke)
                c.restore()
            }
            b
        }
    }

    private fun makeCoin(): Bitmap {
        val (b, c) = newBitmap(24, 24)
        circle(c, 12f, 12f, 10f, 0xFFF8B800)
        circleOutline(c, 12f, 12f, 10f, 0xFF7A5200, 2f)
        circle(c, 12f, 12f, 6.5f, 0xFFFFE680)
        circle(c, 9.5f, 9.5f, 2f, 0xFFFFF8DC)
        return b
    }

    private fun makeCoinSpin(): Array<Bitmap> {
        return arrayOf(20, 12, 4).map { w ->
            val (b, c) = newBitmap(24, 24)
            val rx = w / 2f
            fill.color = 0xFFF8B800.toInt()
            c.drawOval(RectF(12f - rx, 2f, 12f + rx, 22f), fill)
            stroke.color = 0xFF7A5200.toInt()
            stroke.strokeWidth = 2f
            c.drawOval(RectF(12f - rx, 2f, 12f + rx, 22f), stroke)
            if (w >= 12) {
                fill.color = 0xFFFFE680.toInt()
                c.drawOval(RectF(12f - rx + 2f, 4f, 12f + rx - 2f, 20f), fill)
            }
            b
        }.toTypedArray()
    }

    private fun makeJoystickBase(): Bitmap {
        val (b, c) = newBitmap(128, 128)
        circle(c, 64f, 64f, 58f, Color.argb(120, 0x33, 0x41, 0x5C).toLong())
        circleOutline(c, 64f, 64f, 58f, Color.argb(220, 0xFF, 0xFF, 0xFF).toLong(), 3f)
        circleOutline(c, 64f, 64f, 40f, Color.argb(90, 0xFF, 0xFF, 0xFF).toLong(), 2f)
        return b
    }

    private fun makeJoystickKnob(): Bitmap {
        val (b, c) = newBitmap(64, 64)
        circle(c, 32f, 32f, 27f, 0xFFE8E8E8)
        circleOutline(c, 32f, 32f, 27f, 0xFF222222, 3f)
        circle(c, 25f, 25f, 8f, 0xFFFFFFFF)
        return b
    }
}
