package ar.joaquin.airmix

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View

// Todas las vistas dibujan con objetos preasignados (nada de "new" dentro de onDraw).

/**
 * Fader vertical con escala en dB a la izquierda y relleno hasta el cap.
 * Arrastre relativo (no salta al tocar); doble tap = 0 dB.
 */
class FaderView(ctx: Context) : View(ctx) {
    var value = 0f
        private set
    var fillColor = C.FILL
    var onUserChange: ((Float) -> Unit)? = null

    /**
     * Fader protegido (MAIN LR): al tocarlo no se mueve durante GUARD_MS (se llena una barrita);
     * recién ahí queda "agarrado" hasta soltar. Sin doble toque a 0 dB. Igual que iOS.
     */
    var guarded = false
    private var armed = false
    private var holding = false
    private var holdStart = 0L
    private var holdProgress = 0f
    private val holdTick = object : Runnable {
        override fun run() {
            if (!holding) return
            holdProgress = ((android.os.SystemClock.uptimeMillis() - holdStart) / GUARD_MS.toFloat()).coerceIn(0f, 1f)
            if (holdProgress >= 1f) {
                holding = false
                armed = true
                lastY = pendingY
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
            } else postOnAnimation(this)
            invalidate()
        }
    }
    private var pendingY = 0f

    companion object {
        const val GUARD_MS = 600L
    }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val art = FaderArt(resources.displayMetrics.density)
    private val r = RectF()
    private var lastY = 0f
    private var dragging = false
    private val marks = floatArrayOf(10f, 5f, 0f, -5f, -10f, -20f, -30f, -40f, -60f)
    private val markLbl = arrayOf("+10", "+5", "0", "-5", "-10", "-20", "-30", "-40", "-60")
    /** Orden de prioridad de las etiquetas: si el fader es corto, solo entran las primeras (no se enciman). */
    private val labelOrder = intArrayOf(2, 8, 0, 5, 4, 7, 1, 6, 3)
    private val drawnY = FloatArray(9)
    private val gd = GestureDetector(ctx, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            if (guarded) return true
            setValue(0.75f)
            onUserChange?.invoke(value)
            return true
        }
    })

    /** Lector de pantalla: de qué tira es este fader ("CH 01 VOZ 1"). Se arma solo cuando lo pide TalkBack. */
    var a11yName: (() -> String)? = null

    override fun getAccessibilityClassName(): CharSequence = "android.widget.SeekBar"

    override fun onInitializeAccessibilityNodeInfo(info: android.view.accessibility.AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        val name = a11yName?.invoke() ?: ""
        info.contentDescription = (if (name.isEmpty()) "" else "$name · ") + Lang.t("Fader") + " " + Fmt.faderDb(value) + " dB"
        info.rangeInfo = android.view.accessibility.AccessibilityNodeInfo.RangeInfo.obtain(
            android.view.accessibility.AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, 1f, value
        )
        if (!guarded) {
            info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
            info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
        }
    }

    /** Con TalkBack: deslizar arriba / abajo mueve el fader de a poco (el MAIN protegido no se mueve así). */
    override fun performAccessibilityAction(action: Int, args: android.os.Bundle?): Boolean {
        if (!guarded && (action == android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ||
                action == android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            setValue(value + if (action == android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) 0.02f else -0.02f)
            onUserChange?.invoke(value)
            return true
        }
        return super.performAccessibilityAction(action, args)
    }

    fun setValue(v: Float) {
        val n = v.coerceIn(0f, 1f)
        if (n != value) {
            value = n
            invalidate()
        }
    }

    private fun capH() = if (Layout.compact) dpf(24f) else dpf(30f)
    private fun top() = capH() / 2f + dpf(6f)
    private fun travel() = height - capH() - dpf(12f)

    override fun onDraw(c: Canvas) {
        val top = top()
        val travel = travel()
        val bottom = top + travel
        val cx = width * 0.62f
        val tw = dpf(Skin.track)

        // escala
        p.style = Paint.Style.FILL
        p.typeface = FONT
        p.textSize = dpf(11f)
        p.textAlign = Paint.Align.RIGHT
        val lx = cx - dpf(18f)
        val minGap = p.textSize * 1.25f
        var drawn = 0
        for (oi in labelOrder.indices) {
            val i = labelOrder[oi]
            val y = bottom - Fmt.dbToFader(marks[i]) * travel
            p.color = if (marks[i] == 0f) C.TEXT else C.TICK
            c.drawRect(lx + dpf(3f), y - dpf(0.5f), cx - tw / 2f - dpf(3f), y + dpf(0.5f), p)
            var free = true
            for (d in 0 until drawn) if (Math.abs(drawnY[d] - y) < minGap) { free = false; break }
            // Si la tira es muy angosta no hay lugar para los números: solo las rayitas.
            if (free && lx >= dpf(22f)) {
                c.drawText(markLbl[i], lx, y + dpf(3.5f), p)
                drawnY[drawn++] = y
            }
        }

        val y = bottom - value * travel
        // cap (en celular, más angosto: no tapa los números de la escala)
        val hw = if (Layout.compact) minOf(dpf(15f), width * 0.22f) else minOf(dpf(24f), width * 0.3f)
        val ch = capH()
        art.track(c, p, cx, top - dpf(4f), bottom + dpf(4f), y, fillColor, value > 0f)
        art.cap(c, p, cx, y, hw, ch, fillColor, dragging)
        // Fader protegido: barrita que se llena mientras se mantiene apretado (arriba del cap).
        if (guarded && holding) {
            val above = y - ch / 2f - dpf(9f)
            val by = if (above >= 0f) above else y + ch / 2f + dpf(4f)
            p.color = C.METER_BG
            r.set(cx - hw, by, cx + hw, by + dpf(5f))
            c.drawRoundRect(r, dpf(2.5f), dpf(2.5f), p)
            p.color = C.TEXT
            r.set(cx - hw, by, cx - hw + 2f * hw * holdProgress, by + dpf(5f))
            c.drawRoundRect(r, dpf(2.5f), dpf(2.5f), p)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gd.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastY = e.y
                pendingY = e.y
                parent?.requestDisallowInterceptTouchEvent(true)
                if (guarded) {
                    armed = false
                    holding = true
                    holdStart = android.os.SystemClock.uptimeMillis()
                    holdProgress = 0f
                    postOnAnimation(holdTick)
                } else dragging = true
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                if (guarded && !armed) {
                    pendingY = e.y
                    return true
                }
                dragging = true
                val dv = (lastY - e.y) / maxOf(travel(), 1f)
                lastY = e.y
                val nv = (value + dv).coerceIn(0f, 1f)
                if (nv != value) {
                    value = nv
                    invalidate()
                    onUserChange?.invoke(value)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
                holding = false
                armed = false
                holdProgress = 0f
                invalidate()
            }
        }
        return true
    }
}

