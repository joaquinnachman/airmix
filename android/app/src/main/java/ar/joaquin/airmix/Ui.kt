package ar.joaquin.airmix

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView

/**
 * SKINS (Joaquín, 01/01/2027: "que sean más distintas entre sí, fuerte"): además de los colores cambian las formas
 * (redondeo, botones, tiras, tapa del fader, riel y medidores). Mismos valores que Skin en Theme.swift.
 */
object Skin {
    const val GRAFITO = 0
    const val CLARO = 1
    const val VINTAGE = 2
    const val BRINDIS = 3
    const val NEON = 4
    val NAMES = arrayOf("GRAFITO", "CLARO", "VINTAGE", "BRINDIS", "NEÓN")
    private val RADIUS = floatArrayOf(1f, 1.7f, 0.35f, 0.1f, 1.4f)
    private val STRIP_RADIUS = floatArrayOf(8f, 14f, 3f, 0f, 14f)
    private val TRACK = floatArrayOf(6f, 9f, 5f, 2.5f, 4f)

    fun pick(a: Long, b: Long, d: Long, e: Long, f: Long): Int = (when (C.skin) {
        0 -> a
        1 -> b
        2 -> d
        3 -> e
        else -> f
    }).toInt()

    fun r(dp: Float): Float = dp * RADIUS[C.skin]
    val stripRadius: Float get() = STRIP_RADIUS[C.skin]
    /** Ancho del riel del fader. */
    val track: Float get() = TRACK[C.skin]
    /** Botones apagados con contorno en vez de relleno. */
    val outline: Boolean get() = C.skin >= BRINDIS
    /** Medidores en segmentos (LED). */
    val led: Boolean get() = C.skin == VINTAGE || C.skin == NEON
}

/**
 * Paleta AirMix según el SKIN (por defecto, grafito azulado + coral). Mismos valores que C en Theme.swift. Sin asignaciones: son enteros fijos.
 */
object C {
    /** SKIN elegido (⚙ AJUSTES → SKIN): índice de Skin.NAMES. Queda guardado y se rearma la pantalla sin cortar la conexión. */
    var skin = 0
        private set

    /** Skins de fondo claro (texto oscuro): CLARO y VINTAGE. */
    val light: Boolean get() = skin == Skin.CLARO || skin == Skin.VINTAGE

