package ar.joaquin.airmix

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    enum class Tab(private val raw: String) {
        MIX("MEZCLA"), FX("EFECTOS"), METERS("MEDIDORES"), ROOM("SALA"), SCENES("ESCENAS");
        val label: String get() = Lang.t(raw)
    }

    companion object {
        private const val REQ_SAVE = 41
        private const val REQ_OPEN = 42
        private const val REQ_SETLIST = 43
        private const val REQ_RECOVER = 44
    }

    private var tab = Tab.MIX
    private var layers: List<Layer> = emptyList()
    private var layerIdx = 0
    private var sends = SendTarget.MAIN
    private var detail: Strip? = null
    private var section = Section.CONFIG

    private lateinit var content: FrameLayout
    private lateinit var notesPanel: View
    private lateinit var notesEdit: EditText
    private lateinit var timerLabel: TextView
    private var lastTimerText = ""
    private var pendingExport: String? = null
    private lateinit var rail: LinearLayout
    private lateinit var conn: Btn
    private lateinit var wifi: WifiView
    private lateinit var overlay: FrameLayout
    private var wifiTick = 0
    private lateinit var soloChip: Btn
    private lateinit var clipChip: Btn
    private var shownLinks: Set<Int> = emptySet()
    private var linkTick = 0
    private val tabBtns = HashMap<Tab, Btn>()
    private val layerBtns = ArrayList<Btn>()

    private val handler = Handler(Looper.getMainLooper())
    private var connected = false
    private var requeryTick = 0
    private var ticking = false
    private val tick = object : Runnable {
        override fun run() {
            onTick()
            if (ticking) handler.postDelayed(this, 33)
        }
    }

    /** Hubo conexión en esta sesión: recién ahí un corte merece la franja roja. */
    private var everConnected = false
    private lateinit var lostBanner: TextView
    private lateinit var lockBtn: Btn
    /** Celular: botón SENDS de la barra de arriba (ver updateSendsBtn). */
    private lateinit var sendsSlot: FrameLayout
    private var sendsShown: SendTarget? = null
    private lateinit var start: StartScreen
    private lateinit var musChip: Btn
    private var discoverTick = 0
    private lateinit var bigTimer: FrameLayout
    private lateinit var bigTimerText: TextView
    private var locked = false

    // Tutorial y novedades (Guide.kt): la capa y las partes que marca.
    private lateinit var guide: GuideOverlay
    private var railLayers: View? = null
    private var railScroll: View? = null
    private var timerView: View? = null
    private var toolViews: List<View> = emptyList()
    private var railTools: List<View> = emptyList()
    private var homeHeader: View? = null
    private var firstStrip: View? = null
    private var masterStrip: View? = null

    private var dialog: AlertDialog? = null
    private var dialogList: LinearLayout? = null
    private val seen = HashSet<String>()

    /** Celular: la letra del sistema agrandada no puede romper la interfaz compacta (en tablet no se toca). */
    override fun attachBaseContext(base: Context) {
        val cfg = base.resources.configuration
        if (cfg.screenHeightDp in 1..519 && cfg.fontScale > 1f) {
            val c = android.content.res.Configuration(cfg)
            c.fontScale = 1f
            super.attachBaseContext(base.createConfigurationContext(c))
        } else super.attachBaseContext(base)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Antes que nada: instalación nueva (tutorial) o actualización (solo novedades).
        Lang.load(this)
        C.load(this)
        applyActivityTheme()
        Guide.setup(prefs())
        // Celular en horizontal: menos de ~520 dp de alto -> interfaz compacta.
        Layout.compact = resources.configuration.screenHeightDp in 1..519
        prefs().getString("model", null)?.let { App.applyModel(it) }
        ShowTimer.load(prefs())
        Setlist.load(prefs())
        if (App.client == null) App.client = MixerClient(applicationContext).also { it.start() }
        App.client?.x32 = App.console.isX32
        setContentView(buildRoot())
        watchLinks()
        rebuildRail()
        render()
        // Siempre arranca en la pantalla de conexión (y después, la de elegir modo).
        // Si hay una consola usada antes, se le habla en silencio para que aparezca enseguida.
        val ip = prefs().getString("ip", null)
        if (ip != null) App.client?.connect(ip, prefs().getInt("port", 0))
        openStart(connection = true)
    }

    override fun onResume() {
        super.onResume()
        hideBars()
        // Aviso de actualización (cada 6 h como mucho), nunca conectado a la consola ni con el candado puesto.
        handler.postDelayed({ Updater.check(this) { App.client?.isConnected() != true && !locked } }, 3000)
        if (!ticking) {
            ticking = true
            handler.post(tick)
        }
    }

    override fun onPause() {
        // SALA: si la app pasa a segundo plano, nada queda sonando ni con la salida +3 dB.
        Room.cancel("Cancelada: la app pasó a segundo plano. Todo volvió como estaba.")
        PinkNoise.stop()
        ticking = false
        handler.removeCallbacks(tick)
        super.onPause()
    }

    override fun onDestroy() {
        if (isFinishing) {
            App.client?.stop()
            App.client = null
        }
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (locked) return
        if (::guide.isInitialized && guide.shown) {
            guide.cancel()
            return
        }
        if (::start.isInitialized && start.shown) {
            if (start.page == 2 && !Demo.on) start.showConnection() else super.onBackPressed()
            return
        }
        if (::overlay.isInitialized && overlay.visibility == View.VISIBLE) {
            hideSends()
            return
        }
        if (::bigTimer.isInitialized && bigTimer.visibility == View.VISIBLE) {
            bigTimer.visibility = View.GONE
            return
        }
        if (detail != null) {
            detail = null
            render()
        } else {
            super.onBackPressed()
        }
    }

    @Suppress("DEPRECATION")
    private fun hideBars() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
    }

    private fun prefs() = getSharedPreferences("airmix", Context.MODE_PRIVATE)

    // ------------------------------------------------------------------ tick (30 fps)

    private fun onTick() {
        val c = App.client ?: return
        var n = 0
        while (n < 500) {
            val m = c.incoming.poll() ?: break
            n++
            if (m.address == "node" || m.address == "/node") {
                Scenes.onNode(m.args.getOrNull(0)?.toString() ?: "")
                continue
            }
            if (m.address == "/xinfo") {
                if (m.args.size >= 4) onXinfo(m.args[1].toString(), m.args[2].toString(), m.args[3].toString())
                continue
            }
            if (m.args.isNotEmpty()) App.store.incoming(m.address, m.args[0])
        }
        while (true) {
            val d = c.discovered.poll() ?: break
            if (start.shown) start.onDiscovered(d) else onDiscovered(d)
        }
        if (start.shown) {
            if (start.page == 1 && ++discoverTick >= 90) {
                discoverTick = 0
                c.discover()
            }
            if (c.isConnected()) start.onConnected()
            else if (start.waitTimedOut(android.os.SystemClock.uptimeMillis())) vibrate(longArrayOf(0, 80))
        }
        val isConn = c.isConnected()
        if (isConn != connected) {
            connected = isConn
            updateConn()
            if (isConn) {
                if (c.port != 0) prefs().edit().putInt("port", c.port).apply()
                App.store.requeryObserved()
            } else {
                App.store.dropChecks()
                java.util.Arrays.fill(c.meters, -100f)
                Clip.reset()
                for (v in App.meterViews) v.invalidate()
            }
            showLostBanner(!isConn && everConnected && !Demo.on)
            if (isConn) everConnected = true
        }
        if (Room.running) Room.tick(android.os.SystemClock.uptimeMillis())
        if (Demo.on) {
            // MODO DEMO: señal simulada en los medidores (y en el RTA si hay un EQ abierto).
            val now = android.os.SystemClock.uptimeMillis()
            Demo.tick(c.meters, c.rta, c.rtaWanted, now)
            Clip.scan(c.meters, now)
            for (v in App.meterViews) v.invalidate()
        } else if (connected) {
            Clip.scan(c.meters, android.os.SystemClock.uptimeMillis())
            for (v in App.meterViews) v.invalidate()
        }
        // Calidad del wifi: la luz se recalcula cada ~0,5 s.
        if (++wifiTick >= 15) {
            wifiTick = 0
            wifi.update(if (connected) c.rttMs else -1f)
        }
        // Links estéreo: si cambian (desde la app, la consola u otra app), se rearman las capas.
        if (++linkTick >= 15) {
            linkTick = 0
            val now = linkedPairs()
            if (now != shownLinks) {
                shownLinks = now
                val keepDetail = detail
                rebuildRail()
                detail = keepDetail
                render()
            }
        }
        if (connected) App.store.confirmTick()
        if (connected && ++requeryTick >= 45) {
            requeryTick = 0
            App.store.requeryMissing()
        }
        updateTimer()
    }

    private fun updateTimer() {
        val ms = ShowTimer.elapsed()
        val t = ShowTimer.format(ms)
        if (t == lastTimerText) return
        lastTimerText = t
        timerLabel.text = t
        if (::bigTimerText.isInitialized) bigTimerText.text = t
        timerLabel.setTextColor(
            when {
                ShowTimer.isRunning() -> C.GREEN
                ms > 0 -> C.YELLOW
                else -> C.TEXT_DIM
            }
        )
    }

    /** Observa (sin vista) el estado de link de todos los pares, para que se pidan y se reintenten. */
    private val watchedLinks = HashSet<String>()
    private fun watchLinks() {
        for (p in chLinkPairs()) {
            val a = chLinkAddr(p)
            if (watchedLinks.add(a)) App.store.observe(a) {}
        }
        // Fuente del RTA (X Air): se conoce de antemano para poder devolverla al salir del EQ.
        if (!App.console.isX32 && watchedLinks.add(RTA_SOURCE)) App.store.observe(RTA_SOURCE) {}
        // X32: ruteo de entradas (para saber qué preamp alimenta cada canal).
        if (App.console.isX32) for (a in X32_IN_ROUTING) if (watchedLinks.add(a)) App.store.observe(a) {}
        // Tipos de efecto cargados (para TAP tempo).
        for (n in 1..TapTempo.slots()) {
            val a = "/fx/$n/type"
            if (watchedLinks.add(a)) App.store.observe(a) {}
        }
    }

    /** Botón TAP de la pantalla principal: se mide en el momento del toque (ACTION_DOWN), no al soltar. */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    private fun tapButton(): Btn {
        val b = Btn(this, if (TapTempo.bpm > 0) "TAP ${TapTempo.bpm}" else "TAP", BtnStyle.OUTLINE, sz(15f, 12f))
        b.activeColor = C.ACCENT
        b.fitOneLine(8)
        b.setOnTouchListener { v, e ->
            if (e.actionMasked == android.view.MotionEvent.ACTION_DOWN) {
                val n = TapTempo.tap(android.os.SystemClock.uptimeMillis())
                b.active = true
                v.postDelayed({ b.active = false }, 90)
                if (n >= 0) {
                    b.text = T("TAP ${TapTempo.bpm}")
                    if (n == 0) Toast.makeText(this, T("No hay delays cargados en los efectos"), Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        return b
    }

    private fun onXinfo(name: String, model: String, fw: String) {
        // La calidad del wifi pide /xinfo cada segundo: si no cambió nada, no se hace nada.
        if (name == App.mixerName && fw == App.firmware && model == App.console.model) return
        App.mixerName = name
        App.firmware = fw
        prefs().edit().putString("model", model).apply()
        val changed = App.applyModel(model)
        updateConn()
        watchLinks()
        if (changed) {
            sends = SendTarget.MAIN
            detail = null
            rebuildRail()
            render()
        }
    }

    private fun updateConn() {
        val ip = App.client?.host?.hostAddress ?: ""
        if (Demo.on) {
            conn.text = T("▶ MODO DEMO  ✕")
            conn.setTextColor(C.YELLOW)
        } else if (connected) {
            // Celular: solo el modelo (la IP se ve en la pantalla de conexión).
            conn.text = if (Layout.compact) "●  ${App.console.model}" else T("●  ${App.console.model}  $ip")
            conn.setTextColor(C.GREEN)
        } else {
            conn.text = T("●  SIN CONEXIÓN")
            conn.setTextColor(C.RED)
        }
    }

    // ------------------------------------------------------------------ layout base

    /** ⚙ AJUSTES: arriba a la derecha en tablet, abajo del riel en celular. */
    private fun gearButton(): Btn {
        val b = Btn(this, "", BtnStyle.OUTLINE, sz(18f, 15f))
        b.text = Icons.text(Icons.Kind.GEAR)
        b.contentDescription = T("Ajustes")
        b.tag = "tour:ajustes"
        if (!Layout.compact) b.vInset = dp(2)
        b.setOnClickListener { showSettings() }
        return b
    }

    private fun buildRoot(): View {
        val root = col()
        root.setBackgroundColor(C.BG)

        val top = row()
        val k = Layout.compact
        top.setBackgroundColor(C.TOP)
        top.setPadding(dp(sz(16, 10)), 0, dp(sz(12, 8)), 0)
        // Logo D1 (perilla y faders + "mix"), mismo vector que el ícono. Generado por tools/logo/gen.py.
        val logo = ImageView(this)
        logo.setImageResource(if (C.light) R.drawable.logo_lockup_light else R.drawable.logo_lockup)
        logo.scaleType = ImageView.ScaleType.FIT_START
        logo.contentDescription = T("OnMix")
        top.addView(logo, lp(dp(sz(118, 88)), dp(sz(28, 21))))
        // Versión instalada (sale del versionName, así siempre coincide).
        val ver = try { packageManager.getPackageInfo(packageName, 0).versionName ?: "" } catch (_: Exception) { "" }
        top.addView(label(ver, sz(12f, 10f), C.TEXT_DIM, Gravity.START or Gravity.BOTTOM), lp(dp(sz(48, 38)), dp(sz(26, 20))).m(l = dp(sz(6, 4))))
        top.addView(View(this), lp(dp(sz(12, 4)), 1))
        for (t in Tab.values()) {
            val b = Btn(this, t.label, BtnStyle.TAB, sz(16f, 12f))
            b.fitOneLine(8)
            if (k) b.setPadding(dp(3), 0, dp(3), 0)
            b.vInset = dp(sz(2, 5))
            b.setOnClickListener {
                tab = t
                routingOpen = false
                render()
            }
            tabBtns[t] = b
            top.addView(b, lp(dp(sz(112, if (resources.configuration.screenWidthDp < 760) 58 else 67)), dp(44)).m(r = dp(sz(6, 2))))
        }
        if (!k) top.addView(View(this), lp(0, 1, 1f))
        // Aviso de solo prendido (CLR SOLO ahora vive en MEDIDORES): tocarlo apaga todos los solos.
        soloChip = Btn(this, "● SOLO", BtnStyle.LIGHT, sz(14f, 12f))
        soloChip.activeColor = C.SOLO
        soloChip.active = true
        soloChip.visibility = View.GONE
        soloChip.setOnClickListener { clearSolos() }
        soloChip.bind("/-stat/solo") { v -> soloChip.visibility = if (v.asI() != 0) View.VISIBLE else View.GONE }
        top.addView(soloChip, lp(dp(sz(96, 54)), dp(sz(40, 32))).m(r = dp(sz(8, 4))))
        // Lo copiado (COPIAR / PEGAR): se ve hasta que se borra. En celular, solo el ícono.
        clipChip = Btn(this, "", BtnStyle.LIGHT, sz(13f, 14f))
        clipChip.activeColor = C.SENDS
        clipChip.active = true
        clipChip.maxLines = 1
        clipChip.ellipsize = android.text.TextUtils.TruncateAt.END
        clipChip.visibility = View.GONE
        clipChip.setOnClickListener { clipInfo() }
        top.addView(clipChip, lp(dp(sz(190, 36)), dp(sz(40, 32))).m(r = dp(sz(8, 4))))
        Clipboard.onChange = { updateClipChip() }
        updateClipChip()
        // MÚSICO: en qué monitor estás (tocar = volver a elegir).
        musChip = Btn(this, "", BtnStyle.LIGHT, sz(14f, 12f))
        musChip.activeColor = C.SENDS
        musChip.active = true
        musChip.maxLines = 1
        musChip.ellipsize = android.text.TextUtils.TruncateAt.END
        musChip.visibility = View.GONE
        musChip.setOnClickListener { openStart(connection = false) }
        top.addView(musChip, lp(dp(sz(230, 150)), dp(sz(40, 32))).m(r = dp(sz(8, 4))))
        lockBtn = Btn(this, "", BtnStyle.OUTLINE, sz(18f, 15f))
        setLockIcon(false)
        lockBtn.activeColor = C.ACCENT
        lockBtn.setOnClickListener {
            Toast.makeText(this, if (locked) T("Mantené apretado para desbloquear") else T("Mantené apretado para bloquear la pantalla"), Toast.LENGTH_SHORT).show()
        }
        lockBtn.setOnLongClickListener {
            setLocked(!locked)
            true
        }
        // ⚙ AJUSTES: idioma, tema, RUTEO, tutorial, novedades, actualización y ACERCA DE (antes estaban en ESCENAS).
        // En celular está abajo del riel (rebuildRail): arriba a la derecha va SENDS.
        if (!k) top.addView(gearButton(), lp(dp(52), dp(44)).m(r = dp(8)))
        lockBtn.vInset = dp(sz(2, 5))
        top.addView(lockBtn, lp(dp(sz(52, 42)), dp(44)).m(r = dp(sz(8, 3))))
        conn = Btn(this, "", BtnStyle.OUTLINE, sz(14f, 12f))
        conn.maxLines = 1
        conn.ellipsize = android.text.TextUtils.TruncateAt.END
        conn.setPadding(dp(8), 0, dp(8), 0)
        conn.setOnClickListener { if (Demo.on) confirmStopDemo() else openStart(connection = !connected) }
        // Calidad del wifi: loguito + luz de rojo a verde según el tiempo de respuesta de la consola.
        wifi = WifiView(this)
        wifi.setOnClickListener {
            val rtt = App.client?.rttMs ?: -1f
            val msg = when {
                Demo.on -> "Modo demo: no hay consola."
                !connected || rtt < 0f -> "Sin datos del wifi: no hay conexión con la consola."
                else -> "La consola responde en ${rtt.toInt()} ms (verde ≤ ${WifiView.GOOD_MS.toInt()} ms, rojo ≥ ${WifiView.BAD_MS.toInt()} ms o respuestas perdidas)."
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
        top.addView(wifi, lp(dp(sz(40, 32)), dp(44)).m(r = dp(sz(6, 3))))
        conn.vInset = dp(sz(2, 5))
        if (k) {
            // Lo que sobra es para el estado de la conexión; a la derecha de todo, SENDS (encima del MAIN LR).
            conn.setPadding(dp(5), 0, dp(5), 0)
            conn.fitOneLine(8)
            top.addView(conn, lp(0, dp(44), 1f))
        } else top.addView(conn, lp(dp(240), dp(44)))
        sendsSlot = FrameLayout(this)
        sendsSlot.tag = "tour:mix.sends"
        sendsShown = null
        if (k) top.addView(sendsSlot, lp(dp(104), dp(44)).m(l = dp(4))) else sendsSlot.tag = null
        root.addView(top, lp(MATCH, dp(sz(60, 46))))
        updateConn()

        val body = row()
        body.gravity = Gravity.TOP
        rail = col()
        rail.setBackgroundColor(C.NAV_BG)
        body.addView(rail, lp(dp(sz(116, 92)), MATCH))
        val host = FrameLayout(this)
        content = FrameLayout(this)
        host.addView(content, FrameLayout.LayoutParams(MATCH, MATCH))
        notesPanel = buildNotes()
        notesPanel.visibility = View.GONE
        body.addView(host, lp(0, MATCH, 1f))
        if (Layout.compact) {
            // Celular: no hay lugar para correr las tiras; el panel va encima.
            host.addView(notesPanel, FrameLayout.LayoutParams(dp(372), MATCH, Gravity.END))
        } else {
            // Tablet: el panel ocupa su lugar y las tiras se angostan hacia la izquierda (no quedan tapadas).
            body.addView(notesPanel, lp(dp(420), MATCH))
        }
        root.addView(body, lp(MATCH, 0, 1f))

        // Capa de arriba: franja de corte, reloj gigante y candado (que bloquea todo menos a sí mismo).
        val frame = LockFrame(this)
        frame.addView(root, FrameLayout.LayoutParams(MATCH, MATCH))
        bigTimer = buildBigTimer()
        bigTimer.visibility = View.GONE
        frame.addView(bigTimer, FrameLayout.LayoutParams(MATCH, MATCH))
        lostBanner = label("⚠  SE CORTÓ LA CONEXIÓN CON LA CONSOLA  ·  reconectando…", sz(20f, 15f), Color.WHITE)
        lostBanner.setBackgroundColor(C.RED)
        lostBanner.fitOneLine(9)
        lostBanner.setPadding(dp(12), 0, dp(12), 0)
        lostBanner.setOnClickListener { lostBanner.visibility = View.GONE }
        lostBanner.visibility = View.GONE
        lostBanner.elevation = dp(16).toFloat()
        // No tapa el reloj, los nombres ni los faders: en tablet va sobre la fila de arriba de MEZCLA; en celular, sobre las
        // pestañas (entre el logo y el candado). Un toque la saca (arriba sigue diciendo SIN CONEXIÓN).
        frame.addView(lostBanner, FrameLayout.LayoutParams(MATCH, dp(sz(56, 46)), Gravity.TOP).also {
            it.topMargin = dp(sz(60, 0))
            it.leftMargin = dp(sz(116, 138))
            it.rightMargin = dp(sz(0, 312))
        })
        // Envíos de una tira (mantener apretado el nombre): panel encima de todo; tocar afuera lo cierra.
        overlay = FrameLayout(this)
        overlay.setBackgroundColor(Color.argb(110, 0, 0, 0))
        overlay.visibility = View.GONE
        overlay.elevation = dp(20).toFloat()
        overlay.setOnClickListener { hideSends() }
        frame.addView(overlay, FrameLayout.LayoutParams(MATCH, MATCH))
        StripSends.onShow = { s -> showSends(s) }
        start = StartScreen(this)
        start.visibility = View.GONE
        start.onRescan = {
            App.client?.discover()
            handler.postDelayed({ App.client?.discover() }, 1500)
        }
        start.onConnect = { ip, port, model ->
            if (Demo.on) leaveDemo()
            if (model != null) {
                App.applyModel(model)
                prefs().edit().putString("model", model).apply()
            }
            connectTo(ip, port)
            watchLinks()
            rebuildRail()
            render()
        }
        start.onDemo = {
            if (Demo.on) {
                stopDemo()
            } else {
                pickDemoModel { m ->
                    startDemo(m)
                    start.showModes()
                }
            }
        }
        start.onFull = {
            Mode.musicianBus = 0
            start.hide()
            applyMode()
            afterMode()
        }
        start.onMusician = { b ->
            Mode.musicianBus = b
            prefs().edit().putInt("musicianBus", b).apply()
            start.hide()
            applyMode()
            afterMode()
        }
        // Tutorial y novedades: encima de la mezcla, debajo de la pantalla de inicio.
        guide = GuideOverlay(this)
        guide.elevation = dp(26).toFloat()
        guide.locate = { key -> tourRect(key) }
        frame.addView(guide, FrameLayout.LayoutParams(MATCH, MATCH))
        frame.addView(start, FrameLayout.LayoutParams(MATCH, MATCH))
        return frame
    }

    /** Pantalla de inicio: conexión (1) o elegir modo (2). */
    private fun openStart(connection: Boolean) {
        if (locked) return
        hideSends()
        start.lastIp = prefs().getString("ip", null)
        start.lastBus = prefs().getInt("musicianBus", 0)
        if (connection) start.showConnection() else start.showModes()
    }

    /** Aplica CONTROL TOTAL o MÚSICO a toda la interfaz. */
    /** Auriculares dibujados + texto (chip de MÚSICO). */
    private fun headText(t: String): CharSequence =
        android.text.SpannableStringBuilder(Icons.text(Icons.Kind.HEADPHONES)).append("  ").append(t)

    private fun applyMode() {
        val m = Mode.musician
        if (m && Mode.musicianBus > App.console.buses) Mode.musicianBus = 1
        for ((t, b) in tabBtns) b.visibility = if (!m || t == Tab.MIX) View.VISIBLE else View.GONE
        if (m) tab = Tab.MIX
        musChip.visibility = if (m) View.VISIBLE else View.GONE
        if (m) {
            val bus = Mode.musicianBus
            musChip.text = headText("MONITOR $bus")
            musChip.bind(Strip(Kind.BUS, bus).nameAddr) { v ->
                if (Mode.musicianBus == bus) {
                    val n = v.toString().trim()
                    musChip.text = headText(if (n.isEmpty()) "MONITOR $bus" else "MONITOR $bus · ${n.uppercase()}")
                }
            }
        }
        sends = if (m) SendTarget(bus = Mode.musicianBus) else SendTarget.MAIN
        detail = null
        layerIdx = 0
        rebuildRail()
        render()
    }

    /** Sale del demo sin pasar por la pantalla de inicio (porque ya se está conectando a una consola real). */
    private fun leaveDemo() {
        Demo.stop()
        Clip.reset()
        sends = SendTarget.MAIN
        detail = null
        layerIdx = 0
        connected = false
        updateConn()
    }

    // ------------------------------------------------------------------ tutorial y novedades

    /** Después de elegir CONTROL TOTAL o MÚSICO: novedades (si se actualizó) o el tutorial (si es la primera vez). */
    private fun afterMode() {
        if (locked || guide.shown) return
        if (Guide.newsPending(prefs())) {
            showNews()
            return
        }
        if (Mode.musician) maybeScreenTour("mus")
        else if (Guide.pending(prefs(), "mix")) startMixTour()
    }

    /** Bienvenida + recorrido por MEZCLA (también a mano, desde ESCENAS o ACERCA DE). */
    private fun startMixTour() {
        if (locked) return
        hideSends()
        bigTimer.visibility = View.GONE
        if (notesPanel.visibility == View.VISIBLE) toggleNotes()
        tab = Tab.MIX
        detail = null
        if (!Mode.musician) sends = SendTarget.MAIN
        layerIdx = 0
        render()
        guide.showWelcome(
            onStart = { guide.showTour(Guide.MIX, onDone = { Guide.done(prefs(), "mix") }, onSkip = { Guide.skipAll(prefs()) }) },
            onSkip = { Guide.skipAll(prefs()) }
        )
    }

    private fun showNews() {
        if (locked) return
        hideSends()
        guide.showNews { Guide.newsDone(prefs()) }
    }

    /** Recorrido corto de una pantalla grande, la primera vez que se entra. */
    private fun maybeScreenTour(id: String) {
        if (locked || guide.shown || start.shown) return
        if (!Guide.pending(prefs(), id)) return
        val t = Guide.SCREENS[id] ?: return
        guide.showTour(t, onDone = { Guide.done(prefs(), id) }, onSkip = { Guide.skipAll(prefs()) })
    }

    private val tourLoc = IntArray(2)

    private fun winRect(v: View?): android.graphics.RectF? {
        if (v == null || !v.isShown || v.width == 0 || v.height == 0) return null
        v.getLocationInWindow(tourLoc)
        return android.graphics.RectF(tourLoc[0].toFloat(), tourLoc[1].toFloat(), (tourLoc[0] + v.width).toFloat(), (tourLoc[1] + v.height).toFloat())
    }

    private fun union(vs: List<View?>): android.graphics.RectF? {
        var r: android.graphics.RectF? = null
        for (v in vs) {
            val x = winRect(v) ?: continue
            if (r == null) r = x else r.union(x)
        }
        return r
    }

    /** Dónde está (en la ventana) cada parte que marca el tutorial. Las demás se buscan por tag "tour:…". */
    private fun tourRect(key: String): android.graphics.RectF? = when (key) {
        "mix.capas" -> winRect(railLayers)?.also { r -> winRect(railScroll)?.let { if (!r.intersect(it)) r.setEmpty() } }
        "mix.nombre" -> winRect(firstStrip?.findViewWithTag<View>("tour:name"))
        "mix.fader" -> {
            val s = winRect(firstStrip)
            val n = winRect(firstStrip?.findViewWithTag<View>("tour:name"))
            if (s != null && n != null) s.top = n.bottom + dp(2)
            s
        }
        "mix.main" -> winRect(masterStrip)
        "mix.header" -> winRect(homeHeader)
        "mix.tabs" -> union(tabBtns.values.filter { it.visibility == View.VISIBLE })
        "mix.derecha" -> union(listOf(lockBtn, wifi, conn))
        "mix.reloj" -> winRect(timerView)
        "mix.herramientas" -> union(if (Layout.compact) railTools else toolViews)
        else -> winRect(window.decorView.findViewWithTag<View>("tour:$key"))
    }

    /** Raíz que, con el candado puesto, se come todos los toques salvo los del candado. */
    private inner class LockFrame(ctx: Context) : FrameLayout(ctx) {
        private val r = android.graphics.Rect()
        private val loc = IntArray(2)

        private fun onLock(e: android.view.MotionEvent): Boolean {
            lockBtn.getLocationOnScreen(loc)
            r.set(loc[0], loc[1], loc[0] + lockBtn.width, loc[1] + lockBtn.height)
            return r.contains(e.rawX.toInt(), e.rawY.toInt())
        }

        override fun onInterceptTouchEvent(e: android.view.MotionEvent): Boolean = locked && !onLock(e)

        @android.annotation.SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(e: android.view.MotionEvent): Boolean = locked
    }

    private fun showSends(s: Strip) {
        if (locked) return
        val n = StripSends.targets(s).size
        if (n == 0) return
        overlay.removeAllViews()
        val colW = dp(sz(82, 66))
        val maxW = resources.displayMetrics.widthPixels - dp(32)
        val w = minOf(n * colW + dp(24), maxW).coerceAtLeast(dp(220))
        val h = dp(sz(380, 280)).coerceAtMost(resources.displayMetrics.heightPixels - dp(sz(80, 56)))
        // Las flechas rearman el panel con la tira vecina en el mismo lugar (las suscripciones
        // de la anterior se sueltan solas al sacar sus vistas).
        overlay.addView(stripSendsPanel(s) { d -> showSends(StripSends.neighbor(s, d)) }, FrameLayout.LayoutParams(w, h, Gravity.CENTER))
        overlay.visibility = View.VISIBLE
    }

    private fun hideSends() {
        overlay.visibility = View.GONE
        overlay.removeAllViews()
    }

    private fun showLostBanner(show: Boolean) {
        if (!::lostBanner.isInitialized) return
        val was = lostBanner.visibility == View.VISIBLE
        lostBanner.visibility = if (show) View.VISIBLE else View.GONE
        if (show && !was) vibrate(longArrayOf(0, 400, 200, 400))
    }

    private fun vibrate(pattern: LongArray) {
        try {
            val v = if (android.os.Build.VERSION.SDK_INT >= 31) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }
            v.vibrate(android.os.VibrationEffect.createWaveform(pattern, -1))
        } catch (_: Exception) {}
    }

    /** Solo para las capturas automáticas de CI (ScreensTest). */
    internal fun debugScreen(name: String) {
        when (name) {
            "app" -> start.hide()
            "inicio" -> {
                bigTimer.visibility = View.GONE
                hideSends()
                if (Demo.on) leaveDemo()
                start.lastIp = "192.168.1.1"
                start.showConnection()
                start.onDiscovered(MixerInfo("192.168.1.20", 10024, "XR18-7A-03-D1", "XR18", "1.17"))
            }
            "modo" -> {
                App.store.incoming("/bus/1/config/name", "MON 1")
                App.store.incoming("/bus/2/config/name", "MON 2")
                App.store.incoming("/bus/1/config/color", 4)
                App.store.incoming("/bus/2/config/color", 3)
                start.lastBus = 1
                start.showModes()
            }
            "musico" -> start.onMusician?.invoke(1)
            // Pantalla de inicio con la última consola usada también encontrada (el caso del arreglo de 0.6.1).
            "inicio-repetida" -> {
                if (Mode.musician) {
                    Mode.musicianBus = 0
                    applyMode()
                }
                bigTimer.visibility = View.GONE
                hideSends()
                if (Demo.on) leaveDemo()
                start.lastIp = "192.168.1.1"
                start.showConnection()
                start.onDiscovered(MixerInfo("192.168.1.1", 10024, "XR12-2F-41-8C", "XR12", "1.17"))
                start.onDiscovered(MixerInfo(" 192.168.1.1:10024", 10024, "XR12-2F-41-8C", "XR12", "1.17"))
                start.onDiscovered(MixerInfo("192.168.1.20", 10024, "XR18-7A-03-D1", "XR18", "1.17"))
            }
            "inicio-ultima" -> {
                start.lastIp = "192.168.1.1"
                start.showConnection()
            }
            // 0.6.6: ⚙ AJUSTES abierto (idioma, tema, RUTEO, tutorial, novedades, actualización, ACERCA DE).
            "ajustes" -> {
                start.hide()
                bigTimer.visibility = View.GONE
                guide.cancel()
                tab = Tab.MIX
                detail = null
                render()
                showSettings()
            }
            // 0.8.0: PRIVACIDAD Y TÉRMINOS.
            "legal" -> {
                start.hide()
                bigTimer.visibility = View.GONE
                guide.cancel()
                hideSends()
                showLegal()
            }
            "escenas" -> {
                start.hide()
                bigTimer.visibility = View.GONE
                hideSends()
                routingOpen = false
                tab = Tab.SCENES
                detail = null
                render()
            }
            // Tutorial: bienvenida, un paso (FADER, S Y MUTE) y novedades.
            "tutorial" -> {
                start.hide()
                guide.visibility = View.GONE
                startMixTour()
            }
            "tutorial-paso" -> {
                startMixTour()
                guide.showTour(Guide.MIX, onDone = {}, onSkip = {})
                repeat(2) { guide.debugNext() }
            }
            "tutorial-main" -> {
                startMixTour()
                guide.showTour(Guide.MIX, onDone = {}, onSkip = {})
                repeat(3) { guide.debugNext() }
            }
            "novedades" -> {
                guide.visibility = View.GONE
                showNews()
            }
            "sin-guia" -> guide.cancel()
            "sin-corte" -> {
                lostBanner.visibility = View.GONE
                locked = false
            }
            // 0.6.2: la tira maestra con recuadro en SENDS ON FADER (color del bus) y en el detalle del MAIN.
            "sends-bus", "detalle-main" -> {
                if (Mode.musician) {
                    Mode.musicianBus = 0
                    applyMode()
                }
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                hideSends()
                App.store.incoming("/bus/1/config/name", "MON 1")
                App.store.incoming("/bus/1/config/color", 4)
                tab = Tab.MIX
                layerIdx = 0
                detail = null
                if (name == "sends-bus") {
                    sends = SendTarget(bus = 1)
                    render()
                } else {
                    sends = SendTarget.MAIN
                    openDetail(Strip(Kind.LR))
                }
            }
            "favoritos" -> {
                prefs().edit().putString("favs", "CH:1;CH:2;CH:7;CH:8;BUS:1").apply()
                rebuildRail()
                tab = Tab.MIX
                detail = null
                layerIdx = layers.size - 1
                render()
            }
            "medidores" -> {
                tab = Tab.METERS
                lineCheck = false
                render()
            }
            "linecheck" -> {
                val now = android.os.SystemClock.uptimeMillis() + 60_000L
                for (i in listOf(0, 1, 2, 6, 7)) Clip.signalAt[i] = now
                Clip.at[2] = now
                tab = Tab.METERS
                lineCheck = true
                render()
            }
            "reloj" -> {
                bigTimer.visibility = View.VISIBLE
                bigTimerText.text = "1:23:45"
            }
            "efectos" -> {
                bigTimer.visibility = View.GONE
                for ((n, t) in listOf(0, 10, 13, 21).withIndex()) App.store.incoming("/fx/${n + 1}/type", t)
                for (n in 1..4) for (k in 1..12) App.store.incoming("/fx/$n/par/${Fmt.two(k)}", (k * 7 % 10) / 10f)
                tab = Tab.FX
                render()
            }
            "sala" -> {
                bigTimer.visibility = View.GONE
                Room.demo()
                tab = Tab.ROOM
                render()
            }
            "demo" -> {
                bigTimer.visibility = View.GONE
                locked = false
                lockBtn.active = false
                setLockIcon(false)
                startDemo()
            }
            "envios" -> {
                start.hide()
                bigTimer.visibility = View.GONE
                if (!Demo.on) startDemo()
                showSends(Strip(Kind.CH, 1))
            }
            // 0.6.6: el panel de envíos después de tocar › (pasa al CH 02 en el mismo lugar).
            "envios-siguiente" -> {
                start.hide()
                bigTimer.visibility = View.GONE
                if (!Demo.on) startDemo()
                showSends(StripSends.neighbor(Strip(Kind.CH, 1), 1))
            }
            // 0.7.0: RUTEO (XR12 y XR18 de demo), demo de X32, capa DCA y CONFIG del MAIN.
            "ruteo", "ruteo-xr18" -> {
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                hideSends()
                if (name == "ruteo-xr18") startDemo("XR18")
                tab = Tab.SCENES
                detail = null
                routingOpen = true
                render()
            }
            "demo-x32" -> {
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                hideSends()
                routingOpen = false
                startDemo("X32")
            }
            "dca" -> {
                tab = Tab.MIX
                detail = null
                routingOpen = false
                layerIdx = layers.indexOfFirst { it.kind == Kind.DCA }.coerceAtLeast(0)
                render()
            }
            // 0.7.0: la app en inglés (y de vuelta a castellano).
            "ingles", "aleman", "castellano" -> {
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                hideSends()
                Lang.set(this, when (name) { "ingles" -> "en"; "aleman" -> "de"; else -> "es" })
                applyLanguage()
                tab = Tab.MIX
                detail = null
                layerIdx = 0
                render()
            }
            // 0.6.5: tema claro (y de vuelta al oscuro) y el canal abierto pintado al volver a MEZCLA.
            // 0.7.1: elegir qué mezcla mueven los faders (XR12 y X32, que tiene 16 buses).
            "sends-menu", "sends-menu-x32" -> {
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                startDemo(if (name == "sends-menu") "XR12" else "X32")
                showSendsPopup()
            }
            // 0.7.0: selector de skins y cada skin aplicado (MEZCLA del demo).
            "skins" -> {
                start.hide()
                guide.cancel()
                showSkins()
            }
            "skin-vintage", "skin-brindis", "skin-neon" -> {
                start.hide()
                guide.cancel()
                hideSends()
                setSkin(if (name == "skin-vintage") Skin.VINTAGE else if (name == "skin-brindis") Skin.BRINDIS else Skin.NEON)
                if (!Demo.on) startDemo("XR12")
                tab = Tab.MIX
                detail = null
                layerIdx = 0
                render()
            }
            "claro", "oscuro" -> {
                start.hide()
                guide.cancel()
                bigTimer.visibility = View.GONE
                hideSends()
                setLight(name == "claro")
                tab = Tab.MIX
                detail = null
                layerIdx = 0
                lastOpen = Strip(Kind.CH, 3)
                render()
            }
            "eq" -> {
                tab = Tab.MIX
                routingOpen = false
                section = Section.EQ
                openDetail(Strip(Kind.CH, 3))
            }
            "main-config" -> {
                tab = Tab.MIX
                routingOpen = false
                section = Section.CONFIG
                openDetail(Strip(Kind.LR))
            }
            // 0.6.4: compresor del MAIN (que no se corte a la derecha) y escala dBFS de los medidores.
            "main-dyn" -> {
                tab = Tab.MIX
                routingOpen = false
                section = Section.DYN
                openDetail(Strip(Kind.LR))
            }
            "corte" -> {
                bigTimer.visibility = View.GONE
                tab = Tab.MIX
                layerIdx = 0
                render()
                lostBanner.visibility = View.VISIBLE
                locked = true
                lockBtn.active = true
                setLockIcon(true)
            }
        }
    }

    /** Candado dibujado (abierto / cerrado) y su descripción para el lector de pantalla. */
    private fun setLockIcon(on: Boolean) {
        lockBtn.text = Icons.text(if (on) Icons.Kind.LOCK else Icons.Kind.UNLOCK)
        lockBtn.contentDescription = T(if (on) "Candado puesto: mantené apretado para desbloquear" else "Candado: mantené apretado para bloquear la pantalla")
    }

    /** CANDADO: mantener apretado para bloquear / desbloquear. La pantalla sigue prendida y mostrando todo. */
    private fun setLocked(on: Boolean) {
        locked = on
        lockBtn.active = on
        setLockIcon(on)
        vibrate(longArrayOf(0, 60))
        Toast.makeText(this, if (on) T("Pantalla bloqueada. Mantené el candado para desbloquear.") else T("Pantalla desbloqueada"), Toast.LENGTH_SHORT).show()
    }

    /** Reloj del show en pantalla completa: solo el tiempo, gigante. Toque = cerrar; mantener = poner en cero. */
    private fun buildBigTimer(): FrameLayout {
        val f = FrameLayout(this)
        f.setBackgroundColor(Color.BLACK)
        f.isClickable = true
        f.elevation = dp(20).toFloat()
        bigTimerText = TextView(this)
        bigTimerText.typeface = FONT
        bigTimerText.setTextColor(Color.WHITE)
        bigTimerText.gravity = Gravity.CENTER
        bigTimerText.maxLines = 1
        bigTimerText.includeFontPadding = false
        bigTimerText.fontFeatureSettings = "tnum" // números de ancho fijo: el reloj no "baila"
        bigTimerText.setAutoSizeTextTypeUniformWithConfiguration(40, 600, 2, android.util.TypedValue.COMPLEX_UNIT_SP)
        bigTimerText.text = ShowTimer.format(ShowTimer.elapsed())
        f.addView(bigTimerText, FrameLayout.LayoutParams(MATCH, MATCH).also { it.setMargins(dp(24), dp(24), dp(24), dp(24)) })
        f.setOnClickListener { f.visibility = View.GONE }
        f.setOnLongClickListener {
            confirmTimerReset()
            true
        }
        return f
    }

    private fun confirmTimerReset() {
        AlertDialog.Builder(this, C.DIALOG)
            .setMessage(T("¿Poner el cronómetro en cero?"))
            .setPositiveButton(T("Reset")) { _, _ ->
                ShowTimer.reset(prefs())
                lastTimerText = ""
                updateTimer()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    /**
     * Riel izquierdo: reloj + capas (con scroll si son muchas, ej. X32) + NOTAS + MUTE FX.
     * Celular: todo más chico, y TAP / SENDS ON FADER vienen acá abajo (así la fila de arriba de MEZCLA no existe).
     * MÚSICO: solo canales, AUX y FX RTN (su monitor va fijo a la derecha); sin MUTE FX, TAP ni SENDS.
     */
    /** Aviso de "hay más capas" arriba o abajo del riel: flechita sobre un degradé del color del riel. */
    private fun railMore(up: Boolean): View {
        val t = label(if (up) "▲" else "▼", sz(13f, 11f), C.TEXT)
        val bg = C.NAV_BG
        t.background = android.graphics.drawable.GradientDrawable(
            if (up) android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM else android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
            intArrayOf(bg, (bg and 0x00FFFFFF) or (0xCC shl 24), bg and 0x00FFFFFF)
        )
        t.gravity = if (up) Gravity.CENTER_HORIZONTAL or Gravity.TOP else Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
        t.visibility = View.INVISIBLE
        t.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        return t
    }

    private fun rebuildRail() {
        val mus = Mode.musician
        layers = if (mus) buildLayers().filter { it.kind == Kind.CH || it.kind == Kind.AUX || it.kind == Kind.RTN }
        else buildLayers() + Layer("FAVS", favStrips(prefs().getString("favs", "") ?: ""), fav = true)
        if (layerIdx >= layers.size) layerIdx = 0
        rail.removeAllViews()
        layerBtns.clear()
        val k = Layout.compact

        val timerBox = col()
        timerBox.gravity = Gravity.CENTER
        timerBox.background = rounded(C.SURFACE, 12)
        if (!k) timerBox.addView(label("SHOW", 11f, C.TEXT_DIM), lp(MATCH, dp(16)))
        timerLabel = label("00:00", sz(24f, 17f), C.TEXT_DIM)
        lastTimerText = ""
        timerBox.addView(timerLabel, lp(MATCH, dp(sz(30, 22))))
        if (!k) timerBox.addView(label("tocá: ▶ / ❚❚", 10f, C.TICK), lp(MATCH, dp(14)))
        timerBox.isClickable = true
        timerBox.setOnClickListener {
            ShowTimer.toggle(prefs())
            lastTimerText = ""
            updateTimer()
        }
        // Mantener apretado: reloj gigante para mostrarle al dúo (el reset quedó adentro, manteniendo apretado).
        timerBox.setOnLongClickListener {
            lastTimerText = ""
            bigTimer.visibility = View.VISIBLE
            updateTimer()
            true
        }
        rail.addView(timerBox, lp(MATCH, dp(sz(76, 30))).m(dp(sz(10, 5)), dp(sz(10, 4)), dp(sz(10, 5)), dp(2)))
        timerView = timerBox

        val list = col()
        list.setPadding(dp(sz(10, 5)), dp(sz(8, 2)), dp(sz(10, 5)), dp(sz(8, 2)))
        layers.forEachIndexed { i, l ->
            val b = Btn(this, l.label, BtnStyle.NAV, sz(15f, 11f))
            b.maxLines = 1
            b.activeColor = if (l.fav) C.YELLOW else Sector.of(l.kind)
            b.idleText = if (l.fav) C.YELLOW else Sector.of(l.kind)
            b.refresh()
            // FAVS con la estrella dibujada: toma el color del texto (se ve también con el botón prendido).
            if (l.fav) b.text = android.text.SpannableStringBuilder("FAVS  ").append(Icons.text(Icons.Kind.STAR))
            b.setOnClickListener {
                layerIdx = i
                tab = Tab.MIX
                detail = null
                render()
            }
            layerBtns.add(b)
            // Celular: con las 8 capas de una XR12 entra todo, también FAVS.
            list.addView(b, lp(MATCH, dp(sz(50, 24))).m(b = dp(sz(6, 1))))
        }
        val sv = ScrollView(this)
        sv.isVerticalScrollBarEnabled = false
        sv.addView(list, FrameLayout.LayoutParams(MATCH, WRAP))
        // Si las capas no entran (X32 en el celular), una flechita con degradé avisa que hay más arriba / abajo.
        val railBox = FrameLayout(this)
        railBox.addView(sv, FrameLayout.LayoutParams(MATCH, MATCH))
        val moreUp = railMore(true)
        val moreDown = railMore(false)
        railBox.addView(moreUp, FrameLayout.LayoutParams(MATCH, dp(sz(22, 16)), Gravity.TOP))
        railBox.addView(moreDown, FrameLayout.LayoutParams(MATCH, dp(sz(22, 16)), Gravity.BOTTOM))
        val more = {
            moreUp.visibility = if (sv.canScrollVertically(-1)) View.VISIBLE else View.INVISIBLE
            moreDown.visibility = if (sv.canScrollVertically(1)) View.VISIBLE else View.INVISIBLE
        }
        sv.setOnScrollChangeListener { _, _, _, _, _ -> more() }
        sv.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> more() }
        rail.addView(railBox, lp(MATCH, 0, 1f))
        railLayers = list
        railScroll = sv
        railTools = emptyList()

        val notesBtn = Btn(this, "", BtnStyle.OUTLINE, sz(15f, 14f))
        notesBtn.text = if (k) Icons.text(Icons.Kind.NOTES) else Icons.text(Icons.Kind.NOTES, "NOTAS")
        notesBtn.contentDescription = T("NOTAS")
        notesBtn.setOnClickListener { toggleNotes() }
        if (mus) {
            if (!k) rail.addView(notesBtn, lp(MATCH, dp(44)).m(dp(10), dp(8), dp(10), dp(14)))
            else {
                val g = row()
                g.addView(notesBtn, lp(0, dp(40), 1f).m(r = dp(3)))
                g.addView(gearButton(), lp(0, dp(40), 1f))
                rail.addView(g, lp(MATCH, WRAP).m(dp(5), dp(4), dp(5), dp(6)))
            }
            return
        }
        val fx = Btn(this, if (k) "MUTE FX" else "MUTE\nFX", BtnStyle.MUTE, sz(17f, 11f))
        fx.maxLines = 2
        fx.activeColor = C.MUTE
        val refresh: (Any) -> Unit = {
            val all = FxMute.allMuted()
            fx.active = all
            fx.text = if (all) (if (k) T("FX OFF") else T("FX\nMUTEADOS")) else (if (k) T("MUTE FX") else T("MUTE\nFX"))
        }
        for (a in FxMute.targets()) fx.bind(a, refresh)
        fx.setOnClickListener {
            FxMute.toggle()
            refresh(0)
        }
        if (!k) {
            rail.addView(notesBtn, lp(MATCH, dp(44)).m(dp(10), dp(8), dp(10), 0))
            rail.addView(fx, lp(MATCH, dp(78)).m(dp(10), dp(8), dp(10), dp(14)))
            return
        }
        // Celular: 2 × 2 chiquito (NOTAS · MUTE FX / TAP · ⚙). SENDS está arriba a la derecha, sobre el MAIN.
        val g1 = row()
        g1.addView(notesBtn, lp(0, dp(28), 1f).m(r = dp(3)))
        g1.addView(fx, lp(0, dp(28), 1.6f))
        rail.addView(g1, lp(MATCH, WRAP).m(dp(5), dp(2), dp(5), 0))
        val g2 = row()
        g2.addView(tapButton(), lp(0, dp(28), 1f).m(r = dp(3)))
        g2.addView(gearButton(), lp(0, dp(28), 1f))
        rail.addView(g2, lp(MATCH, WRAP).m(dp(5), dp(3), dp(5), dp(4)))
        railTools = listOf(g1, g2)
    }

    /** CLR SOLO: apaga todos los solos (vive en MEDIDORES y en el aviso "● SOLO" de arriba). */
    private fun clearSolos() {
        val n = if (App.console.isX32) 80 else 36
        for (i in 1..n) App.store.set("/-stat/solosw/${Fmt.two(i)}", 0)
        App.store.set("/-stat/solo", 0)
    }

    /** ESCENAS → ⇄ RUTEO abierto (se cierra con VOLVER o al cambiar de pestaña). */
    private var routingOpen = false

    private fun render() {
        if (::overlay.isInitialized && overlay.visibility == View.VISIBLE) hideSends()
        content.removeAllViews()
        updateSendsBtn()
        for ((t, b) in tabBtns) b.active = t == tab
        for (i in layerBtns.indices) {
            layerBtns[i].active = tab == Tab.MIX && i == layerIdx
        }
        val v: View = when (tab) {
            Tab.MIX -> {
                val d = detail
                if (d != null) buildDetail(d) else buildHome()
            }
            Tab.FX -> Rack.build(this)
            Tab.METERS -> buildMeters()
            Tab.ROOM -> RoomScreen.build(this)
            Tab.SCENES -> if (routingOpen) Routing.build(this) { routingOpen = false; render() } else buildScenes()
        }
        content.addView(v, FrameLayout.LayoutParams(MATCH, MATCH))
        // Primera vez en una pantalla grande: su recorrido corto (cuando ya está dibujada).
        val tour = when (tab) {
            Tab.FX -> "fx"
            Tab.METERS -> "meters"
            Tab.ROOM -> "room"
            Tab.SCENES -> "scenes"
            Tab.MIX -> null
        }
        val cur = tab
        if (tour != null && !routingOpen && ::guide.isInitialized && Guide.pending(prefs(), tour)) content.post { if (tab == cur && detail == null) maybeScreenTour(tour) }
    }

    /** LINE CHECK: fichas verdes/grises por entrada en vez de las barras. */
    private var lineCheck = false

    /** MEDIDORES + LINE CHECK arriba a la izquierda + CLR SOLO arriba a la derecha. */
    private fun buildMeters(): View {
        val root = col()
        root.setBackgroundColor(C.BG)
        val bar = row()
        bar.setPadding(dp(16), dp(6), dp(16), 0)
        val lc = Btn(this, "LINE CHECK", BtnStyle.OUTLINE, sz(14f, 12f))
        lc.activeColor = C.GREEN
        lc.active = lineCheck
        lc.setOnClickListener {
            lineCheck = !lineCheck
            render()
        }
        lc.tag = "tour:meters.lc"
        bar.addView(lc, lp(dp(sz(140, 116)), dp(sz(40, 32))))
        if (lineCheck) {
            bar.addView(
                label("Verde = llega señal · gris = no llega nada · borde rojo = clip", sz(14f, 11f), C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL).also { it.maxLines = 1 },
                lp(0, dp(sz(40, 32)), 1f).m(l = dp(14))
            )
        } else bar.addView(View(this), lp(0, 1, 1f))
        val clr = Btn(this, "CLR SOLO", BtnStyle.OUTLINE, sz(14f, 12f))
        clr.setOnClickListener { clearSolos() }
        clr.tag = "tour:meters.clr"
        bar.addView(clr, lp(dp(sz(120, 100)), dp(sz(40, 32))))
        root.addView(bar, lp(MATCH, WRAP))
        val mv: View = if (lineCheck) LineCheckView(this) else AllMetersView(this)
        mv.tag = "tour:meters.all"
        root.addView(mv, lp(MATCH, 0, 1f))
        return root
    }

    /** Última tira abierta: queda pintada suave con su color al volver a MEZCLA. */
    private var lastOpen: Strip? = null

    private fun openDetail(s: Strip) {
        detail = s
        lastOpen = s
        render()
    }

    // ------------------------------------------------------------------ MEZCLA

    private fun buildHome(): View {
        val root = col()
        root.setBackgroundColor(C.BG)
        val sendsMode = sends != SendTarget.MAIN
        val layer = layers.getOrNull(layerIdx)

        val header = row()
        header.setPadding(dp(16), 0, dp(10), 0)
        homeHeader = header
        firstStrip = null
        toolViews = emptyList()
        val mus = Mode.musician
        if (mus) {
            // MÚSICO: el encabezado es su monitor, con el color del bus. Los faders son lo que le llega.
            val bus = Mode.musicianBus
            val bg = rounded(C.SENDS, 0)
            header.background = bg
            val title = label("MONITOR $bus", sz(20f, 14f), C.on(C.SENDS), Gravity.START or Gravity.CENTER_VERTICAL)
            title.maxLines = 1
            title.bind(Strip(Kind.BUS, bus).nameAddr) { v ->
                val n = v.toString().trim()
                title.text = if (n.isEmpty()) T("MONITOR $bus  ·  lo que te llega") else T("MONITOR $bus  ·  ${n.uppercase()}  ·  lo que te llega")
            }
            title.bind(Strip(Kind.BUS, bus).colorAddr) { v ->
                bg.setColor(BusColor.fill(v.asI()))
                title.setTextColor(BusColor.ink(v.asI()))
            }
            header.addView(title, lp(0, MATCH, 1f))
            val change = Btn(this, "CAMBIAR MONITOR", BtnStyle.LIGHT, sz(15f, 12f))
            change.solid = true
            change.setOnClickListener { openStart(connection = false) }
            header.addView(change, lp(dp(sz(190, 140)), dp(sz(40, 30))))
        } else if (sendsMode) {
            val bg = rounded(if (sends.fx > 0) C.ACCENT else C.SENDS, 0)
            header.background = bg
            val title = label("SENDS ON FADER  →  ${sends.display("")}", sz(20f, 14f), C.on(if (sends.fx > 0) C.ACCENT else C.SENDS), Gravity.START or Gravity.CENTER_VERTICAL)
            val target = sends
            if (target.bus > 0) {
                title.bind(target.nameAddr!!) { v -> title.text = T("SENDS ON FADER  →  ${target.display(v.toString())}") }
                // El encabezado toma el color del bus.
                title.bind(Strip(Kind.BUS, target.bus).colorAddr) { v ->
                    bg.setColor(BusColor.fill(v.asI()))
                    title.setTextColor(BusColor.ink(v.asI()))
                }
            } else if (target.fx > 0) {
                title.bind("/fx/${target.fx}/type") { v -> title.text = T("SENDS ON FADER  →  ${Fx.label(target.fx, v.asI())}") }
            }
            header.addView(title, lp(0, MATCH, 1f))
            val change = Btn(this, "CAMBIAR ▾", BtnStyle.LIGHT, sz(15f, 12f))
            change.solid = true
            change.setOnClickListener { showSendsPopup() }
            header.addView(change, lp(dp(sz(130, 100)), dp(sz(40, 32))).m(r = dp(8)))
            val exit = Btn(this, "SALIR ✕", BtnStyle.LIGHT, sz(15f, 12f))
            exit.solid = true
            exit.setOnClickListener {
                sends = SendTarget.MAIN
                render()
            }
            header.addView(exit, lp(dp(sz(110, 84)), dp(sz(40, 32))))
        } else {
            header.setBackgroundColor(C.PANEL)
            val sc = if (layer?.fav == true) C.YELLOW else Sector.of(layer?.kind ?: Kind.CH)
            header.addView(View(this).also { it.background = rounded(sc, 3) }, lp(dp(6), dp(28)).m(r = dp(12)))
            header.addView(
                label(layer?.label ?: "", sz(20f, 15f), sc, Gravity.START or Gravity.CENTER_VERTICAL),
                lp(0, MATCH, 1f)
            )
            if (layer?.fav == true) {
                val edit = Btn(this, "ELEGIR TIRAS", BtnStyle.OUTLINE, sz(15f, 12f))
                edit.setOnClickListener { editFavorites() }
                header.addView(edit, lp(dp(sz(150, 116)), dp(sz(40, 32))).m(r = dp(8)))
            }
            // En celular ya están en otro lado (TAP abajo del riel, SENDS en la barra de arriba).
            if (!Layout.compact) {
                val tap = tapButton()
                header.addView(tap, lp(dp(sz(110, 84)), dp(sz(40, 32))).m(r = dp(8)))
                val sel = Btn(this, "SENDS: MAIN OUT ▾", BtnStyle.OUTLINE, sz(15f, 12f))
                sel.setOnClickListener { showSendsPopup() }
                sel.tag = "tour:mix.sends"
                header.addView(sel, lp(dp(sz(190, 140)), dp(sz(40, 32))))
                toolViews = listOf(tap)
            }
        }
        // Celular: la fila de arriba solo aparece si dice algo que no está en otro lado
        // (SENDS ON FADER, MÚSICO o elegir FAVS). La capa ya está marcada en el riel; TAP y SENDS están abajo del riel.
        if (!Layout.compact || sendsMode || mus || layer?.fav == true) root.addView(header, lp(MATCH, dp(sz(56, 32))))

        val strips = row()
        strips.gravity = Gravity.TOP
        strips.setPadding(dp(4), dp(4), dp(4), dp(4))
        val list = layer?.strips ?: emptyList()
        // Capas de canales: tantas tiras como haya (un par linkeado ocupa un lugar). El resto: 8 lugares fijos.
        if (layer?.fav == true && list.isEmpty()) {
            val empty = col()
            empty.gravity = Gravity.CENTER
            empty.addView(label("Todavía no elegiste favoritos.", sz(20f, 15f), C.TEXT), lp(MATCH, dp(40)))
            empty.addView(label("Armá tu propia capa con las tiras que más usás (hasta $MAX_FAVS): por ejemplo las voces, las pistas y un bus.", sz(15f, 12f), C.TEXT_DIM).also { it.maxLines = 2 }, lp(MATCH, WRAP).m(t = dp(6)))
            val pick = Btn(this, "ELEGIR TIRAS", BtnStyle.LIGHT, 17f)
            pick.activeColor = C.YELLOW
            pick.active = true
            pick.setOnClickListener { editFavorites() }
            empty.addView(pick, lp(dp(220), dp(52)).m(t = dp(16)))
            strips.addView(empty, lp(0, MATCH, 8f))
        }
        val slots = if (layer?.kind == Kind.CH || layer?.fav == true) list.size else 8
        for (i in 0 until slots) {
            val v = if (i < list.size) stripView(list[i], sends, open = lastOpen?.let { o -> o.kind == list[i].kind && o.idx == list[i].idx } == true) { openDetail(it) } else View(this)
            if (i == 0 && i < list.size) firstStrip = v
            strips.addView(v, lp(0, MATCH, 1f).m(dp(2), 0, dp(2), 0))
        }
        val master = when {
            mus -> Strip(Kind.BUS, Mode.musicianBus)
            sends.bus > 0 -> Strip(Kind.BUS, sends.bus)
            sends.fx > 0 -> Strip(Kind.FXSEND, sends.fx)
            else -> Strip(Kind.LR)
        }
        // MÚSICO: su monitor (volumen y mute) a la derecha; sin EQ del monitor.
        val mv = stripView(master, SendTarget.MAIN, framed = true) { if (!mus) openDetail(it) }
        masterStrip = mv
        strips.addView(mv, lp(0, MATCH, 1f).m(dp(10), 0, dp(2), 0))
        root.addView(strips, lp(MATCH, 0, 1f))
        return root
    }

    /** Elegir las tiras de FAVORITOS (hasta MAX_FAVS), con su nombre actual. */
    private fun editFavorites() {
        val all = favCandidates()
        val saved = (prefs().getString("favs", "") ?: "").split(';').filter { it.isNotEmpty() }.toMutableList()
        val labels = all.map { s ->
            val n = (App.store.get(s.nameAddr) as? String).orEmpty()
            if (n.isEmpty()) s.title else "${s.title}  ·  $n"
        }.toTypedArray()
        val checked = BooleanArray(all.size) { all[it].favKey() in saved }
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Favoritos (hasta $MAX_FAVS)"))
            .setMultiChoiceItems(labels, checked) { d, which, on ->
                if (on && checked.count { it } > MAX_FAVS) {
                    checked[which] = false
                    (d as AlertDialog).listView.setItemChecked(which, false)
                    Toast.makeText(this, T("Máximo $MAX_FAVS tiras"), Toast.LENGTH_SHORT).show()
                } else checked[which] = on
            }
            .setPositiveButton(T("Listo")) { _, _ ->
                // Mantiene el orden en que estaban; las nuevas van al final.
                val keys = all.indices.filter { checked[it] }.map { all[it].favKey() }
                val ordered = saved.filter { it in keys } + keys.filter { it !in saved }
                prefs().edit().putString("favs", ordered.joinToString(";")).apply()
                rebuildRail()
                render()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
        // Pide los nombres que falten, para la próxima vez que se abra.
        for (s in all) if (App.store.get(s.nameAddr) == null) App.client?.query(s.nameAddr)
    }

    /**
     * SENDS ON FADER: elegir qué mezcla mueven los faders. Panel grande en el medio, con todo a la vista también en el
     * celular (antes era un menú pegado al botón y los monitores quedaban afuera de la pantalla). Igual que SendsPicker en iOS.
     */
    private fun showSendsPopup() {
        if (locked || Mode.musician) return
        hideSends()
        val box = col()
        box.background = rounded(C.SURFACE, 14, C.LINE)
        box.setPadding(dp(sz(16, 12)), dp(sz(12, 6)), dp(sz(16, 12)), dp(sz(16, 10)))
        box.isClickable = true
        val head = row()
        head.addView(label("¿QUÉ MEZCLA MUEVEN LOS FADERS?", sz(18f, 15f), C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL), lp(0, WRAP, 1f))
        head.addView(label("Tocá afuera para cerrar", sz(13f, 12f), C.TEXT_DIM, Gravity.END or Gravity.CENTER_VERTICAL), lp(WRAP, WRAP))
        box.addView(head, lp(MATCH, dp(sz(34, 28))))
        val cell = { t: SendTarget, label: String ->
            val b = Btn(this, label, BtnStyle.LIGHT, sz(17f, 15f))
            b.fitOneLine(9)
            b.setPadding(dp(8), 0, dp(8), 0)
            b.activeColor = if (t.fx > 0) C.ACCENT else C.SENDS
            b.active = t == sends
            if (t.bus > 0) {
                b.bind(t.nameAddr!!) { v -> b.text = t.display(v.toString()) }
                // Color del bus: texto de ese color; si está elegido, fondo de ese color.
                b.bind(Strip(Kind.BUS, t.bus).colorAddr) { v ->
                    b.activeColor = BusColor.of(v.asI())
                    b.refresh()
                    if (!b.active) b.setTextColor(BusColor.of(v.asI()))
                    else if (BusColor.ink(v.asI()) != C.INK) b.setTextColor(BusColor.ink(v.asI()))
                }
            } else if (t.fx > 0) {
                b.bind("/fx/${t.fx}/type") { v -> b.text = Fx.label(t.fx, v.asI()) }
            }
            b.setOnClickListener {
                sends = t
                tab = Tab.MIX
                detail = null
                render()
            }
            b
        }
        val h = dp(sz(58, 44))
        val gap = dp(sz(8, 5))
        box.addView(cell(SendTarget.MAIN, "MAIN OUT  ·  la sala"), lp(MATCH, h).m(t = gap))
        fun group(title: String, list: List<SendTarget>, cols: Int) {
            if (list.isEmpty()) return
            box.addView(label(title, sz(13f, 11f), C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL), lp(MATCH, WRAP).m(t = gap))
            for (chunk in list.chunked(cols)) {
                val r = row()
                for (k in 0 until cols) {
                    val v = if (k < chunk.size) cell(chunk[k], chunk[k].label) else View(this)
                    r.addView(v, lp(0, h, 1f).m(l = if (k == 0) 0 else gap))
                }
                box.addView(r, lp(MATCH, WRAP).m(t = gap))
            }
        }
        val n = App.console.buses
        group("MONITORES / BUSES", (1..n).map { SendTarget(bus = it) }, if (n <= 2) 2 else if (n <= 6) 3 else 4)
        group("ENVÍOS A EFECTOS", (1..App.console.fxSends).map { SendTarget(fx = it) }, 4)
        overlay.removeAllViews()
        val w = minOf(dp(sz(640, 600)), resources.displayMetrics.widthPixels - dp(24))
        val sv = scroll(box)
        sv.isFillViewport = false
        overlay.addView(sv, FrameLayout.LayoutParams(w, WRAP, Gravity.CENTER).also { it.setMargins(0, dp(6), 0, dp(6)) })
        overlay.visibility = View.VISIBLE
    }

    /**
     * Celular: SENDS siempre a la vista arriba a la derecha, encima del MAIN LR (pedido de Joaquín, 01/01/2027: "dejalos
     * donde estaban con el main out que era clarísimo"). Dice qué mezcla mueven los faders, con el color del bus.
     */
    private fun updateSendsBtn() {
        if (!::sendsSlot.isInitialized) return
        sendsSlot.visibility = if (Layout.compact && !Mode.musician) View.VISIBLE else View.GONE
        if (!Layout.compact || (sendsShown == sends && sendsSlot.childCount > 0)) return
        sendsShown = sends
        sendsSlot.removeAllViews()
        val t = sends
        val b = Btn(this, "", BtnStyle.OUTLINE, 12f)
        b.vInset = dp(5)
        b.fitOneLine(8)
        b.setPadding(dp(5), 0, dp(5), 0)
        b.activeColor = if (t.fx > 0) C.ACCENT else C.SENDS
        b.active = t != SendTarget.MAIN
        b.text = "SENDS: ${t.label} ▾"
        if (t.bus > 0) {
            b.bind(t.nameAddr!!) { v -> b.text = v.toString().trim().ifEmpty { t.label } + " ▾" }
            b.bind(Strip(Kind.BUS, t.bus).colorAddr) { v ->
                b.activeColor = BusColor.fill(v.asI())
                b.refresh()
                b.setTextColor(BusColor.ink(v.asI()))
            }
        } else if (t.fx > 0) b.bind("/fx/${t.fx}/type") { v -> b.text = Fx.label(t.fx, v.asI()) + " ▾" }
        b.contentDescription = "SENDS ON FADER"
        b.setOnClickListener { showSendsPopup() }
        sendsSlot.addView(b, FrameLayout.LayoutParams(MATCH, MATCH))
    }

    // ------------------------------------------------------------------ DETALLE

    private fun buildDetail(s: Strip): View {
        val mus = Mode.musician
        // MÚSICO: del canal, solo GATE, COMPRESOR y EQ (sin CONFIG ni envíos a otros monitores).
        val secs = if (mus) sectionsFor(s).filter { it == Section.GATE || it == Section.DYN || it == Section.EQ }.ifEmpty { listOf(Section.EQ) }
        else sectionsFor(s)
        if (section !in secs) section = secs.first()

        val root = col()
        root.setBackgroundColor(C.BG)

        val bar = row()
        bar.setBackgroundColor(C.PANEL)
        bar.setPadding(dp(10), 0, dp(10), 0)
        // Celular: todo más angosto para que entren las pestañas, 📋 y las flechas sin desplazar.
        val k = Layout.compact
        val back = Btn(this, "‹  VOLVER", BtnStyle.OUTLINE, sz(16f, 12f))
        back.setOnClickListener {
            detail = null
            render()
        }
        bar.addView(back, lp(dp(sz(120, 80)), dp(sz(42, 36))))
        val title = label(s.title, sz(22f, 15f), C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL)
        title.bind(s.nameAddr) { v ->
            val n = v.toString()
            title.text = if (n.isEmpty()) s.title else T("${s.title}  ·  $n")
        }
        title.maxLines = 1
        title.ellipsize = android.text.TextUtils.TruncateAt.END
        if (k) {
            title.fitOneLine(9)
            bar.addView(title, lp(0, MATCH, 1f).m(l = dp(8), r = dp(4)))
        } else bar.addView(title, lp(dp(230), MATCH).m(l = dp(12)))
        for (sec in secs) {
            val b = Btn(this, sec.label, BtnStyle.TAB, sz(16f, 12f))
            if (k) b.fitOneLine(8)
            b.active = sec == section
            val onAddr = when (sec) {
                Section.GATE -> "${s.prefix}/gate/on"
                Section.DYN -> "${s.prefix}/dyn/on"
                Section.EQ -> "${s.prefix}/eq/on"
                else -> null
            }
            if (onAddr != null) b.bind(onAddr) { v -> b.text = (if (v.asI() != 0) "● " else "") + sec.label }
            b.setOnClickListener {
                section = sec
                render()
            }
            b.vInset = dp(sz(1, 4))
            bar.addView(b, lp(dp(sz(96, 60)), dp(44)).m(r = dp(sz(4, 2))))
        }
        if (!k) bar.addView(View(this), lp(0, 1, 1f))
        // COPIAR / PEGAR seteos de esta tira.
        if (mus) {
            bar.addView(label("⚠ cambia también lo que suena en la sala", sz(13f, 11f), C.YELLOW, Gravity.END or Gravity.CENTER_VERTICAL).also { it.maxLines = 1 }, lp(WRAP, dp(42)).m(r = dp(10)))
        } else {
            val cp = Btn(this, "", BtnStyle.OUTLINE, sz(15f, 16f))
            cp.text = if (Layout.compact) Icons.text(Icons.Kind.COPY) else Icons.text(Icons.Kind.COPY, "COPIAR")
            cp.contentDescription = T("COPIAR")
            cp.maxLines = 1
            cp.setOnClickListener { clipMenu(cp, s) }
            bar.addView(cp, lp(dp(sz(120, 44)), dp(44)).m(r = dp(sz(6, 3))))
        }
        val prev = Btn(this, "‹", BtnStyle.OUTLINE, 24f)
        prev.setOnClickListener { step(s, -1) }
        prev.contentDescription = T("Canal anterior")
        bar.addView(prev, lp(dp(sz(54, 44)), dp(44)).m(r = dp(sz(6, 3))))
        val next = Btn(this, "›", BtnStyle.OUTLINE, 24f)
        next.setOnClickListener { step(s, 1) }
        next.contentDescription = T("Canal siguiente")
        bar.addView(next, lp(dp(sz(54, 44)), dp(44)))
        root.addView(bar, lp(MATCH, dp(sz(60, 48))))

        val body = row()
        body.gravity = Gravity.TOP
        body.setPadding(dp(4), dp(4), dp(4), dp(4))
        val tgt = if (mus) SendTarget(bus = Mode.musicianBus) else SendTarget.MAIN
        // Detalle del MAIN LR: mismo recuadro que en MEZCLA.
        val framed = s.kind == Kind.LR
        if (Layout.compact) body.addView(stripView(s, tgt, framed, open = true) {}, lp(dp(96), MATCH).m(r = dp(4)))
        else body.addView(stripView(s, tgt, framed, open = true) {}, lp(0, MATCH, 1f).m(r = dp(4)))
        val panel = FrameLayout(this)
        panel.background = rounded(C.PANEL, 14)
        panel.addView(Panels.build(this, s, section), FrameLayout.LayoutParams(MATCH, MATCH))
        body.addView(panel, lp(0, MATCH, if (Layout.compact) 1f else 8f))
        root.addView(body, lp(MATCH, 0, 1f))
        return root
    }

    // ------------------------------------------------------------------ COPIAR / PEGAR

    private fun updateClipChip() {
        if (!::clipChip.isInitialized) return
        val c = Clipboard.clip
        clipChip.visibility = if (c == null) View.GONE else View.VISIBLE
        clipChip.text = if (c == null) "" else if (Layout.compact) Icons.text(Icons.Kind.COPY) else android.text.SpannableStringBuilder(Icons.text(Icons.Kind.COPY)).append("  ").append(T(c.label))
        clipChip.contentDescription = if (c == null) null else T("Copiado: ${c.label}")
    }

    private fun clipInfo() {
        val c = Clipboard.clip ?: return
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Copiado: ${c.label}"))
            .setMessage(T("Abrí otra tira del mismo tipo y tocá COPIAR → Pegar. También podés pegarlo en varias de una vez."))
            .setPositiveButton(T("Pegar en varios…")) { _, _ -> pasteMany() }
            .setNeutralButton(T("Borrar lo copiado")) { _, _ -> Clipboard.clear() }
            .setNegativeButton(T("Cerrar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun clipMenu(anchor: View, s: Strip) {
        val pm = android.widget.PopupMenu(this, anchor)
        val opts = Clipboard.options(s, if (detail == s) section else null)
        opts.forEachIndexed { i, w ->
            val what = if (w == Clipboard.What.ALL) (if (s.kind == Kind.CH) "CANAL ENTERO" else "${s.title} ENTERO") else w.label
            pm.menu.add(0, i, i, T("Copiar $what"))
        }
        val c = Clipboard.clip
        if (c != null && Clipboard.canPaste(s)) pm.menu.add(1, 100, 100, T("Pegar ${c.label} acá"))
        if (c != null) {
            pm.menu.add(1, 101, 101, T("Pegar ${c.label} en varios…"))
            pm.menu.add(1, 102, 102, T("Borrar lo copiado"))
        }
        // PRESETS de canal: guardados en el dispositivo, se cargan en cualquier tira del mismo tipo.
        pm.menu.add(2, 200, 200, Icons.text(Icons.Kind.STAR, "Guardar como preset…"))
        if (Presets.stripPresets(this, s).isNotEmpty()) pm.menu.add(2, 201, 201, Icons.text(Icons.Kind.STAR, "Cargar preset…"))
        if (s.kind == Kind.CH) pm.menu.add(2, 203, 203, T("EQ de fábrica…"))
        pm.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                203 -> loadFactoryPreset(s)
                100 -> confirmPaste(listOf(s))
                101 -> pasteMany()
                102 -> Clipboard.clear()
                200 -> saveStripPreset(s)
                201 -> loadStripPreset(s)
                else -> {
                    val w = opts[item.itemId]
                    Clipboard.copy(s, w) { n ->
                        Toast.makeText(this, if (n > 0) T("Copiado: ${Clipboard.clip?.label} ($n valores)") else T("No se pudo leer de la consola: ¿está conectada?"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            true
        }
        pm.show()
    }

    private fun saveStripPreset(s: Strip) {
        val edit = EditText(this)
        edit.setTextColor(C.TEXT)
        edit.hint = T("Ej.: VOZ 1 EN BAR")
        edit.setSingleLine()
        edit.filters = arrayOf(android.text.InputFilter.LengthFilter(32))
        val box = FrameLayout(this)
        box.setPadding(dp(24), dp(8), dp(24), 0)
        box.addView(edit)
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Guardar ${s.title} como preset"))
            .setMessage(T("Guarda EQ, compresor, gate y filtro (no nombre, entrada, GAIN, 48V ni envíos)."))
            .setView(box)
            .setPositiveButton(T("Guardar")) { _, _ ->
                val name = edit.text.toString().trim().ifEmpty { s.title }
                Presets.saveStrip(this, s, name) { n ->
                    Toast.makeText(this, if (n > 0) T("Preset \"$name\" guardado") else T("No se pudo leer de la consola: ¿está conectada?"), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    /** EQ DE FÁBRICA: punto de partida para un canal (EQ y filtro de graves). */
    private fun loadFactoryPreset(s: Strip) {
        val list = Presets.factory(s)
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("EQ de fábrica para ${s.title}"))
            .setItems(list.map { T(it.name) }.toTypedArray()) { _, i ->
                val p = list[i]
                AlertDialog.Builder(this, C.DIALOG)
                    .setTitle(T(p.name))
                    .setMessage(T("Reemplaza el EQ y el filtro de graves de ${s.title}. No toca GAIN, compresor, gate ni envíos. Es un punto de partida: ajustalo de oído."))
                    .setPositiveButton(T("Cargar")) { _, _ ->
                        Presets.applyStrip(p, s)
                        Toast.makeText(this, T("✓ Cargado en ${s.title}"), Toast.LENGTH_SHORT).show()
                        render()
                    }
                    .setNegativeButton(T("Cancelar"), null)
                    .setOnDismissListener { hideBars() }
                    .show()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun loadStripPreset(s: Strip) {
        val list = Presets.stripPresets(this, s)
        if (list.isEmpty()) return
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Cargar preset en ${s.title}"))
            .setItems(list.map { it.name }.toTypedArray()) { _, i ->
                val p = list[i]
                AlertDialog.Builder(this, C.DIALOG)
                    .setTitle(p.name)
                    .setMessage(T("Reemplaza la configuración de ${s.title} (no toca nombre, entrada, GAIN, 48V ni envíos)."))
                    .setPositiveButton(T("Cargar")) { _, _ ->
                        Presets.applyStrip(p, s)
                        Toast.makeText(this, T("✓ Cargado en ${s.title}"), Toast.LENGTH_SHORT).show()
                        render()
                    }
                    .setNeutralButton(T("Borrar preset")) { _, _ -> Presets.deleteStrip(this, p) }
                    .setNegativeButton(T("Cancelar"), null)
                    .setOnDismissListener { hideBars() }
                    .show()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun pasteMany() {
        val c = Clipboard.clip ?: return
        val list = Clipboard.targets()
        if (list.isEmpty()) return
        val labels = list.map { t ->
            val n = (App.store.get(t.nameAddr) as? String).orEmpty()
            if (n.isEmpty()) t.title else "${t.title}  ·  $n"
        }.toTypedArray()
        val checked = BooleanArray(list.size)
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Pegar ${c.label} en…"))
            .setMultiChoiceItems(labels, checked) { _, i, on -> checked[i] = on }
            .setPositiveButton(T("Siguiente")) { _, _ ->
                val sel = list.indices.filter { checked[it] }.map { list[it] }
                if (sel.isNotEmpty()) confirmPaste(sel)
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun confirmPaste(targets: List<Strip>) {
        val c = Clipboard.clip ?: return
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Pegar ${c.label}"))
            .setMessage("En: ${targets.joinToString(", ") { it.title }}.\n\nReemplaza lo que tienen ahora (no se tocan nombre, entrada, GAIN ni 48V).")
            .setPositiveButton(T("Pegar")) { _, _ ->
                var n = 0
                for (t in targets) n += Clipboard.paste(t)
                Toast.makeText(this, "✓ Pegado en ${targets.size} ${if (targets.size == 1) "tira" else "tiras"}", Toast.LENGTH_SHORT).show()
                if (n > 0 && detail != null) render()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun step(s: Strip, dir: Int) {
        val list = stripsOfKind(s.kind)
        val i = list.indexOf(s.copy(pair = false))
        if (i < 0 || list.isEmpty()) return
        openDetail(list[(i + dir + list.size) % list.size])
    }

    // ------------------------------------------------------------------ conexión

    private fun showConnect() {
        if (dialog != null) return
        val box = col()
        box.setPadding(dp(24), dp(12), dp(24), dp(4))
        box.addView(label("Consolas encontradas en la red:", 16f, C.TEXT_DIM, Gravity.START), lp(MATCH, dp(30)))
        val list = col()
        list.addView(label("Buscando…", 16f, C.TEXT_DIM, Gravity.START), lp(MATCH, dp(40)))
        box.addView(list, lp(MATCH, WRAP))
        box.addView(label("O escribí la IP de la consola (XR12 / XR16 / XR18 / X32):", 16f, C.TEXT_DIM, Gravity.START), lp(MATCH, dp(30)).m(t = dp(16)))
        val ip = EditText(this)
        ip.setText(prefs().getString("ip", "192.168.1.1"))
        ip.setTextColor(C.TEXT)
        ip.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        ip.setSingleLine()
        box.addView(ip, lp(MATCH, WRAP))

        dialogList = list
        seen.clear()
        dialog = AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Conectar a la consola"))
            .setView(box)
            .setPositiveButton(T("Conectar")) { _, _ -> connectTo(ip.text.toString(), 0) }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener {
                dialog = null
                dialogList = null
                hideBars()
            }
            .show()
        App.client?.discover()
        handler.postDelayed({ App.client?.discover() }, 1500)
    }

    private fun onDiscovered(d: MixerInfo) {
        val list = dialogList ?: return
        if (!seen.add(d.ip)) return
        if (seen.size == 1) list.removeAllViews()
        val b = Btn(this, "${d.model}  ·  ${d.name}  ·  ${d.ip}", BtnStyle.LIGHT, 18f)
        b.setOnClickListener {
            App.applyModel(d.model)
            prefs().edit().putString("model", d.model).apply()
            connectTo(d.ip, d.port)
            dialog?.dismiss()
            rebuildRail()
            render()
        }
        list.addView(b, lp(MATCH, dp(54)).m(t = dp(6)))
    }

    private fun connectTo(ip: String, port: Int) {
        val c = App.client ?: return
        if (c.connect(ip, port)) {
            prefs().edit().putString("ip", ip.trim()).putInt("port", port).apply()
            App.store.resetValues()
            connected = false
            updateConn()
            Toast.makeText(this, T("Conectando a ${ip.trim()}…"), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, T("IP inválida"), Toast.LENGTH_SHORT).show()
        }
    }

    // ------------------------------------------------------------------ NOTAS

    private val saveNotes = Runnable { prefs().edit().putString("notes", notesEdit.text.toString()).apply() }

    private var notesTab = 0 // 0 = NOTAS, 1 = TEMAS
    private lateinit var notesBody: FrameLayout
    private lateinit var notesBox: View
    private lateinit var songsBox: View
    private lateinit var songsList: LinearLayout
    private lateinit var songsSource: TextView
    private val notesActions = ArrayList<View>()
    private val notesTabs = ArrayList<Btn>()

    private fun buildNotes(): View {
        val panel = col()
        panel.background = rounded(C.SURFACE, 16, C.LINE)
        panel.setPadding(dp(16), dp(12), dp(16), dp(16))
        panel.isClickable = true
        panel.elevation = dp(12).toFloat()

        val head = row()
        for ((i, t) in listOf("NOTAS", "TEMAS").withIndex()) {
            val b = Btn(this, t, BtnStyle.TAB, sz(16f, 14f))
            b.setOnClickListener { showNotesTab(i) }
            notesTabs.add(b)
            head.addView(b, lp(dp(sz(80, 62)), dp(40)).m(r = dp(6)))
        }
        head.addView(View(this), lp(0, 1, 1f))
        val mark = Btn(this, "+ MARCA", BtnStyle.LIGHT, sz(14f, 12f))
        mark.setOnClickListener { insertMark() }
        head.addView(mark, lp(dp(sz(84, 72)), dp(40)).m(r = dp(6)))
        val clear = Btn(this, "BORRAR", BtnStyle.OUTLINE, sz(13f, 11f))
        clear.setOnClickListener {
            AlertDialog.Builder(this, C.DIALOG)
                .setMessage(T("¿Borrar todas las notas?"))
                .setPositiveButton(T("Borrar")) { _, _ -> notesEdit.setText("") }
                .setNegativeButton(T("Cancelar"), null)
                .setOnDismissListener { hideBars() }
                .show()
        }
        head.addView(clear, lp(dp(sz(72, 60)), dp(40)).m(r = dp(6)))
        notesActions.add(mark)
        notesActions.add(clear)
        val close = Btn(this, "✕", BtnStyle.OUTLINE, 16f)
        close.setOnClickListener { toggleNotes() }
        head.addView(close, lp(dp(sz(42, 36)), dp(40)))
        panel.addView(head)

        notesEdit = EditText(this)
        notesEdit.setTextColor(C.TEXT)
        notesEdit.setHintTextColor(C.TICK)
        notesEdit.hint = T("Anotá lo que necesites: cambios de set, problemas de monitor, pedidos…")
        notesEdit.textSize = 17f
        notesEdit.gravity = Gravity.TOP or Gravity.START
        notesEdit.background = rounded(C.BG, 12)
        notesEdit.setPadding(dp(14), dp(12), dp(14), dp(12))
        notesEdit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        notesEdit.setText(prefs().getString("notes", ""))
        notesEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                handler.removeCallbacks(saveNotes)
                handler.postDelayed(saveNotes, 700)
            }
        })
        notesBox = notesEdit
        songsBox = buildSongs()
        notesBody = FrameLayout(this)
        notesBody.addView(notesBox, FrameLayout.LayoutParams(MATCH, MATCH))
        notesBody.addView(songsBox, FrameLayout.LayoutParams(MATCH, MATCH))
        panel.addView(notesBody, lp(MATCH, 0, 1f).m(t = dp(8)))
        showNotesTab(notesTab)
        val wrap = FrameLayout(this)
        wrap.setPadding(dp(8), dp(8), dp(8), dp(8))
        wrap.addView(panel, FrameLayout.LayoutParams(MATCH, MATCH))
        return wrap
    }

    private fun showNotesTab(i: Int) {
        notesTab = i
        for (k in notesTabs.indices) notesTabs[k].active = k == i
        notesBox.visibility = if (i == 0) View.VISIBLE else View.GONE
        songsBox.visibility = if (i == 1) View.VISIBLE else View.GONE
        for (a in notesActions) a.visibility = if (i == 0) View.VISIBLE else View.GONE
        if (i == 1) {
            notesEdit.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(notesEdit.windowToken, 0)
        }
    }

    // ------------------------------------------------------------------ TEMAS (lista de temas)

    private fun buildSongs(): View {
        val box = col()
        val tools = row()
        val load = Btn(this, "CARGAR ARCHIVO…", BtnStyle.LIGHT, 14f)
        load.setOnClickListener { openSetlistFile() }
        tools.addView(load, lp(0, dp(42), 1.4f).m(r = dp(6)))
        val add = Btn(this, "+ TEMA", BtnStyle.LIGHT, 14f)
        add.setOnClickListener { editSong(-1) }
        tools.addView(add, lp(0, dp(42), 1f).m(r = dp(6)))
        val empty = Btn(this, "VACIAR", BtnStyle.OUTLINE, 13f)
        empty.setOnClickListener {
            if (Setlist.songs.isEmpty()) return@setOnClickListener
            AlertDialog.Builder(this, C.DIALOG)
                .setMessage(T("¿Vaciar la lista de temas?"))
                .setPositiveButton(T("Vaciar")) { _, _ ->
                    Setlist.songs.clear()
                    Setlist.current = -1
                    Setlist.source = ""
                    songsChanged()
                }
                .setNegativeButton(T("Cancelar"), null)
                .setOnDismissListener { hideBars() }
                .show()
        }
        tools.addView(empty, lp(0, dp(42), 0.8f))
        box.addView(tools)
        songsSource = label("", 12f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL)
        box.addView(songsSource, lp(MATCH, dp(22)).m(t = dp(4)))
        songsList = col()
        val sv = ScrollView(this)
        sv.isVerticalScrollBarEnabled = false
        sv.addView(songsList, FrameLayout.LayoutParams(MATCH, WRAP))
        box.addView(sv, lp(MATCH, 0, 1f))
        val nav = row()
        val prev = Btn(this, "◀  ANTERIOR", BtnStyle.OUTLINE, 15f)
        prev.setOnClickListener { stepSong(-1) }
        nav.addView(prev, lp(0, dp(48), 1f).m(r = dp(6)))
        val next = Btn(this, "SIGUIENTE  ▶", BtnStyle.LIGHT, 15f)
        next.activeColor = C.ACCENT
        next.active = true
        next.setOnClickListener { stepSong(1) }
        nav.addView(next, lp(0, dp(48), 1f))
        box.addView(nav, lp(MATCH, WRAP).m(t = dp(8)))
        renderSongs()
        return box
    }

    private fun songsChanged() {
        Setlist.save(prefs())
        renderSongs()
    }

    private fun stepSong(dir: Int) {
        val n = Setlist.songs.size
        if (n == 0) return
        Setlist.current = when {
            Setlist.current < 0 -> if (dir > 0) 0 else n - 1
            else -> (Setlist.current + dir).coerceIn(0, n - 1)
        }
        songsChanged()
    }

    private fun renderSongs() {
        songsList.removeAllViews()
        val n = Setlist.songs.size
        songsSource.text = when {
            n == 0 -> "Sin temas. Cargá un .txt / .doc / .docx (un tema por línea) o agregalos a mano."
            Setlist.source.isNotEmpty() -> "$n temas · ${Setlist.source}"
            else -> "$n temas"
        }
        songsSource.maxLines = 2
        Setlist.songs.forEachIndexed { i, s ->
            val cur = i == Setlist.current
            val r = row()
            r.background = rounded(if (cur) C.SURFACE2 else C.BG, 10, if (cur) C.ACCENT else 0)
            r.setPadding(dp(8), dp(4), dp(4), dp(4))
            r.addView(label("${i + 1}", 15f, if (cur) C.ACCENT else C.TEXT_DIM), lp(dp(30), MATCH))
            val txt = col()
            val t = label(s.title, 16f, if (cur) C.TEXT else C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL)
            t.maxLines = 2
            txt.addView(t, lp(MATCH, WRAP))
            if (s.note.isNotEmpty()) {
                val nt = label(s.note, 13f, C.TEXT_DIM, Gravity.START or Gravity.CENTER_VERTICAL)
                nt.typeface = FONT_MEDIUM
                nt.maxLines = 3
                txt.addView(nt, lp(MATCH, WRAP).m(t = dp(2)))
            }
            txt.isClickable = true
            txt.setOnClickListener {
                Setlist.current = if (cur) -1 else i
                songsChanged()
            }
            r.addView(txt, lp(0, WRAP, 1f).m(l = dp(4), r = dp(4)))
            for ((sym, act) in listOf<Pair<String, () -> Unit>>(
                "▲" to { Setlist.move(i, -1); songsChanged() },
                "▼" to { Setlist.move(i, 1); songsChanged() },
                "" to { editSong(i) },
                "✕" to { Setlist.remove(i); songsChanged() }
            )) {
                val b = Btn(this, sym, BtnStyle.SMALL, 15f)
                if (sym.isEmpty()) b.text = Icons.text(Icons.Kind.NOTES)
                b.contentDescription = T(when (sym) { "▲" -> "Subir"; "▼" -> "Bajar"; "✕" -> "Borrar"; else -> "Editar" })
                b.setOnClickListener { act() }
                r.addView(b, lp(dp(40), dp(44)).m(l = dp(3)))
            }
            songsList.addView(r, lp(MATCH, WRAP).m(t = dp(6)))
        }
    }

    /** Editar (i >= 0) o agregar (i = -1) un tema. */
    private fun editSong(i: Int) {
        val s = Setlist.songs.getOrNull(i)
        val box = col()
        box.setPadding(dp(24), dp(8), dp(24), 0)
        val title = EditText(this)
        title.hint = T("Tema")
        title.setSingleLine()
        title.setTextColor(C.TEXT)
        title.setText(s?.title ?: "")
        box.addView(title, lp(MATCH, WRAP))
        val note = EditText(this)
        note.hint = T("Nota (tono, quién arranca, cambios…)")
        note.setTextColor(C.TEXT)
        note.setText(s?.note ?: "")
        box.addView(note, lp(MATCH, WRAP).m(t = dp(8)))
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(if (s == null) T("Agregar tema") else T("Editar tema"))
            .setView(box)
            .setPositiveButton(T("Guardar")) { _, _ ->
                val t = title.text.toString().trim()
                if (t.isEmpty()) return@setPositiveButton
                if (s == null) Setlist.songs.add(Song(t, note.text.toString().trim()))
                else {
                    s.title = t
                    s.note = note.text.toString().trim()
                }
                songsChanged()
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    @Suppress("DEPRECATION")
    private fun openSetlistFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*")
            .putExtra(
                Intent.EXTRA_MIME_TYPES, arrayOf(
                    "text/plain", "text/rtf", "application/rtf", "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/octet-stream"
                )
            )
        try { startActivityForResult(i, REQ_SETLIST) } catch (_: Exception) {}
    }

    private fun onSetlistFile(bytes: ByteArray, display: String) {
        val text = DocText.extract(bytes)
        val list = text?.let { Setlist.parse(it) } ?: emptyList()
        if (list.isEmpty()) {
            Toast.makeText(this, T("No encontré temas en ese archivo. Probá con un .txt o .docx, un tema por línea."), Toast.LENGTH_LONG).show()
            return
        }
        val apply = {
            Setlist.songs.clear()
            Setlist.songs.addAll(list)
            Setlist.current = -1
            Setlist.source = display
            songsChanged()
            Toast.makeText(this, T("${list.size} temas cargados"), Toast.LENGTH_SHORT).show()
        }
        if (Setlist.songs.isEmpty()) apply()
        else AlertDialog.Builder(this, C.DIALOG)
            .setMessage(T("¿Reemplazar la lista actual (${Setlist.songs.size} temas) por los ${list.size} de \"$display\"?"))
            .setPositiveButton(T("Reemplazar")) { _, _ -> apply() }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun toggleNotes() {
        val show = notesPanel.visibility != View.VISIBLE
        notesPanel.visibility = if (show) View.VISIBLE else View.GONE
        if (!show) {
            notesEdit.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(notesEdit.windowToken, 0)
            saveNotes.run()
            hideBars()
        }
    }

    /** Inserta "[12:34] " con el tiempo del show (o la hora, si el cronómetro está en cero). */
    private fun insertMark() {
        val ms = ShowTimer.elapsed()
        val stamp = if (ms > 0) ShowTimer.format(ms)
        else java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date())
        val ed = notesEdit.text
        var pos = notesEdit.selectionStart
        if (pos < 0) pos = ed.length
        val prefix = if (pos > 0 && ed[pos - 1] != '\n') "\n" else ""
        ed.insert(pos, "$prefix[$stamp] ")
        notesEdit.requestFocus()
    }

    // ------------------------------------------------------------------ ESCENAS

    private fun scenesDir(): java.io.File = java.io.File(filesDir, "scenes").also { it.mkdirs() }

    private fun safeName(n: String): String =
        n.trim().ifEmpty { "escena" }.replace(Regex("[^A-Za-z0-9 _\\-áéíóúñÁÉÍÓÚÑ]"), "_").take(40)

    private fun buildScenes(): View {
        val root = row()
        root.gravity = Gravity.TOP
        root.setBackgroundColor(C.BG)
        root.setPadding(dp(14), dp(14), dp(14), dp(14))

        // --- guardar
        val left = col()
        val saveCard = card()
        saveCard.addView(sectionTitle("GUARDAR LA MEZCLA ACTUAL"), lp(MATCH, dp(24)))
        val name = EditText(this)
        name.setTextColor(C.TEXT)
        name.setHintTextColor(C.TICK)
        name.hint = T("Nombre de la escena")
        name.setText(java.text.SimpleDateFormat("dd-MM", java.util.Locale.US).format(java.util.Date()))
        name.setSingleLine()
        name.background = rounded(C.BG, 10, C.LINE)
        name.setPadding(dp(14), 0, dp(14), 0)
        saveCard.addView(name, lp(MATCH, dp(50)).m(t = dp(8)))
        val notes = EditText(this)
        notes.setTextColor(C.TEXT)
        notes.setHintTextColor(C.TICK)
        notes.hint = T("Nota (opcional): lugar, fecha…")
        notes.setSingleLine()
        notes.background = rounded(C.BG, 10, C.LINE)
        notes.setPadding(dp(14), 0, dp(14), 0)
        saveCard.addView(notes, lp(MATCH, dp(50)).m(t = dp(8)))
        val save = Btn(this, "LEER CONSOLA Y GUARDAR", BtnStyle.LIGHT, 17f)
        save.activeColor = C.ACCENT
        save.active = true
        save.setOnClickListener { Scenes.save(name.text.toString(), notes.text.toString()) }
        saveCard.addView(save, lp(MATCH, dp(54)).m(t = dp(12)))
        saveCard.addView(
            label("Se guarda en la tablet, sin internet: en la app y en Descargas/OnMix (se ve en Mis archivos). Se abre en X-Air Edit / X32-Edit.", 13f, C.TEXT_DIM, Gravity.START).also { it.maxLines = 3 },
            lp(MATCH, WRAP).m(t = dp(10))
        )
        saveCard.tag = "tour:scenes.save"
        left.addView(saveCard, lp(MATCH, WRAP))

        val statusCard = card()
        statusCard.addView(sectionTitle("ESTADO"), lp(MATCH, dp(24)))
        val status = label("Listo.", 15f, C.TEXT, Gravity.START or Gravity.TOP)
        status.maxLines = 8
        statusCard.addView(status, lp(MATCH, WRAP).m(t = dp(6)))
        left.addView(statusCard, lp(MATCH, WRAP).m(t = dp(14)))
        // ACERCA DE, RUTEO, idioma, tema y tutorial pasaron a ⚙ AJUSTES (arriba a la derecha): acá queda guardar, cargar y abrir.
        Scenes.onStatus = { msg -> status.text = T(msg) }
        Scenes.onSaveReady = { n, text -> onSceneRead(n, text) }
        // Celular: la columna de la izquierda se desplaza (si no, el estado queda fuera de la pantalla).
        root.addView(if (Layout.compact) scroll(left) else left, lp(0, MATCH, 1f).m(r = dp(14)))

        // --- cargar
        val loadCard = card()
        val head = row()
        head.addView(sectionTitle(if (Layout.compact) "ESCENAS" else "ESCENAS EN LA TABLET").also { it.maxLines = 1 }, lp(0, dp(40), 1f))
        val open = Btn(this, "ABRIR .scn…", BtnStyle.OUTLINE, 15f)
        open.setOnClickListener { openDocument() }
        head.addView(open, lp(dp(sz(140, 110)), dp(40)))
        loadCard.tag = "tour:scenes.list"
        loadCard.addView(head)
        val list = col()
        val files = scenesDir().listFiles()?.filter { it.name.endsWith(".scn") }?.sortedByDescending { it.lastModified() } ?: emptyList()
        if (files.isEmpty()) {
            list.addView(label("Todavía no hay escenas guardadas.", 15f, C.TEXT_DIM, Gravity.START), lp(MATCH, dp(40)))
            // Si se reinstaló la app, las copias siguen en Descargas/OnMix: se recuperan de una.
            val rec = Btn(this, "RECUPERAR ESCENAS DE DESCARGAS/ONMIX", BtnStyle.LIGHT, 14f)
            rec.activeColor = C.SENDS
            rec.active = true
            rec.setOnClickListener { recoverScenes() }
            list.addView(rec, lp(MATCH, dp(50)).m(t = dp(8)))
            list.addView(
                label("Abre Descargas/OnMix: seleccioná todas las escenas (mantené apretada una y tocá las demás) y quedan otra vez en la app. Las de antes de la 0.8.0 están en Descargas/AirMix.", 13f, C.TEXT_DIM, Gravity.START).also { it.maxLines = 3 },
                lp(MATCH, WRAP).m(t = dp(6))
            )
        }
        val df = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.US)
        for (file in files) {
            val r = row()
            r.background = rounded(C.SURFACE2, 10)
            r.setPadding(dp(14), 0, dp(8), 0)
            val t = label(file.name.removeSuffix(".scn"), 17f, C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL)
            r.addView(t, lp(0, MATCH, 1f))
            r.addView(label(df.format(java.util.Date(file.lastModified())), 13f, C.TEXT_DIM), lp(dp(100), MATCH))
            val load = Btn(this, "CARGAR", BtnStyle.LIGHT, 15f)
            load.activeColor = C.SENDS
            load.active = true
            load.setOnClickListener {
                val text = file.readText(Charsets.ISO_8859_1)
                confirmLoad(Scenes.parse(text, file.name.removeSuffix(".scn")))
            }
            r.addView(load, lp(dp(100), dp(40)).m(r = dp(6)))
            val share = Btn(this, "EXPORTAR", BtnStyle.OUTLINE, 13f)
            share.setOnClickListener { exportMenu(share, file.name.removeSuffix(".scn"), file.readText(Charsets.ISO_8859_1)) }
            r.addView(share, lp(dp(90), dp(40)).m(r = dp(6)))
            val del = Btn(this, "✕", BtnStyle.OUTLINE, 15f)
            del.setOnClickListener {
                AlertDialog.Builder(this, C.DIALOG)
                    .setMessage(T("¿Borrar \"${file.name}\" de la tablet?"))
                    .setPositiveButton(T("Borrar")) { _, _ ->
                        file.delete()
                        render()
                    }
                    .setNegativeButton(T("Cancelar"), null)
                    .setOnDismissListener { hideBars() }
                    .show()
            }
            r.addView(del, lp(dp(44), dp(40)))
            list.addView(r, lp(MATCH, dp(56)).m(t = dp(8)))
        }
        loadCard.addView(scroll(list), lp(MATCH, 0, 1f).m(t = dp(6)))
        root.addView(loadCard, lp(0, MATCH, 1.3f))
        return root
    }

    // ------------------------------------------------------------------ MODO DEMO

    private fun confirmStartDemo() {
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Modo demo"))
            .setMessage(T("Simula la consola que elijas (XR12, XR16, XR18 o X32) para probar la app sin consola: nombres, faders, mutes, envíos, EQ, efectos y medidores que se mueven.\n\nMientras está prendido no sale nada por la red. Para salir, tocá \"MODO DEMO ✕\" arriba a la derecha."))
            .setPositiveButton(T("Entrar")) { _, _ -> startDemo() }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun confirmStopDemo() {
        AlertDialog.Builder(this, C.DIALOG)
            .setMessage(T("¿Salir del modo demo? Se vuelve a la consola real (si está en la red)."))
            .setPositiveButton(T("Salir del demo")) { _, _ -> stopDemo() }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    /**
     * ⚙ AJUSTES (arriba a la derecha, tablet y celular): idioma, tema, ⇄ RUTEO, tutorial, novedades,
     * buscar actualización y ACERCA DE. En MÚSICO no está RUTEO; con el candado puesto no abre.
     */
    private fun showSettings() {
        if (locked) return
        hideSends()
        val mus = Mode.musician
        val items = ArrayList<Pair<CharSequence, () -> Unit>>()
        fun add(t: CharSequence, a: () -> Unit) { items.add(Pair(t, a)) }
        val langName = Lang.NAMES.getOrElse(Lang.CODES.indexOf(Lang.code)) { "Español" }
        add(android.text.SpannableStringBuilder(Icons.text(Icons.Kind.GLOBE, "IDIOMA")).append(" · ").append(langName.uppercase())) { pickLanguage() }
        add(android.text.SpannableStringBuilder(Icons.text(if (C.light) Icons.Kind.SUN else Icons.Kind.MOON, "SKIN")).append(" · ").append(T(Skin.NAMES[C.skin]))) { showSkins() }
        if (!mus) add(Icons.text(Icons.Kind.ROUTING, "RUTEO")) {
            tab = Tab.SCENES
            detail = null
            routingOpen = true
            render()
        }
        add(T("?  VER TUTORIAL")) { if (mus) startMusicianTour() else startMixTour() }
        add(Icons.text(Icons.Kind.STAR, "VER NOVEDADES")) { showNews() }
        add(T("BUSCAR ACTUALIZACIÓN")) { Updater.check(this, manual = true) { true } }
        add(T("PRIVACIDAD Y TÉRMINOS")) { showLegal() }
        add(T("ACERCA DE")) { showAbout() }

        // Panel arriba a la derecha, abajo del engranaje (mismo fondo oscuro que ENVÍOS: tocar afuera cierra).
        val box = col()
        box.background = rounded(C.SURFACE, 14, C.LINE)
        box.setPadding(dp(sz(16, 12)), dp(sz(10, 6)), dp(sz(16, 12)), dp(sz(14, 10)))
        box.isClickable = true
        val head = row()
        head.gravity = Gravity.CENTER_VERTICAL
        val title = label("", sz(18f, 15f), C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL)
        title.text = Icons.text(Icons.Kind.GEAR, "AJUSTES")
        head.addView(title, lp(0, WRAP, 1f))
        head.addView(label("Tocá afuera para cerrar", sz(13f, 12f), C.TEXT_DIM, Gravity.END or Gravity.CENTER_VERTICAL), lp(WRAP, WRAP))
        box.addView(head, lp(MATCH, dp(sz(36, 28))))
        val cols = 2
        var r: LinearLayout? = null
        items.forEachIndexed { i, (text, act) ->
            if (i % cols == 0) {
                val nr = row()
                r = nr
                box.addView(nr, lp(MATCH, dp(sz(54, 44))).m(t = dp(sz(10, 6))))
            }
            val b = Btn(this, "", BtnStyle.OUTLINE, sz(16f, 13f))
            b.text = text
            b.fitOneLine(9)
            b.setPadding(dp(8), 0, dp(8), 0)
            b.setOnClickListener {
                hideSends()
                act()
            }
            r!!.addView(b, lp(0, MATCH, 1f).m(l = if (i % cols == 0) 0 else dp(sz(10, 6))))
        }
        if (items.size % cols != 0) r?.addView(View(this), lp(0, MATCH, 1f).m(l = dp(sz(10, 6))))
        overlay.removeAllViews()
        val w = minOf(dp(sz(540, 460)), resources.displayMetrics.widthPixels - dp(24))
        overlay.addView(box, FrameLayout.LayoutParams(w, WRAP, Gravity.TOP or Gravity.END).also {
            it.topMargin = dp(sz(58, 44))
            it.rightMargin = dp(sz(12, 8))
        })
        overlay.visibility = View.VISIBLE
    }

    /** ⚙ AJUSTES → SKIN: las cinco muestras dibujadas; tocar una la aplica en el momento (sin cortar la conexión) y deja elegir otra. */
    private fun showSkins() {
        if (locked) return
        hideSends()
        val box = col()
        box.background = rounded(C.SURFACE, 14, C.LINE)
        box.setPadding(dp(sz(16, 10)), dp(sz(10, 6)), dp(sz(16, 10)), dp(sz(16, 10)))
        box.isClickable = true
        val head = row()
        head.gravity = Gravity.CENTER_VERTICAL
        head.addView(label("ELEGÍ EL SKIN", sz(18f, 15f), C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL), lp(0, WRAP, 1f))
        head.addView(label("Tocá afuera para cerrar", sz(13f, 12f), C.TEXT_DIM, Gravity.END or Gravity.CENTER_VERTICAL), lp(WRAP, WRAP))
        box.addView(head, lp(MATCH, dp(sz(36, 26))).m(b = dp(sz(8, 4))))
        val r = row()
        Skin.NAMES.forEachIndexed { i, name ->
            val on = i == C.skin
            val card = col()
            val pad = dp(4)
            card.setPadding(pad, pad, pad, pad)
            card.background = rounded(C.PANEL, 8).also { it.setStroke(dp(if (on) 3 else 1), if (on) C.ACCENT else C.LINE) }
            card.addView(SkinPreview(this, i), lp(MATCH, 0, 1f))
            val t = label(name, sz(16f, 12f), if (on) C.ACCENT else C.TEXT)
            if (on) t.text = "✓ " + T(name)
            t.fitOneLine(8)
            card.addView(t, lp(MATCH, dp(sz(34, 26))))
            card.contentDescription = "SKIN " + T(name)
            card.isSelected = on
            card.setOnClickListener {
                if (i != C.skin) setSkin(i)
                showSkins()
            }
            r.addView(card, lp(0, MATCH, 1f).m(l = if (i == 0) 0 else dp(sz(10, 6))))
        }
        box.addView(r, lp(MATCH, dp(sz(300, 214))))
        overlay.removeAllViews()
        overlay.addView(box, FrameLayout.LayoutParams(minOf(dp(sz(980, 760)), resources.displayMetrics.widthPixels - dp(16)), WRAP, Gravity.CENTER))
        overlay.visibility = View.VISIBLE
    }

    /** VER TUTORIAL en MÚSICO: el recorrido corto de su pantalla (el de MEZCLA muestra cosas que en MÚSICO no están). */
    private fun startMusicianTour() {
        if (locked) return
        tab = Tab.MIX
        detail = null
        layerIdx = 0
        render()
        val t = Guide.SCREENS["mus"] ?: return
        guide.showTour(t, onDone = { Guide.done(prefs(), "mus") }, onSkip = {})
    }

    /** ⚙ AJUSTES → IDIOMA: elegir el idioma de la app. Se rearma la pantalla en el lugar (no corta la conexión). */
    private fun pickLanguage() {
        val cur = Lang.CODES.indexOf(Lang.code)
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(Icons.text(Icons.Kind.GLOBE, "Idioma"))
            .setSingleChoiceItems(Lang.NAMES.toTypedArray(), cur) { d, i ->
                d.dismiss()
                if (i != cur) {
                    Lang.set(this, Lang.CODES[i])
                    applyLanguage()
                }
            }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    /** Solo para las capturas: GRAFITO o CLARO. */
    private fun setLight(on: Boolean) = setSkin(if (on) Skin.CLARO else Skin.GRAFITO)

    private fun setSkin(i: Int) {
        C.set(this, i)
        applyActivityTheme()
        applyLanguage()
    }

    /** Menús y campos de texto del sistema, acordes al tema. */
    private fun applyActivityTheme() {
        setTheme(if (C.light) android.R.style.Theme_Material_Light_NoActionBar_Fullscreen else android.R.style.Theme_Material_NoActionBar_Fullscreen)
    }

    private fun applyLanguage() {
        val keepDetail = detail
        val keepTab = tab
        val keepRouting = routingOpen
        setContentView(buildRoot())
        watchLinks()
        rebuildRail()
        detail = keepDetail
        // Se queda en la pantalla donde estaba (idioma y tema ahora se cambian desde ⚙ AJUSTES, en cualquier pestaña).
        tab = keepTab
        routingOpen = keepRouting
        applyMode()
        render()
        updateConn()
    }

    /** DEMO: elegir qué consola simular (XR12, XR16, XR18 o X32), para que la prueba sea a medida. */
    private fun pickDemoModel(then: (String) -> Unit) {
        val labels = arrayOf(
            "XR12  ·  12 canales, 2 buses",
            "XR16  ·  16 canales, 4 buses",
            "XR18  ·  16 canales, 6 buses",
            "X32 / M32  ·  32 canales, 16 buses, DCA"
        )
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("¿Qué consola querés probar?"))
            .setItems(labels.map { T(it) }.toTypedArray()) { _, i -> then(Demo.MODELS[i]) }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun startDemo(model: String = Demo.model) {
        everConnected = false
        showLostBanner(false)
        Demo.start(model)
        Mode.musicianBus = 0
        sends = SendTarget.MAIN
        detail = null
        tab = Tab.MIX
        layerIdx = 0
        watchLinks()
        rebuildRail()
        render()
        updateConn()
    }

    private fun stopDemo() {
        Demo.stop()
        prefs().getString("model", null)?.let { App.applyModel(it) }
        Clip.reset()
        sends = SendTarget.MAIN
        detail = null
        layerIdx = 0
        connected = false
        watchLinks()
        rebuildRail()
        render()
        updateConn()
        App.store.requeryObserved()
        Mode.musicianBus = 0
        applyMode()
        openStart(connection = true)
    }

    /** ⚙ AJUSTES → PRIVACIDAD Y TÉRMINOS (texto aprobado por Joaquín el 01/01/2027; tabla en Legal.kt = Legal.swift). */
    private fun showLegal() {
        if (locked) return
        hideSends()
        val c = col()
        c.setPadding(dp(sz(28, 18)), dp(sz(16, 8)), dp(sz(28, 18)), dp(12))
        for (it in Legal.TEXT) {
            val t = TextView(this)
            t.setTextColor(if (it.kind == 'p' || it.kind == 'b') C.TEXT_DIM else C.TEXT)
            t.textSize = when (it.kind) { 'H' -> sz(22f, 19f); 'h' -> sz(17f, 15f); else -> sz(15f, 14f) }
            if (it.kind == 'H' || it.kind == 'h') t.typeface = android.graphics.Typeface.DEFAULT_BOLD
            t.setLineSpacing(0f, 1.2f)
            if (it.kind == 'u') {
                t.text = it.text
                t.setTextColor(C.ACCENT)
                t.minHeight = dp(44)
                t.gravity = Gravity.CENTER_VERTICAL
                t.setOnClickListener { _ -> try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(it.text))) } catch (_: Exception) {} }
            } else t.text = (if (it.kind == 'b') "•  " else "") + T(it.text)
            c.addView(t, lp(MATCH, WRAP).m(t = dp(when (it.kind) { 'H' -> 20; 'h' -> 14; 'b' -> 5; else -> 7 })))
        }
        val box = col()
        box.background = rounded(C.SURFACE, 14, C.LINE)
        box.setPadding(0, dp(sz(10, 6)), 0, dp(sz(10, 6)))
        box.isClickable = true
        val head = row()
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(dp(sz(28, 18)), 0, dp(sz(20, 12)), 0)
        head.addView(label("PRIVACIDAD Y TÉRMINOS", sz(18f, 15f), C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL), lp(0, WRAP, 1f))
        val x = Btn(this, "Cerrar", BtnStyle.OUTLINE, sz(15f, 13f))
        x.setOnClickListener { hideSends() }
        head.addView(x, lp(dp(sz(120, 96)), dp(44)))
        box.addView(head, lp(MATCH, dp(sz(50, 46))))
        val sv = android.widget.ScrollView(this)
        sv.addView(c)
        box.addView(sv, lp(MATCH, 0, 1f))
        overlay.removeAllViews()
        val m = resources.displayMetrics
        overlay.addView(box, FrameLayout.LayoutParams(minOf(dp(sz(760, 680)), m.widthPixels - dp(24)), m.heightPixels - dp(sz(80, 24)), Gravity.CENTER))
        overlay.visibility = View.VISIBLE
    }

    /** ACERCA DE: autoría, contacto y créditos. */
    private fun showAbout() {
        val ver = try { packageManager.getPackageInfo(packageName, 0).versionName ?: "" } catch (_: Exception) { "" }
        val msg = listOf(
            "OnMix $ver",
            T("Creada por Joaquín Nachman · 2026") + "\n" + T("Instagram: @joaquinnachman"),
            T("Errores y sugerencias: joaquinnachman@gmail.com"),
            T("App independiente, compatible con consolas Behringer X Air y X32. No está afiliada a Behringer ni a Music Tribe."),
            T("Tablas de efectos y formato de escenas basados en el trabajo de Patrick-Gilles Maillot. Tipografía del logo: Sora (SIL OFL).")
        ).joinToString("\n\n")
        // Tutorial, novedades y buscar actualización están en ⚙ AJUSTES, al lado de ACERCA DE.
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Acerca de"))
            .setMessage(msg)
            // Se cierra tocando afuera o con Cerrar.
            .setPositiveButton(T("Cerrar"), null)
            .setNeutralButton(T("Reportar error")) { _, _ ->
                val i = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:joaquinnachman@gmail.com"))
                    .putExtra(Intent.EXTRA_SUBJECT, "OnMix $ver: error / sugerencia")
                try { startActivity(i) } catch (_: Exception) {
                    Toast.makeText(this, T("joaquinnachman@gmail.com"), Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton(T("Instagram")) { _, _ ->
                try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://instagram.com/joaquinnachman"))) } catch (_: Exception) {}
            }
            .setOnDismissListener { hideBars() }
            .show()
    }

    private fun onSceneRead(name: String, text: String) {
        val f = java.io.File(scenesDir(), safeName(name) + ".scn")
        f.writeText(text, Charsets.ISO_8859_1)
        if (tab == Tab.SCENES) render()
        // Copia local en Descargas/OnMix: no necesita internet (la tablet suele estar en el WiFi de la consola).
        val where = saveToDownloads(name, text)
        Scenes.onStatus?.invoke(
            if (where != null) "✓ Guardada en la tablet: \"${f.name}\" (en la app y en $where)."
            else "✓ Guardada en la app como \"${f.name}\". No se pudo copiar a Descargas: usá EXPORTAR."
        )
    }

    /** EXPORTAR: a Descargas de la tablet (local) o a otra carpeta / app con el selector del sistema. */
    private fun exportMenu(anchor: View, name: String, text: String) {
        val pm = android.widget.PopupMenu(this, anchor)
        pm.menu.add(0, 1, 0, T("Guardar en Descargas/OnMix (tablet)"))
        pm.menu.add(0, 2, 1, T("Elegir carpeta o app…"))
        pm.setOnMenuItemClickListener { item ->
            if (item.itemId == 1) {
                val where = saveToDownloads(name, text)
                Toast.makeText(this, if (where != null) T("Guardada en $where") else T("No se pudo guardar en Descargas"), Toast.LENGTH_LONG).show()
            } else {
                exportDocument(name, text)
            }
            true
        }
        pm.show()
    }

    /**
     * Guarda el .scn en Descargas/OnMix de la tablet (MediaStore, Android 10+, sin permisos).
     * Devuelve la ruta para mostrar, o null si no se pudo.
     */
    private fun saveToDownloads(name: String, text: String): String? {
        val file = safeName(name) + ".scn"
        val bytes = text.toByteArray(Charsets.ISO_8859_1)
        return try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                val cv = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, file)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/OnMix")
                }
                val uri = contentResolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: return null
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return null
                "Descargas/OnMix/$file"
            } else {
                @Suppress("DEPRECATION")
                val dir = java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "OnMix")
                dir.mkdirs()
                java.io.File(dir, file).writeBytes(bytes)
                "Descargas/OnMix/$file"
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun confirmLoad(scene: Scenes.Scene) {
        if (Scenes.busy()) return
        val ph = Scenes.phantomOn(scene)
        val warn = if (ph.isEmpty()) "\n\n48V: apagado en todas las entradas."
        else "\n\n⚠ ESTA ESCENA PRENDE 48V EN: entrada ${ph.joinToString(", ")}. El resto queda apagado."
        AlertDialog.Builder(this, C.DIALOG)
            .setTitle(T("Cargar \"${scene.name}\""))
            .setMessage(T("Esto reemplaza la mezcla actual de la consola (${scene.lines.size} bloques). Los links stereo y el 48V quedan como dice la escena; lo que no trae, apagado.$warn\n\nAntes de cargar se verifica el formato con la consola; lo que no se pueda verificar queda como está."))
            .setPositiveButton(T("Cargar")) { _, _ -> Scenes.load(scene) }
            .setNegativeButton(T("Cancelar"), null)
            .setOnDismissListener { hideBars() }
            .show()
    }

    @Suppress("DEPRECATION")
    private fun exportDocument(name: String, text: String) {
        pendingExport = text
        val i = Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/octet-stream")
            .putExtra(Intent.EXTRA_TITLE, safeName(name) + ".scn")
        try { startActivityForResult(i, REQ_SAVE) } catch (_: Exception) {}
    }

    /** Selector del sistema abierto en Descargas/OnMix, con selección múltiple. */
    @Suppress("DEPRECATION")
    private fun recoverScenes() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*")
            .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            i.putExtra(
                android.provider.DocumentsContract.EXTRA_INITIAL_URI,
                android.net.Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload%2FOnMix")
            )
        }
        try { startActivityForResult(i, REQ_RECOVER) } catch (_: Exception) {}
    }

    /** Ya hay una copia con ese nombre en Descargas/OnMix, o en la carpeta de antes, Descargas/AirMix (para no duplicarla). */
    private fun inDownloads(name: String): Boolean {
        if (android.os.Build.VERSION.SDK_INT < 29) {
            @Suppress("DEPRECATION")
            val dir = java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "OnMix")
            val old = java.io.File(dir.parentFile, "AirMix")
            return java.io.File(dir, safeName(name) + ".scn").exists() || java.io.File(old, safeName(name) + ".scn").exists()
        }
        return try {
            contentResolver.query(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(android.provider.MediaStore.MediaColumns._ID),
                "${android.provider.MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${android.provider.MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
                arrayOf(safeName(name) + ".scn", "%Mix%"), null
            )?.use { it.count > 0 } ?: false
        } catch (_: Exception) { false }
    }

    @Suppress("DEPRECATION")
    private fun openDocument() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*")
        try { startActivityForResult(i, REQ_OPEN) } catch (_: Exception) {}
    }

    private fun displayName(uri: android.net.Uri): String {
        try {
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) return c.getString(0) ?: ""
            }
        } catch (_: Exception) {}
        return (uri.lastPathSegment ?: "").substringAfterLast('/').substringAfterLast(':')
    }

    @Deprecated("Activity API")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        hideBars()
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        try {
            if (requestCode == REQ_RECOVER) {
                val uris = ArrayList<android.net.Uri>()
                val clip = data.clipData
                if (clip != null) for (k in 0 until clip.itemCount) uris.add(clip.getItemAt(k).uri) else uris.add(uri)
                var n = 0
                for (u in uris) {
                    val text = contentResolver.openInputStream(u)?.use { it.readBytes().toString(Charsets.ISO_8859_1) } ?: continue
                    val sc = Scenes.parse(text, displayName(u).removeSuffix(".scn"))
                    if (sc.lines.isEmpty()) continue
                    java.io.File(scenesDir(), safeName(displayName(u).removeSuffix(".scn").ifEmpty { sc.name }) + ".scn").writeText(text, Charsets.ISO_8859_1)
                    n++
                }
                if (tab == Tab.SCENES) render()
                Toast.makeText(this, if (n > 0) T("$n escenas recuperadas") else T("No se encontraron escenas .scn"), Toast.LENGTH_LONG).show()
            } else if (requestCode == REQ_SETLIST) {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
                onSetlistFile(bytes, displayName(uri))
            } else if (requestCode == REQ_SAVE) {
                val text = pendingExport ?: return
                contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.ISO_8859_1)) }
                pendingExport = null
                Toast.makeText(this, T("Escena exportada"), Toast.LENGTH_SHORT).show()
            } else if (requestCode == REQ_OPEN) {
                val text = contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.ISO_8859_1) } ?: return
                var display = uri.lastPathSegment ?: "escena"
                display = display.substringAfterLast('/').substringAfterLast(':').removeSuffix(".scn")
                val scene = Scenes.parse(text, display)
                if (scene.lines.isEmpty()) {
                    Toast.makeText(this, T("Ese archivo no parece una escena .scn"), Toast.LENGTH_LONG).show()
                    return
                }
                java.io.File(scenesDir(), safeName(scene.name) + ".scn").writeText(text, Charsets.ISO_8859_1)
                // Copia de respaldo en Descargas/OnMix, que sobrevive aunque se desinstale la app.
                if (!inDownloads(scene.name)) saveToDownloads(scene.name, text)
                if (tab == Tab.SCENES) render()
                confirmLoad(scene)
            }
        } catch (e: Exception) {
            Toast.makeText(this, T("No se pudo leer/escribir el archivo: ${e.message}"), Toast.LENGTH_LONG).show()
        }
    }
}
