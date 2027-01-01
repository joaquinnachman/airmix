package ar.joaquin.airmix

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * PRESETS guardados en el dispositivo (sin internet). Igual en Presets.swift.
 *  - De canal: la configuración de una tira (EQ, compresor, gate, filtro…) sin nombre, entrada, GAIN, 48V ni envíos.
 *    Se cargan en cualquier tira del mismo tipo.
 *  - De efecto: tipo de efecto + todos sus parámetros. Se cargan en cualquier FX.
 * Los valores se guardan con su tipo ("i:3", "f:0.5", "s:texto") para escribirlos igual que vinieron.
 */
object Presets {
    const val MAX = 60
    private const val KEY_STRIP = "presets_strip"
    private const val KEY_FX = "presets_fx"

    class Preset(val name: String, val kind: String, val type: Int, val values: List<Pair<String, Any>>)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE)

    private fun enc(v: Any): String = when (v) {
        is Int -> "i:$v"
        is Float -> "f:$v"
        is Double -> "f:$v"
        else -> "s:$v"
    }

    private fun dec(s: String): Any? = when {
        s.startsWith("i:") -> s.substring(2).toIntOrNull()
        s.startsWith("f:") -> s.substring(2).toFloatOrNull()
        s.startsWith("s:") -> s.substring(2)
        else -> null
    }

    private fun load(ctx: Context, key: String): MutableList<Preset> {
        val out = ArrayList<Preset>()
        try {
            val arr = JSONArray(prefs(ctx).getString(key, "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val vals = ArrayList<Pair<String, Any>>()
                val vo = o.getJSONObject("v")
                for (k in vo.keys()) dec(vo.getString(k))?.let { vals.add(k to it) }
                out.add(Preset(o.getString("n"), o.optString("k"), o.optInt("t", -1), vals))
            }
        } catch (_: Exception) {}
        return out
    }

    private fun save(ctx: Context, key: String, list: List<Preset>) {
        val arr = JSONArray()
        for (p in list) {
            val vo = JSONObject()
            for ((k, v) in p.values) vo.put(k, enc(v))
            arr.put(JSONObject().put("n", p.name).put("k", p.kind).put("t", p.type).put("v", vo))
        }
        prefs(ctx).edit().putString(key, arr.toString()).apply()
    }

    // ------------------------------------------------------------------ canal

    /** Tipo de tira para presets (un canal se carga en canales, un bus en buses…). */
    fun kindKey(s: Strip): String = s.kind.name

    fun stripPresets(ctx: Context, s: Strip): List<Preset> = load(ctx, KEY_STRIP).filter { it.kind == kindKey(s) }

    /** Lo que guarda un preset de canal: todo menos envíos (y lo que el portapapeles nunca copia). */
    private fun stripLeaves(s: Strip): List<String> = Clipboard.leaves(s, Clipboard.What.ALL).filter { !it.removePrefix(s.prefix + "/").startsWith("mix/") }

    /** Pide a la consola lo que falte y, un momento después, guarda. done(n) = cuántos valores. */
    fun saveStrip(ctx: Context, s: Strip, name: String, done: (Int) -> Unit) {
        val st = App.store
        val addrs = stripLeaves(s)
        for (a in addrs) if (st.get(a) == null) App.client?.query(a)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val vals = ArrayList<Pair<String, Any>>()
            for (a in addrs) st.get(a)?.let { vals.add(a.removePrefix(s.prefix + "/") to it) }
            if (vals.isNotEmpty()) {
                val list = load(ctx, KEY_STRIP)
                list.removeAll { it.kind == kindKey(s) && it.name.equals(name, true) }
                list.add(0, Preset(name, kindKey(s), -1, vals))
                save(ctx, KEY_STRIP, list.take(MAX))
            }
            done(vals.size)
        }, 700)
    }

    /**
     * PRESETS DE FÁBRICA: punto de partida de EQ y filtro de graves para un canal. Ajustes suaves, que más bien sacan
     * (poco riesgo de acople). No tocan ganancia, compresor, gate ni envíos. Mismos valores que en Presets.swift.
     */
    private class F(val name: String, val hpf: Float, vararg val bands: FloatArray)

    // Banda = tipo (1 LShv, 2 PEQ, 4 HShv), Hz, dB, Q.
    private val FACTORY = arrayOf(
        F("VOZ GRAVE", 100f, floatArrayOf(2f, 250f, -3f, 1.4f), floatArrayOf(2f, 500f, -1.5f, 1.4f), floatArrayOf(2f, 3500f, 2f, 1f), floatArrayOf(4f, 10000f, 2f, 1f)),
        F("VOZ AGUDA", 120f, floatArrayOf(2f, 300f, -2.5f, 1.4f), floatArrayOf(2f, 900f, -1.5f, 1.6f), floatArrayOf(2f, 4500f, 1.5f, 1f), floatArrayOf(4f, 11000f, 2f, 1f)),
        F("GUITARRA ACÚSTICA", 90f, floatArrayOf(2f, 200f, -3f, 1.4f), floatArrayOf(2f, 800f, -2f, 1.6f), floatArrayOf(2f, 5000f, 1.5f, 1.2f), floatArrayOf(4f, 10000f, 1.5f, 1f)),
        F("GUITARRA ELÉCTRICA", 90f, floatArrayOf(2f, 250f, -2f, 1.4f), floatArrayOf(2f, 1200f, 1f, 1f), floatArrayOf(2f, 3500f, -1.5f, 2f), floatArrayOf(4f, 7000f, -2f, 1f)),
        F("BAJO", 40f, floatArrayOf(1f, 80f, 2f, 1f), floatArrayOf(2f, 250f, -3f, 1.2f), floatArrayOf(2f, 900f, 2f, 1.2f), floatArrayOf(4f, 5000f, -2f, 1f)),
        F("TECLADO / PIANO", 40f, floatArrayOf(2f, 300f, -2f, 1.2f), floatArrayOf(2f, 1000f, 0f, 1f), floatArrayOf(2f, 4000f, 1f, 1f), floatArrayOf(4f, 10000f, 1.5f, 1f)),
        F("BOMBO", 30f, floatArrayOf(2f, 60f, 3f, 1.2f), floatArrayOf(2f, 350f, -5f, 1.2f), floatArrayOf(2f, 3500f, 3f, 1.4f), floatArrayOf(4f, 8000f, 0f, 1f)),
        F("REDOBLANTE", 90f, floatArrayOf(2f, 200f, 2f, 1.4f), floatArrayOf(2f, 450f, -3f, 1.6f), floatArrayOf(2f, 4500f, 2.5f, 1.2f), floatArrayOf(4f, 9000f, 1.5f, 1f))
    )

    /** Solo para canales (EQ de 4 bandas y filtro de graves, en X Air y X32). */
    fun factory(s: Strip): List<Preset> = if (s.kind != Kind.CH) emptyList() else FACTORY.map { f ->
        val v = ArrayList<Pair<String, Any>>()
        v.add("preamp/hpf" to Fmt.logInv(20f, 400f, f.hpf))
        v.add("preamp/hpon" to 1)
        f.bands.forEachIndexed { i, b ->
            v.add("eq/${i + 1}/type" to b[0].toInt())
            v.add("eq/${i + 1}/f" to Fmt.logInv(20f, 20000f, b[1]))
            v.add("eq/${i + 1}/g" to (b[2] + 15f) / 30f)
            v.add("eq/${i + 1}/q" to Fmt.logInv(10f, 0.3f, b[3]))
        }
        v.add("eq/on" to 1)
        Preset(f.name, kindKey(s), -1, v)
    }

    fun applyStrip(p: Preset, s: Strip): Int {
        var n = 0
        for ((rel, v) in p.values) {
            App.store.set("${s.prefix}/$rel", v)
            n++
        }
        return n
    }

    fun deleteStrip(ctx: Context, p: Preset) {
        val list = load(ctx, KEY_STRIP)
        list.removeAll { it.kind == p.kind && it.name == p.name }
        save(ctx, KEY_STRIP, list)
    }

    // ------------------------------------------------------------------ efectos

    fun fxPresets(ctx: Context): List<Preset> = load(ctx, KEY_FX)

    fun saveFx(ctx: Context, n: Int, name: String, done: (Int) -> Unit) {
        val st = App.store
        val type = st.int("/fx/$n/type", -1)
        val count = Fx.params(Fx.abbr(n, type)).size
        val addrs = (1..count).map { "/fx/$n/par/${Fmt.two(it)}" }
        for (a in addrs) if (st.get(a) == null) App.client?.query(a)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val vals = ArrayList<Pair<String, Any>>()
            for (i in addrs.indices) st.get(addrs[i])?.let { vals.add(Fmt.two(i + 1) to it) }
            if (type >= 0 && vals.isNotEmpty()) {
                val list = load(ctx, KEY_FX)
                list.removeAll { it.name.equals(name, true) }
                list.add(0, Preset(name, Fx.typeName(n, type), type, vals))
                save(ctx, KEY_FX, list.take(MAX))
            }
            done(if (type < 0) 0 else vals.size)
        }, 700)
    }

    /** Carga: primero el tipo de efecto y, cuando la consola lo cambió, los parámetros. */
    fun applyFx(p: Preset, n: Int) {
        App.store.set("/fx/$n/type", p.type)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            for ((k, v) in p.values) App.store.set("/fx/$n/par/$k", v)
        }, 500)
    }

    fun deleteFx(ctx: Context, p: Preset) {
        val list = load(ctx, KEY_FX)
        list.removeAll { it.name == p.name }
        save(ctx, KEY_FX, list)
    }
}
