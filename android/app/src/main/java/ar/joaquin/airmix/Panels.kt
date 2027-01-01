package ar.joaquin.airmix

import android.app.AlertDialog
import android.content.Context
import android.text.InputFilter
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast

/**
 * Tira de canal (igual en HOME y en el detalle). En celular se compacta para que el fader tenga recorrido.
 * framed: la tira maestra de la derecha (MAIN LR, o el bus / FX en SENDS ON FADER y en MÚSICO) lleva un
 * recuadro fino de su color para distinguirla de los canales.
 * open: el canal cuyo detalle está abierto (o el último que se abrió): fondo suave de su color de la consola.
 */
fun Context.stripView(s: Strip, target: SendTarget, framed: Boolean = false, open: Boolean = false, onOpen: (Strip) -> Unit): View {
    val col = col()
    if (framed) {
        // Borde de 1,5 dp por dentro (no le quita ancho al fader ni al MUTE) y fondo apenas más claro.
        val frame = android.graphics.drawable.GradientDrawable()
        frame.setColor(C.STRIP_MASTER)
        frame.cornerRadius = dp(Skin.stripRadius.coerceAtMost(12f)).toFloat()
        val w = dp(if (C.skin == Skin.GRAFITO) 1.5f else 2f).coerceAtLeast(1)
        frame.setStroke(w, frameColor(Sector.of(s.kind)))
        col.background = frame
        if (s.kind == Kind.BUS) col.bind(s.colorAddr) { v -> frame.setStroke(w, frameColor(BusColor.of(v.asI()))) }
    } else if (open) {
        val bg = stripBg(stripEdge(s.kind), C.TEXT, 0.13f)
        col.background = bg
        col.bind(s.colorAddr) { v ->
            val i = v.asI().coerceIn(0, 15) % 8
            stripTint(bg, if (i == 0) C.TEXT else SCRIBBLE_COLORS[i], if (i == 0) 0.13f else if (C.light) 0.30f else 0.24f)
        }
    } else {
        col.background = stripBg(stripEdge(s.kind))
    }
    val k = Layout.compact
    // MÚSICO: sin solo (en la XR12 es uno para toda la consola), sin paneo de sala y sin envíos a otros monitores.
    val mus = Mode.musician

    // Celular: el rótulo "CH 01" no ocupa una fila propia; va chiquito en la fila del S y los dB.
    // Celular, par linkeado: "7-8" ("CH 07-08" no entra).
    val title = label(if (k && s.pair) "${s.idx}-${s.idx + 1}" else s.title, sz(13f, 10f), if (open && !framed) C.TEXT else Sector.of(s.kind))
    if (!k) col.addView(title, lp(MATCH, dp(24)).m(t = dp(6)))

    val name = label(s.title, sz(15f, 12f))
    name.setPadding(dp(4), 0, dp(4), 0)
    name.fitOneLine(sz(8, 7))
    applyScribble(name, 0)
    name.setOnClickListener { onOpen(s) }
    name.tag = "tour:name"
    // Mantener apretado el nombre (o el título) → envíos de esta tira a cada bus (no choca con mover el fader).
    if (!mus && s.sendAddr(SendTarget(bus = 1)) != null) {
        name.setOnLongClickListener { StripSends.show(name, s); true }
        title.setOnLongClickListener { StripSends.show(title, s); true }
    }
    name.bind(s.nameAddr) { v -> name.text = v.toString().ifEmpty { s.title } }
    name.bind(s.colorAddr) { v -> applyScribble(name, v.asI()) }
    col.addView(name, lp(MATCH, dp(sz(36, 26))).m(dp(sz(8, 3)), dp(if (k) 3 else 0), dp(sz(8, 3)), dp(sz(6, 2))))

    val pan = s.panAddr
    if (pan != null && !mus) col.addView(PanView(this, pan), lp(MATCH, dp(sz(30, 18))))
    else col.addView(View(this), lp(MATCH, dp(sz(30, if (mus) 6 else 18)))) // sin paneo: mismo lugar, así los faders quedan a la par

    val sendAddr = s.sendAddr(target)
    val faderAddr = sendAddr ?: s.faderAddr
    val info = row()
    info.gravity = Gravity.CENTER_VERTICAL
    info.setPadding(dp(sz(8, 3)), 0, dp(sz(8, 3)), 0)
    var solo: View? = null
    if (!mus) info.addView(toggle("S", s.soloAddr, BtnStyle.SMALL, color = C.SOLO, sp = sz(15f, 11f)).also { it.contentDescription = T("SOLO ${s.title}"); solo = it }, lp(dp(sz(38, 24)), dp(sz(32, 22))))
    if (k && s.kind != Kind.LR) {
        title.maxLines = 1
        title.fitOneLine(7)
        info.addView(title, lp(0, dp(22), 1f))
    }
    val dbText = label("", sz(14f, 10f), if (sendAddr != null) C.SENDS else C.TEXT, Gravity.END or Gravity.CENTER_VERTICAL)
    dbText.fitOneLine(7)
    info.addView(dbText, lp(0, dp(sz(32, 22)), 1f).m(l = dp(2)))
    col.addView(info, lp(MATCH, dp(sz(40, 24))))
    // dB de pico de lo que está sonando (el medidor verde), abajo del dB del fader.
    if (s.meterL >= 0) {
        val pk = PeakView(this, s.meterL, s.meterR, sz(13f, 10f))
        col.addView(pk, lp(MATCH, dp(sz(16, 11))).m(l = dp(sz(8, 3)), r = dp(sz(8, 3))))
    } else col.addView(View(this), lp(MATCH, dp(sz(16, 11)))) // DCA: sin medidor, pero a la misma altura que el MAIN

    val faderRow = row()
    val fader = FaderView(this)
    fader.fillColor = if (sendAddr != null) C.SENDS else Sector.of(s.kind)
    // MAIN LR: el fader se protege de roces (hay que mantenerlo apretado ~0,6 s para moverlo).
    fader.guarded = s.kind == Kind.LR && faderAddr == s.faderAddr
    fader.a11yName = { s.title + " " + (App.store.get(s.nameAddr)?.toString()?.trim() ?: "") }
    fader.bind(faderAddr) { v ->
        val f = v.asF()
        fader.setValue(f)
        dbText.text = Fmt.faderDb(f)
    }
    fader.onUserChange = { f ->
        App.store.set(faderAddr, f)
        dbText.text = Fmt.faderDb(f)
    }
    // En "sends on fader" a un bus, el fader y los dB toman el color del bus.
    if (sendAddr != null && target.bus > 0) {
        fader.bind(Strip(Kind.BUS, target.bus).colorAddr) { v ->
            val c = BusColor.of(v.asI())
            fader.fillColor = c
            fader.invalidate()
            dbText.setTextColor(c)
        }
    }
    faderRow.addView(fader, lp(0, MATCH, 1f))
    if (s.meterL >= 0) {
        val stereo = s.meterR >= 0
        // A la derecha de la barra, su propia escala en dBFS (no la del fader).
        val scaleDp = sz(20, 16)
        faderRow.addView(
            MeterView(this, s.meterL, s.meterR, dp(scaleDp).toFloat()),
            lp(dp((if (stereo) sz(12, 12) else sz(7, 8)) + scaleDp), MATCH).m(t = dp(sz(18, 8)), r = dp(sz(4, 2)), b = dp(sz(18, 8)))
        )
    }
    col.addView(faderRow, lp(MATCH, 0, 1f))
    // MAIN LR: mutear exige mantener apretado 2 s (para no mutear el PA sin querer). Desmutear: un toque.
    val mute: View = if (s.kind == Kind.LR) HoldMuteBtn(this, s.onAddr, sz(18f, 13f))
    else toggle("MUTE", s.onAddr, BtnStyle.MUTE, invert = true, color = C.MUTE, sp = sz(18f, 13f))
    mute.contentDescription = T("MUTE ${s.title}")
    col.addView(mute, lp(MATCH, dp(sz(48, 30))).m(dp(sz(8, 3)), dp(sz(6, 2)), dp(sz(8, 3)), dp(sz(10, 3))))
    if (k) col.setPadding(0, 0, 0, 0)
    // S: el dibujo es chico, pero responde en unos 44 dp (usa también el renglón del pico, que no se toca).
    solo?.let { b ->
        val r = android.graphics.Rect()
        col.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            r.set(0, 0, b.width, b.height)
            col.offsetDescendantRectToMyCoords(b, r)
            r.left = 0
            r.right = maxOf(r.right, dp(44))
            r.bottom = maxOf(r.bottom, r.top + dp(44))
            col.touchDelegate = android.view.TouchDelegate(r, b)
        }
    }
    return col
}

