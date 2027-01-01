package ar.joaquin.airmix

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView

/**
 * EFECTOS como un rack de equipos: cada FX es un frente de 19" con orejas y tornillos,
 * un display con el nombre del efecto (tocarlo cambia el tipo) y todas sus perillas para editar ahí mismo.
 * Igual en Rack.swift (iOS).
 */
object RackColors {
    val FACE_TOP = Color.parseColor("#3A4049")
    val FACE_BOTTOM = Color.parseColor("#20252B")
    val EAR = Color.parseColor("#2B3037")
    val EDGE = Color.parseColor("#4B525C")
    val SCREW = Color.parseColor("#14171B")
    val SCREW_RING = Color.parseColor("#5A626D")
    val LCD_BG = Color.parseColor("#0B1410")
    val LCD_EDGE = Color.parseColor("#22382A")
    val LCD_TEXT = Color.parseColor("#FFB04A")
    val KNOB_SKIRT = Color.parseColor("#15181C")
    val KNOB_CAP = Color.parseColor("#3C434C")
    val KNOB_CAP_HI = Color.parseColor("#5B636E")
    val TICK = Color.parseColor("#8A929C")
    val LCD_FONT: Typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
}


/**
 * Cada efecto con la cara del equipo que emula (pedido de Joaquín, 14/12/2026: "que se vean como el efecto
 * que se importa"). Colores del frente, del display y de las perillas por familia; sin marcas comerciales.
 * MISMA tabla en Rack.swift (FxLook).
 */
