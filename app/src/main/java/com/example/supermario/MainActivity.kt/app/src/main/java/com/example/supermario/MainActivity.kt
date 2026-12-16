
package com.example.supermario

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 59, 45)
        window.navigationBarColor = Color.rgb(23, 59, 45)
        setContentView(GameView())
    }

    inner class GameView : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private data class Coin(var x: Float, var y: Float, val speed: Float)
        private val coins = mutableListOf<Coin>()
        private val rng = Random(System.currentTimeMillis())
        private var px = 0f
        private var py = 0f
        private var score = 0
        private var direction = 0f
        private var lastFrame = 0L
        private var lastSpawn = 0L
        private fun col(s: String) = Color.parseColor(s)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (px == 0f) {
                px = w / 2f
                py = h - 120f
            }
            val now = System.currentTimeMillis()
            val dt = if (lastFrame == 0L) .016f else
                ((now-lastFrame).coerceAtMost(40L)/1000f)
            lastFrame = now

            canvas.drawColor(col("#78D7F5"))
            p.color = col("#D7F7FF")
            canvas.drawCircle(w*.16f,h*.19f,45f,p)
            canvas.drawCircle(w*.82f,h*.24f,58f,p)
            p.color = col("#68C96B")
            canvas.drawOval(RectF(-80f,h*.43f,w*.55f,h*.65f),p)
            canvas.drawOval(RectF(w*.35f,h*.40f,w+90f,h*.66f),p)
            p.color = col("#2E9D50")
            canvas.drawRect(0f,h-55f,w,h,p)
            p.color = col("#8B5A2B")
            canvas.drawRect(0f,h-39f,w,h,p)

            p.color = col("#173B2D")
            canvas.drawRoundRect(RectF(14f,12f,w-14f,94f),20f,20f,p)
            p.color = Color.WHITE
            p.textAlign = Paint.Align.LEFT
            p.textSize = 21f
            p.isFakeBoldText = true
            canvas.drawText("COIN ADVENTURE",28f,43f,p)
            p.textSize = 18f
            p.isFakeBoldText = false
            canvas.drawText("Score: $score   Level: ${score/10+1}",28f,75f,p)

            p.color = col("#E74C3C")
            canvas.drawRoundRect(RectF(w-91f,20f,w-25f,59f),12f,12f,p)
            p.color = Color.WHITE
            p.textAlign = Paint.Align.CENTER
            p.textSize = 16f
            canvas.drawText("EXIT",w-58f,46f,p)

            val level = score/10+1
            val delay = (1050L-(level-1)*75L).coerceAtLeast(300L)
            if (now-lastSpawn > delay) {
                coins.add(Coin(
                    rng.nextFloat()*(w-50f)+25f,
                    110f,
                    190f+(level-1)*45f+rng.nextInt(0,70)
                ))
                lastSpawn = now
            }

            val iter = coins.iterator()
            while (iter.hasNext()) {
                val coin = iter.next()
                coin.y += coin.speed*dt
                p.color = col("#FFB800")
                canvas.drawCircle(coin.x,coin.y,18f,p)
                p.color = col("#FFE66D")
                canvas.drawCircle(coin.x,coin.y,13f,p)

                if (abs(coin.x-px)<43f && abs(coin.y-py)<48f) {
                    score++
                    iter.remove()
                } else if (coin.y>h+25f) {
                    iter.remove()
                }
            }

            drawMario(canvas,px,py)
            p.color = Color.WHITE
            p.textSize = 14f
            p.textAlign = Paint.Align.CENTER
            canvas.drawText(
                "Touch left or right side to move",
                w/2f,h-68f,p
            )

            px = (px+direction*430f*dt).coerceIn(42f,w-42f)
            postInvalidateDelayed(16L)
        }

        private fun drawMario(canvas: Canvas,x: Float,y: Float) {
            p.color = col("#5B321E")
            canvas.drawRoundRect(RectF(x-31f,y+22f,x-3f,y+37f),7f,7f,p)
            canvas.drawRoundRect(RectF(x+3f,y+22f,x+31f,y+37f),7f,7f,p)
            p.color = col("#1769D2")
            canvas.drawRoundRect(RectF(x-25f,y-10f,x+25f,y+29f),9f,9f,p)
            p.color = col("#F4B183")
            canvas.drawOval(RectF(x-21f,y-48f,x+21f,y-7f),p)
            p.color = col("#D92D27")
            canvas.drawRoundRect(RectF(x-27f,y-57f,x+27f,y-39f),8f,8f,p)
            canvas.drawRoundRect(RectF(x-19f,y-69f,x+19f,y-49f),8f,8f,p)
            p.color = col("#4B2B20")
            canvas.drawRoundRect(RectF(x-14f,y-25f,x+14f,y-18f),4f,4f,p)
            p.color = Color.WHITE
            canvas.drawCircle(x-8f,y-37f,4f,p)
            canvas.drawCircle(x+8f,y-37f,4f,p)
            p.color = Color.BLACK
            canvas.drawCircle(x-8f,y-37f,1.8f,p)
            canvas.drawCircle(x+8f,y-37f,1.8f,p)
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            when (e.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    if (e.y < 100f && e.x > width-110f) {
                        if (e.action == MotionEvent.ACTION_DOWN) {
                            AlertDialog.Builder(this@MainActivity)
                                .setTitle("Exit game?")
                                .setMessage("Do you want to close the game?")
                                .setNegativeButton("Cancel",null)
                                .setPositiveButton("Exit") { _,_ -> finish() }
                                .show()
                        }
                        direction = 0f
                    } else {
                        direction = if (e.x < width/2f) -1f else 1f
                    }
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    direction = 0f
                    return true
                }
            }
            return true
        }
    }
}