/** Definición de una perilla. Para parámetros enumerados, steps > 0 y el valor es el índice. */
class Spec(
    val label: String,
    val addr: String,
    val steps: Int = 0,
    val def: Float = 0f,
    val bipolar: Boolean = false,
    val fmt: (Float) -> String
)

/** Perilla tipo anillo: arrastre vertical, doble tap = valor por defecto. */
class KnobView(ctx: Context, private val spec: Spec) : View(ctx) {
    private var pos = 0f

    /** Lector de pantalla: nombre y valor de la perilla (se arma solo cuando lo pide TalkBack). */
    override fun onInitializeAccessibilityNodeInfo(info: android.view.accessibility.AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        val v = if (spec.steps > 1) spec.fmt(Math.round(pos * (spec.steps - 1)).toFloat()) else spec.fmt(pos)
        info.contentDescription = Lang.t(spec.label) + ": " + v
        info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
        info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }

    override fun performAccessibilityAction(action: Int, args: android.os.Bundle?): Boolean {
        val fwd = action == android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        if (fwd || action == android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            val step = if (spec.steps > 1) 1f / (spec.steps - 1) else 0.02f
            lastSent = -1
            sendNorm((pos + if (fwd) step else -step).coerceIn(0f, 1f))
            return true
        }
        return super.performAccessibilityAction(action, args)
    }

