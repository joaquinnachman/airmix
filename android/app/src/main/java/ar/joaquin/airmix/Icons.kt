package ar.joaquin.airmix

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ReplacementSpan

/**
 * Íconos dibujados (vectores propios, mismo trazo) en lugar de los emojis. Se dibujan con el color del
 * texto del botón, así siguen el tema claro / oscuro y el estado prendido / apagado.
 * Grilla de 24 × 24, trazo de 2. Mismas formas que Icons.swift (iOS).
 * Los Path se arman una sola vez: al dibujar no se crea nada.
 */
object Icons {
    enum class Kind { LOCK, UNLOCK, COPY, STAR, NOTES, HEADPHONES, GLOBE, SUN, MOON, ROUTING, GEAR }

    private val paths = HashMap<Kind, Path>()

    fun path(k: Kind): Path = paths.getOrPut(k) { build(k) }

    private fun build(k: Kind): Path {
        val p = Path()
        when (k) {
            Kind.LOCK, Kind.UNLOCK -> {
                p.addRoundRect(RectF(5f, 11f, 19f, 21f), 2f, 2f, Path.Direction.CW)
                // Arco: abierto = la pata derecha queda arriba, separada del cuerpo.
                p.moveTo(8f, 11f)
                p.lineTo(8f, 7.5f)
                p.arcTo(RectF(8f, 3.5f, 16f, 11.5f), 180f, 180f)
                p.lineTo(16f, if (k == Kind.LOCK) 11f else 8f)
                p.moveTo(12f, 15f)
                p.lineTo(12f, 17f)
            }
            Kind.COPY -> {
                p.addRoundRect(RectF(9f, 9f, 20f, 20f), 2f, 2f, Path.Direction.CW)
                p.moveTo(15f, 9f)
                p.lineTo(15f, 6f)
                p.quadTo(15f, 4f, 13f, 4f)
                p.lineTo(6f, 4f)
                p.quadTo(4f, 4f, 4f, 6f)
                p.lineTo(4f, 13f)
                p.quadTo(4f, 15f, 6f, 15f)
                p.lineTo(9f, 15f)
            }
            Kind.STAR -> {
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 9.5f else 4f
                    val a = Math.toRadians(-90.0 + i * 36.0)
                    val x = 12f + (Math.cos(a) * r).toFloat()
                    val y = 12.8f + (Math.sin(a) * r).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
            }
            Kind.NOTES -> {
                // Lápiz en diagonal.
                p.moveTo(4f, 20f)
                p.lineTo(5f, 15.5f)
                p.lineTo(15.5f, 5f)
                p.lineTo(19f, 8.5f)
                p.lineTo(8.5f, 19f)
                p.close()
                p.moveTo(13f, 7.5f)
                p.lineTo(16.5f, 11f)
            }
            Kind.HEADPHONES -> {
                p.moveTo(4f, 15f)
                p.lineTo(4f, 12f)
                p.arcTo(RectF(4f, 4f, 20f, 20f), 180f, 180f)
                p.lineTo(20f, 15f)
                p.addRoundRect(RectF(3f, 14f, 8f, 21f), 2f, 2f, Path.Direction.CW)
                p.addRoundRect(RectF(16f, 14f, 21f, 21f), 2f, 2f, Path.Direction.CW)
            }
            Kind.GLOBE -> {
                p.addCircle(12f, 12f, 9f, Path.Direction.CW)
                p.addOval(RectF(8f, 3f, 16f, 21f), Path.Direction.CW)
                p.moveTo(3f, 12f)
                p.lineTo(21f, 12f)
            }
            Kind.SUN -> {
                p.addCircle(12f, 12f, 4f, Path.Direction.CW)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    p.moveTo(12f + (Math.cos(a) * 7f).toFloat(), 12f + (Math.sin(a) * 7f).toFloat())
                    p.lineTo(12f + (Math.cos(a) * 9.5f).toFloat(), 12f + (Math.sin(a) * 9.5f).toFloat())
                }
            }
            Kind.MOON -> {
                // Medialuna: arco grande por fuera, arco chico por dentro.
                p.moveTo(15f, 3.6f)
                p.arcTo(RectF(3f, 3f, 21f, 21f), -70f, -260f + 40f)
                p.cubicTo(13f, 19f, 8f, 13f, 15f, 3.6f)
                p.close()
            }
            Kind.ROUTING -> {
                p.moveTo(4f, 8f)
                p.lineTo(19f, 8f)
                p.moveTo(15f, 4f)
                p.lineTo(19f, 8f)
                p.lineTo(15f, 12f)
                p.moveTo(20f, 16f)
                p.lineTo(5f, 16f)
                p.moveTo(9f, 12f)
                p.lineTo(5f, 16f)
                p.lineTo(9f, 20f)
            }
            Kind.GEAR -> {
                p.addCircle(12f, 12f, 3f, Path.Direction.CW)
                // Rueda con 8 dientes.
                for (i in 0 until 16) {
                    val tooth = i % 2 == 0
                    val a0 = Math.toRadians(i * 22.5 - 9.0)
                    val a1 = Math.toRadians(i * 22.5 + 9.0)
                    val r = if (tooth) 9.5 else 7f.toDouble()
                    val x0 = 12f + (Math.cos(a0) * r).toFloat()
                    val y0 = 12f + (Math.sin(a0) * r).toFloat()
                    if (i == 0) p.moveTo(x0, y0) else p.lineTo(x0, y0)
                    p.lineTo(12f + (Math.cos(a1) * r).toFloat(), 12f + (Math.sin(a1) * r).toFloat())
                }
                p.close()
            }
        }
        return p
    }

    /** Dibuja el ícono en (x, y) con lado `size`, con el color y el grosor del paint (que deja como estaba). */
    fun draw(c: Canvas, k: Kind, x: Float, y: Float, size: Float, paint: Paint) {
        val style = paint.style
        val sw = paint.strokeWidth
        val cap = paint.strokeCap
        val join = paint.strokeJoin
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        val n = c.save()
        c.translate(x, y)
        c.scale(size / 24f, size / 24f)
        c.drawPath(path(k), paint)
        c.restoreToCount(n)
        paint.style = style
        paint.strokeWidth = sw
        paint.strokeCap = cap
        paint.strokeJoin = join
    }

    /** Ícono dentro de un texto (botones): toma el color del texto y queda centrado en el renglón. */
    class Span(val kind: Kind, private val scale: Float = 1.15f) : ReplacementSpan() {
        override fun getSize(paint: Paint, text: CharSequence?, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
            // Si el renglón es solo el ícono, sin esto queda con alto 0 y no se ve.
            if (fm != null) paint.getFontMetricsInt(fm)
            return (paint.textSize * scale).toInt()
        }

        override fun draw(c: Canvas, text: CharSequence?, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
            val s = paint.textSize * scale
            // Centrado sobre la altura de las mayúsculas.
            val mid = y + (paint.ascent() + paint.descent()) / 2f
            draw(c, kind, x, mid - s / 2f, s, paint)
        }
    }

    /** "[ícono] TEXTO" (o solo el ícono si el texto está vacío). El texto se traduce. */
    fun text(k: Kind, label: String = ""): CharSequence {
        val b = SpannableStringBuilder("\u25A0")
        b.setSpan(Span(k), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (label.isNotEmpty()) b.append("  ").append(Lang.t(label))
        return b
    }
}
