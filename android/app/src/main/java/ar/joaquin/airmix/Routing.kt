package ar.joaquin.airmix

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

/**
 * RUTEO (pedido de Joaquín, 14/12/2026, como el panel de ruteo de MX-Mix): por si hay que cambiar algún ruteo.
 * Igual que Routing.swift. Direcciones (X Air: behringer.world X-Air OSC + XAirSetScene.h de P.-G. Maillot;
 * X32: X32CmdList.csv / X32CfgMain.h):
 *  X Air
 *   - entrada de cada canal: /ch/NN/config/insrc (ya usada en CONFIG → PREAMP);
 *   - XR18 (USB 18×18): /ch/NN/preamp/rtnsw (0 = preamp, 1 = USB) y /ch/NN/config/rtnsrc (U01-18);
 *   - salida MAIN y auriculares: /routing/main/01|02/src (LR, MON, U0102 … U1718; las USB solo en XR18);
 *   - AUX OUT: /routing/aux/NN/src y /pos (ya usadas en CONFIG del bus);
 *   - XR18: USB SENDS /routing/usb/01..18/src (0-37) y /pos; ULTRANET /routing/p16/01..16/src (0-55) y /pos.
 *  X32
 *   - bloques de entradas: /config/routing/IN/1-8 … 25-32 (0-19: AN, AES50 A, AES50 B, CARD);
 *   - fuente de cada canal: /ch/NN/config/source.
 */
object Routing {
    /** Fuentes de /routing/usb (0-37) y, con las 18 USB al final, de /routing/aux y /routing/p16 (0-55). */
    private val XAIR_SRC_BASE: List<String> = (1..16).map { "CH ${Fmt.two(it)}" } + listOf("AUX L", "AUX R") +
        (1..4).flatMap { listOf("FX$it L", "FX$it R") } + (1..6).map { "BUS $it" } + (1..4).map { "FX SEND $it" } +
        listOf("MAIN L", "MAIN R")
    private val XAIR_SRC_USB: List<String> = XAIR_SRC_BASE + (1..18).map { "USB $it" }

    private val MAIN_SRC_FULL: List<String> = listOf("MAIN LR", "MONITOR") + (1..17 step 2).map { "USB $it-${it + 1}" }
    private val MAIN_SRC_SHORT: List<String> = listOf("MAIN LR", "MONITOR")

    private val X32_IN_BLOCKS: List<String> = listOf("AN 1-8", "AN 9-16", "AN 17-24", "AN 25-32") +
        listOf("A 1-8", "A 9-16", "A 17-24", "A 25-32", "A 33-40", "A 41-48") +
        listOf("B 1-8", "B 9-16", "B 17-24", "B 25-32", "B 33-40", "B 41-48") +
        listOf("CARD 1-8", "CARD 9-16", "CARD 17-24", "CARD 25-32")

    /** XR18 / X18 / MR18: interfaz USB de 18 canales y salida Ultranet. */
    fun hasUsb(): Boolean {
        val c = App.console
        return !c.isX32 && c.channels >= 16 && c.buses >= 6
    }

    fun build(ctx: Context, onBack: () -> Unit): View = with(ctx) {
        val root = col()
        root.setBackgroundColor(C.BG)
        val bar = row()
        bar.setBackgroundColor(C.PANEL)
        bar.setPadding(dp(10), 0, dp(10), 0)
        val back = Btn(this, "‹  VOLVER", BtnStyle.OUTLINE, 16f)
        back.setOnClickListener { onBack() }
        bar.addView(back, lp(dp(120), dp(42)))
        bar.addView(label("⇄  RUTEO  ·  ${App.console.model}", 22f, C.TEXT, Gravity.START or Gravity.CENTER_VERTICAL), lp(0, MATCH, 1f).m(l = dp(14)))
        root.addView(bar, lp(MATCH, dp(sz(60, 48))))

        val body = col()
        body.setPadding(dp(sz(20, 10)), dp(sz(16, 8)), dp(sz(20, 10)), dp(16))
        body.addView(
            label("Cambiar un ruteo en pleno show puede dejar algo sin sonido: revisalo antes de tocar.", sz(14f, 12f), C.YELLOW, Gravity.START).also { it.maxLines = 2 },
            lp(MATCH, WRAP).m(b = dp(12))
        )
        if (App.console.isX32) x32(this, body) else xair(this, body)
        root.addView(scroll(hwrap(body)), lp(MATCH, 0, 1f))
        root
    }