    private var acc = 0f
    private var lastY = 0f
    private var lastSent = -1
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()
    private val gd = GestureDetector(ctx, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            lastSent = -1
            sendNorm(spec.def)
            return true
        }
    })

    init {
        bind(spec.addr) { v ->
            val n = v.asF()
            pos = if (spec.steps > 1) (n / (spec.steps - 1)).coerceIn(0f, 1f) else n.coerceIn(0f, 1f)
            invalidate()
        }
    }

    private fun sendNorm(v: Float) {
        if (spec.steps > 1) {
            val i = Math.round(v * (spec.steps - 1))
            if (i != lastSent) {
                lastSent = i
                App.store.set(spec.addr, i)
            }
        } else {
            App.store.set(spec.addr, v)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gd.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastY = e.y
                acc = pos
                lastSent = -1
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = lastY - e.y
                lastY = e.y
                acc = (acc + dy / dpf(240f)).coerceIn(0f, 1f)
                sendNorm(acc)
            }
        }
        return true
    }

    private fun valueText(): String =
        if (spec.steps > 1) spec.fmt(Math.round(pos * (spec.steps - 1)).toFloat()) else spec.fmt(pos)

    override fun onDraw(c: Canvas) {
        val h = height.toFloat()
        val r = h * 0.34f
        val cx = r + dpf(8f)
        val cy = h / 2f
        oval.set(cx - r, cy - r, cx + r, cy + r)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = dpf(5f)
        p.color = C.KNOB_BG
        c.drawArc(oval, 135f, 270f, false, p)
        p.color = C.ACCENT
        if (spec.bipolar) {
            val sweep = (pos - 0.5f) * 270f
            if (sweep != 0f) c.drawArc(oval, 270f, sweep, false, p)
        } else if (pos > 0f) {
            c.drawArc(oval, 135f, pos * 270f, false, p)
        }
        p.style = Paint.Style.FILL
        p.color = C.KNOB_FACE
        c.drawCircle(cx, cy, r * 0.7f, p)
        val ang = Math.toRadians((135f + pos * 270f).toDouble())
        p.color = C.TEXT
        c.drawCircle(
            cx + (Math.cos(ang) * r * 0.45f).toFloat(),
            cy + (Math.sin(ang) * r * 0.45f).toFloat(), dpf(3f), p
        )
        p.typeface = FONT
        p.textAlign = Paint.Align.LEFT
        val tx = cx + r + dpf(16f)
        p.textSize = dpf(12f)
        p.color = C.TEXT_DIM
        c.drawText(Lang.t(spec.label), tx, cy - dpf(6f), p)
        p.textSize = dpf(17f)
        p.color = C.TEXT
        c.drawText(valueText(), tx, cy + dpf(15f), p)
    }
}

/** Paneo: riel con punto; arrastre horizontal, doble tap = centro. */
class PanView(ctx: Context, private val addr: String) : View(ctx) {
    private var pos = 0.5f
    private var lastX = 0f
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gd = GestureDetector(ctx, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            App.store.set(addr, 0.5f)
            return true
        }
    })

    init {
        bind(addr) { v ->
            pos = v.asF().coerceIn(0f, 1f)
            invalidate()
        }
    }

    override fun onDraw(c: Canvas) {
        val pad = dpf(10f)
        val w = width - 2 * pad
        val cy = height / 2f
        val cx = pad + w / 2f
        p.style = Paint.Style.FILL
        p.color = C.METER_BG
        c.drawRect(pad, cy - dpf(2f), pad + w, cy + dpf(2f), p)
        val x = pad + pos * w
        p.color = C.ACCENT
        c.drawRect(minOf(cx, x), cy - dpf(2f), maxOf(cx, x), cy + dpf(2f), p)
        p.color = C.TICK
        c.drawRect(cx - dpf(1f), cy - dpf(6f), cx + dpf(1f), cy + dpf(6f), p)
        p.color = C.PAN_DOT
        if (C.skin == Skin.VINTAGE || C.skin == Skin.BRINDIS) c.drawRect(x - dpf(4f), cy - dpf(7f), x + dpf(4f), cy + dpf(7f), p)
        else c.drawCircle(x, cy, dpf(7f), p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gd.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = e.x
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val nv = (pos + (e.x - lastX) / maxOf(width - dpf(20f), 1f)).coerceIn(0f, 1f)
                lastX = e.x
                if (nv != pos) App.store.set(addr, nv)
            }
        }
        return true
    }
}

