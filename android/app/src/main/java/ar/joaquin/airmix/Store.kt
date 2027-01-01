package ar.joaquin.airmix

import android.os.SystemClock
import android.view.View

/** Estado global de la app (una sola instancia, vive mientras viva el proceso). */
object App {
    val store = Store()
    var client: MixerClient? = null

    /** Perfil de la consola. Arranca con el último modelo usado (o XR12) hasta que la consola responde /xinfo. */
    var console: Console = Console.fromModel("XR12")
        private set
    var firmware = ""
    var mixerName = ""

    /** Vistas de medidores visibles: se redibujan desde un único tick. */
    val meterViews = HashSet<View>()

    /** Devuelve true si cambió la forma de la consola (canales, buses, familia). */
    fun applyModel(m: String): Boolean {
        val n = Console.fromModel(m)
        val changed = !n.sameShape(console)
        console = n
        client?.x32 = n.isX32
        return changed
    }
}

/**
 * Valores de la consola por dirección OSC. Solo se usa desde el hilo principal.
 * Las vistas se suscriben al adjuntarse y se desuscriben al desadjuntarse
 * (ver View.bind), así no queda nada colgado cuando cambiás de pantalla.
 */
class Store {
    private val values = HashMap<String, Any>()
    private val listeners = HashMap<String, ArrayList<(Any) -> Unit>>()
    private val touched = HashMap<String, Long>()
    private val attempts = HashMap<String, Int>()

    fun get(addr: String): Any? = values[addr]
    fun float(addr: String, def: Float = 0f): Float = (values[addr] as? Number)?.toFloat() ?: def
    fun int(addr: String, def: Int = 0): Int = (values[addr] as? Number)?.toInt() ?: def

    /** Cambio hecho por el usuario: actualiza, manda a la consola y avisa a las vistas. */
    fun set(addr: String, v: Any) {
        confirmLater(addr, values[addr], v)
        values[addr] = v
        touched[addr] = SystemClock.uptimeMillis()
        send(addr, v)
        notify(addr, v)
    }

    // ------------------------------------------------------------------ cambios confirmados
    //
    // UDP puede perder un paquete: la app mostraba MUTE y la consola seguía abierta. Un momento después de cada cambio
    // de mezcla (fader, envío, MUTE, SOLO, paneo, 48V) se le pregunta a la consola qué tiene:
    //  - lo mismo: listo;
    //  - lo de antes (o un punto intermedio del recorrido del fader): se perdió el último paquete, se reenvía (hasta 3 veces);
    //  - otra cosa: lo movió otro (X-Air Edit, otra tablet). Manda la consola y se muestra eso.
    // Igual que en Store.swift.

    /** Salida a la consola (las pruebas la reemplazan). */
    internal var send: (String, Any) -> Unit = { a, v -> App.client?.send(a, v) }
    internal var ask: (String) -> Unit = { a -> App.client?.query(a) }

    private class Check(var want: Float, var raw: Any, var lo: Float, var hi: Float) {
        var due = 0L
        var asked = false
        var asks = 0
        var resends = 0
    }

    private val checks = HashMap<String, Check>()

    private fun confirmable(a: String): Boolean =
        a.endsWith("/fader") || a.endsWith("/mix/on") || a.endsWith("/level") || a.endsWith("/pan") ||
            a.endsWith("/phantom") || a.startsWith("/-stat/solosw/") || (a.startsWith("/dca/") && a.endsWith("/on"))

    private fun confirmLater(addr: String, old: Any?, v: Any) {
        if (Demo.on || Scenes.loading || v !is Number || !confirmable(addr)) return
        val want = v.toFloat()
        val k = checks[addr] ?: Check(want, v, (old as? Number)?.toFloat() ?: want, (old as? Number)?.toFloat() ?: want).also { checks[addr] = it }
        k.lo = minOf(k.lo, want)
        k.hi = maxOf(k.hi, want)
        k.want = want
        k.raw = v
        k.asked = false
        k.asks = 0
        k.resends = 0
        k.due = SystemClock.uptimeMillis() + CONFIRM_MS
    }

    /** true = la respuesta mostró un paquete perdido y ya se reenvió: no hay que mostrar ese valor viejo. */
    private fun confirm(addr: String, v: Any): Boolean {
        val k = checks[addr] ?: return false
        if (!k.asked || v !is Number) return false
        val x = v.toFloat()
        val ok = Math.abs(x - k.want) <= CONFIRM_TOL
        if (!ok && k.resends < 3 && x >= k.lo - CONFIRM_TOL && x <= k.hi + CONFIRM_TOL) {
            k.resends++
            k.asked = false
            k.asks = 0
            k.due = SystemClock.uptimeMillis() + RESEND_MS
            send(addr, k.raw)
            return true
        }
        checks.remove(addr)
        return false
    }

