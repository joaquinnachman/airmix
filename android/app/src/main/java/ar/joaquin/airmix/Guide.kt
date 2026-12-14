package ar.joaquin.airmix

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * TUTORIAL Y NOVEDADES (diseño aprobado por Joaquín el 29/11/2026, lienzo "Tutorial y novedades").
 * Las tablas (pasos, textos, dibujos y novedades) son iguales en Guide.swift.
 *
 * - Instalación nueva: después de elegir CONTROL TOTAL, bienvenida + recorrido de 8 pasos por MEZCLA;
 *   cada pantalla grande (EFECTOS, MEDIDORES, SALA, ESCENAS y el modo MÚSICO) tiene su recorrido corto la primera vez.
 * - Después de actualizar: solo las novedades de la versión, una vez (se guarda la última versión vista).
 * - Todo omitible; lo omitido no vuelve a salir solo. A mano: ESCENAS → "? VER TUTORIAL", ACERCA DE → VER TUTORIAL / VER NOVEDADES.
 */
object Guide {
    class Step(val target: String, val art: String, val title: String, val text: String)
    class Tour(val id: String, val name: String, val steps: List<Step>)
    class News(val art: String, val title: String, val text: String)

    /** Versión de las novedades de abajo (= versionName). Se completa en cada update junto con LEEME.md. */
    const val NEWS_VERSION = "0.6.3"
    val NEWS = listOf(
        News("capas", "DCA DE VUELTA EN LA IZQUIERDA", "Los grupos DCA volvieron a su capa en el panel de la izquierda, abajo de los buses."),
        News("main", "MAIN LR COMPLETO", "El detalle del MAIN tiene ahora CONFIG como cualquier canal: nombre, color, mute y solo, además del compresor y el EQ de 6 bandas."),
        News("fader", "PICO DE CADA CANAL", "Abajo del dB del fader aparece el pico de lo que está sonando (verde; amarillo desde -12, rojo desde -3) y una rayita de pico en el medidor."),
        News("rack", "EFECTOS CON SU CARA", "Cada efecto del rack se ve como el equipo que emula: reverbs, placa, delays, modulación, EQ a válvulas, compresores, amps…"),
        News("escenas", "RUTEO E IDIOMA", "En ESCENAS: ⇄ RUTEO para cambiar entradas, salidas, AUX OUT, USB y Ultranet; y 🌐 para usar la app en español, inglés, francés, alemán o portugués."),
        News("inicio", "DEMO A MEDIDA", "PROBAR SIN CONSOLA ahora te deja elegir XR12, XR16, XR18 o X32, con nombres de canal genéricos (VOZ 1, VOZ 2…)."),
    )

    val MIX = Tour("mix", "", listOf(
        Step("mix.capas", "capas", "CAPAS", "Elegí qué tiras ves: canales, AUX, retornos de efectos, buses o tus FAVS ★. La que está pintada es la que estás viendo."),
        Step("mix.nombre", "nombre", "NOMBRE DEL CANAL", "Tocalo para abrir el detalle (EQ, compresor, gate, config). Mantenelo apretado para ver los envíos de ese canal a cada monitor."),
        Step("mix.fader", "fader", "FADER, S Y MUTE", "Arrastrá el fader para subir o bajar. S es el solo para escuchar ese canal; MUTE lo corta. Las marcas rojas avisan que clipeó."),
        Step("mix.main", "main", "MAIN LR", "El volumen general. El fader está protegido: mantenelo apretado medio segundo y recién ahí se mueve. Para mutearlo hay que mantener MUTE 2 segundos."),
        Step("mix.tabs", "tabs", "PANTALLAS", "MEZCLA es esta. EFECTOS es el rack; MEDIDORES, todos los niveles y el LINE CHECK; SALA mide dónde puede acoplar; ESCENAS guarda y carga."),
        Step("mix.derecha", "derecha", "CANDADO, WIFI Y CONEXIÓN", "Candado: mantenelo apretado y la pantalla no responde a toques (sigue mostrando todo). La luz del wifi va de verde a rojo según la conexión."),
        Step("mix.reloj", "reloj", "RELOJ DEL SHOW", "Tocalo para arrancar o pausar. Mantenelo apretado para verlo gigante y mostrárselo al dúo desde lejos."),
        Step("mix.herramientas", "herramientas", "TAP, SENDS Y MUTE FX", "TAP marca el tempo de los delays. SENDS ON FADER convierte los faders en la mezcla de un monitor. MUTE FX (abajo a la izquierda) corta todos los efectos entre temas."),
    ))