/**
 * Aviso de clip: si un medidor llega a 0 dBFS, queda marcado en rojo 3 segundos (aunque el nivel ya bajó).
 * Lo actualiza el tick central; los medidores solo lo consultan (sin asignaciones).
 */
object Clip {
    const val HOLD_MS = 3000L
    const val THRESHOLD = -0.5f
    val at = LongArray(MixerClient.METER_COUNT)
    /** Último momento con señal (para LINE CHECK). */
    val signalAt = LongArray(MixerClient.METER_COUNT)
    const val SIGNAL_DB = -50f
    /**
     * Pico de cada medidor (pedido de Joaquín, 14/12/2026: el dB de pico del instrumento, además del dB del fader).
     * Se sostiene 2 s y después cae ~12 dB/s hacia el nivel actual.
     */
    val peak = FloatArray(MixerClient.METER_COUNT) { -100f }
    private val peakAt = LongArray(MixerClient.METER_COUNT)
    const val PEAK_HOLD_MS = 2000L

    fun scan(m: FloatArray, now: Long) {
        val n = minOf(m.size, at.size)
        for (i in 0 until n) {
            val v = m[i]
            if (v >= THRESHOLD) at[i] = now
            if (v >= SIGNAL_DB) signalAt[i] = now
            if (v >= peak[i]) {
                peak[i] = v
                peakAt[i] = now
            } else if (now - peakAt[i] > PEAK_HOLD_MS) {
                peak[i] = maxOf(v, peak[i] - 0.4f)
            }
        }
    }

    fun on(i: Int, now: Long): Boolean = i in at.indices && at[i] != 0L && now - at[i] < HOLD_MS
    fun signal(i: Int, now: Long): Boolean = i in signalAt.indices && signalAt[i] != 0L && now - signalAt[i] < 1500L

    fun reset() {
        java.util.Arrays.fill(at, 0L)
        java.util.Arrays.fill(signalAt, 0L)
        java.util.Arrays.fill(peak, -100f)
    }
}

/**
 * dB de pico de la tira (verde; amarillo desde -12, rojo desde -3), al lado del dB del fader.
 * Lo redibuja el tick central (como los medidores). Textos precalculados: sin asignaciones.
 */
class PeakView(ctx: Context, private val l: Int, private val r: Int = -1, private val sizeSp: Float) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var shown = Int.MIN_VALUE

    init {
        p.typeface = FONT
        p.textAlign = Paint.Align.RIGHT
        p.textSize = sizeSp * resources.displayMetrics.scaledDensity.coerceAtMost(resources.displayMetrics.density * 1.0f)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        App.meterViews.add(this)
    }

    override fun onDetachedFromWindow() {
        App.meterViews.remove(this)
        super.onDetachedFromWindow()
    }

    /** Pico en dB entero (o Int.MIN_VALUE si no hay señal). */
    private fun current(): Int {
        val pk = Clip.peak
        if (l !in pk.indices) return Int.MIN_VALUE
        var v = pk[l]
        if (r in pk.indices && pk[r] > v) v = pk[r]
        return if (v <= -60f) Int.MIN_VALUE else Math.round(v).coerceIn(-60, 12)
    }

    override fun invalidate() {
        // Solo redibuja si cambió el número (el tick llama 30 veces por segundo).
        if (current() != shown) super.invalidate()
    }

    override fun onDraw(c: Canvas) {
        val v = current()
        shown = v
        val txt = if (v == Int.MIN_VALUE) TXT_NONE else TXT[v + 60]
        p.color = when {
            v == Int.MIN_VALUE -> C.TICK
            v >= -3 -> C.RED
            v >= -12 -> C.YELLOW
            else -> C.GREEN
        }
        val y = height / 2f - (p.descent() + p.ascent()) / 2f
        c.drawText(txt, width.toFloat(), y, p)
    }

    companion object {
        /** "▲ -12" … "▲ +12" (índice = dB + 60). */
        val TXT = Array(73) { i -> val d = i - 60; if (d > 0) "▲ +$d" else "▲ $d" }
        const val TXT_NONE = "▲ —"
    }
}

