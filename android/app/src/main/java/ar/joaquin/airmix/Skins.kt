package ar.joaquin.airmix

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.view.View

/**
 * Riel y tapa del fader, con una forma por SKIN. Igual que FaderArt en Skins.swift.
 * El degradé se arma una vez por tamaño y skin: al dibujar no se crea nada.
 */
class FaderArt(private val d: Float) {
    private val r = RectF()
    private var shader: LinearGradient? = null
    private var shaderH = 0f
    private var shaderSkin = -1

    private fun grad(h: Float): LinearGradient? {
        if (shaderSkin != C.skin || shaderH != h) {
            shaderSkin = C.skin
            shaderH = h
            val a = -h / 2f
            val b = h / 2f
            shader = when (C.skin) {
                Skin.GRAFITO -> LinearGradient(0f, a, 0f, b, intArrayOf(Color.WHITE, C.CAP, C.CAP_SHADE), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
                // Tecla de baquelita, hundida en el medio.
                Skin.VINTAGE -> LinearGradient(0f, a, 0f, b, intArrayOf(0xFF6A5D50.toInt(), 0xFF2A231C.toInt(), 0xFF080604.toInt(), 0xFF2E261F.toInt(), 0xFF100C09.toInt()), floatArrayOf(0f, 0.2f, 0.5f, 0.85f, 1f), Shader.TileMode.CLAMP)
                // Lingote dorado.
                Skin.BRINDIS -> LinearGradient(0f, a, 0f, b, intArrayOf(0xFFFFF6D0.toInt(), 0xFFE3B94F.toInt(), 0xFF8A6420.toInt(), 0xFFF3D683.toInt(), 0xFFB98A2C.toInt()), floatArrayOf(0f, 0.3f, 0.52f, 0.62f, 1f), Shader.TileMode.CLAMP)
                else -> null
            }
        }
        return shader
    }

    private fun box(c: Canvas, p: Paint, x0: Float, y0: Float, x1: Float, y1: Float, rad: Float) {
        r.set(x0, y0, x1, y1)
        c.drawRoundRect(r, rad, rad, p)
    }

    private fun glow(p: Paint, color: Int, alpha: Int) {
        p.color = color
        p.alpha = alpha
    }

    fun track(c: Canvas, p: Paint, cx: Float, top: Float, bottom: Float, y: Float, fill: Int, filled: Boolean) {
        val h = Skin.track * d / 2f
        val rad = if (C.skin == Skin.VINTAGE || C.skin == Skin.BRINDIS) 0f else h
        p.style = Paint.Style.FILL
        p.color = if (C.skin == Skin.BRINDIS) C.LINE else C.METER_BG
        box(c, p, cx - h, top, cx + h, bottom, rad)
        if (!filled) return
        if (C.skin == Skin.NEON) {
            glow(p, fill, 45)
            box(c, p, cx - h - 5 * d, y, cx + h + 5 * d, bottom + 3 * d, 7 * d)
            glow(p, fill, 90)
            box(c, p, cx - h - 2 * d, y, cx + h + 2 * d, bottom + d, 4 * d)
        }
        p.color = fill
        box(c, p, cx - h, y, cx + h, bottom, rad)
    }

    fun cap(c: Canvas, p: Paint, cx: Float, y: Float, hw: Float, ch: Float, fill: Int, drag: Boolean) {
        val n = c.save()
        c.translate(cx, y)
        p.style = Paint.Style.FILL
        when (C.skin) {
            Skin.CLARO -> {
                // Píldora lisa con aro blanco.
                val rad = ch / 2f
                glow(p, Color.BLACK, 45)
                box(c, p, -hw - d, -ch / 2f + 2 * d, hw + d, ch / 2f + 4 * d, rad)
                p.color = Color.WHITE
                box(c, p, -hw - d, -ch / 2f - d, hw + d, ch / 2f + d, rad + d)
                p.color = if (drag) C.CAP_DRAG else C.CAP
                box(c, p, -hw + d, -ch / 2f + d, hw - d, ch / 2f - d, rad)
                p.color = Color.WHITE
                box(c, p, -hw * 0.5f, -1.5f * d, hw * 0.5f, 1.5f * d, 1.5f * d)
            }
            Skin.VINTAGE -> {
                glow(p, Color.BLACK, 90)
                box(c, p, -hw + d, -ch / 2f + 4 * d, hw + 2 * d, ch / 2f + 4 * d, 2 * d)
                p.alpha = 255
                p.shader = grad(ch)
                box(c, p, -hw, -ch / 2f, hw, ch / 2f, 2 * d)
                p.shader = null
                glow(p, 0xFFF5EBD3.toInt(), if (drag) 130 else 70)
                for (i in 1..2) {
                    val o = ch * (0.13f + 0.13f * i)
                    c.drawRect(-hw + 3 * d, -o - 0.5f * d, hw - 3 * d, -o + 0.5f * d, p)
                    c.drawRect(-hw + 3 * d, o - 0.5f * d, hw - 3 * d, o + 0.5f * d, p)
                }
                p.color = 0xFFF5EBD3.toInt()
                c.drawRect(-hw, -1.5f * d, hw, 1.5f * d, p)
            }
            Skin.BRINDIS -> {
                val h = ch * 0.34f
                glow(p, Color.BLACK, 160)
                c.drawRect(-hw - d, -h - d, hw + d, h + 3 * d, p)
                p.alpha = 255
                p.shader = grad(h * 2)
                c.drawRect(-hw, -h, hw, h, p)
                p.shader = null
                p.color = Color.BLACK
                c.drawRect(-hw, -0.75f * d, hw, 0.75f * d, p)
                if (drag) {
                    glow(p, Color.WHITE, 90)
                    c.drawRect(-hw, -h, hw, h, p)
                }
            }
            Skin.NEON -> {
                val rad = 9 * d
                glow(p, fill, if (drag) 110 else 50)
                box(c, p, -hw - 5 * d, -ch / 2f - 5 * d, hw + 5 * d, ch / 2f + 5 * d, rad + 5 * d)
                glow(p, fill, 100)
                box(c, p, -hw - 2 * d, -ch / 2f - 2 * d, hw + 2 * d, ch / 2f + 2 * d, rad + 2 * d)
                p.color = fill
                box(c, p, -hw, -ch / 2f, hw, ch / 2f, rad)
                p.color = if (drag) C.CAP_DRAG else C.CAP
                box(c, p, -hw + 2 * d, -ch / 2f + 2 * d, hw - 2 * d, ch / 2f - 2 * d, rad - 2 * d)
                p.color = Color.WHITE
                box(c, p, -hw + 7 * d, -1.5f * d, hw - 7 * d, 1.5f * d, 1.5f * d)
            }
            else -> {
                val rad = 6 * d
                glow(p, Color.BLACK, 110)
                box(c, p, -hw, -ch / 2f + 3 * d, hw, ch / 2f + 4 * d, rad)
                p.alpha = 255
                if (drag) p.color = C.CAP_DRAG else p.shader = grad(ch)
                box(c, p, -hw, -ch / 2f, hw, ch / 2f, rad)
                p.shader = null
                glow(p, C.INK, 60)
                val o = ch * 0.27f
                c.drawRect(-hw + 6 * d, -o - 0.5f * d, hw - 6 * d, -o + 0.5f * d, p)
                c.drawRect(-hw + 6 * d, o - 0.5f * d, hw - 6 * d, o + 0.5f * d, p)
                p.color = fill
                c.drawRect(-hw, -1.5f * d, hw, 1.5f * d, p)
            }
        }
        p.alpha = 255
        c.restoreToCount(n)
    }
}

/** Muestra de un skin para el selector: una mini mezcla dibujada con los colores y las formas de ese skin. */
class SkinPreview(ctx: Context, private val skin: Int) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val d = resources.displayMetrics.density * 0.62f
    private val art = FaderArt(d)
    private val r = RectF()