    val SCREENS = mapOf(
        "fx" to Tour("fx", "EFECTOS", listOf(
            Step("fx.unit1", "rack", "EL RACK DE EFECTOS", "Cada efecto de la consola es un equipo del rack. Tocá el display ámbar para cambiar el efecto; las perillas se mueven arrastrando para arriba o abajo."),
            Step("fx.presets", "rack", "PRESETS Y RETORNO", "★ PRESETS guarda un efecto tal como está para cargarlo en otro FX. A la derecha de cada equipo, el RETORNO y el MUTE del efecto."),
        )),
        "meters" to Tour("meters", "MEDIDORES", listOf(
            Step("meters.all", "medidores", "TODOS LOS NIVELES", "Canales, buses y main de un vistazo. Si algo clipea, queda una marca roja 3 segundos."),
            Step("meters.lc", "medidores", "LINE CHECK", "Para la prueba de línea: cada entrada se pinta verde si llega señal y gris si no llega nada."),
            Step("meters.clr", "medidores", "CLR SOLO", "Apaga todos los solos de una. Si quedó alguno prendido, también lo avisa el ● SOLO de arriba."),
        )),
        "room" to Tour("room", "SALA", listOf(
            Step("room.left", "sala", "PREPARAR LA MEDICIÓN", "Elegí los micrófonos y la salida (MAIN o un monitor), poné el ruido rosa y tocá MEDIR. Usalo a volumen moderado."),
            Step("room.right", "sala", "DÓNDE PUEDE ACOPLAR", "Por cada micrófono aparecen las frecuencias con riesgo. ✂ CORTAR baja esa banda en el EQ de la salida (te pide OK). Al terminar, todo vuelve como estaba."),
        )),
        "scenes" to Tour("scenes", "ESCENAS", listOf(
            Step("scenes.save", "escenas", "GUARDAR LA MEZCLA", "LEER CONSOLA Y GUARDAR copia toda la mezcla en el dispositivo, sin internet. Se abre también en X-Air Edit."),
            Step("scenes.list", "escenas", "CARGAR UNA ESCENA", "Tocá CARGAR para mandarla a la consola. Antes te avisa qué entradas quedan con 48V."),
            Step("scenes.help", "tutorial", "VOLVER A VER EL TUTORIAL", "Con ? VER TUTORIAL (o desde ACERCA DE) repasás todo cuando quieras."),
        )),
        "mus" to Tour("mus", "MÚSICO", listOf(
            Step("mix.header", "musico", "TU MONITOR", "Los faders son lo que te llega a vos: subí o bajá cada canal en tu monitor. La sala no se toca. CAMBIAR MONITOR te lleva a elegir otro."),
            Step("mix.main", "fader", "VOLUMEN DE TU MONITOR", "A la derecha, el volumen general de tu monitor y su MUTE."),
            Step("mix.nombre", "nombre", "EQ DEL CANAL", "Tocá el nombre de un canal para su EQ y compresor. Ojo: eso cambia también lo que suena en la sala."),
        )),
    )

    private val ALL = listOf("mix") + SCREENS.keys

    /** Primera vez que corre esta versión del tutorial: instalación nueva → tutorial; actualización → solo novedades. */
    fun setup(p: SharedPreferences) {
        if (p.getBoolean("guideInit", false)) return
        val fresh = p.all.isEmpty()
        val e = p.edit().putBoolean("guideInit", true)
        if (fresh) e.putString("newsSeen", NEWS_VERSION) else for (t in ALL) e.putBoolean("tour_$t", true)
        e.apply()
    }

    fun pending(p: SharedPreferences, id: String) = !p.getBoolean("tour_$id", false)
    fun done(p: SharedPreferences, id: String) = p.edit().putBoolean("tour_$id", true).apply()
    fun skipAll(p: SharedPreferences) {
        val e = p.edit()
        for (t in ALL) e.putBoolean("tour_$t", true)
        e.apply()
    }
    fun newsPending(p: SharedPreferences) = NEWS.isNotEmpty() && p.getString("newsSeen", "") != NEWS_VERSION
    fun newsDone(p: SharedPreferences) = p.edit().putString("newsSeen", NEWS_VERSION).apply()

    /** Solo para las capturas de CI: nada sale solo. */
    fun markAllSeen(p: SharedPreferences) {
        val e = p.edit().putBoolean("guideInit", true).putString("newsSeen", NEWS_VERSION)
        for (t in ALL) e.putBoolean("tour_$t", true)
        e.commit()
    }
}

// ---------------------------------------------------------------------- dibujos (miniaturas)

/**
 * Miniaturas del tutorial: figuras simples en una caja de w × h (como los SVG del diseño). Igual en Guide.swift.
 * R = rectángulo lleno, S = rectángulo con borde, C = círculo lleno, O = círculo con borde,
 * L = línea quebrada, T = texto centrado en (x, y).
 */
object GuideArt {
    sealed class Op
    class R(val x: Float, val y: Float, val w: Float, val h: Float, val r: Float, val c: Long) : Op()
    class S(val x: Float, val y: Float, val w: Float, val h: Float, val r: Float, val c: Long, val lw: Float) : Op()
    class Ci(val x: Float, val y: Float, val r: Float, val c: Long) : Op()
    class O(val x: Float, val y: Float, val r: Float, val c: Long, val lw: Float) : Op()
    class L(val pts: FloatArray, val c: Long, val lw: Float) : Op()
    class T(val x: Float, val y: Float, val s: String, val size: Float, val c: Long) : Op()
    class Art(val w: Float, val h: Float, val ops: List<Op>)