class FxLook(
    val top: Int, val bottom: Int, val ear: Int, val edge: Int,
    val lcdBg: Int, val lcdEdge: Int, val lcdText: Int,
    val accent: Int, val label: Int, val cap: Int, val capHi: Int, val value: Int,
    /** Rótulo chico del equipo (tipo de aparato), arriba del display. */
    val tag: String
) {
    companion object {
        private fun c(h: String) = Color.parseColor(h)
        private fun look(top: String, bottom: String, ear: String, edge: String, lcdBg: String, lcdEdge: String, lcdText: String,
                         accent: String, label: String, cap: String, capHi: String, value: String, tag: String) =
            FxLook(c(top), c(bottom), c(ear), c(edge), c(lcdBg), c(lcdEdge), c(lcdText), c(accent), c(label), c(cap), c(capHi), c(value), tag)

        /** Reverbs digitales: azul noche, display celeste. */
        private val REVERB = look("#24344D", "#131C2B", "#1A2536", "#3C5272", "#06101C", "#1E3550", "#9FD3FF", "#6FB8FF", "#A9BCD6", "#2E3B50", "#4D6080", "#9FD3FF", "DIGITAL REVERB")
        /** Placa clásica: gris claro con texto oscuro. */
        private val PLATE = look("#C9CDD2", "#9EA4AC", "#8D939B", "#E2E5E9", "#101418", "#3B4148", "#FFB04A", "#D9472B", "#2A2F36", "#2A2F36", "#4A5260", "#2A2F36", "VINTAGE PLATE")
        /** Reverb vintage (rack de los 70): crema con perillas negras. */
        private val VINTAGE = look("#E3D9C2", "#C4B796", "#AFA27F", "#F1E9D6", "#1A1208", "#4A3A1E", "#FF8C3A", "#B5472E", "#3A2E1C", "#1E1A14", "#4A4236", "#3A2E1C", "VINTAGE REVERB")
        /** Sala vintage: negro y plata. */
        private val ROOMV = look("#2A2A2C", "#151516", "#3A3A3D", "#77777C", "#0A0A0A", "#333336", "#E8E8EC", "#C9C9CF", "#BDBDC4", "#3E3E42", "#7A7A80", "#E8E8EC", "VINTAGE ROOM")
        /** Delays: verde oscuro con LEDs verdes. */
        private val DELAY = look("#26352C", "#141D17", "#1C281F", "#3F5847", "#041008", "#1C3A24", "#7CFC9A", "#55E07A", "#A6C9B0", "#2A3A30", "#48604F", "#7CFC9A", "STEREO DELAY")
        /** Modulación (chorus, flanger, phaser…): violeta. */
        private val MOD = look("#3E2948", "#21152A", "#2E1F36", "#62467A", "#12081A", "#3A2450", "#F2A6FF", "#E27BFF", "#CDB4DA", "#3A2A46", "#5E4772", "#F2A6FF", "MODULATION")
        /** Parlante rotativo: madera. */
        private val ROTARY = look("#7A4A26", "#4A2B14", "#3A2210", "#9C6436", "#140B04", "#4A2E14", "#FFC266", "#FFB347", "#F3D9B5", "#2A1A0C", "#5A3A1E", "#FFC266", "ROTARY SPEAKER")
        /** Combinados (delay/chorus + reverb): petróleo. */
        private val COMBO = look("#1F3A3E", "#102225", "#172C2F", "#3B6268", "#041214", "#1B3E42", "#7FE9F0", "#3FD3DC", "#A8CDD0", "#24403F", "#3F6466", "#7FE9F0", "MULTI FX")
        /** EQ gráficos y TrueEQ: plateado, LEDs verdes. */
        private val GEQ = look("#BFC4CA", "#8F959D", "#7D838B", "#DDE1E5", "#0B140D", "#2E3B31", "#5DF08A", "#2FA65A", "#23282E", "#2B3036", "#555D68", "#23282E", "GRAPHIC EQ")
        /** EQ a válvulas (programa / medios): gris azulado con rótulos crema. */
        private val TUBE_EQ = look("#5E7687", "#3F5161", "#34444F", "#8AA2B3", "#0E1418", "#34444F", "#F4E6C4", "#F4E6C4", "#EDE2C6", "#1C1E20", "#45484C", "#F4E6C4", "PROGRAM EQ")
        /** Compresor a válvulas (vari-mu): gris verdoso. */
        private val VARIMU = look("#6F7C70", "#4A544B", "#3E473F", "#98A699", "#10140F", "#3A4539", "#F7E7B0", "#F7E7B0", "#ECE6CF", "#1E201E", "#4A4F4A", "#F7E7B0", "VARI-MU COMPRESSOR")
        /** Nivelador óptico: plateado con perillas negras. */
        private val OPTO = look("#CFD2D6", "#A4A9AF", "#8E949B", "#E6E8EB", "#151515", "#3F3F3F", "#FFD27A", "#C0392B", "#2B2B2B", "#1A1A1A", "#444444", "#2B2B2B", "OPTICAL LEVELER")
        /** Limitador FET: negro con perillas plateadas. */
        private val FET = look("#1C1D20", "#0E0F11", "#2A2C30", "#55595F", "#05070A", "#2E3238", "#8FD0FF", "#5DB2FF", "#C7CCD3", "#8A9099", "#C9CED5", "#8FD0FF", "FET LIMITER")
        /** Dinámica / mastering (combinador, limitador, de-esser, wave designer…): grafito con ámbar. */
        private val DYN = look("#30343A", "#1A1D21", "#24272C", "#4E545C", "#0B1410", "#22382A", "#FFB04A", "#FFB04A", "#A9B1BA", "#3C434C", "#5B636E", "#FFB04A", "DYNAMICS")
        /** Realce (enhancer, exciter, imager, sonic): azul acero. */
        private val ENH = look("#2D3F55", "#18232F", "#203040", "#4A6582", "#07101A", "#21374F", "#8CE3FF", "#42C8F5", "#B3C6DA", "#2A3A4D", "#4A5F78", "#8CE3FF", "ENHANCER")
        /** Amp / overdrive: tolex negro con dorado. */
        private val AMP = look("#202020", "#0E0E0E", "#2C2C2C", "#C8A24A", "#120E06", "#4A3A16", "#FFD36B", "#E3B34A", "#E9D9A6", "#111111", "#3A3A3A", "#FFD36B", "GUITAR AMP")
        /** Pitch shifter: negro con naranja. */
        private val PITCH = look("#2B2320", "#16110F", "#221B18", "#5A4438", "#140A04", "#4A2A14", "#FF9A4A", "#FF7A2E", "#D8C2B2", "#3A2E28", "#5E4A40", "#FF9A4A", "PITCH SHIFTER")

        fun of(abbr: String?): FxLook = when (abbr) {
            "HALL", "AMBI", "ROOM", "CHAM", "GATE", "RVRS" -> REVERB
            "PLAT", "RPLT" -> PLATE
            "VREV" -> VINTAGE
            "VRM" -> ROOMV
            "DLY", "3TAP", "4TAP" -> DELAY
            "CRS", "FLNG", "PHAS", "DIMC", "FILT", "PAN", "SUB" -> MOD
            "ROTA" -> ROTARY
            "D/RV", "CR/R", "FL/R", "D/CR", "D/FL", "MODD" -> COMBO
            "GEQ2", "GEQ", "TEQ2", "TEQ" -> GEQ
            "P1A", "P1A2", "PQ5", "PQ5S" -> TUBE_EQ
            "FAC", "FAC1M", "FAC2" -> VARIMU
            "LEC", "LEC2" -> OPTO
            "ULC", "ULC2" -> FET
            "CMB", "CMB2", "LIM", "DES", "DES2", "WAVD" -> DYN
            "ENH", "ENH2", "EXC", "EXC2", "IMG", "EDI", "SON" -> ENH
            "AMP", "AMP2", "DRV", "DRV2" -> AMP
            "PIT", "PIT2" -> PITCH
            else -> DYN
        }
    }
}