/** Color del recuadro de la tira maestra: el del sector o bus, apenas apagado para que se note sin gritar. */
private fun frameColor(c: Int): Int = (c and 0x00FFFFFF) or (0xA6 shl 24)

/** Texto en una sola línea que se achica (hasta minSp) en vez de partirse cuando la tira es angosta. */
fun android.widget.TextView.fitOneLine(minSp: Int) {
    maxLines = 1
    ellipsize = android.text.TextUtils.TruncateAt.END
    val max = (textSize / resources.displayMetrics.scaledDensity).toInt().coerceAtLeast(minSp + 1)
    setAutoSizeTextTypeUniformWithConfiguration(minSp, max, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
}

/**
 * MUTE con retención: hay que mantenerlo apretado 2 s para mutear (se llena una barra; si soltás antes, se cancela).
 * Si ya está muteado, un toque lo desmutea.
 */
class HoldMuteBtn(ctx: Context, private val addr: String, sp: Float) : Btn(ctx, "MUTE", BtnStyle.MUTE, sp) {
    private var progress = 0f
    private var start = 0L
    private var holding = false
    /** El toque actual ya muteó: al soltar no hay que hacer nada (si no, el UP lo desmuteaba al toque). */
    private var done = false
    private val p = android.graphics.Paint()
    private val tick = object : Runnable {
        override fun run() {
            if (!holding) return
            progress = ((android.os.SystemClock.uptimeMillis() - start) / HOLD_MS.toFloat()).coerceIn(0f, 1f)
            invalidate()
            if (progress >= 1f) {
                holding = false
                done = true
                progress = 0f
                text = T("MUTE")
                App.store.set(addr, 0)
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
            } else {
                postOnAnimation(this)
            }
        }
    }

    init {
        activeColor = C.MUTE
        maxLines = 1
        bind(addr) { v -> active = v.asI() == 0 }
    }

    private fun muted() = App.store.int(addr, 1) == 0

    override fun onTouchEvent(e: android.view.MotionEvent): Boolean {
        when (e.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                done = false
                if (!muted()) {
                    holding = true
                    start = android.os.SystemClock.uptimeMillis()
                    text = T("MANTENÉ…")
                    postOnAnimation(tick)
                }
            }
            android.view.MotionEvent.ACTION_UP -> {
                if (done) {
                    done = false
                } else if (holding) {
                    holding = false
                    progress = 0f
                    text = T("MUTE")
                    invalidate()
                } else if (muted() && e.x in 0f..width.toFloat() && e.y in 0f..height.toFloat()) {
                    App.store.set(addr, 1)
                }
            }
            android.view.MotionEvent.ACTION_CANCEL -> {
                holding = false
                progress = 0f
                text = T("MUTE")
                invalidate()
            }
        }
        return true
    }

    override fun onDraw(c: android.graphics.Canvas) {
        if (progress > 0f) {
            p.color = C.MUTE
            p.alpha = 170
            c.drawRect(0f, 0f, width * progress, height.toFloat(), p)
        }
        super.onDraw(c)
    }

    companion object {
        const val HOLD_MS = 2000L
    }
}

object Panels {
    private val DYN_MODES = listOf("COMP", "EXP")
    private val EQ_TYPES = listOf("LCut", "LShv", "PEQ", "VEQ", "HShv", "HCut")
    private val RATIOS = listOf("1.1", "1.3", "1.5", "2.0", "2.5", "3.0", "4.0", "5.0", "7.0", "10", "20", "100")

    fun build(ctx: Context, s: Strip, sec: Section): View = when (sec) {
        Section.CONFIG -> ctx.scroll(ctx.hwrap(config(ctx, s)))
        Section.GATE -> ctx.scroll(ctx.hwrap(gate(ctx, s.prefix)))
        Section.DYN -> ctx.scroll(ctx.hwrap(dyn(ctx, s.prefix)))
        Section.EQ -> eq(ctx, s.prefix, if (s.kind == Kind.CH) 4 else 6, s.kind == Kind.CH, s.selIdx(), s.rtaSource(), s.title)
        Section.SENDS -> sends(ctx, s)
    }

    private fun Context.knob(spec: Spec): KnobView {
        val k = KnobView(this, spec)
        k.layoutParams = lp(dp(sz(190, 160)), dp(sz(80, 66)))
        return k
    }

    private fun Context.knobRow(vararg specs: Spec): LinearLayout {
        val r = row()
        for (sp in specs) r.addView(knob(sp))
        return r
    }

    private fun Context.panelRoot(): LinearLayout {
        val root = col()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        return root
    }

    private fun Context.addCard(root: LinearLayout, title: String): LinearLayout {
        val c = card()
        c.addView(sectionTitle(title), lp(MATCH, dp(22)).m(b = dp(8)))
        root.addView(c, lp(MATCH, WRAP).m(b = dp(14)))
        return c
    }

    // ------------------------------------------------------------------ CONFIG