    private const val CORAL = 0xFFEF8A5A
    private const val CYAN = 0xFF5FC4EC
    private const val TXT = 0xFFEEF0F3
    private const val GREY = 0xFFB9C0CA

    val ARTS: Map<String, Art> = mapOf(
        "capas" to Art(70f, 62f, listOf(
            R(4f, 2f, 62f, 12f, 4f, CORAL), R(14f, 20f, 42f, 6f, 3f, 0xB3EF8A5A),
            R(20f, 32f, 30f, 6f, 3f, 0xFFC58AF9), R(16f, 44f, 38f, 6f, 3f, 0xFF3DD6C6), R(18f, 56f, 34f, 6f, 3f, CYAN),
        )),
        "nombre" to Art(86f, 60f, listOf(
            R(4f, 8f, 78f, 22f, 6f, 0xFF3DDC84), R(18f, 16f, 50f, 6f, 3f, 0xFF14161A),
            O(56f, 40f, 10f, TXT, 2f), Ci(56f, 40f, 4f, TXT),
        )),
        "fader" to Art(60f, 74f, listOf(
            R(27f, 2f, 6f, 52f, 3f, 0xFF22262D), R(27f, 24f, 6f, 30f, 3f, CORAL),
            R(14f, 16f, 32f, 14f, 4f, 0xFFDFE2E6), R(6f, 58f, 48f, 14f, 5f, 0xFFEF6F6C),
        )),
        "main" to Art(74f, 74f, listOf(
            R(22f, 2f, 6f, 52f, 3f, TXT), R(9f, 12f, 32f, 14f, 4f, 0xFFDFE2E6), R(9f, 8f, 32f, 3f, 1.5f, 0xFFFFFFFF),
            R(2f, 58f, 48f, 14f, 5f, 0xFF232831), R(2f, 70f, 30f, 3f, 0f, 0xFFEF6F6C), T(63f, 35f, "2 s", 14f, 0xFFF2C14E),
        )),
        "tabs" to Art(96f, 40f, listOf(
            S(2f, 8f, 26f, 24f, 6f, CORAL, 2f), R(34f, 17f, 16f, 6f, 3f, GREY), R(56f, 17f, 16f, 6f, 3f, GREY), R(78f, 17f, 16f, 6f, 3f, GREY),
        )),
        "derecha" to Art(96f, 40f, listOf(
            R(2f, 10f, 14f, 12f, 2f, 0xFFF2C14E), L(floatArrayOf(5f, 10f, 5f, 7f, 7f, 3.5f, 9f, 3f, 11f, 3.5f, 13f, 7f, 13f, 10f), 0xFFF2C14E, 2f),
            L(floatArrayOf(26f, 16f, 30f, 12.5f, 35f, 11f, 40f, 12.5f, 44f, 16f), GREY, 2f),
            L(floatArrayOf(30f, 20f, 35f, 17.5f, 40f, 20f), GREY, 2f),
            Ci(50f, 22f, 3f, 0xFF3DDC84), R(58f, 8f, 36f, 24f, 6f, 0xFF0F1F17), S(58f, 8f, 36f, 24f, 6f, 0xFF1F5A3D, 1f),
        )),
        "reloj" to Art(86f, 56f, listOf(
            R(2f, 4f, 82f, 48f, 10f, 0xFF171A20), T(43f, 29f, "42:10", 26f, TXT),
        )),
        "herramientas" to Art(96f, 56f, listOf(
            S(2f, 4f, 44f, 22f, 6f, 0xFF2C313A, 2f), T(24f, 15f, "TAP", 12f, TXT),
            R(50f, 4f, 44f, 22f, 6f, 0xFF232831), T(72f, 15f, "MUTE FX", 11f, TXT),
            R(2f, 30f, 92f, 22f, 6f, CYAN), T(48f, 41f, "SENDS ON FADER", 11f, 0xFF06222F),
        )),
        "rack" to Art(96f, 56f, listOf(
            R(0f, 8f, 96f, 40f, 4f, 0xFF3A3F47), R(6f, 8f, 84f, 40f, 4f, 0xFF1D222A),
            R(12f, 14f, 40f, 16f, 3f, 0xFF2A1D08), T(32f, 22f, "PLATE", 9f, 0xFFF2C14E),
            O(64f, 22f, 6f, GREY, 2f), O(80f, 22f, 6f, GREY, 2f), O(64f, 38f, 5f, GREY, 2f), O(80f, 38f, 5f, CORAL, 2f),
            R(12f, 36f, 40f, 5f, 2.5f, 0xFF3A3F47),
        )),
        "medidores" to Art(96f, 56f, listOf(
            R(6f, 22f, 7f, 30f, 2f, 0xFF3DDC84), R(17f, 12f, 7f, 40f, 2f, 0xFF3DDC84), R(28f, 30f, 7f, 22f, 2f, 0xFF3DDC84),
            R(39f, 10f, 7f, 42f, 2f, 0xFF3DDC84), R(39f, 4f, 7f, 4f, 1f, 0xFFEF6F6C), R(50f, 18f, 7f, 34f, 2f, 0xFF3DDC84),
            R(61f, 34f, 7f, 18f, 2f, 0xFF3DDC84), R(72f, 14f, 7f, 38f, 2f, 0xFFF2C14E), R(83f, 26f, 7f, 26f, 2f, 0xFF3DDC84),
        )),
        "sala" to Art(96f, 56f, listOf(
            R(12f, 8f, 14f, 24f, 7f, GREY), L(floatArrayOf(19f, 32f, 19f, 46f), GREY, 2f), L(floatArrayOf(12f, 46f, 26f, 46f), GREY, 2f),
            L(floatArrayOf(36f, 16f, 40f, 22f, 41f, 28f, 40f, 34f, 36f, 40f), CORAL, 2f),
            L(floatArrayOf(44f, 10f, 50f, 19f, 52f, 28f, 50f, 37f, 44f, 46f), CORAL, 2f),
            R(62f, 34f, 5f, 16f, 1f, 0xFF3A3F47), R(69f, 28f, 5f, 22f, 1f, 0xFF3A3F47), R(76f, 12f, 5f, 38f, 1f, 0xFFEF6F6C),
            R(83f, 30f, 5f, 20f, 1f, 0xFF3A3F47), R(90f, 36f, 5f, 14f, 1f, 0xFF3A3F47),
        )),
        "escenas" to Art(96f, 56f, listOf(
            R(4f, 4f, 88f, 13f, 4f, 0xFF1D222A), R(10f, 8.5f, 36f, 4f, 2f, TXT), R(66f, 7f, 22f, 7f, 3f, CYAN),
            R(4f, 21f, 88f, 13f, 4f, 0xFF1D222A), R(10f, 25.5f, 28f, 4f, 2f, TXT), R(66f, 24f, 22f, 7f, 3f, CYAN),
            R(4f, 38f, 88f, 13f, 4f, 0xFF1D222A), R(10f, 42.5f, 32f, 4f, 2f, TXT), R(66f, 41f, 22f, 7f, 3f, CYAN),
        )),
        "musico" to Art(96f, 56f, listOf(
            L(floatArrayOf(24f, 32f, 25f, 22f, 30f, 14f, 38f, 9f, 48f, 7f, 58f, 9f, 66f, 14f, 71f, 22f, 72f, 32f), TXT, 4f),
            R(16f, 28f, 13f, 20f, 5f, CYAN), R(67f, 28f, 13f, 20f, 5f, CYAN),
            Ci(85f, 40f, 3f, 0xFF8FD3EF), R(87f, 24f, 2f, 16f, 0f, 0xFF8FD3EF), R(87f, 24f, 7f, 3f, 0f, 0xFF8FD3EF),
        )),
        "tutorial" to Art(96f, 56f, listOf(
            R(2f, 2f, 92f, 52f, 6f, 0xFF1D222A), R(8f, 10f, 10f, 38f, 3f, 0xFF3A3F47), R(22f, 10f, 10f, 38f, 3f, 0xFF3A3F47),
            S(20f, 7f, 14f, 44f, 4f, CORAL, 2f),
            R(40f, 14f, 50f, 28f, 5f, 0xFF14171C), S(40f, 14f, 50f, 28f, 5f, 0xFF3A3F47, 1f),
            R(45f, 19f, 18f, 3f, 1.5f, CORAL), R(45f, 26f, 38f, 3f, 1.5f, GREY), R(45f, 32f, 28f, 3f, 1.5f, GREY),
        )),
        "inicio" to Art(96f, 56f, listOf(
            Ci(24f, 28f, 20f, 0xFF121519), O(24f, 28f, 20f, 0xFF2A2F38, 1.5f), L(floatArrayOf(24f, 28f, 24f, 9f), CORAL, 1.5f),
            Ci(34f, 19f, 2.5f, CYAN),
            R(50f, 12f, 44f, 18f, 4f, 0xFF161A20), S(50f, 12f, 44f, 18f, 4f, CYAN, 1.5f),
            R(53f, 16f, 12f, 10f, 2f, 0xFF0C2A36), R(68f, 19.5f, 22f, 3f, 1.5f, TXT),
            R(50f, 40f, 44f, 3f, 1.5f, 0xFF8A919C),
        )),
    )
}

