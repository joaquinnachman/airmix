package ar.joaquin.airmix

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * Capturas de pantalla para revisar celular y tablet en cada versión (regla de CLAUDE.md).
 * Se generan en CI con Robolectric y se suben al Release (android-celular-…, android-tablet-…).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class ScreensTest {
    private val out = File("build/screens").also { it.mkdirs() }

    private fun launch(): MainActivity {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE).edit()
            .putString("ip", "10.255.255.1").putString("model", "XR12").putString("lang", "es").commit()
        // Tutorial y novedades: en las capturas de siempre no salen solos (tienen sus propias capturas).
        Guide.markAllSeen(ctx.getSharedPreferences("airmix", Context.MODE_PRIVATE))
        // Nombres y colores de ejemplo, como si la consola ya hubiera respondido.
        val names = listOf("VOZ 1", "VOZ 2", "GUITARRA", "BAJO", "TECLADO L", "TECLADO R", "PISTA L", "PISTA R")
        for (i in 1..8) {
            App.store.incoming("/ch/${Fmt.two(i)}/config/name", names[i - 1])
            App.store.incoming("/ch/${Fmt.two(i)}/config/color", (i % 7) + 1)
            App.store.incoming("/ch/${Fmt.two(i)}/mix/fader", 0.55f + i * 0.03f)
            App.store.incoming("/ch/${Fmt.two(i)}/mix/on", 1)
        }
        App.store.incoming("/lr/mix/fader", 0.75f)
        App.store.incoming("/lr/mix/on", 1)
        val act = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        idle()
        return act
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(800))

    private fun call(act: MainActivity, name: String, vararg args: Any) {
        val m = MainActivity::class.java.declaredMethods.first { it.name == name && it.parameterCount == args.size }
        m.isAccessible = true
        m.invoke(act, *args)
        idle()
    }

    private fun shoot(act: MainActivity, name: String) {
        val v: View = act.window.decorView
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        FileOutputStream(File(out, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun all(prefix: String) {
        val act = launch()
        // Al abrir aparece la pantalla de inicio; para las capturas de siempre se la saca.
        act.debugScreen("app")
        idle()
        shoot(act, "$prefix-1-mezcla")
        call(act, "toggleNotes")
        shoot(act, "$prefix-2-notas")
        call(act, "toggleNotes")
        App.store.incoming(chLinkAddr(7), 1)
        idle()
        shoot(act, "$prefix-3-link-7-8")
        call(act, "openDetail", Strip(Kind.CH, 1))
        shoot(act, "$prefix-4-config")
        // Deja pasar el "corte" inicial (sin consola en el test), que limpia las marcas de señal/clip.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5))
        for ((i, name) in listOf("favoritos", "linecheck", "reloj", "efectos", "sala", "corte", "demo", "envios").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${5 + i}-$name")
        }
        // Pantallas de inicio (conexión y elegir modo) y el modo MÚSICO.
        for ((i, name) in listOf("inicio", "modo", "musico").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${13 + i}-$name")
        }
        // 0.6.1: inicio sin repetidos, ESCENAS con "? VER TUTORIAL", tutorial (bienvenida y pasos) y novedades.
        for ((i, name) in listOf("inicio-repetida", "inicio-ultima", "escenas", "tutorial", "tutorial-paso", "tutorial-main", "novedades").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${16 + i}-$name")
        }
        act.debugScreen("sin-guia")
        idle()
        // 0.6.2: recuadro de la tira maestra en SENDS ON FADER y en el detalle del MAIN.
        for ((i, name) in listOf("sends-bus", "detalle-main").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${23 + i}-$name")
        }
        act.debugScreen("sin-guia")
        idle()
        // 0.7.0: RUTEO, demo de X32 (con capa DCA), CONFIG del MAIN y los racks de efectos.
        for ((i, name) in listOf("ruteo", "ruteo-xr18", "demo-x32", "dca", "main-config", "efectos").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${25 + i}-$name")
        }
        act.debugScreen("sin-guia")
        idle()
        // 0.7.0: la app en inglés (MEZCLA, ESCENAS, detalle y EFECTOS) y vuelta a castellano.
        act.debugScreen("ingles")
        idle()
        shoot(act, "$prefix-31-ingles-mezcla")
        for ((i, name) in listOf("escenas", "main-config", "efectos", "ruteo").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${32 + i}-ingles-$name")
        }
        act.debugScreen("castellano")
        idle()
        act.debugScreen("sin-guia")
        idle()
        // 0.6.4: compresor del MAIN entero (3 perillas por fila) y medidores con escala dBFS (MEDIDORES).
        act.debugScreen("main-dyn")
        idle()
        shoot(act, "$prefix-36-main-dyn")
        act.debugScreen("medidores")
        idle()
        shoot(act, "$prefix-37-medidores")
        // 0.6.5: tema claro (MEZCLA con el CH 03 recién abierto) y el mismo resaltado en el oscuro.
        act.debugScreen("oscuro")
        idle()
        shoot(act, "$prefix-38-canal-abierto")
        act.debugScreen("eq")
        idle()
        shoot(act, "$prefix-39-eq")
        act.debugScreen("claro")
        idle()
        shoot(act, "$prefix-40-claro-mezcla")
        for ((i, name) in listOf("eq", "main-dyn", "main-config", "efectos", "medidores", "linecheck", "sala", "escenas", "ruteo", "envios", "sends-bus", "corte", "modo", "inicio-repetida").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${41 + i}-claro-$name")
        }
        act.debugScreen("app")
        act.debugScreen("sin-corte")
        act.debugScreen("oscuro")
        idle()
        act.debugScreen("sin-guia")
        idle()
        // 0.6.6: ⚙ AJUSTES, envíos con flechas ‹ › (y después de tocar ›), y la app en inglés y alemán (los textos más largos).
        act.debugScreen("ajustes")
        idle()
        shoot(act, "$prefix-55-ajustes")
        act.debugScreen("legal")
        idle()
        shoot(act, "$prefix-87-legal")
        act.debugScreen("envios")
        idle()
        shoot(act, "$prefix-56-envios")
        act.debugScreen("envios-siguiente")
        idle()
        shoot(act, "$prefix-57-envios-siguiente")
        for ((lang, base) in listOf("ingles" to 58, "aleman" to 64)) {
            act.debugScreen(lang)
            idle()
            shoot(act, "$prefix-$base-$lang-mezcla")
            for ((i, name) in listOf("ajustes", "efectos", "escenas", "envios", "modo").withIndex()) {
                act.debugScreen(name)
                idle()
                shoot(act, "$prefix-${base + 1 + i}-$lang-$name")
            }
            act.debugScreen("app")
            idle()
        }
        act.debugScreen("castellano")
        idle()
        // 0.7.1: panel para elegir la mezcla de SENDS.
        for ((i, name) in listOf("sends-menu-x32", "sends-menu").withIndex()) {
            act.debugScreen(name)
            idle()
            shoot(act, "$prefix-${85 + i}-$name")
        }
        // 0.7.0: selector de skins y los tres nuevos en las pantallas que más se usan.
        for (skin in listOf("vintage", "brindis", "neon")) {
            act.debugScreen("skin-$skin")
            idle()
            shoot(act, "$prefix-70-$skin-mezcla")
            for ((i, name) in listOf("skins", "eq", "main-dyn", "efectos", "medidores", "sala", "escenas", "ruteo", "envios", "sends-bus", "modo").withIndex()) {
                act.debugScreen(name)
                idle()
                shoot(act, "$prefix-${71 + i}-$skin-$name")
            }
            act.debugScreen("app")
            act.debugScreen("sin-corte")
            idle()
        }
        act.debugScreen("oscuro")
        idle()
        act.debugScreen("sin-guia")
        idle()
        Mode.musicianBus = 0
        // Deja el modo demo apagado para la próxima prueba (celular / tablet comparten el proceso).
        if (Demo.on) Demo.stop()
        App.store.incoming(chLinkAddr(7), 0)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun celular() = all("celular")

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tablet() = all("tablet")

    /** Celular con la letra del sistema agrandada (la interfaz compacta no se tiene que romper). */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun celularLetraGrande() {
        RuntimeEnvironment.setFontScale(1.3f)
        val act = launch()
        act.debugScreen("app")
        idle()
        shoot(act, "celular-letra-grande-mezcla")
        RuntimeEnvironment.setFontScale(1f)
    }
}