    private fun config(ctx: Context, s: Strip): View = with(ctx) {
        val root = panelRoot()
        // Bus de X Air: qué sale por la salida física AUX OUT con el mismo número, y desde qué punto.
        val out = AuxOut.of(s)
        if (out > 0) {
            val oc = addCard(root, "SALIDA FÍSICA  ·  AUX OUT $out")
            val r = row()
            r.addView(selector("SALE", AuxOut.srcAddr(out), AuxOut.SRC), lp(dp(sz(220, 180)), dp(56)))
            r.addView(selector("DESDE", AuxOut.posAddr(out), AuxOut.POS), lp(dp(sz(240, 190)), dp(56)).m(l = dp(14)))
            oc.addView(r)
            oc.addView(label("Lo que manda la consola por el conector AUX OUT $out de atrás. Para un monitor: el BUS $out, desde POST FADER.", 13f, C.TEXT_DIM, Gravity.START).also { it.maxLines = 2 }, lp(MATCH, WRAP).m(t = dp(8)))
        }

        val idCard = addCard(root, "IDENTIDAD")
        val r1 = row()

        val name = EditText(ctx)
        name.setTextColor(C.TEXT)
        name.background = rounded(C.BG, 10, C.LINE)
        name.typeface = FONT
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        name.setSingleLine()
        name.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        name.imeOptions = EditorInfo.IME_ACTION_DONE
        name.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(12))
        name.setPadding(dp(16), 0, dp(16), 0)
        name.hint = T("Nombre")
        name.bind(s.nameAddr) { v -> if (!name.hasFocus()) name.setText(v.toString()) }
        val ok = Btn(ctx, "OK", BtnStyle.LIGHT, 18f)
        ok.activeColor = C.GREEN
        val commit = {
            name.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(name.windowToken, 0)
            NameCommit.send(ctx, s.nameAddr, name.text.toString(), ok)
        }
        name.setOnEditorActionListener { _, id, _ ->
            if (id == EditorInfo.IME_ACTION_DONE) {
                commit()
                true
            } else false
        }
        ok.setOnClickListener { commit() }
        r1.addView(name, lp(dp(sz(260, 190)), dp(52)))
        r1.addView(ok, lp(dp(sz(84, 60)), dp(52)).m(l = dp(8), r = dp(sz(8, 14))))
        r1.addView(View(ctx), lp(0, 1, 1f))
        r1.addView(toggle("MUTE", s.onAddr, BtnStyle.MUTE, invert = true, color = C.MUTE, sp = 18f), lp(dp(sz(120, 92)), dp(52)))
        r1.addView(toggle("SOLO", s.soloAddr, color = C.SOLO, sp = 18f), lp(dp(sz(120, 92)), dp(52)).m(l = dp(sz(12, 8))))
        idCard.addView(r1)

        // LINK STEREO: une el canal con su par (1-2, 3-4…). En MEZCLA el par pasa a ser una sola tira.
        if (s.kind == Kind.CH) {
            val odd = if (s.idx % 2 == 1) s.idx else s.idx - 1
            if (odd + 1 <= App.console.channels) {
                val lr = row()
                val link = toggle("LINK STEREO  ${odd}-${odd + 1}", chLinkAddr(odd), color = C.SENDS, sp = 16f)
                lr.addView(link, lp(dp(sz(240, 190)), dp(48)))
                lr.addView(
                    label("Une los dos canales: fader, mute y EQ van juntos y en MEZCLA se ven como una sola tira.", 13f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL).also { it.maxLines = 2 },
                    (if (Layout.compact) lp(dp(270), dp(48)) else lp(0, dp(48), 1f)).m(l = dp(14))
                )
                idCard.addView(lr, lp(MATCH, WRAP).m(t = dp(12)))
            }
        }

        // Paleta de color (la misma de la consola): fila de llenos y fila de contorno.
        idCard.addView(sectionTitle("COLOR"), lp(MATCH, dp(20)).m(t = dp(14), b = dp(6)))
        val swatches = ArrayList<TextView>()
        for (rowIdx in 0..1) {
            val r = row()
            for (k in 0 until 8) {
                val ci = rowIdx * 8 + k
                val sw = label("", 15f)
                applyScribble(sw, ci)
                sw.contentDescription = COLOR_NAMES[ci]
                sw.isClickable = true
                sw.setOnClickListener { App.store.set(s.colorAddr, ci) }
                swatches.add(sw)
                r.addView(sw, lp(dp(54), dp(40)).m(r = dp(8)))
            }
            idCard.addView(r, lp(MATCH, WRAP).m(b = dp(8)))
        }
        idCard.bind(s.colorAddr) { v ->
            val cur = v.asI()
            for (i in swatches.indices) swatches[i].text = if (i == cur) "✓" else ""
        }

