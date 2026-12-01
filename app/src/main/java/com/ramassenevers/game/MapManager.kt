package com.ramassenevers.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

enum class TileType(val solid: Boolean) {
    GRASS(false),
    ROAD(false),
    ROAD_MARKING(false),
    CROSSWALK(false),
    SIDEWALK(false),
    PAVERS(false),
    QUAY(false),
    WATER(true),
    ROOF(true),
    ARCADE(true)
}

class Decor(val type: Int, val tx: Int, val ty: Int) {
    companion object {
        const val TREE = 0
        const val LAMP = 1
        const val FOUNTAIN = 2
    }
}

class Special(val bitmap: Bitmap, val px: Float, val py: Float, val w: Float, val h: Float)

class MapManager(private val assets: GameAssets) {

    companion object {
        const val COLS = 110
        const val ROWS = 75
    }

    val tiles = Array(ROWS) { Array(COLS) { TileType.GRASS } }
    val decor = mutableListOf<Decor>()
    val specials = mutableListOf<Special>()

    val spawnX = (55 * AssetGenerator.TILE + AssetGenerator.TILE / 2).toFloat()
    val spawnY = (33 * AssetGenerator.TILE + AssetGenerator.TILE / 2).toFloat()

    init {
        build()
    }

    fun waterY(x: Int): Int = 64 + (COLS - 1 - x) / 22

    fun tileAt(tx: Int, ty: Int): TileType {
        if (tx < 0 || ty < 0 || tx >= COLS || ty >= ROWS) return TileType.WATER
        return tiles[ty][tx]
    }

    fun isSolid(tx: Int, ty: Int): Boolean = tileAt(tx, ty).solid

    fun isSolidPixel(px: Float, py: Float): Boolean =
        isSolid((px / AssetGenerator.TILE).toInt(), (py / AssetGenerator.TILE).toInt())

    fun collidesCircle(cx: Float, cy: Float, r: Float): Boolean {
        return isSolidPixel(cx, cy) ||
            isSolidPixel(cx - r, cy - r) ||
            isSolidPixel(cx + r, cy - r) ||
            isSolidPixel(cx - r, cy + r) ||
            isSolidPixel(cx + r, cy + r)
    }

    fun bitmapFor(t: TileType): Bitmap = when (t) {
        TileType.GRASS -> assets.grass
        TileType.ROAD -> assets.road
        TileType.ROAD_MARKING -> assets.roadMarking
        TileType.CROSSWALK -> assets.crosswalk
        TileType.SIDEWALK -> assets.sidewalk
        TileType.PAVERS -> assets.pavers
        TileType.QUAY -> assets.quay
        TileType.WATER -> assets.water
        TileType.ROOF -> assets.roof
        TileType.ARCADE -> assets.arcade
    }

    fun draw(canvas: Canvas, camX: Float, camY: Float, scale: Float, viewW: Int, viewH: Int) {
        val ts = AssetGenerator.TILE * scale
        val tx0 = maxOf(0, (camX / ts).toInt())
        val ty0 = maxOf(0, (camY / ts).toInt())
        val tx1 = minOf(COLS - 1, ((camX + viewW / scale) / ts).toInt() + 1)
        val ty1 = minOf(ROWS - 1, ((camY + viewH / scale) / ts).toInt() + 1)
        for (ty in ty0..ty1) {
            for (tx in tx0..tx1) {
                val t = tiles[ty][tx]
                val bmp = if (t == TileType.ROOF && (tx * 31 + ty * 17) % 7 == 0) assets.roof2 else bitmapFor(t)
                val l = (tx * AssetGenerator.TILE - camX) * scale
                val tp = (ty * AssetGenerator.TILE - camY) * scale
                canvas.drawBitmap(bmp, null, RectF(l, tp, l + ts, tp + ts), null)
            }
        }
        for (s in specials) {
            val l = (s.px - camX) * scale
            val tp = (s.py - camY) * scale
            canvas.drawBitmap(s.bitmap, null, RectF(l, tp, l + s.w * scale, tp + s.h * scale), null)
        }
        val sorted = decor.sortedBy { it.ty }
        for (d in sorted) {
            val bmp = when (d.type) {
                Decor.TREE -> assets.tree
                Decor.LAMP -> assets.lamp
                else -> assets.fountain
            }
            val l = (d.tx * AssetGenerator.TILE + AssetGenerator.TILE / 2f - bmp.width / 2f - camX) * scale
            val tp = (d.ty * AssetGenerator.TILE + AssetGenerator.TILE - bmp.height - camY) * scale
            canvas.drawBitmap(bmp, null, RectF(l, tp, l + bmp.width * scale, tp + bmp.height * scale), null)
        }
    }

