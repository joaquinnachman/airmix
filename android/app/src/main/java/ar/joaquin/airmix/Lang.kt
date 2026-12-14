package ar.joaquin.airmix

import android.content.Context

/**
 * Idioma de la interfaz (pedido de Joaquín, 14/12/2026): español, inglés, francés, alemán y portugués.
 * Se elige en ESCENAS → 🌐 IDIOMA. La tabla está en assets/i18n.tsv y es IDÉNTICA a ios/AirMix/i18n.tsv:
 * una fila por texto, columnas es / en / fr / de / pt (con \n para saltos de línea).
 * La clave es el texto en castellano tal como está en el código ("{}" = una parte que cambia: un número, un nombre);
 * si un texto no está en la tabla, queda en castellano.
 * Los nombres técnicos de consola (EQ, GATE, MUTE, BUS, FX, dB…) quedan como en la consola.
 */
object Lang {
    val CODES = listOf("es", "en", "fr", "de", "pt")
    val NAMES = listOf("Español", "English", "Français", "Deutsch", "Português")

    var code = "es"
        private set
    private var map: HashMap<String, String> = HashMap()
    /** Textos con partes que cambian ("Guardar {} como preset"): patrón + traducción. */
    private var templates: List<Pair<Regex, String>> = emptyList()

    /** Lee el idioma guardado (o el del sistema, la primera vez) y carga su tabla. */
    fun load(ctx: Context) {
        val prefs = ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE)
        val sys = java.util.Locale.getDefault().language
        // Quien ya usaba la app (guideInit) sigue en castellano; una instalación nueva toma el idioma del sistema.
        val old = prefs.getBoolean("guideInit", false)
        val c = prefs.getString("lang", null) ?: if (!old && sys in CODES) sys else "es"
        if (prefs.getString("lang", null) == null) prefs.edit().putString("lang", c).apply()
        apply(ctx, c)
    }

    fun set(ctx: Context, c: String) {
        ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE).edit().putString("lang", c).apply()
        apply(ctx, c)
    }

    private fun apply(ctx: Context, c: String) {
        code = if (c in CODES) c else "es"
        val col = CODES.indexOf(code)
        val m = HashMap<String, String>()
        val tpl = ArrayList<Pair<Regex, String>>()
        val tplLen = ArrayList<Int>()
        if (col > 0) {
            try {
                ctx.assets.open("i18n.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                    for (line in lines) {
                        if (line.isEmpty() || line.startsWith("#")) continue
                        val f = line.split('\t')
                        if (f.size <= col || f[col].isEmpty()) continue
                        val k = unescape(f[0])
                        val v = unescape(f[col])
                        if (k.contains("{}")) {
                            val pat = k.split("{}").joinToString("(.*?)") { Regex.escape(it) }
                            tpl.add(Regex("^$pat$", RegexOption.DOT_MATCHES_ALL) to v)
                            tplLen.add(k.replace("{}", "").length)
                        } else m[k] = v
                    }
                }
            } catch (_: Exception) {
            }
        }
        map = m
        // Los más específicos (más texto fijo) primero.
        templates = tpl.indices.sortedByDescending { tplLen[it] }.map { tpl[it] }
        cache.clear()
    }

    private fun unescape(s: String): String = if (s.indexOf('\\') < 0) s else s.replace("\\n", "\n").replace("\\t", "\t")

    /** Texto traducido (sin asignaciones si está en castellano o en la tabla). */
    /** Resultados ya calculados (también los que no tienen traducción): sin regex ni asignaciones al repetir. */
    private val cache = HashMap<String, String>()

    fun t(s: String): String {
        if (code == "es" || s.isEmpty()) return s
        map[s]?.let { return it }
        cache[s]?.let { return it }
        if (cache.size > 3000) cache.clear()
        val r = template(s)
        cache[s] = r
        return r
    }

    private fun template(s: String): String {
        for ((re, v) in templates) {
            val m = re.matchEntire(s) ?: continue
            val sb = StringBuilder()
            var i = 1
            var from = 0
            while (true) {
                val at = v.indexOf("{}", from)
                if (at < 0) break
                sb.append(v, from, at)
                sb.append(m.groupValues.getOrElse(i) { "" })
                i++
                from = at + 2
            }
            sb.append(v, from, v.length)
            return sb.toString()
        }
        return s
    }
}

/** Atajo: texto de la interfaz en el idioma elegido. */
fun T(s: String): String = Lang.t(s)