        if (s.kind == Kind.CH) {
            val p = s.prefix
            val isX32 = App.console.isX32

            val pre = addCard(root, "PREAMP")
            // ENTRADA FÍSICA del canal: se elige acá. GAIN y 48V siguen solos al preamp nuevo.
            val srcRow = row()
            srcRow.addView(selector("ENTRADA", s.sourceAddr, sourceOptions()), lp(dp(200), dp(56)))
            val dup = label("", 13f, C.YELLOW, Gravity.START or Gravity.CENTER_VERTICAL)
            dup.maxLines = 2
            val checkDup = {
                val mine = App.store.get(s.sourceAddr)?.asI()
                val others = stripsOfKind(Kind.CH).filter { it.idx != s.idx && App.store.get(it.sourceAddr)?.asI() == mine && mine != null }
                dup.text = if (others.isEmpty() || (isX32 && mine == 0)) "" else
                    "⚠ La misma entrada la usa también: " + others.joinToString(", ") { it.title } + "."
            }
            for (o in stripsOfKind(Kind.CH)) dup.bind(o.sourceAddr) { checkDup() }
            srcRow.addView(dup, lp(0, dp(56), 1f).m(l = dp(14)))
            pre.addView(srcRow, lp(MATCH, WRAP).m(b = dp(8)))
            val r3 = row()
            // GAIN y 48V dependen de la fuente del canal: se rearman cuando cambia.
            val gainSlot = FrameLayout(ctx)
            val phantomSlot = FrameLayout(ctx)
            val gainInfo = label("", 12f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL)
            var shownHa: String? = "?"
            val refreshHa: (Int) -> Unit = refresh@{ src ->
                val ha = s.headampFor(src)
                if (ha == shownHa) return@refresh
                shownHa = ha
                gainSlot.removeAllViews()
                phantomSlot.removeAllViews()
                if (ha == null) {
                    gainSlot.addView(label("SIN PREAMP\n(fuente sin ganancia)", 13f, C.TEXT_DIM).also { it.maxLines = 2 }, FrameLayout.LayoutParams(MATCH, MATCH))
                    gainInfo.text = ""
                    return@refresh
                }
                // Entradas de línea (XR12 CH 5-12, XR16 CH 9-16): -12…+20 dB; preamps de micrófono: -12…+60 dB.
                val gMax = App.console.gainMaxDb(ha)
                gainSlot.addView(knob(Spec("GAIN", "$ha/gain", def = 12f / (gMax + 12f)) { Fmt.db(Fmt.lin(-12f, gMax, it)) }), FrameLayout.LayoutParams(MATCH, MATCH))
                phantomSlot.addView(toggle("48V", "$ha/phantom", color = C.MUTE, sp = 17f), FrameLayout.LayoutParams(MATCH, MATCH))
                // Diagnóstico: si la consola no contesta por esa entrada, se avisa (y se ve la dirección usada).
                gainInfo.text = T("Preamp: $ha")
                gainInfo.setTextColor(C.TEXT_DIM)
                gainInfo.postDelayed({
                    if (shownHa == ha && App.store.get("$ha/gain") == null) {
                        gainInfo.text = T("Preamp: $ha · la consola no responde")
                        gainInfo.setTextColor(C.YELLOW)
                    }
                }, 2500)
            }
            gainSlot.bind(s.sourceAddr) { v -> refreshHa(v.asI()) }
            // X32: el preamp también depende del ruteo de entradas (local / AES50).
            if (isX32) for (ra in X32_IN_ROUTING) gainSlot.bind(ra) { App.store.get(s.sourceAddr)?.let { refreshHa(it.asI()) } }
            r3.addView(gainSlot, lp(dp(190), dp(80)))
            // X32 tiene TRIM digital por canal; en X Air la ganancia de entrada es solo el headamp.
            if (isX32) r3.addView(knob(Spec("TRIM", "$p/preamp/trim", def = 0.5f, bipolar = true) { Fmt.db(Fmt.lin(-18f, 18f, it)) }))
            r3.addView(knob(Spec("LOW CUT", "$p/preamp/hpf", def = 0f) { Fmt.hz(Fmt.log(20f, 400f, it)) }))
            pre.addView(r3)
            pre.addView(gainInfo, lp(MATCH, dp(18)))
            val r4 = row()
            r4.addView(toggle("LOW CUT", "$p/preamp/hpon", sp = 17f), lp(dp(120), dp(50)).m(r = dp(12)))
            r4.addView(phantomSlot, lp(dp(100), dp(50)).m(r = dp(12)))
            r4.addView(toggle("Ø PHASE", "$p/preamp/invert", sp = 17f), lp(dp(120), dp(50)).m(r = dp(12)))
            r4.addView(toggle("MAIN LR", s.lrAssignAddr, sp = 17f), lp(dp(130), dp(50)))
            pre.addView(r4, lp(MATCH, WRAP).m(t = dp(8)))

            val grp = addCard(root, "GRUPOS")
            val r5 = row()
            r5.addView(label("DCA", 15f, C.TEXT_DIM), lp(dp(50), dp(46)))
            for (i in 0 until App.console.dcas) r5.addView(bitToggle("${i + 1}", "$p/grp/dca", i), lp(dp(46), dp(46)).m(r = dp(6)))
            grp.addView(r5)
            val r6 = row()
            r6.addView(label("MUTE", 15f, C.TEXT_DIM), lp(dp(50), dp(46)))
            for (i in 0 until App.console.muteGroups) r6.addView(bitToggle("${i + 1}", "$p/grp/mute", i, C.MUTE), lp(dp(46), dp(46)).m(r = dp(6)))
            grp.addView(r6, lp(MATCH, WRAP).m(t = dp(8)))
        }
        root
    }

    // ------------------------------------------------------------------ GATE / DYN

    private fun keySource(ctx: Context, addr: String): View = with(ctx) {
        val key = label("", 15f, C.TEXT_DIM)
        key.maxLines = 2
        key.background = rounded(C.SURFACE2, 10)
        key.bind(addr) { v ->
            val x = v.asI()
            key.text = T("KEY SOURCE\n") + App.console.keySourceName(x)
        }
        key.layoutParams = lp(dp(150), dp(56)).m(l = dp(16))
        key
    }

    private fun gate(ctx: Context, p: String): View = with(ctx) {
        val b = "$p/gate"
        val root = panelRoot()
        val main = addCard(root, "GATE")
        val top = row()
        top.addView(onOff("$b/on"), lp(dp(120), dp(52)))
        top.addView(selector("TIPO", "$b/mode", App.console.gateModes), lp(dp(180), dp(52)).m(l = dp(14)))
        main.addView(top)
        val mid = row()
        mid.addView(DynGraphView(ctx, p, true), lp(dp(220), dp(190)))
        // Cuánto está cerrando el gate (X Air).
        GrMeterView.index(p, true).let { if (it >= 0) mid.addView(GrMeterView(ctx, it, C.GREEN), lp(dp(44), dp(190)).m(l = dp(8))) }
        val knobs = col()
        knobs.addView(knobRow(
            Spec("THRESHOLD", "$b/thr", def = 0f) { Fmt.db(Fmt.lin(-80f, 0f, it)) },
            Spec("RANGE", "$b/range", def = 1f) { Fmt.db(Fmt.lin(3f, 60f, it)) }
        ))
        knobs.addView(knobRow(
            Spec("ATTACK", "$b/attack", def = 0.2f) { Fmt.ms(Fmt.lin(0f, 120f, it)) },
            Spec("HOLD", "$b/hold", def = 0.5f) { Fmt.ms(Fmt.log(0.02f, 2000f, it)) },
            Spec("RELEASE", "$b/release", def = 0.5f) { Fmt.ms(Fmt.log(5f, 4000f, it)) }
        ))
        mid.addView(knobs, lp(WRAP, WRAP).m(l = dp(20)))
        main.addView(mid, lp(MATCH, WRAP).m(t = dp(12)))

        val key = addCard(root, "SIDECHAIN")
        val r = row()
        r.addView(knob(Spec("FILTRO", "$b/filter/f", def = 0.5f) { Fmt.hz(Fmt.log(20f, 20000f, it)) }))
        r.addView(toggle("FILTRO", "$b/filter/on", sp = 17f), lp(dp(110), dp(52)))
        r.addView(keySource(ctx, "$b/keysrc"))
        key.addView(r)
        root
    }

    private fun dyn(ctx: Context, p: String): View = with(ctx) {
        val b = "$p/dyn"
        val root = panelRoot()
        val main = addCard(root, "DINÁMICA")
        val top = row()
        top.addView(onOff("$b/on"), lp(dp(120), dp(52)))
        top.addView(selector("TIPO", "$b/mode", DYN_MODES), lp(dp(160), dp(52)).m(l = dp(14)))
        top.addView(View(ctx), lp(dp(sz(0, 10)), 1, 1f))
        top.addView(choice("$b/auto", listOf("MANUAL", "AUTO")))
        top.addView(choice("$b/env", listOf("LIN", "LOG")), lp(WRAP, WRAP).m(l = dp(10)))
        top.addView(choice("$b/det", listOf("PEAK", "RMS")), lp(WRAP, WRAP).m(l = dp(10)))
        main.addView(top)
        val mid = row()
        mid.addView(DynGraphView(ctx, p, false), lp(dp(220), dp(190)))
        // Cuánto está comprimiendo (X Air).
        GrMeterView.index(p, false).let { if (it >= 0) mid.addView(GrMeterView(ctx, it, C.YELLOW), lp(dp(44), dp(190)).m(l = dp(8))) }
        val knobs = col()
        // Perillas de a 3 por fila: con 4 por fila, en el detalle del MAIN (riel + tira a la izquierda)
        // GAIN y MIX quedaban cortadas a la derecha en la Tab A8 (Joaquín, 15/12/2026).
        knobs.addView(knobRow(
            Spec("THRESHOLD", "$b/thr", def = 1f) { Fmt.db(Fmt.lin(-60f, 0f, it)) },
            Spec("RATIO", "$b/ratio", steps = 12, def = 3f / 11f) { RATIOS[it.toInt().coerceIn(0, 11)] + " : 1" },
            Spec("KNEE", "$b/knee", def = 0f) { Fmt.num(Fmt.lin(0f, 5f, it)) }
        ))
        knobs.addView(knobRow(
            Spec("ATTACK", "$b/attack", def = 0.2f) { Fmt.ms(Fmt.lin(0f, 120f, it)) },
            Spec("HOLD", "$b/hold", def = 0.5f) { Fmt.ms(Fmt.log(0.02f, 2000f, it)) },
            Spec("RELEASE", "$b/release", def = 0.5f) { Fmt.ms(Fmt.log(5f, 4000f, it)) }
        ))
        knobs.addView(knobRow(
            Spec("GAIN", "$b/mgain", def = 0f) { Fmt.db(Fmt.lin(0f, 24f, it)) },
            Spec("MIX", "$b/mix", def = 1f) { Fmt.pct(Fmt.lin(0f, 100f, it)) }
        ))
        mid.addView(knobs, lp(WRAP, WRAP).m(l = dp(20)))
        main.addView(mid, lp(MATCH, WRAP).m(t = dp(12)))

        val key = addCard(root, "SIDECHAIN")
        val r = row()
        r.addView(knob(Spec("FILTRO", "$b/filter/f", def = 0.5f) { Fmt.hz(Fmt.log(20f, 20000f, it)) }))
        r.addView(toggle("FILTRO", "$b/filter/on", sp = 17f), lp(dp(110), dp(52)))
        // El MAIN no tiene key source (X Air /lr/dyn y X32 /main/st/dyn no traen keysrc).
        val isMain = p == "/lr" || p.startsWith("/main/")
        if (!isMain) r.addView(keySource(ctx, "$b/keysrc"))
        key.addView(r)

        // ORDEN del compresor respecto del EQ. X32/M32: /…/dyn/pos PRE|POST (X32CfgMain.h, P.-G. Maillot).
        // X Air: el orden lo fija la consola (no hay dirección para cambiarlo).
        val ord = addCard(root, "ORDEN")
        val orow = row()
        if (App.console.isX32 && !p.startsWith("/mtx")) {
            orow.addView(choice("$b/pos", listOf("COMP → EQ", "EQ → COMP")))
            orow.addView(label("Si el compresor trabaja antes o después del EQ.", 13f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL).also { it.maxLines = 2 }, lp(dp(260), dp(48)).m(l = dp(14)))
        } else {
            orow.addView(label("En las X Air el orden de la tira lo fija la consola: no se puede cambiar desde ninguna app.", 13f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL).also { it.maxLines = 2 }, lp(dp(520), dp(40)))
        }
        ord.addView(orow)
        root
    }

    // ------------------------------------------------------------------ EQ

    private fun eq(ctx: Context, p: String, bands: Int, hpf: Boolean, sel: Int, rtaSrc: Int? = null, rtaTitle: String = ""): View = with(ctx) {
        val root = col()
        // Celular: botones y perillas más chicos, para que el gráfico tenga alto de verdad.
        root.setPadding(dp(sz(20, 8)), dp(sz(14, 5)), dp(sz(20, 8)), dp(sz(12, 5)))

        val graph = EqGraphView(ctx, p, bands, hpf)
        val names = if (bands == 4) listOf("LOW", "LO MID", "HI MID", "HIGH")
        else listOf("LOW", "LOW 2", "LO MID", "HI MID", "HIGH 2", "HIGH")
        val bandBtns = HashMap<Int, Btn>()
        val bottom = row()
        bottom.background = rounded(C.SURFACE, 14)
        bottom.setPadding(dp(sz(16, 8)), 0, dp(sz(16, 8)), 0)

        val select: (Int) -> Unit = { band ->
            graph.selected = band
            graph.invalidate()
            for ((k, btn) in bandBtns) btn.active = k == band
            bottom.removeAllViews()
            if (band == 0) {
                bottom.addView(toggle("LOW CUT", "$p/preamp/hpon", sp = sz(17f, 13f)), lp(dp(sz(130, 96)), dp(sz(50, 40))))
                bottom.addView(knob(Spec("FREQ", "$p/preamp/hpf", def = 0f) { Fmt.hz(Fmt.log(20f, 400f, it)) }), lp(dp(sz(220, 150)), dp(sz(80, 58))).m(l = dp(sz(24, 14))))
            } else {
                val e = "$p/eq/$band"
                bottom.addView(selector("TIPO", "$e/type", EQ_TYPES), lp(dp(sz(140, 104)), dp(sz(54, 46))))
                bottom.addView(knob(Spec("FREQ", "$e/f", def = 0.5f) { Fmt.hz(Fmt.log(20f, 20000f, it)) }), lp(dp(sz(210, 146)), dp(sz(80, 58))).m(l = dp(sz(20, 12))))
                bottom.addView(knob(Spec("GAIN", "$e/g", def = 0.5f, bipolar = true) { Fmt.db(Fmt.lin(-15f, 15f, it)) }), lp(dp(sz(190, 140)), dp(sz(80, 58))))
                bottom.addView(knob(Spec("Q", "$e/q", def = 0.5f) { Fmt.num(Fmt.log(10f, 0.3f, it)) }), lp(dp(sz(190, 110)), dp(sz(80, 58))))
            }
        }
        graph.onSelect = { select(it) }

        val top = row()
        top.addView(onOff("$p/eq/on").also { if (Layout.compact) it.textSize = 13f }, lp(dp(sz(120, 74)), dp(sz(46, 32))))
        top.addView(View(ctx), lp(dp(sz(20, 6)), 1))
        if (hpf) {
            val b = Btn(ctx, "LOW CUT", BtnStyle.TAB, sz(16f, 12f))
            b.setOnClickListener { select(0) }
            bandBtns[0] = b
            top.addView(b, lp(dp(sz(100, 62)), dp(sz(42, 32))).m(r = dp(sz(6, 2))))
        }
        for (i in 1..bands) {
            val b = Btn(ctx, names[i - 1], BtnStyle.TAB, sz(16f, 12f))
            b.setOnClickListener { select(i) }
            bandBtns[i] = b
            top.addView(b, lp(dp(sz(92, 56)), dp(sz(42, 32))).m(r = dp(sz(6, 2))))
        }
        top.addView(View(ctx), lp(0, 1, 1f))
        // Acople detectado en el RTA: se sugiere un corte angosto en esa frecuencia (se aplica solo si lo tocás).
        val fb = Btn(ctx, "", BtnStyle.LIGHT, sz(14f, 12f))
        fb.activeColor = C.RED
        fb.active = true
        fb.maxLines = 1
        fb.visibility = View.GONE
        var fbHz = 0f
        graph.onFeedback = { hz ->
            fbHz = hz
            fb.visibility = if (hz > 0f) View.VISIBLE else View.GONE
            if (hz > 0f) fb.text = T("✂ CORTAR ${Fmt.hz(hz)}")
        }
        fb.setOnClickListener {
            if (fbHz <= 0f) return@setOnClickListener
            val band = cutFeedback(p, bands, fbHz)
            if (band < 0) Toast.makeText(ctx, T("No hay una banda libre para el corte: liberá una (ganancia en 0 dB)."), Toast.LENGTH_LONG).show()
            else {
                select(band)
                Toast.makeText(ctx, T("Corte en ${Fmt.hz(fbHz)} (banda ${names[band - 1]}). Si sigue, tocá de nuevo para cortar más."), Toast.LENGTH_SHORT).show()
            }
        }
        top.addView(fb, lp(dp(sz(190, 130)), dp(sz(42, 32))).m(r = dp(sz(6, 4))))
        val rta = Btn(ctx, "RTA", BtnStyle.OUTLINE, sz(15f, 12f))
        rta.activeColor = C.SENDS
        rta.active = rtaOn
        graph.rtaOn = rtaOn
        rta.setOnClickListener {
            rtaOn = !rtaOn
            rta.active = rtaOn
            graph.rtaOn = rtaOn
            App.client?.setRta(rtaOn)
        }
        top.addView(rta, lp(dp(sz(72, 46)), dp(sz(42, 32))).m(l = dp(sz(0, 6)), r = dp(sz(6, 4))))
        // De qué es el espectro (X Air: la app pone la fuente del RTA en esta tira).
        // En celular no entra: la tira de la izquierda ya dice qué canal es.
        if (rtaSrc != null && !Layout.compact) {
            top.addView(label("RTA: $rtaTitle", 13f, C.SENDS, Gravity.CENTER).also { it.maxLines = 1 }, lp(dp(110), dp(42)).m(r = dp(6)))
        }
        val rst = Btn(ctx, "RESET", BtnStyle.OUTLINE, sz(15f, 12f))
        rst.setOnClickListener {
            AlertDialog.Builder(ctx, C.DIALOG)
                .setMessage(T("¿Poner el EQ plano? Todas las bandas vuelven a 0 dB con su tipo, frecuencia y Q de fábrica."))
                .setPositiveButton(T("Resetear")) { _, _ -> EqDefaults.reset(p, bands) }
                .setNegativeButton(T("Cancelar"), null)
                .show()
        }
        top.addView(rst, lp(dp(sz(90, 56)), dp(sz(42, 32))))
        root.addView(hwrap(top))
        root.addView(graph, lp(MATCH, 0, 1f).m(t = dp(sz(10, 4)), b = dp(sz(10, 4))))
        root.addView(hwrap(bottom), lp(MATCH, dp(sz(96, 60))))
        select(1)
        // El RTA de la consola muestra el canal seleccionado: lo seleccionamos y pedimos el RTA mientras el EQ esté a la vista.
        root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            private var prevSrc: Int? = null

            override fun onViewAttachedToWindow(v: View) {
                if (sel >= 0) App.store.set("/-stat/selidx", sel)
                // X Air: el RTA muestra la fuente elegida en la consola (por defecto MAIN LR). La ponemos en esta tira
                // y al salir la devolvemos como estaba.
                if (rtaSrc != null) {
                    prevSrc = App.store.get(RTA_SOURCE)?.asI()
                    App.store.set(RTA_SOURCE, rtaSrc)
                }
                App.client?.setRta(rtaOn)
            }

            override fun onViewDetachedFromWindow(v: View) {
                App.client?.setRta(false)
                val prev = prevSrc
                if (rtaSrc != null && prev != null && prev != rtaSrc) App.store.set(RTA_SOURCE, prev)
            }
        })
        root
    }

    /** RTA prendido/apagado (se recuerda mientras la app está abierta). */
    var rtaOn = true

    /**
     * Corte de acople: si ya hay una banda PEQ cortando cerca (±1/6 de octava), la baja 3 dB más;
     * si no, usa la banda libre (PEQ/VEQ en 0 dB) más cercana: PEQ, -6 dB, Q 8 (angosto).
     * Devuelve la banda usada o -1 si no hay ninguna libre.
     */
    fun cutFeedback(p: String, bands: Int, hz: Float): Int {
        val st = App.store
        val target = Fmt.logInv(20f, 20000f, hz).coerceIn(0f, 1f)
        val near = 1f / 18f // 1/6 de octava en la escala de 10 octavas
        for (b in 1..bands) {
            val type = st.int("$p/eq/$b/type", 2)
            val g = Fmt.lin(-15f, 15f, st.float("$p/eq/$b/g", 0.5f))
            if (type == 2 && g < -0.5f && Math.abs(st.float("$p/eq/$b/f", 0.5f) - target) < near) {
                st.set("$p/eq/$b/g", ((g - 3f).coerceAtLeast(-15f) + 15f) / 30f)
                if (st.int("$p/eq/on", 1) == 0) st.set("$p/eq/on", 1)
                return b
            }
        }
        var best = -1
        var dist = 2f
        for (b in 1..bands) {
            val type = st.int("$p/eq/$b/type", 2)
            val g = Fmt.lin(-15f, 15f, st.float("$p/eq/$b/g", 0.5f))
            val free = (type == 2 || type == 3) && Math.abs(g) < 0.5f
            if (!free) continue
            val d = Math.abs(st.float("$p/eq/$b/f", 0.5f) - target)
            if (d < dist) {
                dist = d
                best = b
            }
        }
        if (best < 0) return -1
        st.set("$p/eq/$best/type", 2)
        st.set("$p/eq/$best/f", target)
        st.set("$p/eq/$best/g", (-6f + 15f) / 30f)
        st.set("$p/eq/$best/q", Fmt.logInv(10f, 0.3f, 8f))
        if (st.int("$p/eq/on", 1) == 0) st.set("$p/eq/on", 1)
        return best
    }

    // ------------------------------------------------------------------ ENVÍOS

    private fun sends(ctx: Context, s: Strip): View = with(ctx) {
        val root = row()
        root.gravity = Gravity.TOP
        root.setPadding(dp(12), dp(10), dp(12), dp(10))
        val targets = ArrayList<SendTarget>()
        for (i in 1..App.console.buses) targets.add(SendTarget(bus = i))
        for (i in 1..App.console.fxSends) targets.add(SendTarget(fx = i))
        for (t in targets) {
            val mixIdx = if (t.bus > 0) t.bus else 6 + t.fx
            val addr = "${s.prefix}/mix/${Fmt.two(mixIdx)}/level"
            val c = col()
            c.gravity = Gravity.CENTER_HORIZONTAL
            c.background = rounded(C.SURFACE, 12)
            c.setPadding(dp(4), 0, dp(4), 0)
            // Nombre del destino: "1-JUANCITO" (con el color del bus) o "FX1 · Hall Reverb".
            val title = label(t.label, 14f, if (t.fx > 0) C.ACCENT else C.SENDS)
            title.maxLines = 2
            title.ellipsize = android.text.TextUtils.TruncateAt.END
            c.addView(title, lp(MATCH, dp(40)).m(t = dp(6)))
            val vtxt = label("", 13f, C.TEXT)
            c.addView(vtxt, lp(MATCH, dp(20)))
            val f = FaderView(ctx)
            f.fillColor = if (t.fx > 0) C.ACCENT else C.SENDS
            if (t.bus > 0) {
                title.bind(t.nameAddr!!) { v -> title.text = t.display(v.toString()) }
                title.bind(Strip(Kind.BUS, t.bus).colorAddr) { v ->
                    val col = BusColor.of(v.asI())
                    title.setTextColor(col)
                    f.fillColor = col
                    f.invalidate()
                }
            } else {
                title.bind("/fx/${t.fx}/type") { v -> title.text = Fx.label(t.fx, v.asI()) }
            }
            f.bind(addr) { x ->
                val fl = x.asF()
                f.setValue(fl)
                vtxt.text = Fmt.faderDb(fl)
            }
            f.onUserChange = {
                App.store.set(addr, it)
                vtxt.text = Fmt.faderDb(it)
            }
            c.addView(f, lp(MATCH, 0, 1f).m(b = dp(8)))
            root.addView(c, lp(0, MATCH, 1f).m(dp(3), 0, dp(3), 0))
        }
        root
    }

    // ------------------------------------------------------------------ EFFECTS / otros

    /** FX que se está editando en EFECTOS (se recuerda al cambiar de pestaña). */
    private var fxSel = 1

    fun effects(ctx: Context): View = with(ctx) {
        val root = row()
        root.gravity = Gravity.TOP
        root.setBackgroundColor(C.BG)
        root.setPadding(dp(10), dp(10), dp(10), dp(10))
        val n = App.console.fxUnits
        if (fxSel > n) fxSel = 1

        val editor = FrameLayout(ctx)
        val list = col()
        val tiles = ArrayList<Btn>()
        for (i in 1..n) {
            val b = Btn(ctx, "FX $i", BtnStyle.LIGHT, 16f)
            b.maxLines = 2
            b.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            b.setPadding(dp(14), 0, dp(10), 0)
            b.ellipsize = android.text.TextUtils.TruncateAt.END
            b.bind("/fx/$i/type") { v -> b.text = T("FX $i\n") + Fx.typeName(i, v.asI()) }
            b.active = i == fxSel
            b.setOnClickListener {
                fxSel = i
                for (k in tiles.indices) tiles[k].active = k + 1 == i
                editor.removeAllViews()
                editor.addView(fxEditor(ctx, i), FrameLayout.LayoutParams(MATCH, MATCH))
            }
            tiles.add(b)
            list.addView(b, lp(MATCH, dp(if (n > 4) 60 else 72)).m(b = dp(8)))
        }
        root.addView(scroll(list), lp(dp(240), MATCH).m(r = dp(10)))
        editor.addView(fxEditor(ctx, fxSel), FrameLayout.LayoutParams(MATCH, MATCH))
        root.addView(editor, lp(0, MATCH, 1f))
        root
    }

    private fun fxEditor(ctx: Context, n: Int): View = with(ctx) {
        val root = panelRoot()
        root.setPadding(0, 0, 0, 0)
        val typeAddr = "/fx/$n/type"

        // --- tipo de efecto + retorno
        val head = addCard(root, "FX $n")
        val r = row()
        val typeBtn = Btn(ctx, "—", BtnStyle.LIGHT, 18f)
        typeBtn.maxLines = 2
        typeBtn.gravity = Gravity.CENTER_VERTICAL or Gravity.START
        typeBtn.setPadding(dp(16), 0, dp(16), 0)
        typeBtn.bind(typeAddr) { v -> typeBtn.text = T("EFECTO  ▾\n") + Fx.typeName(n, v.asI()) }
        typeBtn.setOnClickListener {
            val pm = PopupMenu(ctx, typeBtn)
            Fx.typeOptions(n).forEachIndexed { i, name -> pm.menu.add(0, i, i, name) }
            pm.setOnMenuItemClickListener { item ->
                App.store.set(typeAddr, item.itemId)
                // Los parámetros cambian con el tipo: se vuelven a pedir.
                typeBtn.postDelayed({
                    for (k in 1..64) App.store.forget("/fx/$n/par/${Fmt.two(k)}")
                    for (k in 1..16) App.client?.query("/fx/$n/par/${Fmt.two(k)}")
                }, 400)
                true
            }
            pm.show()
        }
        r.addView(typeBtn, lp(dp(260), dp(60)))
        val rtn = Fx.returnPrefix(n)
        if (rtn != null) {
            r.addView(knob(Spec("RETORNO", "$rtn/mix/fader", def = 0.75f) { Fmt.faderDb(it) + " dB" }), lp(dp(190), dp(80)).m(l = dp(16)))
            if (!App.console.isX32) r.addView(knob(Spec("SEND MASTER", "/fxsend/$n/mix/fader", def = 0.75f) { Fmt.faderDb(it) + " dB" }))
            r.addView(View(ctx), lp(0, 1, 1f))
            r.addView(toggle("MUTE", "$rtn/mix/on", BtnStyle.MUTE, invert = true, color = C.MUTE, sp = 17f), lp(dp(100), dp(52)))
        } else {
            r.addView(label("insert", 15f, C.TEXT_DIM), lp(dp(100), dp(52)).m(l = dp(16)))
        }
        head.addView(r)

        // --- parámetros (se rearman cuando cambia el tipo)
        val parCard = addCard(root, "PARÁMETROS")
        val grid = col()
        parCard.addView(grid)
        var shown: String? = "?"
        grid.bind(typeAddr) { v ->
            val abbr = Fx.abbr(n, v.asI())
            if (abbr == shown) return@bind
            shown = abbr
            grid.removeAllViews()
            val pars = Fx.params(abbr)
            for (chunk in pars.indices.chunked(4)) {
                val kr = row()
                for (i in chunk) kr.addView(knob(Fx.spec(n, i, pars[i])))
                grid.addView(kr)
            }
        }
        root.addView(
            label("Doble toque en una perilla = valor inicial. Los cambios van directo a la consola.", 13f, C.TEXT_DIM, Gravity.START),
            lp(MATCH, dp(24))
        )
        scroll(hwrap(root))
    }

    fun placeholder(ctx: Context, what: String): View = with(ctx) {
        val v = label("$what — próxima versión", 20f, C.TEXT_DIM)
        v.setBackgroundColor(C.BG)
        v
    }
}