    private fun fillRect(x0: Int, y0: Int, x1: Int, y1: Int, t: TileType) {
        for (y in y0..y1) for (x in x0..x1) tiles[y][x] = t
    }

    private fun build() {
        for (x in 0 until COLS) {
            val wy = waterY(x)
            tiles[wy - 1][x] = TileType.QUAY
            for (y in wy until ROWS) tiles[y][x] = TileType.WATER
        }
        for (y in 0 until ROWS) {
            val w = 2 + y / 15
            for (x in 2 until minOf(2 + w, COLS)) {
                if (y >= waterY(x)) break
                tiles[y][x] = TileType.WATER
            }
        }
        roadV(54, 55, 4, 74)
        roadV(64, 65, 8, 39)
        roadV(26, 27, 4, 60)
        roadV(90, 91, 4, 60)
        roadH(10, 11, 8, 46)
        roadH(10, 11, 66, 102)
        roadH(46, 47, 4, 106)
        roadH2(56, 56, 10, 88)
        roadH2(24, 24, 30, 40)
        roadH2(24, 24, 58, 88)
        roadH2(16, 16, 70, 88)
        roadH2(42, 42, 73, 96)
        roadV2(38, 38, 14, 56)
        roadV2(76, 76, 20, 45)
        for (t in 0..14) fillRect(30 + t, 24 + t, 31 + t, 25 + t, TileType.ROAD)
        for (t in 0..10) fillRect(70 + t, 24 + t, 71 + t, 25 + t, TileType.ROAD)
        for (x in 64..66) for (y in 37..38) tiles[y][x] = TileType.CROSSWALK
        for (y in 46..48) for (x in 50..53) tiles[y][x] = TileType.CROSSWALK
        for (y in 46..48) for (x in 58..61) tiles[y][x] = TileType.CROSSWALK
        sidewalkAroundRoads()
        fillRect(47, 2, 64, 15, TileType.PAVERS)
        fillRect(49, 3, 61, 13, TileType.ROOF)
        specials += Special(
            assets.cathedral,
            50 * AssetGenerator.TILE.toFloat(),
            4 * AssetGenerator.TILE.toFloat(),
            96f,
            96f
        )
        fillRect(46, 17, 63, 27, TileType.PAVERS)
        for (y in 16..28) tiles[y][45] = TileType.SIDEWALK
        for (x in 45..63) {
            tiles[16][x] = TileType.SIDEWALK
            tiles[28][x] = TileType.SIDEWALK
        }
        roadV(54, 55, 2, 27)
        for (x in 54..56) {
            tiles[16][x] = TileType.CROSSWALK
            tiles[28][x] = TileType.CROSSWALK
        }
        fillRect(41, 17, 45, 27, TileType.ROOF)
        specials += Special(
            assets.palais,
            41 * AssetGenerator.TILE.toFloat(),
            18 * AssetGenerator.TILE.toFloat(),
            128f,
            80f
        )
        fillRect(58, 40, 72, 45, TileType.PAVERS)
        for (x in 58..72) tiles[40][x] = TileType.ARCADE
        for (y in listOf(39, 40, 41, 44, 45)) {
            tiles[y][57] = TileType.SIDEWALK
            tiles[y][73] = TileType.SIDEWALK
        }
        for (x in 57..73) tiles[39][x] = TileType.SIDEWALK
        for (x in 1 until COLS - 1) {
            val yMax = waterY(x) - 2
            for (y in 1..yMax) {
                if (tiles[y][x] == TileType.GRASS) {
                    val inPark = (x in 94..107 && y in 6..30) || (x in 10..20 && y in 58..66)
                    if (!inPark) tiles[y][x] = TileType.ROOF
                }
            }
        }
        addDecor()
    }

