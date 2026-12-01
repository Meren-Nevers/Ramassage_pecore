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
        const val COLS = 60
        const val ROWS = 40
    }

    val tiles = Array(ROWS) { Array(COLS) { TileType.GRASS } }
    val decor = mutableListOf<Decor>()
    val specials = mutableListOf<Special>()

    val spawnX = (36 * AssetGenerator.TILE + AssetGenerator.TILE / 2).toFloat()
    val spawnY = (19 * AssetGenerator.TILE + AssetGenerator.TILE / 2).toFloat()

    init {
        build()
    }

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
                val l = (tx * AssetGenerator.TILE - camX) * scale
                val t = (ty * AssetGenerator.TILE - camY) * scale
                canvas.drawBitmap(bitmapFor(tiles[ty][tx]), null, RectF(l, t, l + ts, t + ts), null)
            }
        }
        for (s in specials) {
            val l = (s.px - camX) * scale
            val t = (s.py - camY) * scale
            canvas.drawBitmap(s.bitmap, null, RectF(l, t, l + s.w * scale, t + s.h * scale), null)
        }
        val sorted = decor.sortedBy { it.ty }
        for (d in sorted) {
            val bmp = when (d.type) {
                Decor.TREE -> assets.tree
                Decor.LAMP -> assets.lamp
                else -> assets.fountain
            }
            val l = (d.tx * AssetGenerator.TILE + AssetGenerator.TILE / 2f - bmp.width / 2f - camX) * scale
            val t = (d.ty * AssetGenerator.TILE + AssetGenerator.TILE - bmp.height - camY) * scale
            canvas.drawBitmap(bmp, null, RectF(l, t, l + bmp.width * scale, t + bmp.height * scale), null)
        }
    }

    private fun fillRect(x0: Int, y0: Int, x1: Int, y1: Int, t: TileType) {
        for (y in y0..y1) for (x in x0..x1) tiles[y][x] = t
    }

    private fun build() {
        for (x in 0 until COLS) {
            tiles[36][x] = TileType.QUAY
            tiles[37][x] = TileType.WATER
            tiles[38][x] = TileType.WATER
            tiles[39][x] = TileType.WATER
        }
        roadV(32, 33, 0, 35)
        roadV(9, 10, 0, 35)
        roadV(47, 48, 0, 35)
        roadH(18, 19, 0, COLS - 1)
        for (x in 12..52) {
            tiles[26][x] = TileType.ROAD_MARKING
            tiles[27][x] = TileType.ROAD
        }
        for (x in 35 until COLS) {
            tiles[8][x] = TileType.ROAD_MARKING
            tiles[9][x] = TileType.ROAD
        }
        for (x in 32..34) {
            tiles[16][x] = TileType.CROSSWALK
            tiles[17][x] = TileType.CROSSWALK
        }
        for (y in 18..20) for (x in 29..31) tiles[y][x] = TileType.CROSSWALK
        for (y in 24..25) for (x in 47..49) tiles[y][x] = TileType.CROSSWALK
        sidewalkAroundRoads()
        fillRect(22, 11, 30, 16, TileType.PAVERS)
        for (y in 10..17) {
            tiles[y][21] = TileType.SIDEWALK
            tiles[y][31] = TileType.SIDEWALK
        }
        for (x in 21..31) {
            tiles[10][x] = TileType.SIDEWALK
            tiles[17][x] = TileType.SIDEWALK
        }
        fillRect(39, 22, 45, 25, TileType.PAVERS)
        for (x in 39..45) tiles[22][x] = TileType.ARCADE
        for (y in 21..25) {
            tiles[y][38] = TileType.SIDEWALK
            tiles[y][46] = TileType.SIDEWALK
        }
        for (x in 38..46) tiles[21][x] = TileType.SIDEWALK
        fillRect(24, 3, 30, 8, TileType.ROOF)
        specials += Special(
            assets.cathedral,
            24 * AssetGenerator.TILE.toFloat(),
            3 * AssetGenerator.TILE.toFloat(),
            96f,
            96f
        )
        for (y in 1..35) for (x in 1 until COLS - 1) {
            if (tiles[y][x] == TileType.GRASS) {
                val inPark = (x in 51..58 && y in 2..17) || (x in 1..7 && y in 22..34)
                if (!inPark) tiles[y][x] = TileType.ROOF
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

    private fun roadH(y0: Int, mark: Int, x0: Int, x1: Int) {
        for (x in x0..x1) {
            tiles[y0][x] = TileType.ROAD
            tiles[y0 + 1][x] = TileType.ROAD
            tiles[y0 + 2][x] = TileType.ROAD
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
            52 to 3, 56 to 5, 54 to 11, 57 to 13, 55 to 16,
            2 to 24, 5 to 28, 3 to 31, 6 to 33,
            5 to 0, 15 to 0, 25 to 0, 45 to 0, 55 to 0,
            0 to 16, 0 to 23, 0 to 31,
            59 to 5, 59 to 15, 59 to 24
        )
        for ((x, y) in trees) decor += Decor(Decor.TREE, x, y)
        val lamps = arrayOf(
            31 to 4, 35 to 4, 31 to 12, 35 to 12, 31 to 24, 35 to 24, 31 to 33, 35 to 33,
            6 to 17, 18 to 17, 40 to 17, 55 to 17
        )
        for ((x, y) in lamps) decor += Decor(Decor.LAMP, x, y)
        decor += Decor(Decor.FOUNTAIN, 26, 13)
        decor += Decor(Decor.FOUNTAIN, 42, 23)
    }
}