object MeterDraw {
    /** Marcas de la escala dBFS del medidor (tablet / celular). Textos fijos: sin asignaciones al dibujar. */
    val SCALE_FULL = floatArrayOf(0f, -6f, -12f, -20f, -30f, -40f)
    val SCALE_COMPACT = floatArrayOf(0f, -12f, -30f)
    private val SCALE_DB = intArrayOf(0, -6, -12, -20, -30, -40)
    private val SCALE_TXT = arrayOf("0", "-6", "-12", "-20", "-30", "-40")

    /**
     * Escala del medidor: rayita + número en dBFS, alineada con MeterDraw.bar (-60 abajo, 0 arriba).
     * gap = 2 dp ya convertido a píxeles.
     */
    fun scale(c: Canvas, tp: Paint, x: Float, h: Float, marks: FloatArray, gap: Float) {
        for (d in marks) {
            val y = h - ((d + 60f) / 60f) * h
            // Solo el número (sin rayita: rayita + signo menos se leía "--12").
            val ty = (y - (tp.descent() + tp.ascent()) / 2f).coerceIn(-tp.ascent(), h)
            c.drawText(label(d), x + gap, ty, tp)
        }
    }

    /** Líneas (x0, y, x1, y) que cortan la barra en segmentos. */
    fun gaps(w: Float, h: Float, step: Float): FloatArray {
        val n = (h / step).toInt().coerceAtLeast(0)
        val a = FloatArray(n * 4)
        for (i in 0 until n) {
            val y = h - (i + 1) * step
            a[i * 4] = 0f
            a[i * 4 + 1] = y
            a[i * 4 + 2] = w
            a[i * 4 + 3] = y
        }
        return a
    }

    /** Texto de una marca de la escala (precalculado). */
    fun label(d: Float): String {
        val di = d.toInt()
        for (i in SCALE_DB.indices) if (SCALE_DB[i] == di) return SCALE_TXT[i]
        return ""
    }

    /** Rayita del pico sostenido (mismo color que la zona donde cae). */
    fun peak(c: Canvas, p: Paint, l: Float, r: Float, h: Float, db: Float) {
        if (db <= -60f) return
        val y = h - ((db + 60f) / 60f).coerceIn(0f, 1f) * h
        p.color = if (db >= -3f) C.METER_RED else if (db >= -12f) C.METER_YELLOW else C.METER_GREEN
        c.drawRect(l, maxOf(0f, y - 1.5f), r, minOf(h, y + 1.5f), p)
    }

    /** Barra vertical de -60 a 0 dB: verde, amarillo desde -12, rojo desde -3. clip = marca roja arriba. */
    fun bar(c: Canvas, p: Paint, l: Float, t: Float, r: Float, b: Float, db: Float, clip: Boolean = false) {
        if (clip) {
            p.color = C.METER_RED
            c.drawRect(l, t, r, t + maxOf((b - t) * 0.07f, 6f), p)
        }
        if (db <= -60f) return
        val h = b - t
        val yv = b - ((db + 60f) / 60f).coerceIn(0f, 1f) * h
        val y12 = b - (48f / 60f) * h
        val y3 = b - (57f / 60f) * h
        p.color = C.METER_GREEN
        c.drawRect(l, maxOf(yv, y12), r, b, p)
        if (yv < y12) {
            p.color = C.METER_YELLOW
            c.drawRect(l, maxOf(yv, y3), r, y12, p)
        }
        if (yv < y3) {
            p.color = C.METER_RED
            c.drawRect(l, yv, r, y3, p)
        }
    }
}

/**
 * Medidor de canal (mono o L/R). Lo redibuja el tick central de MainActivity.
 * scaleW > 0: a la derecha de la barra se dibuja su escala propia en dBFS (0, -6, -12…), en verde apagado,
 * para que no se confunda con la escala del fader (pedido de Joaquín, 15/12/2026).
 */