    fun load(ctx: Context) {
        val p = ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE)
        // Hasta 0.6.6 había solo oscuro / claro ("light").
        skin = p.getInt("skin", if (p.getBoolean("light", false)) Skin.CLARO else Skin.GRAFITO).coerceIn(0, Skin.NAMES.size - 1)
    }

    fun set(ctx: Context, s: Int) {
        ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE).edit().putInt("skin", s).apply()
        skin = s
    }

    /** Dibuja algo con los colores y formas de otro skin (las muestras del selector). Solo en el hilo principal. */
    inline fun with(s: Int, draw: () -> Unit) {
        val keep = swap(s)
        try { draw() } finally { swap(keep) }
    }

    @PublishedApi internal fun swap(s: Int): Int {
        val k = skin
        skin = s
        return k
    }

    /** Estilo de los diálogos según el tema. */
    val DIALOG: Int
        get() = if (light) android.R.style.Theme_DeviceDefault_Light_Dialog_Alert else android.R.style.Theme_DeviceDefault_Dialog_Alert

    /** Un color por skin (sin vararg: no se crea nada al dibujar). */
    private fun c(a: Long, b: Long, d: Long, e: Long, f: Long): Int = Skin.pick(a, b, d, e, f)

    /** Tinta oscura para escribir sobre los colores de la consola (igual en los dos temas). */
    const val INK = 0xFF0B0E11.toInt()

    /** Texto legible encima de un color de relleno (botones prendidos). */
    fun on(bg: Int): Int = when {
        bg == MUTE -> Color.WHITE
        light && lum(bg) < 0.3f -> Color.WHITE
        else -> INK
    }

    private fun lum(x: Int): Float = Color.luminance(x)

    /** Mezcla opaca: k de color encima de base. */
    fun mix(base: Int, color: Int, k: Float): Int = Color.rgb(
        (Color.red(base) + (Color.red(color) - Color.red(base)) * k).toInt(),
        (Color.green(base) + (Color.green(color) - Color.green(base)) * k).toInt(),
        (Color.blue(base) + (Color.blue(color) - Color.blue(base)) * k).toInt()
    )

    // SKINS:BEGIN colores (generado por tools/skins/gen.py: no editar a mano)
    val BG get() = c(0xFF0F1216, 0xFFE9EDF1, 0xFFD9C49C, 0xFF050505, 0xFF0A0420)
    val TOP get() = c(0xFF0B0E11, 0xFFDCE2E8, 0xFFD1B988, 0xFF000000, 0xFF06021A)
    val NAV_BG get() = c(0xFF0B0E11, 0xFFDCE2E8, 0xFFD1B988, 0xFF000000, 0xFF06021A)
    val PANEL get() = c(0xFF161B21, 0xFFF3F5F8, 0xFFE6D5B2, 0xFF0D0C09, 0xFF120832)
    val SURFACE get() = c(0xFF1C222A, 0xFFFFFFFF, 0xFFF5EBD3, 0xFF14120D, 0xFF1A0D45)
    val SURFACE2 get() = c(0xFF252D37, 0xFFDDE3EA, 0xFFE3D0A8, 0xFF1D1A12, 0xFF261262)
    val LINE get() = c(0xFF2E3743, 0xFFAEB9C4, 0xFFA98A58, 0xFF5C4A22, 0xFF5B2FB8)
    val GRAPH get() = c(0xFF0C0F13, 0xFFFFFFFF, 0xFFFFF8E6, 0xFF050505, 0xFF05021A)
    val STRIP get() = c(0xFF141920, 0xFFF8FAFB, 0xFFF0E3C6, 0xFF0B0A08, 0xFF100730)
    val STRIP_HI get() = c(0xFF1C232C, 0xFFFFFFFF, 0xFFFAF1DC, 0xFF1A160C, 0xFF200E5C)
    val STRIP_LO get() = c(0xFF10141A, 0xFFF4F7F9, 0xFFE4D2AA, 0xFF000000, 0xFF0A0420)
    val STRIP_MASTER get() = c(0xFF181E26, 0xFFFFFFFF, 0xFFFAF2DF, 0xFF15120A, 0xFF1B0C4A)
    val ACCENT get() = c(0xFFFF7A45, 0xFFC2410C, 0xFF9E2C14, 0xFFE3B94F, 0xFFFF2FD0)
    val SENDS get() = c(0xFF4CC9F0, 0xFF0A6E94, 0xFF1D4F85, 0xFF9CCBE0, 0xFF19E3FF)
    val MUTE get() = c(0xFFE5484D, 0xFFD3232B, 0xFFC0271D, 0xFFE5484D, 0xFFFF3355)
    val SOLO get() = c(0xFFF5C542, 0xFFF5B301, 0xFFF0AE1A, 0xFFFFE45C, 0xFFFFE600)
    val TEXT get() = c(0xFFE8EDF2, 0xFF161B21, 0xFF2B1A0E, 0xFFFBF3DC, 0xFFF4EEFF)
    val TEXT_DIM get() = c(0xFF8A96A3, 0xFF505B67, 0xFF55402A, 0xFFA3946F, 0xFFA996DD)
    val GRID get() = c(0xFF1F262F, 0xFFE0E5EA, 0xFFE2D2AE, 0xFF1D1A12, 0xFF1D0F4D)
    val DIVIDER get() = c(0xFF2E3743, 0xFFBEC8D1, 0xFFB99C6A, 0xFF3A3018, 0xFF3D2285)
    val GREEN get() = c(0xFF3DD68C, 0xFF0F7A47, 0xFF2A5A1C, 0xFF3DD68C, 0xFF2BFF9E)
    val YELLOW get() = c(0xFFF5C542, 0xFF8A5A00, 0xFF704500, 0xFFF5C542, 0xFFFFE53D)
    val RED get() = c(0xFFE5484D, 0xFFC4212A, 0xFFA52017, 0xFFE5484D, 0xFFFF3355)
    val METER_GREEN get() = c(0xFF3DD68C, 0xFF1FA866, 0xFF6DBE45, 0xFF3DD68C, 0xFF1CFF8F)
    val METER_YELLOW get() = c(0xFFF5C542, 0xFFE8A600, 0xFFF2B632, 0xFFF5C542, 0xFFFFE53D)
    val METER_RED get() = c(0xFFE5484D, 0xFFD3232B, 0xFFE23B24, 0xFFE5484D, 0xFFFF3355)
    val METER_BG get() = c(0xFF0A0D10, 0xFFCBD3DB, 0xFF2A1C10, 0xFF1F1B11, 0xFF03010F)
    val METER_SCALE get() = c(0xFF4F9E78, 0xFF23744C, 0xFF4A6420, 0xFF4F9E78, 0xFF2FB98A)
    val TICK get() = c(0xFF66727F, 0xFF697582, 0xFF75593A, 0xFF7D6F4C, 0xFF7E69BE)
    val FILL get() = c(0xFF5B6775, 0xFF5B6775, 0xFF75593A, 0xFF6B5D3A, 0xFF5B2FB8)
    val CAP get() = c(0xFFE8EDF2, 0xFF2B333D, 0xFF3A322B, 0xFFF6DC8E, 0xFF0A0420)
    val CAP_SHADE get() = c(0xFFB9C2CC, 0xFF12161B, 0xFF0E0B08, 0xFFA87B22, 0xFF0A0420)
    val CAP_DRAG get() = c(0xFFFFFFFF, 0xFF000000, 0xFF000000, 0xFFFFF2C0, 0xFF2A1468)
    val PAN_DOT get() = c(0xFFE8EDF2, 0xFF161B21, 0xFF2B1A0E, 0xFFF6DC8E, 0xFF19E3FF)
    val KNOB_BG get() = c(0xFF2A323C, 0xFFCFD7DE, 0xFFC9B083, 0xFF2A2414, 0xFF2E1778)
    val KNOB_FACE get() = c(0xFF1C222A, 0xFFEEF1F4, 0xFFF5EBD3, 0xFF14120D, 0xFF120832)
    val CHIP_OFF get() = c(0xFF2E3743, 0xFFC6CFD8, 0xFFCDB78C, 0xFF3A3018, 0xFF35208A)
    val BADGE get() = c(0xFF0C2A36, 0xFFD3ECF5, 0xFFD3E0D4, 0xFF1F2A30, 0xFF0B2A5A)
    val OK_BG get() = c(0xFF0F1F17, 0xFFDDF3E7, 0xFFE2E8C4, 0xFF0F1F17, 0xFF06302B)
    val OK_LINE get() = c(0xFF1F5A3D, 0xFF6FBF97, 0xFF8BA35A, 0xFF1F5A3D, 0xFF14A37A)
    val WARM_BG get() = c(0xFF17130F, 0xFFFFF5EE, 0xFFF8E9D2, 0xFF120E05, 0xFF220733)
    val WARM_SUB get() = c(0xFFD9B9A6, 0xFF8A4522, 0xFF8A3A1C, 0xFFE6CF94, 0xFFFF9BE8)
    val WARM_TEXT get() = c(0xFFB9A99D, 0xFF6A5648, 0xFF5F4630, 0xFFB5A47A, 0xFFC9A3D8)
    val COOL_BG get() = c(0xFF0F171D, 0xFFEFF8FC, 0xFFE6E9DC, 0xFF0A0D0F, 0xFF071642)
    val COOL_SUB get() = c(0xFFA9D4E6, 0xFF1D627F, 0xFF1D4F85, 0xFFBFDCE8, 0xFF8FEFFF)
    val COOL_TEXT get() = c(0xFF8FA6B2, 0xFF4A606B, 0xFF4A5650, 0xFF8E9FA6, 0xFF94A9E0)
    val TILE get() = c(0xFF141C23, 0xFFFFFFFF, 0xFFFAF2DF, 0xFF0F0E0A, 0xFF140A3C)
    val TILE_LINE get() = c(0xFF24313A, 0xFFB9CCD7, 0xFFBFA677, 0xFF4A3C1C, 0xFF4527A0)
    val TILE_ON get() = c(0xFF12303D, 0xFFCFEAF5, 0xFFCFDED2, 0xFF1B2B33, 0xFF0B3A66)
    val RADAR_BG get() = c(0xFF121519, 0xFFFFFFFF, 0xFFF5EBD3, 0xFF0D0C09, 0xFF0E0630)
    val RADAR_GRID get() = c(0xFF23272F, 0xFFDAE0E6, 0xFFDCC9A0, 0xFF2A2414, 0xFF2A1670)
    val RADAR_EDGE get() = c(0xFF2A2F38, 0xFFB9C3CD, 0xFFB99C6A, 0xFF5C4A22, 0xFF5B2FB8)
    // SKINS:END colores
}