/**
 * Cambio de nombre con confirmación: manda el nombre, se lo vuelve a pedir a la consola
 * y, si no coincide, reintenta (hasta 3 veces). El botón muestra … / ✓.
 */
object NameCommit {
    fun send(ctx: Context, addr: String, raw: String, ok: Btn, attempt: Int = 1) {
        val txt = raw.trim().take(12)
        ok.text = "…"
        ok.active = false
        App.store.set(addr, txt)
        ok.postDelayed({
            App.store.forget(addr)
            App.client?.query(addr)
        }, 700)
        ok.postDelayed({
            val v = App.store.get(addr)?.toString()
            when {
                v == txt -> {
                    ok.text = "✓"
                    ok.active = true
                    ok.postDelayed({
                        ok.text = T("OK")
                        ok.active = false
                    }, 2000)
                }
                attempt < 3 -> send(ctx, addr, txt, ok, attempt + 1)
                else -> {
                    ok.text = T("OK")
                    Toast.makeText(ctx, T("La consola no confirmó el nombre. Revisá la conexión y tocá OK de nuevo."), Toast.LENGTH_LONG).show()
                }
            }
        }, 1700)
    }
}

/** Mantener apretado el nombre de una tira → mini panel de envíos (lo muestra MainActivity encima de todo). */
object StripSends {
    var onShow: ((Strip) -> Unit)? = null