class MeterView(ctx: Context, private val l: Int, private val r: Int = -1, private val scaleW: Float = 0f) : View(ctx) {
    private val p = Paint()
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG)
    /** Separación de los segmentos LED (VINTAGE y NEÓN): una sola tanda de líneas, armada al cambiar el tamaño. */
    private var gaps: FloatArray? = null
    private val gp = Paint()

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        gaps = if (Skin.led) MeterDraw.gaps(w - scaleW, h.toFloat(), dpf(if (C.skin == Skin.VINTAGE) 7f else 5f)) else null
        gp.color = C.METER_BG
        gp.strokeWidth = dpf(if (C.skin == Skin.VINTAGE) 2f else 1.5f)
    }

    init {
        tp.typeface = FONT
        tp.textAlign = Paint.Align.LEFT
        tp.textSize = if (Layout.compact) dpf(8f) else dpf(10f)
        tp.color = C.METER_SCALE
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        App.meterViews.add(this)
    }

    override fun onDetachedFromWindow() {
        App.meterViews.remove(this)
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat() - scaleW
        val h = height.toFloat()
        p.color = C.METER_BG
        c.drawRect(0f, 0f, w, h, p)
        if (scaleW > 0f) MeterDraw.scale(c, tp, w, h, if (Layout.compact) MeterDraw.SCALE_COMPACT else MeterDraw.SCALE_FULL, dpf(2f))
        val m = App.client?.meters ?: return
        if (l !in m.indices) return
        val now = android.os.SystemClock.uptimeMillis()
        if (r < 0 || r !in m.indices) {
            MeterDraw.bar(c, p, 0f, 0f, w, h, m[l], Clip.on(l, now))
            gaps?.let { c.drawLines(it, gp) }
            MeterDraw.peak(c, p, 0f, w, h, Clip.peak[l])
        } else {
            val half = w / 2f
            MeterDraw.bar(c, p, 0f, 0f, half - 1f, h, m[l], Clip.on(l, now))
            MeterDraw.bar(c, p, half + 1f, 0f, w, h, m[r], Clip.on(r, now))
            gaps?.let { c.drawLines(it, gp) }
            MeterDraw.peak(c, p, 0f, half - 1f, h, Clip.peak[l])
            MeterDraw.peak(c, p, half + 1f, w, h, Clip.peak[r])
        }
    }
}

/** Pantalla METERS: todos los medidores de la consola en una sola vista. */
class AllMetersView(ctx: Context) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labels: List<String> = meterLabels()
    /** Cuáles se escriben: si no entran todas (X32, celular), se saltean para que no se encimen. */
    private val shown = BooleanArray(labels.size)
    private var shownFor = -1

    private fun pickLabels(n: Int, slot: Float, size: Float) {
        shownFor = width
        p.typeface = FONT
        p.textSize = size
        var free = -1f
        for (i in 0 until n) {
            val half = p.measureText(labels[i]) / 2f
            val x = slot * (i + 0.5f)
            // La última (R del MAIN) siempre va: se le guarda el lugar.
            val last = slot * (n - 0.5f) - p.measureText(labels[n - 1]) / 2f
            shown[i] = i == n - 1 || (x - half >= free && x + half + dpf(3f) <= last)
            if (shown[i]) free = x + half + dpf(3f)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        App.meterViews.add(this)
    }

    override fun onDetachedFromWindow() {
        App.meterViews.remove(this)
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        val m = App.client?.meters ?: return
        val n = minOf(labels.size, m.size)
        if (n == 0) return
        val pad = dpf(16f)
        val scaleW = dpf(30f)
        val labelH = dpf(26f)
        val slot = (width - 2 * pad - scaleW) / n
        val bw = slot * 0.6f
        val top = pad
        val bottom = height - pad - labelH
        // Escala dBFS a la izquierda, con líneas tenues a lo ancho (misma escala que las barras: -60 a 0).
        p.typeface = FONT
        p.textSize = dpf(10f)
        p.textAlign = Paint.Align.RIGHT
        val mh = bottom - top
        for (d in MeterDraw.SCALE_FULL) {
            val y = top + mh - ((d + 60f) / 60f) * mh
            p.color = C.GRID
            c.drawRect(pad + scaleW - dpf(4f), y - 0.5f, width - pad, y + 0.5f, p)
            p.color = C.METER_SCALE
            c.drawText(MeterDraw.label(d), pad + scaleW - dpf(7f), y + dpf(3.5f), p)
        }
        p.textSize = dpf(if (n > 50) 9f else 11f)
        p.textAlign = Paint.Align.CENTER
        if (shownFor != width) pickLabels(n, slot, p.textSize)
        val now = android.os.SystemClock.uptimeMillis()
        for (i in 0 until n) {
            val x = pad + scaleW + slot * i + (slot - bw) / 2f
            p.color = C.METER_BG
            c.drawRect(x, top, x + bw, bottom, p)
            MeterDraw.bar(c, p, x, top, x + bw, bottom, m[i], Clip.on(i, now))
            p.color = C.TEXT_DIM
            if (shown[i]) c.drawText(labels[i], x + bw / 2f, bottom + dpf(18f), p)
        }
    }
}

