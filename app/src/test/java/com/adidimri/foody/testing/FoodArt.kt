package com.adidimri.foody.testing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import kotlin.random.Random

/**
 * Simple top-down illustrations of each [TestData] dish, drawn with android.graphics so the
 * screenshots have pictures without bundling or downloading any photos.
 */
object FoodArt {

    const val WIDTH = 640
    const val HEIGHT = 480

    fun forUrl(url: String): Bitmap {
        val id = Regex("(\\d+)").find(url)?.value?.toIntOrNull() ?: 0
        return draw(id)
    }

    fun draw(recipeId: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val random = Random(recipeId)
        val cx = WIDTH / 2f
        val cy = HEIGHT / 2f
        when (recipeId) {
            TestData.shakshuka.id -> shakshuka(canvas, cx, cy, random)
            TestData.buddhaBowl.id -> buddhaBowl(canvas, cx, cy, random)
            TestData.pastaPomodoro.id -> pasta(canvas, cx, cy, random)
            TestData.lemonSalmon.id -> salmon(canvas, cx, cy, random)
            TestData.pancakes.id -> pancakes(canvas, cx, cy, random)
            else -> {
                table(canvas, 0xFF8D6E63.toInt(), 0xFF5D4037.toInt())
                plate(canvas, cx, cy, 190f)
                circle(canvas, cx, cy, 130f, 0xFFFFB74D.toInt())
            }
        }
        return bitmap
    }

    private fun shakshuka(c: Canvas, cx: Float, cy: Float, r: Random) {
        table(c, 0xFF455A64.toInt(), 0xFF263238.toInt())
        // Cast-iron pan with handle.
        val pan = paint(0xFF212121.toInt())
        c.drawRoundRect(RectF(cx + 170f, cy - 22f, cx + 330f, cy + 22f), 20f, 20f, pan)
        shadow(c, cx, cy, 205f)
        circle(c, cx, cy, 205f, 0xFF2B2B2B.toInt())
        circle(c, cx, cy, 185f, 0xFFB23A12.toInt())
        // Chunky sauce.
        repeat(60) {
            val (x, y) = pointIn(r, cx, cy, 170f)
            circle(c, x, y, r.nextInt(8, 22).toFloat(), if (r.nextBoolean()) 0xFFC94A1B.toInt() else 0xFF9E2F0C.toInt())
        }
        // Eggs.
        listOf(-80f to -70f, 70f to -80f, 0f to 10f, -90f to 75f, 85f to 70f).forEach { (dx, dy) ->
            circle(c, cx + dx, cy + dy, 44f, 0xFFFFF8E1.toInt())
            circle(c, cx + dx + 4f, cy + dy - 3f, 18f, 0xFFFFB300.toInt())
        }
        // Feta and herbs.
        repeat(26) {
            val (x, y) = pointIn(r, cx, cy, 170f)
            c.drawRect(x, y, x + 12f, y + 10f, paint(0xFFFAFAFA.toInt()))
        }
        herbs(c, cx, cy, 170f, r, 40)
    }

    private fun buddhaBowl(c: Canvas, cx: Float, cy: Float, r: Random) {
        table(c, 0xFFD7CCC8.toInt(), 0xFFBCAAA4.toInt())
        shadow(c, cx, cy, 205f)
        circle(c, cx, cy, 205f, 0xFF5C6BC0.toInt())
        circle(c, cx, cy, 185f, 0xFFF5F5F5.toInt())
        val colors = listOf(0xFF7CB342, 0xFFFF8F00, 0xFF8E24AA, 0xFFE0C097, 0xFFE53935).map { it.toInt() }
        val oval = RectF(cx - 175f, cy - 175f, cx + 175f, cy + 175f)
        colors.forEachIndexed { i, color -> c.drawArc(oval, i * 72f, 72f, true, paint(color)) }
        // Texture on each wedge: chickpeas, seeds, leaves.
        repeat(120) {
            val (x, y) = pointIn(r, cx, cy, 165f)
            circle(c, x, y, r.nextInt(5, 12).toFloat(), Color.argb(70, 255, 255, 255))
        }
        circle(c, cx, cy, 58f, 0xFF9CCC65.toInt())
        circle(c, cx, cy, 44f, 0xFFDCE775.toInt())
        circle(c, cx, cy, 16f, 0xFF6D4C41.toInt())
    }