    private fun roadV(x0: Int, mark: Int, y0: Int, y1: Int) {
        for (y in y0..y1) {
            tiles[y][x0] = TileType.ROAD
            tiles[y][x0 + 1] = TileType.ROAD
            tiles[y][x0 + 2] = TileType.ROAD
        }
        for (y in y0..y1) tiles[y][mark] = TileType.ROAD_MARKING
    }

    private fun roadV2(x0: Int, mark: Int, y0: Int, y1: Int) {
        for (y in y0..y1) {
            tiles[y][x0] = TileType.ROAD
            tiles[y][x0 + 1] = TileType.ROAD
        }
        for (y in y0..y1) tiles[y][mark] = TileType.ROAD_MARKING
    }

    private fun roadH(y0: Int, mark: Int, x0: Int, x1: Int) {
        for (x in x0..x1) {
            tiles[y0][x] = TileType.ROAD
            tiles[y0 + 1][x] = TileType.ROAD
            tiles[y0 + 2][x] = TileType.ROAD
        }
        for (x in x0..x1) tiles[mark][x] = TileType.ROAD_MARKING
    }

    private fun roadH2(y0: Int, mark: Int, x0: Int, x1: Int) {
        for (x in x0..x1) {
            tiles[y0][x] = TileType.ROAD
            tiles[y0 + 1][x] = TileType.ROAD
        }
        for (x in x0..x1) tiles[mark][x] = TileType.ROAD_MARKING
    }

    private fun sidewalkAroundRoads() {
        for (y in 0 until ROWS) for (x in 0 until COLS) {
            val t = tiles[y][x]
            if (t == TileType.ROAD || t == TileType.ROAD_MARKING) {
                for (p in arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))) {
                    val nx = x + p[0]
                    val ny = y + p[1]
                    if (nx in 0 until COLS && ny in 0 until ROWS && tiles[ny][nx] == TileType.GRASS) {
                        tiles[ny][nx] = TileType.SIDEWALK
                    }
                }
            }
        }
    }

    private fun addDecor() {
        val trees = arrayOf(
            96 to 8, 100 to 12, 105 to 9, 97 to 18, 103 to 22, 99 to 26, 106 to 28,
            12 to 60, 16 to 62, 19 to 59, 13 to 64, 18 to 65,
            12 to 0, 35 to 0, 60 to 0, 80 to 0, 98 to 0, 107 to 0,
            0 to 15, 0 to 35, 0 to 55,
            109 to 10, 109 to 30, 109 to 50
        )
        for ((x, y) in trees) decor += Decor(Decor.TREE, x, y)
        val lamps = arrayOf(
            53 to 8, 57 to 8, 53 to 32, 57 to 32, 53 to 52, 57 to 52, 53 to 62,
            12 to 45, 30 to 49, 48 to 45, 72 to 49, 86 to 45, 100 to 49,
            63 to 13, 67 to 13, 63 to 23, 67 to 23, 63 to 34
        )
        for ((x, y) in lamps) decor += Decor(Decor.LAMP, x, y)
        decor += Decor(Decor.FOUNTAIN, 50, 22)
        decor += Decor(Decor.FOUNTAIN, 62, 43)
    }
}