    private fun Context.box(root: LinearLayout, title: String, note: String? = null): LinearLayout {
        val c = card()
        c.addView(sectionTitle(title), lp(MATCH, dp(22)).m(b = dp(6)))
        if (note != null) c.addView(label(note, 13f, C.TEXT_DIM, Gravity.START).also { it.maxLines = 2 }, lp(MATCH, WRAP).m(b = dp(8)))
        root.addView(c, lp(MATCH, WRAP).m(b = dp(14)))
        return c
    }

    /** En tablet, las filas cortas van de a dos por renglón (si no, media pantalla quedaba vacía). */
    private class TwoCols(private val ctx: Context, private val root: LinearLayout, private val on: Boolean) {
        private var line: LinearLayout? = null
        fun add(r: View) {
            if (!on) {
                root.addView(r, lp(MATCH, WRAP).m(b = ctx.dp(6)))
                return
            }
            val cur = line
            if (cur == null) {
                val l = ctx.row()
                l.addView(r, lp(0, WRAP, 1f))
                l.addView(View(ctx), lp(0, 1, 1f)) // lugar del segundo
                root.addView(l, lp(MATCH, WRAP).m(b = ctx.dp(6)))
                line = l
            } else {
                cur.removeViewAt(1)
                cur.addView(r, lp(0, WRAP, 1f))
                line = null
            }
        }
    }

    /** Fila: rótulo de la tira (con su nombre en vivo) + controles. */
    private fun Context.stripRow(s: Strip): LinearLayout {
        val r = row()
        val name = label(s.title, 15f, Sector.of(s.kind), Gravity.START or Gravity.CENTER_VERTICAL)
        name.bind(s.nameAddr) { v -> val n = v.toString(); name.text = if (n.isEmpty()) s.title else T("${s.title} · $n") }
        name.fitOneLine(10)
        r.addView(name, lp(dp(sz(210, 170)), dp(52)))
        return r
    }