    private fun pasta(c: Canvas, cx: Float, cy: Float, r: Random) {
        table(c, 0xFFEFEBE9.toInt(), 0xFFD7CCC8.toInt())
        checkerCloth(c)
        plate(c, cx, cy, 205f)
        val noodle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 9f
            strokeCap = Paint.Cap.ROUND
        }
        repeat(70) {
            noodle.color = if (r.nextBoolean()) 0xFFF6D365.toInt() else 0xFFE9C46A.toInt()
            val radius = r.nextInt(30, 140).toFloat()
            val start = r.nextInt(0, 360).toFloat()
            c.drawArc(RectF(cx - radius, cy - radius, cx + radius, cy + radius), start, r.nextInt(60, 200).toFloat(), false, noodle)
        }
        repeat(9) {
            val (x, y) = pointIn(r, cx, cy, 120f)
            circle(c, x, y, 22f, 0xFFD62828.toInt())
            circle(c, x - 6f, y - 6f, 6f, 0x55FFFFFF)
        }
        herbs(c, cx, cy, 110f, r, 14, big = true)
    }

    private fun salmon(c: Canvas, cx: Float, cy: Float, r: Random) {
        table(c, 0xFF78909C.toInt(), 0xFF546E7A.toInt())
        // Baking tray.
        c.drawRoundRect(RectF(60f, 50f, WIDTH - 60f, HEIGHT - 50f), 30f, 30f, paint(0xFFB0BEC5.toInt()))
        c.drawRoundRect(RectF(80f, 70f, WIDTH - 80f, HEIGHT - 70f), 24f, 24f, paint(0xFF90A4AE.toInt()))
        // Potatoes.
        repeat(14) {
            val x = r.nextInt(110, WIDTH - 110).toFloat()
            val y = r.nextInt(100, HEIGHT - 100).toFloat()
            circle(c, x, y, r.nextInt(22, 34).toFloat(), 0xFFE6B655.toInt())
        }
        // Green beans.
        val bean = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF43A047.toInt()
            strokeWidth = 12f
            strokeCap = Paint.Cap.ROUND
        }
        repeat(16) {
            val x = r.nextInt(110, WIDTH - 140).toFloat()
            val y = r.nextInt(110, HEIGHT - 110).toFloat()
            c.drawLine(x, y, x + r.nextInt(40, 70), y + r.nextInt(-30, 30), bean)
        }
        // Salmon fillets with fat lines.
        listOf(RectF(150f, 140f, 300f, 230f), RectF(340f, 130f, 490f, 220f), RectF(190f, 260f, 340f, 350f), RectF(370f, 255f, 520f, 345f))
            .forEach { rect ->
                c.drawRoundRect(rect, 28f, 28f, paint(0xFFF4845F.toInt()))
                val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88FFE0D0.toInt(); strokeWidth = 4f }
                var x = rect.left + 22f
                while (x < rect.right - 10f) {
                    c.drawLine(x, rect.top + 10f, x - 18f, rect.bottom - 10f, line)
                    x += 22f
                }
            }
        // Lemon slices.
        listOf(330f to 240f, 130f to 330f).forEach { (x, y) ->
            circle(c, x, y, 30f, 0xFFFFEB3B.toInt())
            circle(c, x, y, 24f, 0xFFFFF59D.toInt())
        }
        herbs(c, cx, cy, 200f, r, 24)
    }

    private fun pancakes(c: Canvas, cx: Float, cy: Float, r: Random) {
        table(c, 0xFFA1887F.toInt(), 0xFF6D4C41.toInt())
        plate(c, cx, cy, 205f)
        listOf(150f, 140f, 130f).forEachIndexed { i, radius ->
            circle(c, cx, cy - i * 6f, radius + 6f, 0xFFB07325.toInt())
            circle(c, cx, cy - i * 6f, radius, 0xFFDDA14B.toInt())
        }
        circle(c, cx, cy - 12f, 95f, 0xFFE8B865.toInt())
        // Syrup.
        circle(c, cx + 10f, cy - 10f, 70f, 0xAA8D4E14.toInt())
        // Butter.
        c.drawRoundRect(RectF(cx - 28f, cy - 50f, cx + 22f, cy - 8f), 8f, 8f, paint(0xFFFFF59D.toInt()))
        // Blueberries.
        repeat(22) {
            val (x, y) = pointIn(r, cx, cy - 12f, 140f)
            circle(c, x, y, 13f, 0xFF283593.toInt())
            circle(c, x - 4f, y - 4f, 4f, 0x557986CB)
        }
        herbs(c, cx + 90f, cy - 90f, 25f, r, 5, big = true)
    }

    // Helpers

    private fun table(c: Canvas, top: Int, bottom: Int) {
        val p = Paint().apply { shader = LinearGradient(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), top, bottom, Shader.TileMode.CLAMP) }
        c.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), p)
    }

    private fun checkerCloth(c: Canvas) {
        val p = paint(0x33D32F2F)
        var x = 0
        while (x < WIDTH) {
            c.drawRect(x.toFloat(), 0f, x + 40f, HEIGHT.toFloat(), p)
            x += 80
        }
        var y = 0
        while (y < HEIGHT) {
            c.drawRect(0f, y.toFloat(), WIDTH.toFloat(), y + 40f, p)
            y += 80
        }
    }

    private fun plate(c: Canvas, cx: Float, cy: Float, radius: Float) {
        shadow(c, cx, cy, radius)
        circle(c, cx, cy, radius, 0xFFFAFAFA.toInt())
        circle(c, cx, cy, radius - 30f, 0xFFEEEEEE.toInt())
        circle(c, cx, cy, radius - 36f, 0xFFF7F7F7.toInt())
    }

    private fun shadow(c: Canvas, cx: Float, cy: Float, radius: Float) {
        circle(c, cx + 10f, cy + 14f, radius + 4f, 0x40000000)
    }

    private fun herbs(c: Canvas, cx: Float, cy: Float, radius: Float, r: Random, count: Int, big: Boolean = false) {
        repeat(count) {
            val (x, y) = pointIn(r, cx, cy, radius)
            val w = if (big) 26f else 12f
            val h = if (big) 14f else 7f
            c.save()
            c.rotate(r.nextInt(0, 180).toFloat(), x, y)
            c.drawOval(RectF(x - w, y - h, x + w, y + h), paint(if (r.nextBoolean()) 0xFF2E7D32.toInt() else 0xFF66BB6A.toInt()))
            c.restore()
        }
    }

    private fun pointIn(r: Random, cx: Float, cy: Float, radius: Float): Pair<Float, Float> {
        while (true) {
            val x = r.nextFloat() * 2 - 1
            val y = r.nextFloat() * 2 - 1
            if (x * x + y * y <= 1f) return (cx + x * radius) to (cy + y * radius)
        }
    }

    private fun circle(c: Canvas, x: Float, y: Float, radius: Float, color: Int) = c.drawCircle(x, y, radius, paint(color))

    private fun paint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
}
