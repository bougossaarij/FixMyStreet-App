package com.example.fixmystreet.ui.map.ui_elements

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlin.math.roundToInt

enum class PinSymbol { NONE, EXCLAMATION, DOTS, CHECK }

/** Dessine les marqueurs ronds de la carte (couleur du statut, bordure blanche, symbole). */
object MapPinFactory {

    private const val PIN_SIZE_DP = 36
    private const val BORDER_DP = 3f

    fun create(context: Context, color: Int, symbol: PinSymbol): Drawable {
        val density = context.resources.displayMetrics.density
        val size = (PIN_SIZE_DP * density).roundToInt()
        val center = size / 2f

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.style = Paint.Style.FILL
        paint.color = android.graphics.Color.WHITE
        canvas.drawCircle(center, center, center, paint)
        paint.color = color
        canvas.drawCircle(center, center, center - BORDER_DP * density, paint)

        drawSymbol(canvas, paint, symbol, size.toFloat(), density)

        return BitmapDrawable(context.resources, bitmap)
    }
    fun createCluster(context: Context, count: Int): Drawable {
        val density = context.resources.displayMetrics.density
        val size = (48 * density).roundToInt()
        val center = size / 2f

        val bitmap = Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Bordure blanche
        paint.style = Paint.Style.FILL
        paint.color = android.graphics.Color.WHITE
        canvas.drawCircle(center, center, center, paint)

        // Fond violet
        paint.color = android.graphics.Color.rgb(112, 65, 180)
        canvas.drawCircle(center, center, center - 3 * density, paint)

        // Nombre de signalements
        paint.color = android.graphics.Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 16 * density
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD

        val textY = center - (paint.ascent() + paint.descent()) / 2
        canvas.drawText(count.toString(), center, textY, paint)

        return BitmapDrawable(context.resources, bitmap)
    }

    private fun drawSymbol(
        canvas: Canvas,
        paint: Paint,
        symbol: PinSymbol,
        size: Float,
        density: Float
    ) {
        val center = size / 2f
        paint.color = android.graphics.Color.WHITE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND

        when (symbol) {
            PinSymbol.NONE -> Unit

            PinSymbol.EXCLAMATION -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3.5f * density
                canvas.drawLine(center, size * 0.28f, center, size * 0.55f, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(center, size * 0.70f, 2.2f * density, paint)
            }

            PinSymbol.DOTS -> {
                paint.style = Paint.Style.FILL
                val radius = 2.2f * density
                val gap = size * 0.2f
                canvas.drawCircle(center - gap, center, radius, paint)
                canvas.drawCircle(center, center, radius, paint)
                canvas.drawCircle(center + gap, center, radius, paint)
            }

            PinSymbol.CHECK -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3.5f * density
                val path = Path().apply {
                    moveTo(size * 0.30f, size * 0.52f)
                    lineTo(size * 0.44f, size * 0.66f)
                    lineTo(size * 0.72f, size * 0.36f)
                }
                canvas.drawPath(path, paint)
            }
        }
    }
}