/**
 * Acento de color por sector (canales, AUX, FX returns, buses…). Mismo mapa en Theme.swift.
 * Se usa en el botón de la capa, el encabezado, el título de cada tira y el relleno del fader.
 * En claro, los mismos tonos más oscuros para que se lean sobre blanco.
 */
object Sector {
    private fun c(a: Long, b: Long, d: Long, e: Long, f: Long): Int = Skin.pick(a, b, d, e, f)
    // SKINS:BEGIN sectores (generado por tools/skins/gen.py: no editar a mano)
    val CH get() = c(0xFFFF7A45, 0xFFC2410C, 0xFF9E2C14, 0xFFE3B94F, 0xFFFF2FD0)
    val AUX get() = c(0xFFC764E8, 0xFF8E2DB0, 0xFF7B2D6B, 0xFFD59AE0, 0xFFB26BFF)
    val RTN get() = c(0xFF2EC4B6, 0xFF0B776C, 0xFF155845, 0xFF7FD1B5, 0xFF1CFFC4)
    val BUS get() = c(0xFF4CC9F0, 0xFF0A6E94, 0xFF1D4F85, 0xFF9CCBE0, 0xFF19E3FF)
    val MTX get() = c(0xFF8C9EFF, 0xFF4454C4, 0xFF4A4A9A, 0xFFB3B4F0, 0xFF8C9BFF)
    val FXSEND get() = c(0xFFFFB547, 0xFF965300, 0xFF754200, 0xFFF0965A, 0xFFFFB300)
    val DCA get() = c(0xFFF06292, 0xFFB81F56, 0xFF9E2350, 0xFFF08FAE, 0xFFFF7A9E)
    val LR get() = c(0xFFE8EDF2, 0xFF161B21, 0xFF2B1A0E, 0xFFFBF3DC, 0xFFF4EEFF)
    // SKINS:END sectores