    fun show(anchor: View, s: Strip) {
        anchor.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
        onShow?.invoke(s)
    }

    /** Destinos con envío desde esta tira: buses y (en X Air) FX 1-4. */
    fun targets(s: Strip): List<SendTarget> {
        val t = ArrayList<SendTarget>()
        for (b in 1..App.console.buses) t.add(SendTarget(bus = b))
        for (f in 1..App.console.fxSends) t.add(SendTarget(fx = f))
        return t.filter { s.sendAddr(it) != null }
    }

    /**
     * Tira anterior / siguiente para las flechas ‹ › del panel (mismo orden que las del detalle;
     * un par linkeado cuenta como una sola tira). Da la vuelta al llegar al final.
     */
    fun neighbor(s: Strip, dir: Int): Strip {
        val links = if (s.kind == Kind.CH) linkedPairs() else emptySet()
        val list = ArrayList<Strip>()
        for (x in stripsOfKind(s.kind)) {
            if (s.kind == Kind.CH && x.idx % 2 == 0 && (x.idx - 1) in links) continue
            list.add(if (s.kind == Kind.CH && x.idx % 2 == 1 && x.idx in links && x.idx < App.console.channels) x.copy(pair = true) else x)
        }
        var i = list.indexOfFirst { it.idx == s.idx || (it.pair && it.idx + 1 == s.idx) }
        if (i < 0 || list.isEmpty()) return s
        for (k in 1..list.size) {
            i = (i + dir + list.size) % list.size
            if (targets(list[i]).isNotEmpty()) return list[i]
        }
        return s
    }
}