/** Dibuja una miniatura de GuideArt centrada y escalada a su caja. */
class GuideArtView(ctx: Context) : View(ctx) {
    var art: String = ""
        set(v) { field = v; invalidate() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()
    private val path = Path()

    override fun onDraw(c: Canvas) {
        val a = GuideArt.ARTS[art] ?: return
        val pad = minOf(width, height) * 0.06f
        val s = minOf((width - 2 * pad) / a.w, (height - 2 * pad) / a.h)
        val ox = (width - a.w * s) / 2f
        val oy = (height - a.h * s) / 2f
        p.typeface = FONT
        p.textAlign = Paint.Align.CENTER
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        for (op in a.ops) when (op) {
            is GuideArt.R -> {
                p.style = Paint.Style.FILL; p.color = op.c.toInt()
                r.set(ox + op.x * s, oy + op.y * s, ox + (op.x + op.w) * s, oy + (op.y + op.h) * s)
                c.drawRoundRect(r, op.r * s, op.r * s, p)
            }
            is GuideArt.S -> {
                p.style = Paint.Style.STROKE; p.color = op.c.toInt(); p.strokeWidth = op.lw * s
                r.set(ox + op.x * s, oy + op.y * s, ox + (op.x + op.w) * s, oy + (op.y + op.h) * s)
                c.drawRoundRect(r, op.r * s, op.r * s, p)
            }
            is GuideArt.Ci -> {
                p.style = Paint.Style.FILL; p.color = op.c.toInt()
                c.drawCircle(ox + op.x * s, oy + op.y * s, op.r * s, p)
            }
            is GuideArt.O -> {
                p.style = Paint.Style.STROKE; p.color = op.c.toInt(); p.strokeWidth = op.lw * s
                c.drawCircle(ox + op.x * s, oy + op.y * s, op.r * s, p)
            }
            is GuideArt.L -> {
                p.style = Paint.Style.STROKE; p.color = op.c.toInt(); p.strokeWidth = op.lw * s
                path.reset()
                var i = 0
                while (i + 1 < op.pts.size) {
                    val x = ox + op.pts[i] * s
                    val y = oy + op.pts[i + 1] * s
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    i += 2
                }
                c.drawPath(path, p)
            }
            is GuideArt.T -> {
                p.style = Paint.Style.FILL; p.color = op.c.toInt(); p.textSize = op.size * s
                val fm = p.fontMetrics
                c.drawText(op.s, ox + op.x * s, oy + op.y * s - (fm.ascent + fm.descent) / 2f, p)
            }
        }
    }
}

/** Puntitos del paso actual (el actual, más largo). */
private class DotsView(ctx: Context, private val color: Int) : View(ctx) {
    var n = 0
    var cur = 0
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    override fun onDraw(c: Canvas) {
        if (n <= 0) return
        // Si no entran (tarjeta angosta), se achican; nunca se cortan.
        val want = (n - 1) * dpf(10f) + dpf(14f)
        val k = if (want > width) width / want else 1f
        val d = dpf(6f) * k
        val wide = dpf(14f) * k
        val gap = dpf(4f) * k
        val total = (n - 1) * (d + gap) + wide
        var x = (width - total) / 2f
        val y = (height - d) / 2f
        for (i in 0 until n) {
            val w = if (i == cur) wide else d
            p.color = if (i == cur) color else G.DOT
            r.set(x, y, x + w, y + d)
            c.drawRoundRect(r, d / 2f, d / 2f, p)
            x += w + gap
        }
    }
}

/** Colores del diseño del tutorial. Iguales en Guide.swift (GC). */
private object G {
    val CORAL = Color.parseColor("#EF8A5A")
    val CORAL_INK = Color.parseColor("#2A140A")
    val CYAN = Color.parseColor("#5FC4EC")
    val CYAN_INK = Color.parseColor("#06222F")
    val CARD = Color.parseColor("#14171C")
    val CARD_LINE = Color.parseColor("#3A3F47")
    val THUMB = Color.parseColor("#0B0D10")
    val THUMB_LINE = Color.parseColor("#2C313A")
    val TEXT = Color.parseColor("#EEF0F3")
    val BODY = Color.parseColor("#B9C0CA")
    val MUTED = Color.parseColor("#8A919C")
    val DOT = Color.parseColor("#3A3F47")
    val DIM_TOUR = Color.argb(189, 5, 6, 8)   // .74
    val DIM_CARD = Color.argb(204, 5, 6, 8)   // .80
}

/**
 * Capa del tutorial: oscurece la pantalla, marca con un recuadro coral la parte que se explica
 * y muestra la tarjeta al lado. Se come todos los toques (mientras está, la consola no se toca sin querer).
 */
class GuideOverlay(ctx: Context) : FrameLayout(ctx) {
    /** Rectángulo (en coordenadas de la ventana) de la parte a marcar, o null si no está en pantalla. */
    var locate: (String) -> RectF? = { null }
    var onEnd: (() -> Unit)? = null