    fun of(k: Kind): Int = when (k) {
        Kind.CH -> CH
        Kind.AUX -> AUX
        Kind.RTN -> RTN
        Kind.BUS -> BUS
        Kind.MTX -> MTX
        Kind.FXSEND -> FXSEND
        Kind.DCA -> DCA
        Kind.LR -> LR
    }
}

val FONT: Typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
val FONT_MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

/** Pantalla chica (celular): se compacta la interfaz. Se decide en MainActivity según la altura. */
object Layout {
    var compact = false
}

/** Valor normal o compacto según la pantalla. */
fun <T> sz(normal: T, compact: T): T = if (Layout.compact) compact else normal

const val MATCH = -1
const val WRAP = -2

fun Context.dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density + 0.5f).toInt()
fun View.dpf(v: Float): Float = v * resources.displayMetrics.density

fun lp(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)
fun LinearLayout.LayoutParams.m(l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0): LinearLayout.LayoutParams {
    setMargins(l, t, r, b)
    return this
}

fun Context.label(s: String, sp: Float, color: Int = C.TEXT, gravity: Int = Gravity.CENTER): TextView =
    TextView(this).apply {
        text = Lang.t(s)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        typeface = FONT
        this.gravity = gravity
        includeFontPadding = false
        maxLines = 1
    }

