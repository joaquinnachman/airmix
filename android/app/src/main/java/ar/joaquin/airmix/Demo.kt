package ar.joaquin.airmix

/**
 * MODO DEMO: simula una consola (XR12, XR16, XR18 o X32, a elección) sin conectar nada (igual que Demo.swift).
 * - Nada sale por la red mientras está prendido (MixerClient.demo descarta todo lo que se manda).
 * - Valores de ejemplo: nombres, faders, mutes, envíos, EQ y efectos; lo que no está en la tabla toma un valor neutro.
 * - Medidores (y RTA) con señal simulada desde el tick de 30 fps, sin asignaciones.
 * - Para SALA, escenas y el aviso de actualización es como estar sin conexión (isConnected() sigue en false).
 */
object Demo {
    @Volatile var on = false
        private set

    /** Modelos que se pueden probar (pedido de Joaquín, 14/12/2026: "tirá el modelo de consola a probar"). */
    val MODELS = listOf("XR12", "XR16", "XR18", "X32")
    var model = "XR12"
        private set
    private var CH = 12
    private const val MAX = 32

    /**
     * Canales de ejemplo con nombres genéricos (sin nombres de músicos): nombre, nivel medio (dB), cuánto se mueve,
     * paneo (0..1), color de scribble, fader (0..1), envío a MON 1, envío a MON 2, envío a la reverb.
     * Igual en Demo.swift.
     */
    private class Role(val name: String, val base: Float, val swing: Float, val pan: Float, val color: Int,
                       val fader: Float, val mon1: Float, val mon2: Float, val rev: Float)

    private val VOZ1 = Role("VOZ 1", -16f, 10f, 0.45f, 1, 0.72f, 0.70f, 0.35f, 0.45f)
    private val VOZ2 = Role("VOZ 2", -18f, 10f, 0.55f, 1, 0.70f, 0.35f, 0.70f, 0.45f)
    private val VOZ3 = Role("VOZ 3", -19f, 9f, 0.5f, 1, 0.66f, 0.40f, 0.40f, 0.40f)
    private val COROS = Role("COROS", -21f, 8f, 0.6f, 1, 0.60f, 0.30f, 0.30f, 0.40f)
    private val GUIT = Role("GUITARRA", -20f, 6f, 0.3f, 3, 0.64f, 0.55f, 0.50f, 0.30f)
    private val GUIT2 = Role("GUITARRA 2", -21f, 6f, 0.7f, 3, 0.62f, 0.45f, 0.45f, 0.25f)
    private val CAJON = Role("CAJON", -14f, 9f, 0.5f, 3, 0.60f, 0.50f, 0.55f, 0.15f)
    private val BAJO = Role("BAJO", -17f, 5f, 0.5f, 4, 0.62f, 0.45f, 0.45f, 0f)
    private val BOMBO = Role("BOMBO", -13f, 9f, 0.5f, 2, 0.66f, 0.45f, 0.45f, 0f)
    private val REDO = Role("REDOBLANTE", -15f, 9f, 0.5f, 2, 0.62f, 0.35f, 0.35f, 0.20f)
    private val HH = Role("HI-HAT", -24f, 6f, 0.65f, 2, 0.50f, 0.20f, 0.20f, 0f)
    private val TOM1 = Role("TOM 1", -26f, 9f, 0.4f, 2, 0.55f, 0.15f, 0.15f, 0.15f)
    private val TOM2 = Role("TOM 2", -26f, 9f, 0.6f, 2, 0.55f, 0.15f, 0.15f, 0.15f)
    private val OHL = Role("OH L", -22f, 6f, 0.0f, 2, 0.55f, 0.20f, 0.20f, 0f)
    private val OHR = Role("OH R", -22f, 6f, 1.0f, 2, 0.55f, 0.20f, 0.20f, 0f)
    private val TECL = Role("TECLADO L", -22f, 4f, 0.0f, 5, 0.55f, 0.30f, 0.30f, 0.20f)
    private val TECR = Role("TECLADO R", -22f, 4f, 1.0f, 5, 0.55f, 0.30f, 0.30f, 0.20f)
    private val PISL = Role("PISTA L", -15f, 3f, 0.0f, 6, 0.58f, 0.40f, 0.40f, 0f)
    private val PISR = Role("PISTA R", -15f, 3f, 1.0f, 6, 0.58f, 0.40f, 0.40f, 0f)
    private val CLICK = Role("CLICK", -12f, 2f, 0.5f, 7, 0.0f, 0.65f, 0.65f, 0f)
    private val PERC = Role("PERCUSION", -24f, 8f, 0.7f, 3, 0.50f, 0.30f, 0.30f, 0.25f)
    private val AMB = Role("AMBIENTE", -32f, 3f, 0.5f, 2, 0.45f, 0f, 0f, 0f)
    private val AMBL = Role("AMBIENTE L", -32f, 3f, 0.0f, 2, 0.45f, 0f, 0f, 0f)
    private val AMBR = Role("AMBIENTE R", -32f, 3f, 1.0f, 2, 0.45f, 0f, 0f, 0f)
    private val SINTE = Role("SINTE", -23f, 5f, 0.5f, 5, 0.52f, 0.25f, 0.25f, 0.25f)
    private val PIAL = Role("PIANO L", -21f, 6f, 0.0f, 5, 0.56f, 0.30f, 0.30f, 0.20f)
    private val PIAR = Role("PIANO R", -21f, 6f, 1.0f, 5, 0.56f, 0.30f, 0.30f, 0.20f)
    private val LOC = Role("LOCUTOR", -20f, 10f, 0.5f, 1, 0.60f, 0f, 0f, 0f)
    private val VOZ4 = Role("VOZ 4", -19f, 9f, 0.5f, 1, 0.64f, 0.35f, 0.35f, 0.40f)
    private val TOM3 = Role("TOM 3", -26f, 9f, 0.7f, 2, 0.55f, 0.15f, 0.15f, 0.15f)
    private val GUIT3 = Role("GUIT ACUST", -20f, 6f, 0.5f, 3, 0.60f, 0.40f, 0.40f, 0.30f)

