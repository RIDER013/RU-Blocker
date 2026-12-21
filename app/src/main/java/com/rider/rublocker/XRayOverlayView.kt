package com.rider.rublocker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.View

class XRayOverlayView(context: Context) : View(context) {
    private val bounds = ArrayList<Rect>()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x2236D9FF
        style = Paint.Style.FILL
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDD36D9FF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
    }

    fun setBounds(items: List<Rect>) {
        bounds.clear()
        bounds.addAll(items.map { Rect(it) })
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        bounds.forEach { rect ->
            canvas.drawRect(rect, fillPaint)
            canvas.drawRect(rect, linePaint)
        }
    }
}