    companion object {
        private val POS = floatArrayOf(0.62f, 0.45f, 0.72f)
        private val LVL = floatArrayOf(0.7f, 0.5f, 0.84f)
        private val COL = intArrayOf(2, 3, 4)
    }

    override fun onDraw(c: Canvas) = C.with(skin) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.style = Paint.Style.FILL
        p.color = C.BG
        c.drawRect(0f, 0f, w, h, p)
        p.color = C.TOP
        c.drawRect(0f, 0f, w, h * 0.13f, p)
        p.color = C.ACCENT
        r.set(w * 0.05f, h * 0.035f, w * 0.34f, h * 0.095f)
        c.drawRoundRect(r, Skin.r(4 * d), Skin.r(4 * d), p)
        val gap = w * 0.03f
        val sw = (w - gap * 4) / 3f
        for (i in 0 until 3) {
            val x = gap + i * (sw + gap)
            r.set(x, h * 0.17f, x + sw, h * 0.97f)
            val rad = Skin.stripRadius * d
            p.color = C.STRIP
            c.drawRoundRect(r, rad, rad, p)
            val edge = stripEdge(Kind.CH)
            if (edge != 0) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.5f * d
                p.color = edge
                c.drawRoundRect(r, rad, rad, p)
                p.style = Paint.Style.FILL
            }
            r.set(x + sw * 0.1f, h * 0.2f, x + sw * 0.9f, h * 0.29f)
            val col = SCRIBBLE_COLORS[COL[i]]
            p.color = col
            c.drawRoundRect(r, Skin.r(5 * d), Skin.r(5 * d), p)
            if (C.skin == Skin.NEON) {
                p.color = C.mix(C.BG, col, 0.24f)
                r.inset(2 * d, 2 * d)
                c.drawRoundRect(r, Skin.r(4 * d), Skin.r(4 * d), p)
            }
            val top = h * 0.38f
            val bottom = h * 0.8f
            val cx = x + sw * 0.42f
            val y = bottom - POS[i] * (bottom - top)
            val mx = x + sw * 0.84f
            p.color = C.METER_BG
            c.drawRect(mx - 3 * d, top, mx + 3 * d, bottom, p)
            MeterDraw.bar(c, p, mx - 3 * d, top, mx + 3 * d, bottom, LVL[i] * 60f - 60f)
            if (Skin.led) {
                p.color = C.METER_BG
                var gy = bottom - 5 * d
                while (gy > top) {
                    c.drawRect(mx - 3 * d, gy, mx + 3 * d, gy + 1.5f * d, p)
                    gy -= 5 * d
                }
            }
            art.track(c, p, cx, top, bottom, y, C.ACCENT, true)
            art.cap(c, p, cx, y, sw * 0.27f, 22 * d, C.ACCENT, false)
            p.color = if (i == 1) C.MUTE else C.LINE
            r.set(x + sw * 0.1f, h * 0.86f, x + sw * 0.9f, h * 0.94f)
            c.drawRoundRect(r, Skin.r(5 * d), Skin.r(5 * d), p)
        }
    }
}