    private fun roles(ch: Int): List<Role> = when {
        ch <= 12 -> listOf(VOZ1, VOZ2, GUIT, CAJON, BAJO, TECL, TECR, PISL, PISR, CLICK, PERC, AMB)
        ch <= 16 -> listOf(VOZ1, VOZ2, VOZ3, GUIT, GUIT2, BAJO, BOMBO, REDO, OHL, OHR, TECL, TECR, PISL, PISR, CLICK, AMB)
        else -> listOf(
            VOZ1, VOZ2, VOZ3, VOZ4, COROS, GUIT, GUIT2, GUIT3, BAJO, BOMBO, REDO, HH, TOM1, TOM2, TOM3, OHL,
            OHR, PERC, CAJON, TECL, TECR, PIAL, PIAR, SINTE, PISL, PISR, CLICK, AMBL, AMBR, LOC, AMB, AMB
        ).mapIndexed { i, r -> if (i == 31) Role("CH 32", -90f, 0f, 0.5f, 0, 0f, 0f, 0f, 0f) else r }
    }

    private val BASE = FloatArray(MAX)
    private val SWING = FloatArray(MAX)
    private val PAN = FloatArray(MAX)
    private val MON1 = FloatArray(MAX)
    private val MON2 = FloatArray(MAX)
    private val PHASE = FloatArray(MAX) { (it * 1.37f) % 6.2f }
    private val VOICE = BooleanArray(MAX)
    private var CLICK_CH = -1
    private val FX_TYPES = intArrayOf(0, 5, 10, 13) // Hall, Plate, Delay, Chorus

    // Direcciones precalculadas (el tick no arma strings).
    private val faderAddr = Array(MAX) { "/ch/${Fmt.two(it + 1)}/mix/fader" }
    private val onAddr = Array(MAX) { "/ch/${Fmt.two(it + 1)}/mix/on" }
    private val lvl = FloatArray(MAX) { -90f }
    private var seed = 12345
    private var lrFaderAddr = "/lr/mix/fader"
    private var lrOnAddr = "/lr/mix/on"

    /** Prende el modo demo con el modelo elegido: borra lo que había de la consola real y carga la de ejemplo. */
    fun start(m: String = model) {
        model = if (m in MODELS) m else "XR12"
        on = true
        App.client?.demo = true
        java.util.Arrays.fill(lvl, -90f)
        App.store.resetValues()
        App.applyModel(model)
        CH = minOf(App.console.channels, MAX)
        val main = Strip(Kind.LR)
        lrFaderAddr = main.faderAddr
        lrOnAddr = main.onAddr
        seedValues()
        App.store.fillMissing()
    }