/** Frente de rack: degradé metálico, orejas a los costados con dos tornillos cada una. */
class RackFace(ctx: Context) : LinearLayout(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()
    private var shader: LinearGradient? = null
    val ear = ctx.dp(26)
    /** Cara del equipo cargado (cambia con el tipo de efecto). */
    var look: FxLook? = null
        set(v) {
            field = v
            if (height > 0) makeShader(height)
            invalidate()
        }

    private fun makeShader(h: Int) {
        val l = look
        shader = LinearGradient(0f, 0f, 0f, h.toFloat(), l?.top ?: RackColors.FACE_TOP, l?.bottom ?: RackColors.FACE_BOTTOM, Shader.TileMode.CLAMP)
    }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setWillNotDraw(false)
        setPadding(ear + ctx.dp(12), ctx.dp(8), ear + ctx.dp(12), ctx.dp(8))
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) = makeShader(h)

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val rad = dpf(6f)
        p.style = Paint.Style.FILL
        p.shader = shader
        r.set(0f, 0f, w, h)
        c.drawRoundRect(r, rad, rad, p)
        p.shader = null
        // franja fina del color del equipo arriba del frente
        look?.let {
            p.color = it.accent
            r.set(ear.toFloat(), dpf(3f), w - ear, dpf(5f))
            c.drawRect(r, p)
        }
        p.color = look?.ear ?: RackColors.EAR
        r.set(0f, 0f, ear.toFloat(), h)
        c.drawRoundRect(r, rad, rad, p)
        r.set(w - ear, 0f, w, h)
        c.drawRoundRect(r, rad, rad, p)
        // tornillos
        for (x in floatArrayOf(ear / 2f, w - ear / 2f)) {
            for (y in floatArrayOf(dpf(18f), h - dpf(18f))) {
                p.color = RackColors.SCREW_RING
                c.drawCircle(x, y, dpf(6.5f), p)
                p.color = RackColors.SCREW
                c.drawCircle(x, y, dpf(5f), p)
                p.color = RackColors.SCREW_RING
                p.strokeWidth = dpf(1.5f)
                c.drawLine(x - dpf(3f), y, x + dpf(3f), y, p)
            }
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = dpf(1f)
        p.color = look?.edge ?: RackColors.EDGE
        r.set(0.5f, 0.5f, w - 0.5f, h - 0.5f)
        c.drawRoundRect(r, rad, rad, p)
        p.style = Paint.Style.FILL
    }
}

