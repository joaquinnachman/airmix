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
 * Paleta AirMix: grafito azulado + coral como acento. Dos temas (Joaquín, 22/12/2026): OSCURO (por defecto) y
 * CLARO, para shows de día al sol. Mismos valores que C en Theme.swift. Sin asignaciones: son enteros fijos.
 */
object C {
    /** Tema claro. Se elige en ⚙ AJUSTES → TEMA, queda guardado y se rearma la pantalla sin cortar la conexión. */
    var light = false
        private set

    fun load(ctx: Context) {
        light = ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE).getBoolean("light", false)
    }

    fun set(ctx: Context, on: Boolean) {
        ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE).edit().putBoolean("light", on).apply()
        light = on
    }

    /** Estilo de los diálogos según el tema. */
    val DIALOG: Int
        get() = if (light) android.R.style.Theme_DeviceDefault_Light_Dialog_Alert else android.R.style.Theme_DeviceDefault_Dialog_Alert

    private fun c(dark: Long, light: Long): Int = (if (this.light) light else dark).toInt()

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

    val BG get() = c(0xFF0F1216, 0xFFE9EDF1)
    val TOP get() = c(0xFF0B0E11, 0xFFDCE2E8)
    val NAV_BG get() = c(0xFF0B0E11, 0xFFDCE2E8)
    val PANEL get() = c(0xFF161B21, 0xFFF3F5F8)
    val SURFACE get() = c(0xFF1C222A, 0xFFFFFFFF)
    val SURFACE2 get() = c(0xFF252D37, 0xFFDDE3EA)
    val LINE get() = c(0xFF2E3743, 0xFFAEB9C4)
    val GRAPH get() = c(0xFF0C0F13, 0xFFFFFFFF)
    val STRIP get() = c(0xFF141920, 0xFFF8FAFB)
    /** Fondo de la tira maestra (MAIN LR / bus en SENDS ON FADER): un toque más claro que el de los canales. */
    val STRIP_MASTER get() = c(0xFF181E26, 0xFFFFFFFF)
    val ACCENT get() = c(0xFFFF7A45, 0xFFC2410C)
    val SENDS get() = c(0xFF4CC9F0, 0xFF0A6E94)
    val MUTE get() = c(0xFFE5484D, 0xFFD3232B)
    val SOLO get() = c(0xFFF5C542, 0xFFF5B301)
    val TEXT get() = c(0xFFE8EDF2, 0xFF161B21)
    val TEXT_DIM get() = c(0xFF8A96A3, 0xFF505B67)
    val GRID get() = c(0xFF1F262F, 0xFFE0E5EA)
    val DIVIDER get() = c(0xFF2E3743, 0xFFBEC8D1)
    val GREEN get() = c(0xFF3DD68C, 0xFF0F7A47)
    val YELLOW get() = c(0xFFF5C542, 0xFF8A5A00)
    val RED get() = c(0xFFE5484D, 0xFFC4212A)
    /** Barras de los medidores (en claro, más vivas que los mismos colores usados como texto). */
    val METER_GREEN get() = c(0xFF3DD68C, 0xFF1FA866)
    val METER_YELLOW get() = c(0xFFF5C542, 0xFFE8A600)
    val METER_RED get() = c(0xFFE5484D, 0xFFD3232B)
    val METER_BG get() = c(0xFF0A0D10, 0xFFCBD3DB)
    /** Escala dBFS de los medidores: verde apagado, distinta del gris de la escala del fader. */
    val METER_SCALE get() = c(0xFF4F9E78, 0xFF23744C)
    val TICK get() = c(0xFF66727F, 0xFF697582)
    val FILL get() = c(0xFF5B6775, 0xFF5B6775)
    val CAP get() = c(0xFFE8EDF2, 0xFF2B333D)
    val CAP_SHADE get() = c(0xFFB9C2CC, 0xFF12161B)
    val CAP_DRAG get() = c(0xFFFFFFFF, 0xFF000000)
    val KNOB_BG get() = c(0xFF2A323C, 0xFFCFD7DE)
    val KNOB_FACE get() = c(0xFF1C222A, 0xFFEEF1F4)
    /** Color "Apagado" de la consola en los nombres de las tiras. */
    val CHIP_OFF get() = c(0xFF2E3743, 0xFFC6CFD8)
    /** Pantalla de inicio y de elegir modo. */
    val BADGE get() = c(0xFF0C2A36, 0xFFD3ECF5)
    val OK_BG get() = c(0xFF0F1F17, 0xFFDDF3E7)
    val OK_LINE get() = c(0xFF1F5A3D, 0xFF6FBF97)
    val WARM_BG get() = c(0xFF17130F, 0xFFFFF5EE)
    val WARM_SUB get() = c(0xFFD9B9A6, 0xFF8A4522)
    val WARM_TEXT get() = c(0xFFB9A99D, 0xFF6A5648)
    val COOL_BG get() = c(0xFF0F171D, 0xFFEFF8FC)
    val COOL_SUB get() = c(0xFFA9D4E6, 0xFF1D627F)
    val COOL_TEXT get() = c(0xFF8FA6B2, 0xFF4A606B)
    val TILE get() = c(0xFF141C23, 0xFFFFFFFF)
    val TILE_LINE get() = c(0xFF24313A, 0xFFB9CCD7)
    val TILE_ON get() = c(0xFF12303D, 0xFFCFEAF5)
    val RADAR_BG get() = c(0xFF121519, 0xFFFFFFFF)
    val RADAR_GRID get() = c(0xFF23272F, 0xFFDAE0E6)
    val RADAR_EDGE get() = c(0xFF2A2F38, 0xFFB9C3CD)
}

/**
 * Acento de color por sector (canales, AUX, FX returns, buses…). Mismo mapa en Theme.swift.
 * Se usa en el botón de la capa, el encabezado, el título de cada tira y el relleno del fader.
 * En claro, los mismos tonos más oscuros para que se lean sobre blanco.
 */
object Sector {
    private fun c(dark: Long, light: Long): Int = (if (C.light) light else dark).toInt()
    val CH get() = c(0xFFFF7A45, 0xFFC2410C)      // coral
    val AUX get() = c(0xFFC764E8, 0xFF8E2DB0)     // violeta
    val RTN get() = c(0xFF2EC4B6, 0xFF0B776C)     // turquesa
    val BUS get() = c(0xFF4CC9F0, 0xFF0A6E94)     // celeste
    val MTX get() = c(0xFF8C9EFF, 0xFF4454C4)     // lavanda
    val FXSEND get() = c(0xFFFFB547, 0xFF965300)  // ámbar
    val DCA get() = c(0xFFF06292, 0xFFB81F56)     // rosa
    val LR get() = c(0xFFE8EDF2, 0xFF161B21)      // blanco (en claro, negro)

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
        cornerRadius = dp(radiusDp).toFloat()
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
        bg.cornerRadius = ctx.dp(if (style == BtnStyle.TAB) 8 else 10).toFloat()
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
        bg.setColor(b)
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
    d.cornerRadius = v.dpf(8f)
    if (c < 8) {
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