/**
 * LINE CHECK (MEDIDORES): una ficha por entrada; verde si está llegando señal (en el último 1,5 s),
 * gris si no, y borde rojo si clipeó. Para ver de un vistazo si falta algo conectado.
 */
class LineCheckView(ctx: Context) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Tamaño de letra que entra en el ancho de la ficha (achica si el nombre es largo). */
    private fun fit(t: String, size: Float, w: Float) {
        p.textSize = size
        val tw = p.measureText(t)
        val room = w - dpf(12f)
        if (tw > room && tw > 0f) p.textSize = size * room / tw
    }
    private val strips: List<Strip> = stripsOfKind(Kind.CH) + stripsOfKind(Kind.AUX)
    private val names = Array(strips.size) { "" }
    private val rect = android.graphics.RectF()

    init {
        for ((i, s) in strips.withIndex()) {
            bind(s.nameAddr) { v ->
                names[i] = v.toString()
                invalidate()
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        App.meterViews.add(this)
    }

    override fun onDetachedFromWindow() {
        App.meterViews.remove(this)
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        val n = strips.size
        if (n == 0) return
        val cols = if (n <= 16) (n + 1) / 2 else 8
        val rows = (n + cols - 1) / cols
        val pad = dpf(12f)
        val gap = dpf(8f)
        val cw = (width - 2 * pad - gap * (cols - 1)) / cols
        val ch = minOf((height - 2 * pad - gap * (rows - 1)) / rows, cw * 1.1f)
        val now = android.os.SystemClock.uptimeMillis()
        p.typeface = FONT
        p.textAlign = Paint.Align.CENTER
        for (i in 0 until n) {
            val s = strips[i]
            val x = pad + (i % cols) * (cw + gap)
            val y = pad + (i / cols) * (ch + gap)
            rect.set(x, y, x + cw, y + ch)
            val sig = Clip.signal(s.meterL, now) || (s.meterR >= 0 && Clip.signal(s.meterR, now))
            p.style = Paint.Style.FILL
            p.color = if (sig) C.METER_GREEN else C.SURFACE2
            c.drawRoundRect(rect, dpf(12f), dpf(12f), p)
            if (Clip.on(s.meterL, now) || (s.meterR >= 0 && Clip.on(s.meterR, now))) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = dpf(4f)
                p.color = C.RED
                c.drawRoundRect(rect, dpf(12f), dpf(12f), p)
                p.style = Paint.Style.FILL
            }
            p.color = if (sig) C.INK else C.TEXT_DIM
            fit(s.title, minOf(ch * 0.2f, dpf(22f)), cw)
            c.drawText(s.title, x + cw / 2f, y + ch * 0.42f, p)
            val nm = names[i]
            if (nm.isNotEmpty()) {
                fit(nm, minOf(ch * 0.16f, dpf(16f)), cw)
                p.color = if (sig) C.INK else C.TEXT
                c.drawText(nm, x + cw / 2f, y + ch * 0.68f, p)
            }
            p.textSize = minOf(ch * 0.11f, dpf(11f))
            p.color = if (sig) C.INK else C.TICK
            c.drawText(if (sig) T("SEÑAL") else T("SIN SEÑAL"), x + cw / 2f, y + ch * 0.88f, p)
        }
    }
}

/**
 * Calidad del wifi (barra de arriba): el loguito de wifi y una luz que va de rojo a verde en gradiente,
 * según el tiempo de respuesta de la consola (MixerClient.rttMs). Igual que WifiQualityView en iOS.
 */