    private enum class Kind { NONE, WELCOME, TOUR, NEWS }
    private var kind = Kind.NONE
    private var tour: Guide.Tour? = null
    private var step = 0
    private var newsIdx = 0
    private var onWelcomeStart: (() -> Unit)? = null
    private var onSkip: (() -> Unit)? = null
    private var onDone: (() -> Unit)? = null

    private val spot = RectF()
    private var hasSpot = false
    private val loc = IntArray(2)
    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hole = Path()
    private var card: View? = null

    init {
        setWillNotDraw(false)
        isClickable = true
        visibility = View.GONE
        ring.style = Paint.Style.STROKE
        ring.color = G.CORAL
        ring.strokeWidth = dpf(3f)
    }

    val shown: Boolean get() = visibility == View.VISIBLE

    @android.annotation.SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean = true

    // ------------------------------------------------------------------ qué mostrar

    fun showWelcome(onStart: () -> Unit, onSkip: () -> Unit) {
        kind = Kind.WELCOME
        onWelcomeStart = onStart
        this.onSkip = onSkip
        setCard(buildWelcome())
    }

    fun showTour(t: Guide.Tour, onDone: () -> Unit, onSkip: () -> Unit) {
        kind = Kind.TOUR
        tour = t
        step = 0
        this.onDone = onDone
        this.onSkip = onSkip
        setCard(buildStep())
    }