/** Perilla de equipo: nombre arriba, perilla con marcas y puntero, valor abajo en "display". */
class RackKnobView(ctx: Context, private val spec: Spec, private val accent: Int = C.ACCENT, private val look: FxLook? = null) : View(ctx) {
    /** Color del rótulo cuando no hay look (RETORNO): lo pone la cara del equipo, así se lee en todas. */
    var labelColor = RackColors.TICK
        set(v) { field = v; invalidate() }
    private var pos = 0f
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

    // Rótulo y valor ya medidos (se recalculan al cambiar el tamaño o el valor, nunca en onDraw):
    // si no entran, se achica la letra antes de cortar ("FEED LO CUT", "32.3 Hz", "BASS MULT" enteros).
    private var lblText = ""
    private var lblSize = 0f
    private var valText = ""
    private var valSize = 0f
    private val measure = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        bind(spec.addr) { v ->
            val n = v.asF()
            pos = if (spec.steps > 1) (n / (spec.steps - 1)).coerceIn(0f, 1f) else n.coerceIn(0f, 1f)
            fitValue()
            invalidate()
        }
        contentDescription = Lang.t(spec.label)
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        measure.typeface = FONT
        val fit = fit(Lang.t(spec.label), dpf(10.5f), w - dpf(4f))
        lblText = fit.first
        lblSize = fit.second
        fitValue()
    }

    private fun fitValue() {
        if (width == 0) return
        measure.typeface = RackColors.LCD_FONT
        val fit = fit(valueText(), dpf(11.5f), width - dpf(2f))
        valText = fit.first
        valSize = fit.second
        contentDescription = Lang.t(spec.label) + ": " + valText
    }

    /** Achica la letra hasta 60 % para que entre; recién ahí corta. Usa `measure` con la tipografía ya puesta. */
    private fun fit(text: String, base: Float, avail: Float): Pair<String, Float> {
        measure.textSize = base
        val w = measure.measureText(text)
        if (w <= avail || avail <= 0f) return text to base
        // Un poco menos que la proporción justa: el redondeo de la letra chica la pasaba por un píxel y se cortaba.
        var size = maxOf(base * avail / w * 0.96f, base * 0.6f)
        measure.textSize = size
        while (size > base * 0.6f && measure.measureText(text) > avail) {
            size -= 0.5f
            measure.textSize = size
        }
        var t = text
        while (t.length > 2 && measure.measureText(t) > avail) t = t.dropLast(1)
        return t to size
    }

    private fun sendNorm(v: Float) {
        if (spec.steps > 1) {
            val i = Math.round(v * (spec.steps - 1))
            if (i != lastSent) {
                lastSent = i
                App.store.set(spec.addr, i)
            }
        } else App.store.set(spec.addr, v)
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
                acc = (acc + dy / dpf(220f)).coerceIn(0f, 1f)
                sendNorm(acc)
            }
        }
        return true
    }

    private fun valueText(): String =
        if (spec.steps > 1) spec.fmt(Math.round(pos * (spec.steps - 1)).toFloat()) else spec.fmt(pos)

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.typeface = FONT
        p.textAlign = Paint.Align.CENTER
        p.textSize = lblSize
        p.color = look?.label ?: labelColor
        c.drawText(lblText, w / 2f, dpf(12f), p)

        val top = dpf(18f)
        val bottom = h - dpf(22f)
        val cy = (top + bottom) / 2f
        val cx = w / 2f
        val rOuter = minOf((bottom - top) / 2f, w / 2f - dpf(4f))
        // marcas alrededor
        p.strokeWidth = dpf(1.5f)
        p.strokeCap = Paint.Cap.ROUND
        for (k in 0..10) {
            val a = Math.toRadians((135f + k * 27f).toDouble())
            val on = k / 10f <= pos + 0.001f
            p.color = if (on) (look?.accent ?: accent) else (look?.label?.let { (it and 0x00FFFFFF) or (0x66 shl 24) } ?: RackColors.TICK)
            val r1 = rOuter * 0.86f
            val r2 = rOuter
            c.drawLine(
                cx + (Math.cos(a) * r1).toFloat(), cy + (Math.sin(a) * r1).toFloat(),
                cx + (Math.cos(a) * r2).toFloat(), cy + (Math.sin(a) * r2).toFloat(), p
            )
        }
        // pollera y tapa
        p.style = Paint.Style.FILL
        p.color = RackColors.KNOB_SKIRT
        c.drawCircle(cx, cy, rOuter * 0.74f, p)
        val cap = look?.cap ?: RackColors.KNOB_CAP
        p.color = cap
        c.drawCircle(cx, cy, rOuter * 0.6f, p)
        p.color = look?.capHi ?: RackColors.KNOB_CAP_HI
        c.drawCircle(cx - rOuter * 0.12f, cy - rOuter * 0.14f, rOuter * 0.3f, p)
        p.color = cap
        c.drawCircle(cx, cy, rOuter * 0.42f, p)
        // puntero
        val a = Math.toRadians((135f + pos * 270f).toDouble())
        p.color = Color.WHITE
        p.strokeWidth = dpf(3f)
        c.drawLine(
            cx + (Math.cos(a) * rOuter * 0.2f).toFloat(), cy + (Math.sin(a) * rOuter * 0.2f).toFloat(),
            cx + (Math.cos(a) * rOuter * 0.66f).toFloat(), cy + (Math.sin(a) * rOuter * 0.66f).toFloat(), p
        )
        // valor
        p.typeface = RackColors.LCD_FONT
        p.textSize = valSize
        p.color = look?.value ?: RackColors.LCD_TEXT
        c.drawText(valText, cx, h - dpf(6f), p)
    }
}