fun Context.row(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

fun Context.col(): LinearLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

fun Context.divider(): View = View(this).apply {
    setBackgroundColor(C.DIVIDER)
    layoutParams = lp(MATCH, dp(1)).m(0, dp(16), 0, dp(16))
}

fun Context.scroll(v: View): ScrollView = ScrollView(this).apply {
    isFillViewport = true
    isVerticalScrollBarEnabled = false
    addView(v, FrameLayout.LayoutParams(MATCH, WRAP))
}

/** En celular, envuelve en scroll horizontal para que nada quede cortado. */
fun Context.hwrap(v: View): View {
    if (!Layout.compact) return v
    val h = android.widget.HorizontalScrollView(this)
    h.isHorizontalScrollBarEnabled = false
    h.addView(v, FrameLayout.LayoutParams(WRAP, WRAP))
    return h
}

fun Context.rounded(color: Int, radiusDp: Int = 10, strokeColor: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = Skin.r(dp(radiusDp).toFloat())
        if (strokeColor != 0) setStroke(dp(1), strokeColor)
    }

/** Card: superficie redondeada para agrupar controles. */
fun Context.card(): LinearLayout = col().apply {
    background = rounded(C.SURFACE, 14)
    setPadding(dp(18), dp(14), dp(18), dp(14))
}

fun Context.sectionTitle(s: String): TextView = label(s, 13f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL).apply {
    letterSpacing = 0.12f
}

enum class BtnStyle { NAV, TAB, LIGHT, MUTE, SMALL, OUTLINE }

open class Btn(ctx: Context, label: String, private val style: BtnStyle = BtnStyle.LIGHT, sp: Float = 16f) : TextView(ctx) {
    var activeColor = C.ACCENT
    /** El dibujo más bajo que la zona de toque: lo que sobra arriba y abajo también responde. */
    var vInset = 0
        set(v) {
            field = v
            background = if (v > 0) android.graphics.drawable.InsetDrawable(bg, 0, v, 0, v) else bg
        }
    /** Con relleno siempre: para botones sobre un fondo de color (encabezado de SENDS ON FADER y de MÚSICO). */
    var solid = false
        set(v) {
            field = v
            refresh()
        }
    /** Color del texto cuando no está activo (0 = el del estilo). */
    var idleText = 0
    var active = false
        set(v) {
            field = v
            refresh()
        }
    private val bg = GradientDrawable()
    private val strokeW = ctx.dp(1)

    init {
        text = Lang.t(label)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        typeface = FONT
        gravity = Gravity.CENTER
        includeFontPadding = false
        bg.cornerRadius = Skin.r(ctx.dp(if (style == BtnStyle.TAB) 8 else 10).toFloat())
        background = bg
        isClickable = true
        refresh()
    }

    fun refresh() {
        val b: Int
        val t: Int
        var stroke = 0
        if (active) {
            b = if (style == BtnStyle.TAB) Color.TRANSPARENT else activeColor
            t = when {
                style == BtnStyle.TAB -> activeColor
                else -> C.on(activeColor)
            }
            if (style == BtnStyle.TAB) stroke = activeColor
        } else {
            when (style) {
                BtnStyle.NAV -> { b = Color.TRANSPARENT; t = C.TEXT_DIM }
                BtnStyle.TAB -> { b = Color.TRANSPARENT; t = C.TEXT_DIM }
                BtnStyle.LIGHT -> { b = C.SURFACE2; t = C.TEXT }
                BtnStyle.MUTE -> { b = C.SURFACE2; t = C.TEXT; stroke = C.LINE }
                BtnStyle.SMALL -> { b = C.SURFACE2; t = C.TEXT_DIM }
                BtnStyle.OUTLINE -> { b = Color.TRANSPARENT; t = C.TEXT; stroke = C.LINE }
            }
        }
        // BRINDIS y NEÓN: los botones apagados van con contorno, sin relleno. VINTAGE: relleno y contorno, como teclas.
        var fill = b
        if (!active && (style == BtnStyle.LIGHT || style == BtnStyle.MUTE || style == BtnStyle.SMALL)) {
            if (Skin.outline && !solid) fill = Color.TRANSPARENT
            if (Skin.outline || C.skin == Skin.VINTAGE) stroke = C.LINE
        }
        bg.setColor(fill)
        bg.setStroke(if (stroke != 0) strokeW else 0, stroke)
        setTextColor(if (!active && idleText != 0) idleText else t)
        // Lector de pantalla: el estado prendido / apagado no depende solo del color.
        isSelected = active
    }
}

/** Botón on/off ligado a un int. invert = true para MUTE (activo cuando mix/on == 0). */
fun Context.toggle(
    text: String, addr: String, style: BtnStyle = BtnStyle.LIGHT, invert: Boolean = false,
    color: Int = C.ACCENT, sp: Float = 16f
): Btn {
    val b = Btn(this, text, style, sp)
    b.activeColor = color
    b.bind(addr) { v ->
        val x = v.asI()
        b.active = if (invert) x == 0 else x != 0
    }
    b.setOnClickListener {
        val cur = App.store.int(addr, if (invert) 1 else 0)
        App.store.set(addr, if (cur != 0) 0 else 1)
    }
    return b
}

/** Interruptor ON/OFF para gate/dyn/eq. */
fun Context.onOff(addr: String): Btn {
    val b = Btn(this, "OFF", BtnStyle.LIGHT, 18f)
    b.activeColor = C.ACCENT
    b.bind(addr) { v ->
        val on = v.asI() != 0
        b.active = on
        b.text = if (on) "● ON" else "○ OFF"
    }
    b.setOnClickListener { App.store.set(addr, if (App.store.int(addr) != 0) 0 else 1) }
    return b
}

/** Selector segmentado (MANUAL/AUTO, PEAK/RMS...). */
fun Context.choice(addr: String, labels: List<String>): LinearLayout {
    val r = row()
    r.background = rounded(C.SURFACE2, 10)
    r.setPadding(dp(3), dp(3), dp(3), dp(3))
    val btns = ArrayList<Btn>()
    labels.forEachIndexed { i, s ->
        val b = Btn(this, s, BtnStyle.NAV, 16f)
        b.setOnClickListener { App.store.set(addr, i) }
        btns.add(b)
        r.addView(b, lp(dp(96), dp(42)))
    }
    r.bind(addr) { v ->
        val x = v.asI()
        for (i in btns.indices) btns[i].active = i == x
    }
    return r
}

/** Selector de lista. */
fun Context.selector(title0: String, addr: String, options0: List<String>): Btn {
    val title = Lang.t(title0)
    val options = options0.map { Lang.t(it) }
    val b = Btn(this, "$title\n—", BtnStyle.LIGHT, 16f)
    b.maxLines = 2
    b.gravity = Gravity.CENTER_VERTICAL or Gravity.START
    b.setPadding(dp(14), 0, dp(14), 0)
    b.bind(addr) { v -> b.text = "$title  ▾\n${options.getOrElse(v.asI()) { "?" }}" }
    b.setOnClickListener {
        val pm = PopupMenu(this, b)
        options.forEachIndexed { i, s -> pm.menu.add(0, i, i, s) }
        pm.setOnMenuItemClickListener { item ->
            App.store.set(addr, item.itemId)
            true
        }
        pm.show()
    }
    return b
}

/** Un bit de una máscara (asignación a DCA / mute groups). */
fun Context.bitToggle(text: String, addr: String, bit: Int, color: Int = C.ACCENT): Btn {
    val b = Btn(this, text, BtnStyle.LIGHT, 17f)
    b.activeColor = color
    b.bind(addr) { v -> b.active = ((v.asI() shr bit) and 1) == 1 }
    b.setOnClickListener { App.store.set(addr, App.store.int(addr) xor (1 shl bit)) }
    return b
}

val SCRIBBLE_COLORS = intArrayOf(
    Color.parseColor("#2E3743"), Color.parseColor("#E5484D"), Color.parseColor("#3DD68C"),
    Color.parseColor("#F5C542"), Color.parseColor("#4C8DF6"), Color.parseColor("#C764E8"),
    Color.parseColor("#4CC9F0"), Color.parseColor("#E8EDF2")
)

/** Los mismos colores para usar como texto, borde o fader en el tema claro (se leen sobre blanco). */
val SCRIBBLE_ON_LIGHT = intArrayOf(
    Color.parseColor("#505B67"), Color.parseColor("#C4212A"), Color.parseColor("#0F7A47"),
    Color.parseColor("#8A5A00"), Color.parseColor("#1F5BC4"), Color.parseColor("#8E2DB0"),
    Color.parseColor("#0A6E94"), Color.parseColor("#3A4450")
)

/** Color de la consola legible sobre el fondo de la app (texto, borde, fader), según el tema. */
fun scribbleText(c: Int): Int = if (C.light) SCRIBBLE_ON_LIGHT[c % 8] else SCRIBBLE_COLORS[c % 8]

val COLOR_NAMES = listOf(
    "Apagado", "Rojo", "Verde", "Amarillo", "Azul", "Magenta", "Cian", "Blanco",
    "Apagado inv.", "Rojo inv.", "Verde inv.", "Amarillo inv.", "Azul inv.", "Magenta inv.", "Cian inv.", "Blanco inv."
)

/** Chip de nombre con el color de scribble de la consola (0-7 lleno, 8-15 contorno). */
fun applyScribble(v: TextView, color: Int) {
    val c = color.coerceIn(0, 15)
    val base = if (c == 0) C.CHIP_OFF else SCRIBBLE_COLORS[c % 8]
    val d = GradientDrawable()
    d.cornerRadius = Skin.r(v.dpf(8f))
    if (c in 1..7 && C.skin == Skin.NEON) {
        // NEÓN: cartel de tubo, borde y letra del color de la consola sobre fondo oscuro.
        d.setColor(C.mix(C.BG, base, 0.24f))
        d.setStroke(v.dpf(2f).toInt(), base)
        v.setTextColor(C.mix(base, Color.WHITE, 0.4f))
    } else if (c < 8) {
        d.setColor(base)
        if (C.light && c == 7) d.setStroke(v.dpf(1f).toInt(), C.LINE) // blanco sobre blanco
        v.setTextColor(if (c == 0) C.TEXT else if (c == 1 || c == 4 || c == 5) Color.WHITE else C.INK)
    } else {
        d.setColor(Color.TRANSPARENT)
        d.setStroke(v.dpf(1.5f).toInt(), if (c == 8) C.TEXT_DIM else scribbleText(c))
        v.setTextColor(if (c == 8) C.TEXT else scribbleText(c))
    }
    v.background = d
}

/** Fondo de una tira según el skin: degradé, redondeo y borde del sector. tint = color de la consola (canal abierto). */
fun Context.stripBg(stroke: Int, tint: Int = 0, k: Float = 0f): GradientDrawable {
    val d = GradientDrawable()
    d.orientation = GradientDrawable.Orientation.TOP_BOTTOM
    d.cornerRadius = dp(Skin.stripRadius).toFloat()
    stripTint(d, tint, k)
    if (stroke != 0) d.setStroke(dp(if (C.skin == Skin.NEON) 1.5f else 1f).coerceAtLeast(1), stroke)
    return d
}

fun stripTint(d: GradientDrawable, tint: Int, k: Float) {
    d.colors = if (k > 0f) intArrayOf(C.mix(C.STRIP_HI, tint, k), C.mix(C.STRIP_LO, tint, k)) else intArrayOf(C.STRIP_HI, C.STRIP_LO)
}

/** Borde de las tiras comunes (0 = sin borde, como GRAFITO). */
fun stripEdge(k: Kind): Int = when (C.skin) {
    Skin.GRAFITO -> 0
    Skin.NEON -> (Sector.of(k) and 0x00FFFFFF) or (0xB0 shl 24)
    else -> C.LINE
}