    fun showNews(onDone: () -> Unit) {
        kind = Kind.NEWS
        newsIdx = 0
        this.onDone = onDone
        this.onSkip = onDone
        setCard(buildNews())
    }

    /** Solo para las capturas de CI: avanza un paso del recorrido. */
    internal fun debugNext() {
        val t = tour ?: return
        if (kind == Kind.TOUR && step < t.steps.size - 1) { step++; setCard(buildStep()) }
    }

    /** VOLVER de Android: es como OMITIR. */
    fun cancel() {
        val s = onSkip
        close()
        s?.invoke()
    }

    private fun close() {
        kind = Kind.NONE
        removeAllViews()
        card = null
        hasSpot = false
        visibility = View.GONE
        onEnd?.invoke()
    }

    private fun setCard(v: View) {
        removeAllViews()
        card = v
        val w = cardWidth()
        addView(v, LayoutParams(w, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        visibility = View.VISIBLE
        hasSpot = false
        // La parte a marcar se busca cuando ya está dibujada (si se acaba de cambiar de pantalla, en la próxima pasada).
        post { requestLayout(); invalidate() }
    }

    private fun cardWidth(): Int {
        val avail = resources.displayMetrics.widthPixels - context.dp(24)
        val want = when (kind) {
            Kind.NEWS -> context.dp(sz(760, 600))
            Kind.WELCOME -> context.dp(sz(560, 440))
            else -> context.dp(sz(560, 480))
        }
        return minOf(want, avail)
    }

    // ------------------------------------------------------------------ dibujo y ubicación

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        val c = card ?: return
        hasSpot = false
        if (kind != Kind.TOUR) return
        val key = tour?.steps?.getOrNull(step)?.target ?: return
        val rect = locate(key) ?: return
        getLocationInWindow(loc)
        rect.offset(-loc[0].toFloat(), -loc[1].toFloat())
        val pad = context.dp(6).toFloat()
        // El recuadro no se sale de la pantalla (si no, el borde coral se corta).
        val e = context.dp(2).toFloat()
        spot.set(maxOf(e, rect.left - pad), maxOf(e, rect.top - pad), minOf(width - e, rect.right + pad), minOf(height - e, rect.bottom + pad))
        hasSpot = true
        val W = width
        val H = height
        val cw = c.measuredWidth
        val ch = c.measuredHeight
        val g = context.dp(sz(18, 10))
        val m = context.dp(8)
        fun cy() = (spot.centerY() - ch / 2f).toInt().coerceIn(m, (H - m - ch).coerceAtLeast(m))
        fun cx() = (spot.centerX() - cw / 2f).toInt().coerceIn(m, (W - m - cw).coerceAtLeast(m))
        val (x, y) = when {
            spot.right + g + cw <= W - m -> Pair((spot.right + g).toInt(), cy())
            spot.left - g - cw >= m -> Pair((spot.left - g - cw).toInt(), cy())
            spot.bottom + g + ch <= H - m -> Pair(cx(), (spot.bottom + g).toInt())
            spot.top - g - ch >= m -> Pair(cx(), (spot.top - g - ch).toInt())
            // No entra al lado: abajo (o arriba) de la pantalla, del lado que tapa menos.
            spot.centerY() < H / 2f -> Pair((W - cw) / 2, H - m - ch)
            else -> Pair((W - cw) / 2, m)
        }
        c.layout(x, y, x + cw, y + ch)
    }

    override fun onDraw(c: Canvas) {
        if (kind == Kind.NONE) return
        if (kind == Kind.TOUR && hasSpot) {
            val rad = context.dp(14).toFloat()
            hole.reset()
            hole.fillType = Path.FillType.EVEN_ODD
            hole.addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
            hole.addRoundRect(spot, rad, rad, Path.Direction.CW)
            dimPaint.color = G.DIM_TOUR
            c.drawPath(hole, dimPaint)
            c.drawRoundRect(spot, rad, rad, ring)
        } else {
            c.drawColor(if (kind == Kind.TOUR) G.DIM_TOUR else G.DIM_CARD)
        }
    }

    // ------------------------------------------------------------------ tarjetas

    private fun txt(s: String, sp: Float, color: Int, bold: Boolean = true, lines: Int = 1): TextView = TextView(context).apply {
        text = Lang.t(s)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        typeface = if (bold) FONT else FONT_MEDIUM
        includeFontPadding = false
        maxLines = lines
        ellipsize = android.text.TextUtils.TruncateAt.END
    }

    private fun bg(fill: Int, radiusDp: Int, stroke: Int = 0, strokeDp: Int = 1): GradientDrawable = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = context.dp(radiusDp).toFloat()
        if (stroke != 0) setStroke(context.dp(strokeDp), stroke)
    }