    /** Apaga el modo demo: se olvidan los valores de ejemplo y se vuelve a pedir todo a la consola (si hay). */
    fun stop() {
        on = false
        App.client?.demo = false
        App.client?.let {
            java.util.Arrays.fill(it.meters, -100f)
            java.util.Arrays.fill(it.rta, -100f)
        }
        App.store.resetValues()
    }

    private fun put(a: String, v: Any) = App.store.incoming(a, v)

    private fun seedValues() {
        val c = App.console
        val rs = roles(CH)
        CLICK_CH = -1
        for (i in 0 until CH) {
            val r = rs[i]
            BASE[i] = r.base; SWING[i] = r.swing; PAN[i] = r.pan; MON1[i] = r.mon1; MON2[i] = r.mon2
            VOICE[i] = r.name.startsWith("VOZ")
            val click = r.name == "CLICK"
            if (click) CLICK_CH = i
            val s = Strip(Kind.CH, i + 1)
            val p = s.prefix
            put(s.nameAddr, r.name)
            put(s.colorAddr, r.color)
            put(s.sourceAddr, if (c.isX32) i + 1 else i)
            put("$p/mix/fader", r.fader)
            put("$p/mix/on", if (click) 0 else 1) // el CLICK no va al PA
            put("$p/mix/pan", r.pan)
            put(s.lrAssignAddr, if (click) 0 else 1)
            put("$p/mix/01/level", r.mon1)
            put("$p/mix/02/level", r.mon2)
            if (c.fxSends > 0) {
                put("$p/mix/07/level", r.rev)
                put("$p/mix/08/level", r.rev * 0.6f)
                put("$p/mix/09/level", if (VOICE[i]) 0.35f else 0f)
                put("$p/mix/10/level", if (i == 2) 0.3f else 0f)
            }
            put("$p/dyn/on", if (VOICE[i] || r.name == "BAJO" || r.name == "BOMBO") 1 else 0)
            put("$p/gate/on", if (r.name.startsWith("TOM")) 1 else 0)
        }
        put("/headamp/01/phantom", 0)
        for (n in 1..c.buses) {
            val b = Strip(Kind.BUS, n)
            put(b.nameAddr, if (n <= 4) "MON $n" else "BUS $n")
            put(b.colorAddr, 3 + (n % 4))
        }
        val fxNames = arrayOf("REVERB", "PLACA", "DELAY", "CHORUS")
        for (n in 1..minOf(4, c.fxUnits)) {
            put("/fx/$n/type", FX_TYPES[n - 1])
            for (k in 1..12) put("/fx/$n/par/${Fmt.two(k)}", (k * 7 % 10) / 10f)
            if (c.fxSends > 0) put("/fxsend/$n/config/name", fxNames[n - 1])
            val rtn = Strip(Kind.RTN, if (c.isX32) 2 * n - 1 else n)
            put(rtn.nameAddr, fxNames[n - 1])
            put(rtn.colorAddr, 6)
            put(rtn.faderAddr, 0.6f)
        }
        val main = Strip(Kind.LR)
        put(main.nameAddr, "MAIN")
        put(main.faderAddr, 0.75f)
        put(main.onAddr, 1)
        put("/-stat/solo", 0)
    }

    /**
     * Valor neutro para una dirección que no está en la tabla (igual que Demo.valueFor en iOS).
     * Las consolas X Air usan 0..1 para casi todo: 0,5 queda en el medio (EQ en 0 dB, paneo al centro).
     */
    fun valueFor(a: String): Any {
        if (a.endsWith("/name")) return ""
        if (a.endsWith("/on")) return if (a.contains("/gate/")) 0 else 1
        if (a.endsWith("/mix/lr") || a.endsWith("/mix/st")) return 1
        if (a.endsWith("/fader")) return 0.75f
        if (a.endsWith("/level")) return 0.4f
        if (a.startsWith("/-stat/") || a.startsWith("/config/")) return 0
        val eq = a.indexOf("/eq/")
        if (eq >= 0) {
            val band = a.substring(eq + 4).substringBefore('/').toIntOrNull()
            if (band != null) {
                val last = if (a.startsWith("/ch/") || a.startsWith("/rtn/")) 4 else 6
                if (a.endsWith("/type")) return when (band) { 1 -> 1; last -> 4; else -> 2 }
                if (a.endsWith("/f")) return (band.toFloat() / (last + 1)).coerceIn(0.05f, 0.95f)
            }
        }
        return 0.5f
    }