    private fun xair(ctx: Context, body: LinearLayout) = with(ctx) {
        val c = App.console
        val usb = hasUsb()

        // --- entradas
        val inCard = box(body, "ENTRADAS", if (usb) "Qué entra a cada canal: la entrada física (con su preamp) o un retorno USB de la compu." else "Qué entrada física entra a cada canal (GAIN y 48V siguen a la entrada).")
        val two = TwoCols(this, inCard, on = !usb && !Layout.compact)
        for (s in stripsOfKind(Kind.CH)) {
            val r = stripRow(s)
            r.addView(selector("ENTRADA", s.sourceAddr, sourceOptions()), lp(dp(190), dp(52)).m(l = dp(8)))
            if (usb) {
                r.addView(toggle("USB", "${s.prefix}/preamp/rtnsw", color = C.SENDS, sp = 16f), lp(dp(84), dp(52)).m(l = dp(10)))
                r.addView(selector("RETORNO USB", "${s.prefix}/config/rtnsrc", (1..18).map { "USB ${Fmt.two(it)}" }), lp(dp(190), dp(52)).m(l = dp(10)))
            }
            two.add(r)
        }

        // --- salidas principales
        val outCard = box(body, "SALIDAS", "MAIN = los conectores MAIN OUT de atrás. AURICULARES = la salida PHONES.")
        val mainOpts = if (usb) MAIN_SRC_FULL else MAIN_SRC_SHORT
        val r1 = row()
        r1.addView(selector("MAIN OUT", "/routing/main/01/src", mainOpts), lp(dp(220), dp(52)))
        r1.addView(selector("AURICULARES", "/routing/main/02/src", mainOpts), lp(dp(220), dp(52)).m(l = dp(14)))
        outCard.addView(r1)

        // --- AUX OUT (lo mismo que CONFIG del bus)
        val nAux = minOf(6, c.buses)
        if (nAux > 0) {
            val auxCard = box(body, "AUX OUT", "Lo que sale por cada AUX OUT de atrás. Para un monitor: el BUS del mismo número, desde POST FADER.")
            for (n in 1..nAux) {
                val r = row()
                r.addView(label("AUX OUT $n", 15f, Sector.BUS, Gravity.START or Gravity.CENTER_VERTICAL), lp(dp(sz(130, 110)), dp(52)))
                r.addView(selector("SALE", AuxOut.srcAddr(n), AuxOut.SRC), lp(dp(200), dp(52)))
                r.addView(selector("DESDE", AuxOut.posAddr(n), AuxOut.POS), lp(dp(230), dp(52)).m(l = dp(10)))
                auxCard.addView(r, lp(MATCH, WRAP).m(b = dp(6)))
            }
        }

        if (!usb) return@with
        // --- USB a la compu (XR18)
        val usbCard = box(body, "USB A LA COMPU", "Qué graba la compu en cada canal USB.")
        for (n in 1..18) {
            val r = row()
            r.addView(label("USB $n", 15f, C.SENDS, Gravity.START or Gravity.CENTER_VERTICAL), lp(dp(sz(130, 110)), dp(52)))
            r.addView(selector("SALE", "/routing/usb/${Fmt.two(n)}/src", XAIR_SRC_BASE), lp(dp(200), dp(52)))
            r.addView(selector("DESDE", "/routing/usb/${Fmt.two(n)}/pos", AuxOut.POS), lp(dp(230), dp(52)).m(l = dp(10)))
            usbCard.addView(r, lp(MATCH, WRAP).m(b = dp(6)))
        }
        // --- Ultranet (XR18)
        val p16 = box(body, "ULTRANET", "Los 16 canales del conector ULTRANET (monitoreo personal P16).")
        for (n in 1..16) {
            val r = row()
            r.addView(label("P16 $n", 15f, Sector.MTX, Gravity.START or Gravity.CENTER_VERTICAL), lp(dp(sz(130, 110)), dp(52)))
            r.addView(selector("SALE", "/routing/p16/${Fmt.two(n)}/src", XAIR_SRC_USB), lp(dp(200), dp(52)))
            r.addView(selector("DESDE", "/routing/p16/${Fmt.two(n)}/pos", AuxOut.POS), lp(dp(230), dp(52)).m(l = dp(10)))
            p16.addView(r, lp(MATCH, WRAP).m(b = dp(6)))
        }
    }

    private fun x32(ctx: Context, body: LinearLayout) = with(ctx) {
        val blocks = box(body, "BLOQUES DE ENTRADA", "De dónde llegan las entradas 1-32 de a 8: AN = locales, A/B = AES50 (stagebox), CARD = tarjeta.")
        val labels = listOf("IN 1-8", "IN 9-16", "IN 17-24", "IN 25-32")
        for (i in X32_IN_ROUTING.indices) {
            val r = row()
            r.addView(label(labels[i], 15f, Sector.CH, Gravity.START or Gravity.CENTER_VERTICAL), lp(dp(sz(130, 110)), dp(52)))
            r.addView(selector("DESDE", X32_IN_ROUTING[i], X32_IN_BLOCKS), lp(dp(220), dp(52)))
            blocks.addView(r, lp(MATCH, WRAP).m(b = dp(6)))
        }
        val inCard = box(body, "FUENTE DE CADA CANAL")
        val two = TwoCols(this, inCard, on = !Layout.compact)
        for (s in stripsOfKind(Kind.CH)) {
            val r = stripRow(s)
            r.addView(selector("FUENTE", s.sourceAddr, sourceOptions()), lp(dp(200), dp(52)).m(l = dp(8)))
            two.add(r)
        }
    }
}