    private fun button(s: String, fill: Int, ink: Int, stroke: Int, sp: Float, onTap: () -> Unit): TextView =
        txt(s, sp, ink).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.06f
            background = bg(fill, 12, stroke)
            setPadding(context.dp(sz(16, 12)), 0, context.dp(sz(16, 12)), 0)
            isClickable = true
            setOnClickListener { onTap() }
        }

    private fun textButton(s: String, sp: Float, onTap: () -> Unit): TextView = txt(s, sp, G.MUTED).apply {
        gravity = Gravity.CENTER_VERTICAL
        letterSpacing = 0.08f
        setPadding(context.dp(4), context.dp(8), context.dp(8), context.dp(8))
        isClickable = true
        setOnClickListener { onTap() }
    }

    private fun lp(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)

    private fun buildWelcome(): View = with(context) {
        val c = col()
        c.gravity = Gravity.CENTER_HORIZONTAL
        c.background = bg(G.CARD, 22, G.CORAL, 2)
        c.setPadding(dp(sz(40, 24)), dp(sz(34, 16)), dp(sz(40, 24)), dp(sz(24, 10)))
        val logo = GuideLogo(this)
        c.addView(logo, lp(dp(sz(96, 64)), dp(sz(50, 32))))
        c.addView(txt("BIENVENIDO A AIRMIX", sz(40f, 26f), G.TEXT).also { it.letterSpacing = 0.05f; it.gravity = Gravity.CENTER }, lp(MATCH, WRAP).m(t = dp(sz(12, 6))))
        val body = txt("Te mostramos en un minuto todo lo que hay en pantalla.\nLo podés saltear y volver a verlo cuando quieras desde ESCENAS → ACERCA DE.", sz(16f, 12f), G.BODY, bold = false, lines = 4)
        body.gravity = Gravity.CENTER
        body.setLineSpacing(0f, 1.3f)
        c.addView(body, lp(MATCH, WRAP).m(t = dp(sz(12, 6))))
        val go = button("EMPEZAR  →", G.CORAL, G.CORAL_INK, 0, sz(24f, 18f)) {
            val s = onWelcomeStart
            s?.invoke()
        }
        go.background = bg(G.CORAL, 14)
        c.addView(go, lp(MATCH, dp(sz(64, 44))).m(t = dp(sz(22, 10))))
        val skip = textButton("OMITIR TUTORIAL", sz(17f, 14f)) { cancel() }
        skip.gravity = Gravity.CENTER
        c.addView(skip, lp(WRAP, WRAP).m(t = dp(sz(10, 4))))
        c
    }

    private fun thumb(art: String, w: Int, h: Int): View = with(context) {
        val f = FrameLayout(this)
        f.background = bg(G.THUMB, 12, G.THUMB_LINE)
        val a = GuideArtView(this)
        a.art = art
        f.addView(a, LayoutParams(MATCH, MATCH).also { it.setMargins(dp(6), dp(6), dp(6), dp(6)) })
        f.layoutParams = LinearLayout.LayoutParams(w, h)
        f
    }

    private fun buildStep(): View = with(context) {
        val t = tour!!
        val st = t.steps[step]
        val n = t.steps.size
        val k = Layout.compact
        val c = col()
        c.background = bg(G.CARD, sz(18, 16), G.CARD_LINE)
        c.setPadding(dp(sz(22, 16)), dp(sz(20, 14)), dp(sz(22, 16)), dp(sz(16, 10)))
        val top = row()
        top.gravity = Gravity.TOP
        top.addView(thumb(st.art, dp(sz(112, 72)), dp(sz(84, 72))))
        val tx = col()
        val count = if (t.name.isEmpty()) "PASO ${step + 1} DE $n" else "${t.name}  ·  ${step + 1} DE $n"
        tx.addView(txt(count, sz(14f, 12f), G.CORAL).also { it.letterSpacing = 0.14f }, lp(MATCH, WRAP))
        tx.addView(txt(st.title, sz(28f, 21f), G.TEXT, lines = 2).also { it.letterSpacing = 0.03f }, lp(MATCH, WRAP).m(t = dp(2)))
        val body = txt(st.text, sz(15f, 12f), G.BODY, bold = false, lines = if (k) 4 else 5)
        body.setLineSpacing(0f, if (k) 1.2f else 1.3f)
        tx.addView(body, lp(MATCH, WRAP).m(t = dp(sz(8, 4))))
        top.addView(tx, lp(0, WRAP, 1f).m(l = dp(sz(16, 12))))
        c.addView(top, lp(MATCH, WRAP))

        val bar = row()
        bar.addView(textButton("OMITIR TODO", sz(16f, 13f)) { cancel() }, lp(WRAP, WRAP))
        val dots = DotsView(this, G.CORAL)
        dots.n = n
        dots.cur = step
        bar.addView(dots, lp(0, dp(12), 1f))
        val prev = button("ANTERIOR", 0, G.TEXT, G.THUMB_LINE, sz(17f, 14f)) {
            if (step > 0) { step--; setCard(buildStep()) }
        }
        prev.alpha = if (step == 0) 0.4f else 1f
        bar.addView(prev, lp(WRAP, dp(sz(48, 38))).m(r = dp(sz(10, 8))))
        val last = step == n - 1
        val next = button(if (last) "LISTO ✓" else "SIGUIENTE  →", G.CORAL, G.CORAL_INK, 0, sz(18f, 15f)) {
            if (last) {
                val d = onDone
                close()
                d?.invoke()
            } else { step++; setCard(buildStep()) }
        }
        bar.addView(next, lp(WRAP, dp(sz(48, 38))))
        c.addView(bar, lp(MATCH, WRAP).m(t = dp(sz(18, 10))))
        c
    }