/** Display del equipo: nombre del efecto en ámbar sobre verde oscuro. */
fun Context.rackLcd(text: String, sp: Float): TextView {
    val t = TextView(this)
    t.text = text
    t.typeface = RackColors.LCD_FONT
    t.setTextColor(RackColors.LCD_TEXT)
    t.textSize = sp
    t.gravity = Gravity.CENTER_VERTICAL or Gravity.START
    t.maxLines = 2
    t.setPadding(dp(12), 0, dp(10), 0)
    t.background = rounded(RackColors.LCD_BG, 6, RackColors.LCD_EDGE)
    return t
}

object Rack {
    private fun presetMenu(ctx: Context, anchor: View, n: Int) {
        val pm = PopupMenu(ctx, anchor)
        pm.menu.add(0, 0, 0, Icons.text(Icons.Kind.STAR, "Guardar FX $n como preset…"))
        val list = Presets.fxPresets(ctx).filter { it.type in Fx.typeOptions(n).indices }
        list.forEachIndexed { i, p -> pm.menu.add(1, 100 + i, 100 + i, T("Cargar: ${p.name}  ·  ${p.kind}")) }
        if (list.isNotEmpty()) pm.menu.add(2, 1, 999, T("Borrar un preset…"))
        pm.setOnMenuItemClickListener { item ->
            when {
                item.itemId == 0 -> {
                    val edit = android.widget.EditText(ctx)
                    edit.setTextColor(C.TEXT)
                    edit.hint = T("Ej.: REVERB VOZ")
                    edit.setSingleLine()
                    edit.filters = arrayOf(android.text.InputFilter.LengthFilter(32))
                    android.app.AlertDialog.Builder(ctx, C.DIALOG)
                        .setTitle(T("Guardar FX $n como preset"))
                        .setView(edit)
                        .setPositiveButton(T("Guardar")) { _, _ ->
                            val name = edit.text.toString().trim().ifEmpty { "FX $n" }
                            Presets.saveFx(ctx, n, name) { k ->
                                android.widget.Toast.makeText(ctx, if (k > 0) T("Preset \"$name\" guardado") else T("No se pudo leer el efecto: ¿está conectada la consola?"), android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton(T("Cancelar"), null)
                        .show()
                }
                item.itemId == 1 -> {
                    android.app.AlertDialog.Builder(ctx, C.DIALOG)
                        .setTitle(T("Borrar preset"))
                        .setItems(list.map { it.name }.toTypedArray()) { _, i -> Presets.deleteFx(ctx, list[i]) }
                        .setNegativeButton(T("Cancelar"), null)
                        .show()
                }
                item.itemId >= 100 -> {
                    val p = list[item.itemId - 100]
                    Presets.applyFx(p, n)
                    // Los parámetros cambian con el tipo: se vuelven a pedir.
                    anchor.postDelayed({
                        for (k in 1..64) App.store.forget("/fx/$n/par/${Fmt.two(k)}")
                        for (k in 1..16) App.client?.query("/fx/$n/par/${Fmt.two(k)}")
                    }, 900)
                    android.widget.Toast.makeText(ctx, T("✓ FX $n: ${p.name}"), android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        pm.show()
    }

    /** Pantalla EFECTOS: un frente de rack por FX, uno abajo del otro. */
    fun build(ctx: Context): View = with(ctx) {
        val list = col()
        list.setBackgroundColor(C.BG)
        list.setPadding(dp(10), dp(10), dp(10), dp(10))
        for (n in 1..App.console.fxUnits) {
            val u = unit(ctx, n)
            if (n == 1) u.tag = "tour:fx.unit1"
            list.addView(u, lp(MATCH, dp(sz(150, 128))).m(b = dp(10)))
        }
        list.addView(
            label("Tocá el display para cambiar el efecto. Arrastrá una perilla hacia arriba o abajo; doble toque = valor inicial.", sz(13f, 11f), C.TEXT_DIM, Gravity.START),
            lp(MATCH, dp(24))
        )
        scroll(list)
    }

    private fun unit(ctx: Context, n: Int): View = with(ctx) {
        val face = RackFace(ctx)
        val typeAddr = "/fx/$n/type"

        var rtnKnob: RackKnobView? = null
        var insert: TextView? = null
        // --- izquierda: número + rótulo del equipo + display (tocar = cambiar tipo)
        val left = col()
        val head = label("FX $n", sz(13f, 11f), C.ACCENT, Gravity.START or Gravity.CENTER_VERTICAL)
        head.fitOneLine(8)
        left.addView(head, lp(MATCH, dp(18)))
        val lcd = rackLcd("—", sz(16f, 13f))
        lcd.bind(typeAddr) { v ->
            lcd.text = Fx.typeName(n, v.asI()).uppercase() + "  ▾"
            // La cara del equipo: frente, display y rótulo según el efecto cargado.
            val lk = FxLook.of(Fx.abbr(n, v.asI()))
            face.look = lk
            lcd.setTextColor(lk.lcdText)
            lcd.background = rounded(lk.lcdBg, 6, lk.lcdEdge)
            head.text = T("FX $n  ·  ${lk.tag}")
            head.setTextColor(lk.accent)
            rtnKnob?.labelColor = lk.label
            insert?.setTextColor(lk.label)
        }
        lcd.setOnClickListener {
            val pm = PopupMenu(ctx, lcd)
            Fx.typeOptions(n).forEachIndexed { i, name -> pm.menu.add(0, i, i, name) }
            pm.setOnMenuItemClickListener { item ->
                App.store.set(typeAddr, item.itemId)
                // Los parámetros cambian con el tipo: se vuelven a pedir.
                lcd.postDelayed({
                    for (k in 1..64) App.store.forget("/fx/$n/par/${Fmt.two(k)}")
                    for (k in 1..16) App.client?.query("/fx/$n/par/${Fmt.two(k)}")
                }, 400)
                true
            }
            pm.show()
        }
        left.addView(lcd, lp(MATCH, 0, 1f).m(t = dp(4)))
        // PRESETS de efecto: guardar el efecto tal como está y recuperarlo sin cargar la escena.
        val pre = Btn(ctx, "", BtnStyle.OUTLINE, sz(13f, 11f))
        pre.text = Icons.text(Icons.Kind.STAR, "PRESETS")
        pre.maxLines = 1
        pre.setOnClickListener { presetMenu(ctx, pre, n) }
        if (n == 1) pre.tag = "tour:fx.presets"
        left.addView(pre, lp(MATCH, dp(sz(30, 24))).m(t = dp(4)))
        face.addView(left, lp(dp(sz(200, 150)), MATCH))

        // --- centro: todas las perillas del efecto (scroll horizontal)
        val knobs = LinearLayout(ctx)
        knobs.orientation = LinearLayout.HORIZONTAL
        val hs = HorizontalScrollView(ctx)
        hs.isHorizontalScrollBarEnabled = false
        // Si no entran todas, el borde se esfuma: se nota que se desplaza (en vez de una perilla cortada).
        hs.isHorizontalFadingEdgeEnabled = true
        hs.setFadingEdgeLength(dp(sz(28, 24)))
        hs.addView(knobs, android.widget.FrameLayout.LayoutParams(WRAP, MATCH))
        // Si entran todas angostándolas un poco (hasta 52 dp), se angostan: así no queda la última cortada.
        val fitKnobs = {
            val w = hs.width
            val c = knobs.childCount
            if (w > 0 && c > 0) {
                val base = dp(sz(78, 66))
                val min = dp(sz(52, 50))
                val kw = when {
                    c * base <= w -> base
                    c * min <= w -> w / c
                    else -> base
                }
                for (i in 0 until c) {
                    val ch = knobs.getChildAt(i)
                    val l = ch.layoutParams
                    if (l.width != kw) {
                        l.width = kw
                        ch.layoutParams = l
                    }
                }
            }
        }
        hs.addOnLayoutChangeListener { _, l, _, r, _, ol, _, or2, _ -> if (r - l != or2 - ol) hs.post { fitKnobs() } }
        var shown: String? = "?"
        knobs.bind(typeAddr) { v ->
            val abbr = Fx.abbr(n, v.asI())
            if (abbr == shown) return@bind
            shown = abbr
            knobs.removeAllViews()
            val pars = Fx.params(abbr)
            val lk = FxLook.of(abbr)
            pre.setTextColor(lk.label)
            for (i in pars.indices) knobs.addView(RackKnobView(ctx, Fx.spec(n, i, pars[i]), look = lk), lp(dp(sz(78, 66)), MATCH))
            hs.post { fitKnobs() }
        }
        face.addView(hs, lp(0, MATCH, 1f).m(l = dp(12), r = dp(12)))

        // --- derecha: retorno + mute (o "INSERT" en X32 FX 5-8)
        val rtn = Fx.returnPrefix(n)
        val right = row()
        if (rtn != null) {
            val k = RackKnobView(ctx, Spec("RETORNO", "$rtn/mix/fader", def = 0.75f) { Fmt.faderDb(it) + " dB" }, Sector.BUS)
            rtnKnob = k
            right.addView(k, lp(dp(sz(78, 66)), MATCH))
            val mute = toggle("MUTE", "$rtn/mix/on", BtnStyle.MUTE, invert = true, color = C.MUTE, sp = sz(15f, 12f))
            right.addView(mute, lp(dp(sz(78, 64)), dp(sz(46, 38))).m(l = dp(6)))
        } else {
            right.addView(label("INSERT", 14f, RackColors.TICK).also { insert = it }, lp(dp(78), MATCH))
        }
        face.addView(right, lp(WRAP, MATCH))
        // Si el tipo ya se conocía, la cara se eligió antes de crear estos dos.
        face.look?.let { rtnKnob?.labelColor = it.label; insert?.setTextColor(it.label) }
        face
    }
}