/**
 * Mini panel con los envíos de una tira (canal, AUX o FX RTN) a cada bus y FX, con nombre y color del bus
 * y un fader para moverlos ahí mismo. Igual que StripSendsPanel en iOS.
 */
fun Context.stripSendsPanel(s: Strip, onStep: ((Int) -> Unit)? = null): View {
    val list = StripSends.targets(s)
    val box = col()
    box.background = rounded(C.SURFACE, 14, C.LINE)
    box.setPadding(dp(10), dp(4), dp(4), dp(10))
    box.isClickable = true // los toques adentro no cierran el panel
    val head = label("ENVÍOS · ${s.title}", sz(16f, 13f), Sector.of(s.kind), Gravity.START or Gravity.CENTER_VERTICAL)
    // El nombre largo se achica (y si no entra se corta) antes de llegar a las flechas.
    head.fitOneLine(9)
    head.ellipsize = android.text.TextUtils.TruncateAt.END
    head.bind(s.nameAddr) { v ->
        val n = v.toString().trim()
        head.text = if (n.isEmpty()) T("ENVÍOS · ${s.title}") else T("ENVÍOS · ${s.title} · $n")
    }
    val top = row()
    top.gravity = Gravity.CENTER_VERTICAL
    val titles = col()
    titles.addView(head, lp(MATCH, dp(sz(24, 20))))
    titles.addView(label("Tocá afuera para cerrar", sz(13f, 12f), C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL), lp(MATCH, dp(sz(18, 16))))
    top.addView(titles, lp(0, WRAP, 1f))
    if (onStep != null) {
        // ‹ › chiquitas, pero con zona de toque de 44 dp; tocarlas no cierra el panel.
        for ((glyph, dir) in listOf("‹" to -1, "›" to 1)) {
            val hit = FrameLayout(this)
            hit.isClickable = true
            hit.contentDescription = Lang.t(if (dir < 0) "Canal anterior" else "Canal siguiente")
            val b = Btn(this, glyph, BtnStyle.OUTLINE, sz(18f, 16f))
            b.isClickable = false
            b.isFocusable = false
            b.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            hit.addView(b, FrameLayout.LayoutParams(dp(sz(34, 30)), dp(sz(30, 28)), Gravity.CENTER))
            hit.setOnClickListener { onStep(dir) }
            top.addView(hit, lp(dp(44), dp(44)))
        }
    }
    box.addView(top, lp(MATCH, dp(44)))

    val r = row()
    r.gravity = Gravity.TOP
    for (t in list) {
        val addr = s.sendAddr(t) ?: continue
        val c = col()
        c.background = stripBg(if (C.skin == Skin.GRAFITO) 0 else C.LINE)
        c.setPadding(dp(3), dp(4), dp(3), dp(4))
        val color = if (t.fx > 0) Sector.FXSEND else C.SENDS
        val name = label(t.label, sz(13f, 11f), color)
        if (t.fx == 0) name.fitOneLine(7)
        name.setPadding(dp(2), 0, dp(2), 0)
        if (t.fx > 0) {
            // En dos renglones ("FX1" / "Hall Reverb"): en uno solo no se leía.
            name.maxLines = 2
            name.ellipsize = android.text.TextUtils.TruncateAt.END
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, sz(12f, 10f))
            name.bind("/fx/${t.fx}/type") { v -> name.text = "FX${t.fx}\n" + Fx.typeName(t.fx, v.asI()) }
        }
        else name.bind(t.nameAddr!!) { v -> name.text = t.display(v.toString()) }
        c.addView(name, lp(MATCH, dp(sz(32, 26))))
        val db = label("", sz(12f, 10f), color)
        db.fitOneLine(7)
        c.addView(db, lp(MATCH, dp(sz(18, 14))))
        val fader = FaderView(this)
        fader.fillColor = color
        if (t.bus > 0) {
            fader.bind(Strip(Kind.BUS, t.bus).colorAddr) { v ->
                val bc = BusColor.of(v.asI())
                fader.fillColor = bc
                fader.invalidate()
                name.setTextColor(bc)
                db.setTextColor(bc)
            }
        }
        fader.bind(addr) { v ->
            fader.setValue(v.asF())
            db.text = Fmt.faderDb(v.asF())
        }
        fader.onUserChange = { f ->
            App.store.set(addr, f)
            db.text = Fmt.faderDb(f)
        }
        c.addView(fader, lp(MATCH, 0, 1f))
        r.addView(c, lp(dp(sz(78, 62)), MATCH).m(r = dp(4)))
    }
    val hs = android.widget.HorizontalScrollView(this)
    hs.isHorizontalScrollBarEnabled = false
    hs.isFillViewport = true
    hs.addView(r, FrameLayout.LayoutParams(WRAP, MATCH))
    box.addView(hs, lp(MATCH, 0, 1f).m(t = dp(4)))
    return box
}