class WifiView(ctx: Context) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()
    private val hsv = FloatArray(3)
    /** Color actual de la luz (gris = sin dato). */
    var light = C.TICK
        private set

    companion object {
        const val GOOD_MS = 20f
        const val BAD_MS = 300f

        /** 0 = verde (≤ 20 ms) … 1 = rojo (≥ 300 ms o respuestas perdidas). -1 = sin dato. */
        fun badness(rtt: Float): Float = if (rtt < 0f) -1f else ((rtt - GOOD_MS) / (BAD_MS - GOOD_MS)).coerceIn(0f, 1f)
    }

    init {
        contentDescription = Lang.t("Calidad del wifi")
    }

    /** Lo llama el tick (cada ~0,5 s). Solo redibuja si cambió el color. */
    fun update(rtt: Float) {
        val b = badness(rtt)
        val c = if (b < 0f) C.TICK else {
            hsv[0] = 120f * (1f - b) // 120° verde → 60° amarillo → 0° rojo
            hsv[1] = 0.78f
            hsv[2] = if (C.light) 0.72f else 0.92f
            Color.HSVToColor(hsv)
        }
        if (c != light) {
            light = c
            invalidate()
        }
    }

    override fun onDraw(c: Canvas) {
        val h = height.toFloat()
        val s = minOf(h * 0.55f, width * 0.5f) // la luz no toca el loguito
        val cx = s / 2f + dpf(2f)
        val by = h / 2f + s * 0.42f
        // Loguito de wifi: tres arcos + punto.
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = maxOf(dpf(1.6f), s * 0.11f)
        p.color = C.TEXT_DIM
        for (k in 1..3) {
            val rad = s * 0.28f * k
            r.set(cx - rad, by - rad, cx + rad, by + rad)
            c.drawArc(r, 225f, 90f, false, p)
        }
        p.style = Paint.Style.FILL
        c.drawCircle(cx, by - dpf(0.5f), p.strokeWidth * 0.75f, p)
        // Luz.
        val lr = maxOf(dpf(4f), s * 0.2f)
        val lx = width - lr - dpf(2f)
        p.color = light
        c.drawCircle(lx, h / 2f, lr, p)
    }
}

/**
 * Medidor de reducción de ganancia (GR) del gate o del compresor, de arriba hacia abajo (0 a 24 dB).
 * Lee App.client.gr (X Air /meters/6) desde el tick común; sin asignaciones en onDraw.
 */
class GrMeterView(ctx: Context, private val index: Int, private val color: Int) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    companion object {
        private val NUMS = Array(25) { "-$it" }
        private const val MAX_DB = 24f

        /** Índice en /meters/6: 0-15 gate de canal, 16-31 compresor de canal, 32-37 compresor de bus, 38 main. */
        fun index(prefix: String, gate: Boolean): Int {
            if (App.console.isX32) return -1
            val n = prefix.substringAfterLast('/').toIntOrNull()
            return when {
                prefix.startsWith("/ch/") && n != null && n in 1..16 -> if (gate) n - 1 else 15 + n
                prefix.startsWith("/bus/") && n != null && n in 1..6 && !gate -> 31 + n
                prefix == "/lr" && !gate -> 38
                else -> -1
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        App.meterViews.add(this)
        App.client?.setGr(true)
    }

    override fun onDetachedFromWindow() {
        App.meterViews.remove(this)
        App.client?.setGr(false)
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val top = dpf(22f)
        val bot = h - dpf(22f)
        p.textAlign = Paint.Align.CENTER
        p.typeface = FONT
        p.textSize = dpf(12f)
        p.color = C.TEXT_DIM
        c.drawText("GR", w / 2f, dpf(15f), p)
        p.color = C.METER_BG
        r.set(w / 2f - dpf(9f), top, w / 2f + dpf(9f), bot)
        c.drawRoundRect(r, dpf(4f), dpf(4f), p)
        val v = (App.client?.gr?.getOrNull(index) ?: 0f).coerceIn(0f, MAX_DB)
        if (v > 0.2f) {
            p.color = color
            r.set(w / 2f - dpf(9f), top, w / 2f + dpf(9f), top + (bot - top) * v / MAX_DB)
            c.drawRoundRect(r, dpf(4f), dpf(4f), p)
        }
        p.color = C.TICK
        for (d in intArrayOf(6, 12, 18)) {
            val y = top + (bot - top) * d / MAX_DB
            c.drawRect(w / 2f - dpf(13f), y - dpf(0.5f), w / 2f - dpf(10f), y + dpf(0.5f), p)
        }
        p.color = if (v > 0.2f) color else C.TEXT_DIM
        c.drawText(NUMS[v.toInt().coerceIn(0, 24)], w / 2f, h - dpf(5f), p)
    }
}