    /** Señal simulada: la llama el tick de 30 fps. Sin asignaciones. */
    fun tick(m: FloatArray, rta: FloatArray, rtaOn: Boolean, nowMs: Long) {
        val t = nowMs / 1000.0
        val x32 = App.console.isX32
        var sumL = 0.0
        var sumR = 0.0
        var mon1 = 0.0
        var mon2 = 0.0
        val st = App.store
        for (i in 0 until CH) {
            // Frases: cada tanto el canal "descansa" (voces sobre todo).
            val phrase = Math.sin(t * 0.37 + PHASE[i] * 1.7)
            val rest = VOICE[i] && phrase < -0.35
            val wob = Math.sin(t * (2.3 + i * 0.41) + PHASE[i]) * 0.6 + Math.sin(t * (5.1 + i * 0.27) + PHASE[i] * 2) * 0.4
            var db = BASE[i] + SWING[i] * 0.5f * wob.toFloat() + noise() * 2.5f
            if (i == CLICK_CH) db = if ((t * 2.0) % 1.0 < 0.12) -12f else -60f // CLICK: golpes
            if (rest) db = -55f + noise() * 3f
            if (BASE[i] <= -90f) db = -100f
            db = db.coerceIn(-100f, -3f)
            // Caída suave (como un medidor real).
            lvl[i] = if (db > lvl[i]) db else maxOf(db, lvl[i] - 1.2f)
            m[i] = lvl[i]
            val f = st.float(faderAddr[i], 0f)
            if (st.int(onAddr[i], 1) != 0 && f > 0f) {
                val p = Math.pow(10.0, (lvl[i] + Fmt.faderToDb(f)) / 10.0)
                val pan = PAN[i].toDouble()
                sumL += p * (1.0 - pan) * 2.0
                sumR += p * pan * 2.0
            }
            val pw = Math.pow(10.0, lvl[i] / 10.0)
            mon1 += pw * MON1[i]
            mon2 += pw * MON2[i]
        }
        val voice = maxOf(lvl[0], lvl[1])
        val lrF = st.float(lrFaderAddr, 0.75f)
        val lrOn = st.int(lrOnAddr, 1) != 0
        val lrDb = if (lrOn && lrF > 0f) Fmt.faderToDb(lrF) else -200f
        if (x32) {
            // X32: 32 ch, 8 aux (32-39), 8 fx rtn (40-47), 16 bus (48-63), 6 mtx (64-69), LR (70-71).
            for (i in CH until 32) m[i] = -100f
            for (i in 32..39) m[i] = -100f
            for (k in 0 until 8) m[40 + k] = (voice - 14f - (k / 2) * 4f - (k % 2) + noise()).coerceIn(-90f, -6f)
            m[48] = db(mon1) - 4f
            m[49] = db(mon2) - 4f
            for (i in 50..69) m[i] = -100f
            m[70] = (db(sumL) + lrDb).coerceIn(-100f, -2f)
            m[71] = (db(sumR) + lrDb).coerceIn(-100f, -2f)
        } else {
            for (i in CH until 16) m[i] = -100f
            m[16] = -100f; m[17] = -100f
            // FX returns (8 medidores, L/R) y FX sends: siguen a las voces.
            for (k in 0 until 4) {
                val v = (voice - 14f - k * 4f + noise()).coerceIn(-90f, -6f)
                m[18 + 2 * k] = v
                m[19 + 2 * k] = v - 1f
                m[32 + k] = v + 3f
            }
            m[26] = db(mon1) - 4f
            m[27] = db(mon2) - 4f
            for (i in 28..31) m[i] = -100f
            m[36] = (db(sumL) + lrDb).coerceIn(-100f, -2f)
            m[37] = (db(sumR) + lrDb).coerceIn(-100f, -2f)
        }
        if (rtaOn) {
            val ph = t * 0.8
            for (b in rta.indices) {
                val shape = -28f - b * 0.22f + 7f * Math.sin(b / 6.5 + ph).toFloat() + 3f * Math.sin(b / 2.3 - ph * 1.7).toFloat()
                rta[b] = (shape + noise() * 2f).coerceIn(-90f, -6f)
            }
        }
    }

    private fun db(p: Double): Float = if (p > 1e-12) (10.0 * Math.log10(p)).toFloat() else -100f

    /** Ruido -1..1 (LCG): sin Random ni asignaciones. */
    private fun noise(): Float {
        seed = seed * 1103515245 + 12345
        return ((seed ushr 8) and 0xffff) / 32768f - 1f
    }
}