    private fun buildNews(): View = with(context) {
        val items = Guide.NEWS
        val n = items.size
        val item = items[newsIdx]
        val k = Layout.compact
        val c = col()
        c.background = bg(G.CARD, 22, G.CYAN, 2)
        c.setPadding(dp(sz(30, 18)), dp(sz(26, 14)), dp(sz(30, 18)), dp(sz(20, 10)))
        val head = row()
        val tag = txt("NOVEDADES", sz(16f, 13f), G.CYAN_INK).also {
            it.letterSpacing = 0.12f
            it.background = bg(G.CYAN, 8)
            it.setPadding(dp(12), dp(4), dp(12), dp(4))
        }
        head.addView(tag, lp(WRAP, WRAP))
        head.addView(txt("AIRMIX ${Guide.NEWS_VERSION}", sz(18f, 14f), G.MUTED).also { it.letterSpacing = 0.05f }, lp(0, WRAP, 1f).m(l = dp(12)))
        head.addView(txt("${newsIdx + 1} DE $n", sz(15f, 12f), G.MUTED).also { it.letterSpacing = 0.1f }, lp(WRAP, WRAP))
        c.addView(head, lp(MATCH, WRAP))
        val th = thumb(item.art, MATCH, dp(sz(270, 96)))
        (th.layoutParams as LinearLayout.LayoutParams).topMargin = dp(sz(18, 10))
        c.addView(th)
        c.addView(txt(item.title, sz(32f, 20f), G.TEXT).also { t -> t.letterSpacing = 0.03f }, lp(MATCH, WRAP).m(t = dp(sz(18, 10))))
        val body = txt(item.text, sz(16f, 12f), G.BODY, bold = false, lines = if (k) 3 else 4)
        body.setLineSpacing(0f, 1.3f)
        body.minHeight = dp(sz(50, 0))
        c.addView(body, lp(MATCH, WRAP).m(t = dp(6)))
        val bar = row()
        bar.addView(textButton("OMITIR", sz(16f, 13f)) { cancel() }, lp(WRAP, WRAP))
        val dots = DotsView(this, G.CYAN)
        dots.n = n
        dots.cur = newsIdx
        bar.addView(dots, lp(0, dp(12), 1f))
        val prev = button("ANTERIOR", 0, G.TEXT, G.THUMB_LINE, sz(17f, 14f)) {
            if (newsIdx > 0) { newsIdx--; setCard(buildNews()) }
        }
        prev.alpha = if (newsIdx == 0) 0.4f else 1f
        bar.addView(prev, lp(WRAP, dp(sz(52, 38))).m(r = dp(sz(10, 8))))
        val last = newsIdx == n - 1
        val next = button(if (last) "LISTO ✓" else "SIGUIENTE  →", G.CYAN, G.CYAN_INK, 0, sz(19f, 15f)) {
            if (last) {
                val d = onDone
                close()
                d?.invoke()
            } else { newsIdx++; setCard(buildNews()) }
        }
        bar.addView(next, lp(WRAP, dp(sz(52, 38))))
        c.addView(bar, lp(MATCH, WRAP).m(t = dp(sz(18, 10))))
        c
    }
}

/** Curva del logo para la bienvenida (mismo trazo que el diseño). */
private class GuideLogo(ctx: Context) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun onDraw(c: Canvas) {
        val s = minOf(width / 46f, height / 24f)
        val ox = (width - 46f * s) / 2f
        val oy = (height - 24f * s) / 2f
        path.reset()
        path.moveTo(ox + 2 * s, oy + 20 * s)
        path.lineTo(ox + 12 * s, oy + 4 * s)
        path.lineTo(ox + 23 * s, oy + 17 * s)
        path.lineTo(ox + 32 * s, oy + 11 * s)
        path.lineTo(ox + 44 * s, oy + 20 * s)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3 * s
        p.strokeJoin = Paint.Join.ROUND
        p.strokeCap = Paint.Cap.ROUND
        p.color = G.CORAL
        c.drawPath(path, p)
        p.style = Paint.Style.FILL
        p.color = Color.WHITE
        c.drawCircle(ox + 12 * s, oy + 4 * s, 3 * s, p)
        c.drawCircle(ox + 44 * s, oy + 20 * s, 2.5f * s, p)
    }
}
