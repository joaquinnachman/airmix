package ar.joaquin.airmix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

/** Cambios confirmados y recarga al reconectar, contra una consola de mentira que pierde paquetes. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StoreTest {
    private val console = HashMap<String, Any>()
    private val store = Store()
    private var lose = 0
    private var sent = 0
    private val asked = ArrayList<String>()

    @Before
    fun setup() {
        if (Demo.on) Demo.stop()
        store.send = { a, v ->
            sent++
            if (lose > 0) lose-- else console[a] = v
        }
        store.ask = { a -> asked.add(a) }
    }

    /** Deja pasar el tiempo, contestando cada pregunta. */
    private fun run(ms: Int) {
        for (i in 0 until ms / 50) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(50))
            store.confirmTick()
            val q = asked.toList()
            asked.clear()
            for (a in q) console[a]?.let { store.incoming(a, it) }
        }
    }

    @Test
    fun mutePerdidoSeReenvia() {
        console["/ch/01/mix/on"] = 1
        store.incoming("/ch/01/mix/on", 1)
        lose = 2
        store.set("/ch/01/mix/on", 0)
        assertEquals(1, console["/ch/01/mix/on"])
        run(4000)
        assertEquals(0, console["/ch/01/mix/on"])
        assertEquals(0, store.int("/ch/01/mix/on", 9))
        assertEquals(3, sent)
    }

    @Test
    fun ultimoPuntoDelFaderPerdido() {
        store.incoming("/ch/02/mix/fader", 0.2f)
        store.set("/ch/02/mix/fader", 0.4f)
        store.set("/ch/02/mix/fader", 0.6f)
        lose = 1
        store.set("/ch/02/mix/fader", 0.8f)
        run(3000)
        assertEquals(0.8f, console["/ch/02/mix/fader"] as Float, 0.001f)
    }

    @Test
    fun siLoMovioOtroMandaLaConsola() {
        store.incoming("/ch/03/mix/fader", 0.2f)
        store.set("/ch/03/mix/fader", 0.4f)
        console["/ch/03/mix/fader"] = 0.9f
        run(3000)
        assertEquals(0.9f, store.float("/ch/03/mix/fader"), 0.001f)
        assertEquals(1, sent)
    }

    @Test
    fun sinPerdidasNoReenvia() {
        store.incoming("/ch/04/mix/on", 1)
        store.set("/ch/04/mix/on", 0)
        run(3000)
        assertEquals(1, sent)
    }

    @Test
    fun siNuncaLlegaSeMuestraLaVerdad() {
        console["/ch/05/mix/on"] = 1
        store.incoming("/ch/05/mix/on", 1)
        lose = 99
        store.set("/ch/05/mix/on", 0)
        run(6000)
        assertEquals(1, store.int("/ch/05/mix/on", 9))
    }

    @Test
    fun alReconectarSePideTambienLoQueNoEstaEnPantalla() {
        store.incoming("/ch/09/mix/fader", 0.3f)
        console["/ch/09/mix/fader"] = 0.7f
        store.requeryObserved()
        assertTrue("/ch/09/mix/fader" in asked)
        asked.clear()
        // Se perdió la respuesta: se vuelve a pedir.
        store.requeryMissing()
        run(100)
        assertEquals(0.7f, store.float("/ch/09/mix/fader"), 0.001f)
    }
}