    /** Lo llama el tick mientras hay conexión: pregunta por los cambios que todavía no se confirmaron. */
    fun confirmTick() {
        if (checks.isEmpty()) return
        val now = SystemClock.uptimeMillis()
        var n = 0
        val it = checks.entries.iterator()
        while (it.hasNext() && n < 16) {
            val (addr, k) = it.next()
            if (k.due > now) continue
            if (k.asks >= 6) {
                it.remove()
                continue
            }
            k.asks++
            k.asked = true
            k.due = now + 500
            ask(addr)
            n++
        }
    }

    /** Se cortó la conexión: al volver manda lo que tenga la consola (no se reenvían cambios viejos en medio del show). */
    fun dropChecks() = checks.clear()

    private companion object {
        const val CONFIRM_MS = 600L
        const val RESEND_MS = 300L
        /** La consola redondea faders (1024 pasos), envíos (161) y paneos (101). */
        const val CONFIRM_TOL = 0.006f
    }

    /** Valor que llegó de la consola. Se ignora si el usuario lo está tocando ahora mismo. */
    fun incoming(addr: String, v: Any) {
        if (stale.isNotEmpty()) stale.remove(addr)
        if (confirm(addr, v)) return
        val t = touched[addr]
        if (t != null && SystemClock.uptimeMillis() - t < 500) return
        values[addr] = v
        notify(addr, v)
    }

    fun observe(addr: String, cb: (Any) -> Unit): () -> Unit {
        val list = listeners.getOrPut(addr) { ArrayList() }
        list.add(cb)
        val v = values[addr]
        if (v != null) cb(v)
        else if (Demo.on) {
            // MODO DEMO: no hay consola a quien preguntar; se usa un valor de ejemplo.
            val d = Demo.valueFor(addr)
            values[addr] = d
            cb(d)
        } else ask(addr)
        return {
            list.remove(cb)
            if (list.isEmpty() && listeners[addr] === list) listeners.remove(addr)
        }
    }

    /** Valores conocidos que todavía no se volvieron a leer después de (re)conectar. */
    private val stale = HashSet<String>()
    private var staleRounds = 0

    /**
     * Al (re)conectar: pide de nuevo todo lo conocido, primero lo que está en pantalla. Hasta 0.6.6 se pedía solo lo
     * que estaba en pantalla, y las otras capas podían mostrar valores de antes del corte.
     */
    fun requeryObserved() {
        dropChecks()
        stale.clear()
        staleRounds = 0
        for (k in listeners.keys) ask(k)
        for (k in values.keys) {
            if (k.startsWith("/-") && !k.startsWith("/-stat/solo")) continue
            stale.add(k)
            if (!listeners.containsKey(k)) ask(k)
        }
    }

    /**
     * Reintento de pedidos sin respuesta (UDP puede perder paquetes, sobre todo cuando una pantalla
     * pide muchas direcciones juntas). Se llama cada ~1,5 s; hasta 6 intentos por dirección.
     */
    fun requeryMissing(max: Int = 48) {
        // Lo que no contestó después de reconectar: hasta 4 vueltas más.
        if (stale.isNotEmpty()) {
            if (staleRounds++ >= 4) stale.clear() else for (k in stale) ask(k)
        }
        var n = 0
        for (k in listeners.keys) {
            if (values[k] != null) continue
            val a = attempts[k] ?: 0
            if (a >= 6) continue
            attempts[k] = a + 1
            ask(k)
            if (++n >= max) break
        }
    }

    /** Olvida el valor local (para pedirlo de nuevo y verificar qué tiene la consola). */
    fun forget(addr: String) {
        values.remove(addr)
        touched.remove(addr)
        attempts.remove(addr)
    }

    /** MODO DEMO: completa con valores de ejemplo todo lo que está en pantalla y no tiene valor. */
    fun fillMissing() {
        for (k in listeners.keys.toList()) if (values[k] == null) incoming(k, Demo.valueFor(k))
    }

    fun resetValues() {
        checks.clear()
        stale.clear()
        values.clear()
        touched.clear()
        attempts.clear()
    }

    private fun notify(addr: String, v: Any) {
        val list = listeners[addr] ?: return
        if (list.size == 1) {
            list[0](v)
            return
        }
        for (cb in list.toTypedArray()) cb(v)
    }
}

fun Any.asF(): Float = (this as? Number)?.toFloat() ?: 0f
fun Any.asI(): Int = (this as? Number)?.toInt() ?: 0

/** Suscribe la vista a una dirección mientras esté en pantalla. */
fun View.bind(addr: String, cb: (Any) -> Unit) {
    val holder = arrayOfNulls<() -> Unit>(1)
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) {
            holder[0]?.invoke()
            holder[0] = App.store.observe(addr, cb)
        }

        override fun onViewDetachedFromWindow(v: View) {
            holder[0]?.invoke()
            holder[0] = null
        }
    })
    if (isAttachedToWindow) holder[0] = App.store.observe(addr, cb)
}
