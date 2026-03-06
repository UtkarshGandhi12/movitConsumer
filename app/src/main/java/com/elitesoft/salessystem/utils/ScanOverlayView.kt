package com.elitesoft.salessystem.utils

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
class ScanOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val overlayPaint = Paint().apply {
        color = Color.parseColor("#B0000000")
        style = Paint.Style.FILL
    }

    private val clearPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        isAntiAlias = true
    }

    private val cornerPaint = Paint().apply {
        color = Color.WHITE
        strokeWidth = 8f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }

    private val laserPaint = Paint().apply {
        color = Color.parseColor("#00FF00")
        strokeWidth = 4f
        isAntiAlias = true
    }

    private var laserOffset = 0f
    private val scanRatio = 0.55f   // PayTM-like size

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawRect(0f, 0f, w, h, overlayPaint)

        val boxSize = min(w, h) * scanRatio
        val left = (w - boxSize) / 2
        val top = (h - boxSize) / 2
        val right = left + boxSize
        val bottom = top + boxSize

        val rect = RectF(left, top, right, bottom)

        // Transparent scan area
        canvas.drawRoundRect(rect, 24f, 24f, clearPaint)

        drawCorners(canvas, rect)
        drawLaser(canvas, rect)

        animateLaser(rect)
    }

    private fun drawCorners(canvas: Canvas, r: RectF) {
        val l = 50f

        // Top-Left
        canvas.drawLine(r.left, r.top, r.left + l, r.top, cornerPaint)
        canvas.drawLine(r.left, r.top, r.left, r.top + l, cornerPaint)

        // Top-Right
        canvas.drawLine(r.right, r.top, r.right - l, r.top, cornerPaint)
        canvas.drawLine(r.right, r.top, r.right, r.top + l, cornerPaint)

        // Bottom-Left
        canvas.drawLine(r.left, r.bottom, r.left + l, r.bottom, cornerPaint)
        canvas.drawLine(r.left, r.bottom, r.left, r.bottom - l, cornerPaint)

        // Bottom-Right
        canvas.drawLine(r.right, r.bottom, r.right - l, r.bottom, cornerPaint)
        canvas.drawLine(r.right, r.bottom, r.right, r.bottom - l, cornerPaint)
    }

    private fun drawLaser(canvas: Canvas, r: RectF) {
        val y = r.top + laserOffset
        canvas.drawLine(r.left + 20f, y, r.right - 20f, y, laserPaint)
    }

    private fun animateLaser(r: RectF) {
        laserOffset += 6f
        if (laserOffset > r.height()) laserOffset = 0f
        postInvalidateDelayed(16)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

}

