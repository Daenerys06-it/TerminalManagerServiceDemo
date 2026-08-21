package com.terminalmanager.sdk.demo.base

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.terminalmanager.sdk.demo.R
import kotlin.math.atan

class KozenWatermark @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var text: String = context.getString(R.string.warter_mark)
    private var textSizePx: Float = 17f * resources.displayMetrics.scaledDensity
    private var bandWidth: Float = 38f * resources.displayMetrics.density

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#80f7f6f6")
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#80cc5037")
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.06f
    }

    init {
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.KozenWatermark,
            0, 0
        ).apply {
            try {
                text = getString(R.styleable.KozenWatermark_text) ?: text
                textSizePx = getDimension(
                    R.styleable.KozenWatermark_textSize,
                    textSizePx
                )
                bandWidth = getDimension(
                    R.styleable.KozenWatermark_bandWidth,
                    bandWidth
                )
            } finally {
                recycle()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        val path = Path()

        // 计算沿对角线的平行四边形路径
        val offsetX = (bandWidth / Math.sqrt(2.0)).toFloat()
        val offsetY = offsetX

        // 四个点顺时针围成倾斜带
        path.moveTo(0f, 0f + offsetY)
        path.lineTo(offsetX, 0f)
        path.lineTo(w, h - offsetY)
        path.lineTo(w - offsetX, h)
        path.close()

        // 绘制倾斜带
        canvas.drawPath(path, backgroundPaint)

        // 沿对角线画文字（需旋转文字）
        canvas.save()

        // 计算旋转角度和中心
        val angle = Math.toDegrees(atan(h / w).toDouble()).toFloat() // 大约是 45°
        canvas.rotate(angle, w / 2, h / 2)

        textPaint.textSize = textSizePx
        textPaint.typeface = Typeface.DEFAULT_BOLD
        val textY = h / 2 - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(text, w / 2, textY, textPaint)

        canvas.restore()
    }

    fun setText(newText: String) {
        text = newText
        invalidate()
    }

    fun setTextSize(sp: Float) {
        textSizePx = sp * resources.displayMetrics.scaledDensity
        invalidate()
    }

    fun setBandWidth(dp: Float) {
        bandWidth = dp * resources.displayMetrics.density
        invalidate()
    }
}