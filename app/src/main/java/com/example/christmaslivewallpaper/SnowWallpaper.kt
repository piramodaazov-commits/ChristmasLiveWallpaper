package com.example.christmaslivewallpaper

import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.graphics.*
import android.os.Handler
import android.os.Looper
import kotlin.math.sin
import kotlin.random.Random

abstract class SnowWallpaperService : WallpaperService() {
    abstract val detailed: Boolean
    override fun onCreateEngine(): Engine = SnowEngine()

    inner class SnowEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var w = 1
        private var h = 1
        private var frame = 0
        private var pile = 0f
        private val flakes = MutableList(if (detailed) 95 else 22) { Flake.random() }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val tick = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) handler.postDelayed(this, if (detailed) 42L else 75L)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            w = width.coerceAtLeast(1)
            h = height.coerceAtLeast(1)
            drawFrame()
        }
        override fun onVisibilityChanged(v: Boolean) {
            visible = v
            handler.removeCallbacks(tick)
            if (v) handler.post(tick)
        }
        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(tick)
            super.onSurfaceDestroyed(holder)
        }
        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(tick)
            super.onDestroy()
        }

        private fun drawFrame() {
            val c = surfaceHolder.lockCanvas() ?: return
            try {
                paint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
                    intArrayOf(Color.rgb(12, 31, 55), Color.rgb(35, 57, 75), Color.rgb(92, 75, 66)),
                    null, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
                paint.shader = null
                drawMoon(c)
                drawVillage(c)
                if (detailed) {
                    pile = (pile + 0.00042f * h).coerceAtMost(h * 0.115f)
                    drawSnowbank(c, pile)
                    drawPlow(c)
                } else drawSnowbank(c, h * 0.012f)

                flakes.forEach { f ->
                    f.y += f.speed * if (detailed) 1.0f else 0.62f
                    f.x += sin((frame * 0.025f) + f.phase) * if (detailed) 0.9f else 0.35f
                    if (f.y > h + 8) { f.y = -8f; f.x = Random.nextFloat() * w }
                    paint.color = Color.argb(if (detailed) 225 else 150, 255, 250, 239)
                    c.drawCircle(f.x, f.y, f.r, paint)
                }
                frame++
            } finally { surfaceHolder.unlockCanvasAndPost(c) }
        }

        private fun drawMoon(c: Canvas) {
            paint.color = Color.argb(35, 255, 220, 164)
            c.drawCircle(w * .79f, h * .17f, w * .085f, paint)
            paint.color = Color.rgb(255, 220, 164)
            c.drawCircle(w * .79f, h * .17f, w * .055f, paint)
        }

        private fun drawVillage(c: Canvas) {
            val baseY = h * .76f
            for (i in 0..8) {
                val x = i * w / 8f
                val top = baseY - h * (.10f + (i % 3) * .035f)
                paint.color = Color.rgb(13, 49, 48)
                val tree = Path().apply {
                    moveTo(x, baseY); lineTo(x + w * .035f, top); lineTo(x + w * .07f, baseY); close()
                }
                c.drawPath(tree, paint)
            }
            for (i in 0..2) {
                val x = w * (.12f + i * .31f)
                val bw = w * .23f
                val bh = h * (.13f + (i % 2) * .035f)
                val y = baseY - bh
                paint.color = Color.rgb(83, 54, 46)
                c.drawRect(x, y, x + bw, baseY, paint)
                paint.color = Color.rgb(255, 190, 103)
                c.drawRect(x + bw * .15f, y + bh * .34f, x + bw * .34f, y + bh * .62f, paint)
                c.drawRect(x + bw * .64f, y + bh * .34f, x + bw * .83f, y + bh * .62f, paint)
                paint.color = Color.rgb(239, 226, 207)
                val roof = Path().apply {
                    moveTo(x - bw * .08f, y + 3); lineTo(x + bw * .5f, y - bh * .43f)
                    lineTo(x + bw * 1.08f, y + 3); close()
                }
                c.drawPath(roof, paint)
                paint.color = Color.rgb(255, 190, 103)
                for (j in 0..4) c.drawCircle(x + bw * (.12f + j * .19f), y - bh * .10f, w * .006f, paint)
            }
            paint.color = Color.rgb(221, 231, 231)
            c.drawOval(-w * .1f, baseY - h * .015f, w * 1.1f, baseY + h * .12f, paint)
        }

        private fun drawSnowbank(c: Canvas, amount: Float) {
            paint.color = Color.rgb(238, 245, 245)
            c.drawOval(-w * .12f, h * .91f - amount, w * 1.12f, h * 1.08f, paint)
        }

        private fun drawPlow(c: Canvas) {
            val cycle = (frame % 430) / 430f
            if (cycle < .52f) return
            val t = (cycle - .52f) / .48f
            val x = -w * .28f + t * w * 1.55f
            val y = h * .91f - pile * .58f
            paint.color = Color.rgb(224, 145, 48)
            c.drawRoundRect(x, y - h * .035f, x + w * .19f, y + h * .005f, 12f, 12f, paint)
            paint.color = Color.rgb(255, 211, 132)
            c.drawRect(x + w * .105f, y - h * .065f, x + w * .17f, y - h * .035f, paint)
            paint.color = Color.rgb(27, 38, 45)
            c.drawCircle(x + w * .045f, y + h * .006f, w * .018f, paint)
            c.drawCircle(x + w * .15f, y + h * .006f, w * .018f, paint)
            paint.color = Color.rgb(224, 236, 238)
            val blade = Path().apply {
                moveTo(x + w * .17f, y - h * .005f); lineTo(x + w * .25f, y + h * .025f)
                lineTo(x + w * .18f, y + h * .03f); close()
            }
            c.drawPath(blade, paint)
        }
    }

    data class Flake(var x: Float, var y: Float, var speed: Float, var r: Float, var phase: Float) {
        companion object {
            fun random() = Flake(Random.nextFloat() * 1200f, Random.nextFloat() * 2200f,
                1.0f + Random.nextFloat() * 3.0f, .8f + Random.nextFloat() * 2.2f,
                Random.nextFloat() * 6.28f)
        }
    }
}

class CalmSnowService : SnowWallpaperService() { override val detailed = false }
class SnowPlowService : SnowWallpaperService() { override val detailed = true }