/**
 * Salidas físicas AUX OUT de X Air (Parameters.txt fw 1.14: /routing/aux/01..06/src y /pos).
 * Hay tantas como buses tenga el modelo (XR12 2, XR16 4, XR18 6). En X32 no se muestra.
 */
object AuxOut {
    val SRC: List<String> = (1..16).map { "CH ${Fmt.two(it)}" } + listOf("AUX L", "AUX R") +
        (1..4).flatMap { listOf("FX$it L", "FX$it R") } + (1..6).map { "BUS $it" } + (1..4).map { "FX SEND $it" } +
        listOf("MAIN L", "MAIN R") + (1..18).map { "USB $it" }
    val POS = listOf(
        "ENTRADA ANALÓG.", "ENTR. ANALÓG. + MUTE", "ENTRADA", "ENTRADA + MUTE", "PRE EQ", "PRE EQ + MUTE",
        "POST EQ", "POST EQ + MUTE", "PRE FADER", "PRE FADER + MUTE", "POST FADER"
    )

    fun srcAddr(n: Int) = "/routing/aux/${Fmt.two(n)}/src"
    fun posAddr(n: Int) = "/routing/aux/${Fmt.two(n)}/pos"

    /** Número de AUX OUT para este bus (0 = no tiene). */
    fun of(s: Strip): Int = if (s.kind == Kind.BUS && !App.console.isX32 && s.idx in 1..minOf(6, App.console.buses)) s.idx else 0
}
