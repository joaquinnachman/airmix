# AirMix — pendientes

Todo va en Android e iOS a la vez. Lo de "Próxima versión" se implementa en la compilación de los lunes (o cuando Joaquín diga "compilá"); "Futuro" y "No hacer", nunca solos.

> Esta lista vive en dos lugares que tienen que quedar iguales: el documento `claude/AirMix-pendientes.md` del Proyecto "Duo GYP" y `PENDIENTES.md` en el repo. Si uno no se puede leer, vale el otro; al cambiar uno, se actualiza el otro.

## Regla fija (desde 23/10/2026)
- **En cada update, revisar la versión de celular (pantalla chica)**, no solo la de tablet.
  - Antes de entregar: renderizar o capturar la pantalla principal y las que se tocaron en tamaño celular.
  - Chequear que no haya textos encimados ni cortados y que los faders se puedan usar.
- Desde 0.4.7 el CI saca capturas solo (celular y tablet, Android e iOS) y las adjunta al Release.
- **Compilación semanal automática (desde 11/11/2026):**
  - Todos los lunes 11:32 (hora de Buenos Aires) una tarea programada implementa lo de "Próxima versión", compila, revisa las capturas y publica el Release.
  - La app avisa sola del update.
  - "Futuro", "No hacer" y la clave de firma no se tocan solos.
- **Copia en Google Drive (desde 29/11/2026):** cada Release nuevo se sube también a la carpeta AIRMIX del Drive de Joaquín (ANDROID: .apk, MAC: .ipa) y se manda a la papelera el anterior. Detalles e ids en CLAUDE.md.

## Decidido: NO hacer
- Deshacer (descartado el 31/10/2026).
- Ideas del 31/10/2026 no elegidas: fader fino, ayuda con la ganancia, reloj por tema, notas por canal, botones de volumen de la tablet, ficha técnica de la escena, aviso de batería.
- Del 12/11/2026, no elegidas: escena por tema, memorias A/B/C/D, aviso grande de envíos, ring out guiado, registro del show, plantilla GyP, modo escenario oscuro, segunda pantalla, prueba de línea paso a paso.
- Del 01/11/2026, no elegidas: automix, PRE/POST de envíos, safes al cargar escenas, GEQ en buses/main, auriculares/solo.
- Respaldo antes de cargar escena, mute groups, medidor grande del MAIN: propuestos el 31/10/2026, Joaquín no los eligió.
- **MANTENER MEZCLA / GAIN sin tocar monitores** (compensar fader, envíos y umbrales al mover el GAIN): Joaquín lo descartó el 22/12/2026. No volver a proponerlo.
- Del 24/12/2026, no elegidas ("ninguna me gusta"): canal SOLO IN-EAR (bloquear el click fuera del MAIN), botón HABLAR para talkback, DISCURSOS en TEMAS, compresor del MAIN a la vista en MEZCLA, mensajes al dúo en su tablet, tema actual compartido con MÚSICO.
- Beta aparte con vuelta atrás: Joaquín lo descartó el 26/11/2026.
- Del 22/11/2026, no elegidas: conexión sola a la última consola, aviso de canal con señal muteado, chequeo antes del show, comparar escena contra la consola, escenas en Google Drive, botón MUTE FX (en realidad ya existía en el riel; se queda como está), compatibilidad con Behringer Wing.
- **Compatibilidad con otras marcas** (Soundcraft, Yamaha, Allen & Heath, etc.) ni un clon "Bis". Joaquín lo descartó el 22/10/2026: es demasiado trabajo. No volver a proponerlo.

## Próxima versión

- **0.8.0 OnMix (rama `v080-onmix`, incluye la 0.7.1): publicarla solo con el OK de Joaquín.** Trae el cambio de nombre a OnMix, ícono y logo D1, Privacidad y Términos en AJUSTES (texto aprobado el 01/01/2027) y todo lo de la 0.7.1. Si el lunes no hay OK, se publica solo la 0.7.1, como dice abajo.
- **Publicar la 0.7.1: juntar la rama `v071-sends` a `main`** (si ya salió la 0.8.0, este punto está hecho). Ya está programada y compilada en Android e iOS, con LEEME, FEATURES, novedades, tutorial y traducciones. Trae:
  - **SENDS arriba, en celular y en tablet** (Joaquín, 01/01/2027: "los sends dejalos donde estaban con el main out que era clarísimo"; "en el celular y en la tablet, no quiero que esté abajo"). En celular va en la barra de arriba, encima del MAIN LR, y el ⚙ bajó al lado de TAP; en tablet, en la fila de arriba de MEZCLA, encima del MAIN LR. El botón dice siempre qué mezcla mueven los faders. **No volver a moverlo abajo.**
  - El menú es un panel grande con MAIN OUT, monitores / buses y efectos: entran todos en el celular, también los 16 buses de una X32.
  - Accesibilidad e íconos que quedaban de 0.6.6: textos chicos más grandes, zonas de toque de unos 44 (S, pestañas, candado, flechas, copiar, botones de TEMAS) y menús sin emojis.
  - Para probar: S en el celular (que no se toque sin querer al agarrar el fader o el paneo), pestañas y flechas; elegir MON 1 / MON 2 desde el botón y volver a MAIN OUT.

## Futuro
- **Clave de firma fuera del repo público: antes de publicar en Play Store** o de repartir la app a mucha más gente (Joaquín, 21/12/2026).
  - `android/airmix-debug.keystore` está en el historial público. Moverla a un secreto de GitHub no alcanza: hace falta una clave nueva.
  - Obliga a desinstalar una vez en cada Android y se pierde lo guardado en la app (presets, salas).
  - Lo decide Joaquín. **La tarea de los lunes no la hace ni la menciona.**
- **Ideas de MX-MIX y Mixing Station para elegir** (MX-MIX 3.1 revisada el 01/01/2027: lo que servía va en la 0.7.0; antes, el 22/12/2026: MX-MIX 3.0 y Mixing Station 3.3.0; la 2.9 de MX-MIX también sumó, para X32/M32, Gain Assist, Automix, copia de mezclas, delay y buscador de acoples):
  - RTA detrás del EQ gráfico en EFECTOS, para cazar acoples.
  - Editar varios canales juntos (nombre, color, ícono).
  - Delay por canal en X32/M32.
  - MONITOREO: fuente de auriculares/monitor, DIM y MONO (en X32 también talkback y oscilador).
  - En X32/M32: ruteo de salidas (XLR OUT, AES50, CARD, Ultranet) en ⇄ RUTEO (hoy solo entradas).
  - (Mute groups ya se habían descartado el 31/10/2026.)

- **Publicar para todos: lo que falta decidir o hacer Joaquín** (27/12/2026):
  - **Nombre nuevo: OnMix** (lo eligió Joaquín el 01/01/2027, para publicar en breve; Teradek ya tiene "Airmix" en las tiendas). Descartados: Palmix, XR-Mix, RemoteMix, RMix.
    - Logo elegido: D1 (lienzo "OnMix — opciones de logo"). Aplicado en la rama `v080-onmix`.
    - Falta buscar "OnMix" a mano en el App Store, Google Play e INPI (clases 9 y 42), y ver dominio e Instagram.
  - Privacidad y términos: aprobados el 01/01/2027 (van en la 0.8.0; link público: `PRIVACIDAD.md` del repo).
  - Identificador para las tiendas: hoy es `ar.joaquin.airmix`. Después de publicar en una tienda no se puede cambiar; decidir antes si pasa a `ar.joaquin.onmix` (junto con la clave de firma nueva, porque los dos obligan a reinstalar).
  - Cuenta de Google Play y 12 personas probando 14 días. Para esa versión: AAB, sin el actualizador propio ni su permiso.

## Decidido: ruido rosa de SALA por cable (21/12/2026)
- Joaquín eligió la A: salida de auriculares de la tablet → entrada plug libre de la XR12 → MAIN LR. La app ya sirve así (el ruido sale por la salida de audio de la tablet), **no hay que programar nada**. B y C quedan descartadas.
- Para probar:
  - cable de mini-plug estéreo a dos plugs mono, enchufando uno solo (un plug estéreo directo a una entrada balanceada cancela la señal);
  - subir a mano ese canal al MAIN, y bajarlo y desenchufar al terminar;
  - en SALA, destildar ese canal de la lista de micrófonos (se tilda solo si tiene señal);
  - tablet en no molestar: cualquier sonido suyo sale por las cajas.

## Para probar en la XR12 (0.7.0)
- **Cambios confirmados:** con el wifi flojo (lejos o con la red cargada), mover faders y tocar MUTE / SOLO: un segundo después la app y X-Air Edit tienen que decir lo mismo. Mover el mismo fader desde las dos a la vez: no se tienen que pelear.
- **Recarga después de un corte:** cortar el wifi, mover desde X-Air Edit algo de otra capa, volver a conectar y mirar esa capa: tiene que mostrar el valor nuevo.
- **Android con los datos prendidos:** abrir la app sin wifi y después conectarse al de la consola: tiene que aparecer sola.
- **Pares linkeados y cargar escena:** que no quede nada yendo y viniendo.
- **EQ de fábrica** (detalle del canal → COPIAR → "EQ de fábrica…"): cargar cada uno a volumen bajo y escucharlo; anotar cuál ajustar.
- **Skins:** los cinco con las luces del show; CLARO y VINTAGE al sol. En la Tab A8, que NEÓN y VINTAGE muevan los medidores igual de fluido que GRAFITO.

## Para probar en la XR12 (0.6.6)
- **⚙ AJUSTES:** el engranaje arriba a la derecha (al lado del candado) abre el panel: IDIOMA, TEMA, RUTEO, VER TUTORIAL, VER NOVEDADES, BUSCAR ACTUALIZACIÓN y ACERCA DE. Tocar afuera lo cierra. Con el candado puesto no abre. En MÚSICO no aparece RUTEO. ESCENAS quedó solo con guardar, cargar y ABRIR .scn.
- **Envíos con flechas:** mantener apretado el nombre de VOZ 1 → panel de ENVÍOS → tocar › varias veces seguidas: pasa a CH 02, CH 03… sin cerrar y sin moverse; ‹ vuelve. Con un par linkeado (CH 07-08), lo saltea como una sola tira. Mover un envío después de cambiar de canal y ver en X-Air Edit que se movió el canal correcto.
- **Íconos:** engranaje, candado abierto / cerrado, lápiz de NOTAS, estrella de FAVS, copiar, auriculares de MÚSICO. En tema claro y oscuro.
- **EFECTOS:** rótulos y valores enteros (FEED LO CUT, BASS MULT, 32.3 Hz). Si no entran todas las perillas, el borde derecho se esfuma y se desplaza.
- **Celular:** en la barra de arriba entran pestañas, ⚙, candado, wifi y conexión sin encimarse.
- **Android 16** (si la Tab A8 se actualiza): la app sigue apaisada y VOLVER cierra envíos / detalle como siempre.
- **A confirmar:**
  - en MÚSICO, AJUSTES → VER TUTORIAL muestra el recorrido corto de MÚSICO (el de MEZCLA tiene cosas que en MÚSICO no están);
  - el lector de pantalla (TalkBack) dice canal y dB de los faders, MUTE / SOLO con su canal y el valor de las perillas; deslizar arriba / abajo con TalkBack mueve faders y perillas de a poco (el MAIN no, sigue protegido);
  - nombre sugerido de la escena: solo la fecha ("28-12").

## Para probar en la XR12 (0.6.5)
- **Canal abierto:** abrir un canal, VOLVER: la tira queda pintada suave con su color de la consola. Con las flechas ‹ › pasa a ser el nuevo. Ver que se lean la escala, los dB y el nombre.
- **Tema claro:** ESCENAS → "☾ OSCURO" → pasa a "☀ CLARO" sin cortar la conexión y queda guardado al cerrar la app. Probarlo al sol: faders, medidores, EQ con RTA y EFECTOS (el rack sigue oscuro a propósito).
- **Franja de corte:** apagar el wifi un momento: la franja roja no tapa el reloj, los nombres ni los faders; un toque la saca.
- **Celular:** en el detalle entran todas las pestañas, 📋 y las flechas; EQ entero en pantalla; FAVS se ve en el riel.
- **A confirmar:** los tonos del tema claro (tabla `C` en Ui.kt / `Palette` en Theme.swift) y la fuerza del color del canal abierto (24 % en oscuro, 30 % en claro: `openColor` en Panels.kt / `stripBackground` en Panels.swift).

## Para probar en la XR12 (0.6.4)
- **Escala de los medidores:** al lado de cada medidor, números verdes en dBFS (tablet: 0, -6, -12, -20, -30, -40; celular: 0, -12, -30). Con el MAIN sonando, comparar con el ▲ pico: tienen que coincidir. En el celular, que no se encime con la escala del fader ni con el ▲.
- **MEDIDORES:** escala dBFS a la izquierda con líneas tenues a lo ancho.
- **Compresor del MAIN:** tocar MAIN LR → DYN: THRESHOLD · RATIO · KNEE / ATTACK · HOLD · RELEASE / GAIN · MIX, todo visible en la Tab A8.
- **GAIN de la PISTA (CH 11/12):** abrir CONFIG del canal y comparar el GAIN con X-Air Edit: tienen que decir lo mismo (rango -12 a +20 dB). Si X-Air Edit dice +18 como máximo, avisar.
- **A confirmar:**
  - las escenas .scn guardan y cargan el GAIN de todas las entradas con el rango de micrófono (-12 a +60). Falta ver qué escribe X-Air Edit para las entradas de línea en una .scn; si usa -12 a +20, hay que ajustar Scenes.kt / Scenes.swift. Pedirle a Joaquín una .scn guardada con X-Air Edit con la pista en un valor conocido.

## Para probar en la XR12 (0.6.3)
- **DCA:** abajo de BUSES en el panel de la izquierda está la capa DCA (4 en la XR12). Mover un DCA y ver que baja los canales asignados (asignación: CONFIG del canal → GRUPOS).
- **MAIN LR:** tocar el nombre del MAIN → ahora está CONFIG (nombre, color, MUTE, SOLO) además de DYN y EQ. Cambiarle el nombre y el color y ver que la consola lo toma.
- **Pico:** abajo del dB del fader de cada tira, "▲ -12" en verde (amarillo desde -12, rojo desde -3); sostiene el pico 2 s y después baja. En el medidor, una rayita de pico. Ver en el celular que no se encime nada.
- **EFECTOS:** cada equipo con la cara del efecto (reverb azul, placa gris, delay verde, chorus violeta, EQ gráfico plateado…). Cambiar el tipo y ver que cambia la cara.
- **⇄ RUTEO** (ESCENAS, abajo a la izquierda): en la XR12, ENTRADAS (cada canal), SALIDAS (MAIN OUT y AURICULARES: MAIN LR / MONITOR) y AUX OUT 1-2. Ver que coincide con X-Air Edit → Routing. **Ojo:** cambiar algo cambia la consola de verdad.
- **Idioma:** ESCENAS → 🌐 → English (y los otros): la app se rearma en ese idioma sin cortar la conexión. Volver a Español.
- **Demo:** PROBAR SIN CONSOLA → elegir X32 → 32 canales, DCA, matrices; nombres VOZ 1, VOZ 2…
- **A confirmar:**
  - traducciones (hechas por Claude; si algún texto queda largo o raro, se cambia en i18n.tsv, igual en las dos apps). Algunos textos con partes variables pueden quedar en castellano;
  - colores de cada equipo del rack (tabla FxLook en Rack.kt / Rack.swift);
  - en la XR12, MAIN OUT y AURICULARES muestran solo MAIN LR / MONITOR (las opciones USB son de la XR18);
  - el orden compresor/EQ solo se puede cambiar en X32/M32: en las X Air lo fija la consola (ninguna app lo puede cambiar).

## Para probar en la XR12 (0.6.2)
- **MAIN LR con recuadro:** en MEZCLA (tablet y celular) la tira MAIN LR tiene un borde fino blanco apagado y fondo un toque más claro; que se note sin molestar y que el fader y el MUTE sigan igual de cómodos. En SENDS ON FADER → MON 1, la tira de la derecha con el borde del color de ese bus (ámbar si elegís un FX). En el detalle del MAIN, el mismo recuadro. En MÚSICO, la tira de su monitor con el color del bus.
- **Novedades:** después de actualizar aparece una vez la tarjeta "NOVEDADES · AIRMIX 0.6.2" (1 novedad).
- **A confirmar:** el tono del borde (blanco al 65 %) y el fondo (#181E26). Si lo querés más o menos marcado, se cambia en `frameColor` / `C.STRIP_MASTER` (Panels.kt, Ui.kt) y `stripBackground` / `C.stripMaster` (Panels.swift, Theme.swift).

## Para probar en la XR12 (0.6.1)
- **Conexión sin repetidos:** con la XR12 prendida, al abrir tiene que aparecer **una sola** tarjeta grande de la XR12, con "última usada" chiquito abajo de la IP. Con la XR12 apagada: ninguna tarjeta grande y, abajo de la lista, la línea chica "Última vez: XR12 · 192.168.1.1 · probar" (tocarla intenta conectar). BUSCAR DE NUEVO no tiene que duplicar nada.
- **Novedades:** después de actualizar y elegir CONTROL TOTAL aparece una sola vez la tarjeta celeste "NOVEDADES · AIRMIX 0.6.1" (2 novedades). Cerrar la app y volver: no tiene que salir de nuevo.
- **Tutorial a mano:** ESCENAS → "? VER TUTORIAL" (o ACERCA DE → ▶ VER TUTORIAL): bienvenida y 8 pasos; que cada recuadro coral marque la parte correcta (capas, nombre de CH 01, su fader/S/MUTE, MAIN LR, pestañas, candado/wifi/conexión, reloj, TAP/SENDS/MUTE FX) y que la tarjeta no tape lo marcado, en la tablet y en el celular. ACERCA DE → ★ VER NOVEDADES las vuelve a mostrar.
- **A confirmar:**
  - quien actualiza (como vos) solo ve las novedades; los recorridos cortos de EFECTOS, MEDIDORES, SALA, ESCENAS y MÚSICO salen solos únicamente en una instalación nueva (para que no aparezcan en medio de un show). Se pueden ver a mano con el tutorial completo.
  - "OMITIR TUTORIAL" / "OMITIR TODO" apagan también los recorridos cortos de las otras pantallas.
  - textos de los recorridos cortos (no estaban en el diseño): están en Guide.kt / Guide.swift, se cambian fácil.

## Para probar en la XR12 (0.6.0)
- **Inicio:** al abrir, la pantalla de conexión tiene que encontrar la XR12 (o mostrarla como "Última usada"); CONECTAR → pasa sola a elegir modo. Probar también CONECTÁ A MANO y PROBAR SIN CONSOLA (DEMO).
- **MÚSICO** (en el celular de un músico, con la tablet en CONTROL TOTAL al mismo tiempo): elegir MONITOR 1; mover faders y ver que cambian los envíos a ese bus (no la sala); MUTE de un canal; EQ de un canal (aparece el aviso); el volumen y el MUTE de su monitor. Confirmar que no aparece nada del MAIN.
- **Celular:** MEZCLA con más recorrido de fader, todas las capas a la izquierda (también FAVS), TAP y SENDS abajo del riel; nada cortado. Probar con la letra del celular como la tenés siempre.
- **GR:** con un compresor trabajando, la barrita amarilla al lado del gráfico tiene que bajar; con el gate, la verde. Dirección usada: X Air `/meters/6` (39 valores: 16 gate, 16 comp, 6 bus, main).
- **AUX OUT:** en CONFIG de BUS 1 y 2, que "SALE" y "DESDE" muestren lo mismo que X-Air Edit (Routing → Aux Out). Direcciones: `/routing/aux/01..02/src` y `/pos` (Parameters.txt fw 1.14).
- **Presets:** guardar el EQ/comp de la voz como preset y cargarlo en otro canal; guardar una reverb ajustada y cargarla en otro FX.

## Hecho en 0.7.0 (01/01/2027, "Compilá y publicá" de Joaquín)
- **Cinco skins** (Skin / FaderArt / SkinPreview; ⚙ AJUSTES → SKIN): GRAFITO, CLARO, VINTAGE, BRINDIS, NEÓN. Cambian colores y formas: redondeo, botones, tiras, tapa y riel del fader, medidores en segmentos. Paletas generadas con `tools/skins/gen.py` para las dos apps. Tutorial y rack de EFECTOS quedan oscuros a propósito.
- **Cambios confirmados** (Store.confirmTick): a los 0,6 s se le pregunta a la consola; si tiene el valor de antes o uno intermedio, se reenvía (hasta 3 veces); si tiene otro, lo movió alguien y manda la consola. Fader, envío, paneo, MUTE, SOLO y 48V. No corre mientras se carga una escena ni reenvía cambios viejos después de un corte. Pruebas en StoreTest.kt (corren en CI; si fallan, no se publica).
- **Recarga completa al reconectar** (requeryObserved / requeryWanted), con reintentos.
- **Android:** el socket se vuelve a atar al wifi si aparece o cambia después de abrir la app.
- **EQ de fábrica** para canales (Presets.factory): 8, solo EQ y filtro de graves.
- **Arreglo:** en iPhone la flechita ▼ del riel tapaba FAVS (desde 0.6.6).
- Ideas tomadas de MX-MIX 3.0 (temas) y 3.1 (reenvío, recarga, wifi sin internet).

## Hecho en 0.6.6 (28/12/2026, compilación de los lunes)
- **Flechitas ‹ › en el panel de ENVÍOS** (StripSends.neighbor en Panels.kt / Panels.swift): arriba a la derecha, zona de toque de 44 dp; pasan al canal anterior / siguiente sin cerrar ni mover el panel; un par linkeado cuenta como una sola tira; al cambiar se rearma el panel y se sueltan las suscripciones del anterior. El nombre largo se achica / corta antes de las flechas.
- **Rama `android-16` juntada a `main`** (targetSdk 36, apaisado fijo en tablets, VOLVER como siempre, repaso de idiomas).
- **Nombre sugerido de la escena: solo la fecha** (sin "GYP").
- **⚙ AJUSTES** (showSettings en MainActivity.kt / SettingsOverlay en ContentView.swift): engranaje arriba a la derecha en tablet y celular; panel con idioma, tema, RUTEO, VER TUTORIAL, VER NOVEDADES, BUSCAR ACTUALIZACIÓN y ACERCA DE. Salieron de ESCENAS. Sin RUTEO en MÚSICO; no abre con candado. Textos del tutorial, novedades y bienvenida corregidos en los 5 idiomas (paso "AJUSTES, CANDADO Y CONEXIÓN"; ESCENAS → "VOLVER A VER EL TUTORIAL" marca el ⚙).
- **Cortes:** perillas de EFECTOS que se angostan hasta 52 dp para que entren todas y letra que se achica antes de cortar; si igual no entran, borde que se esfuma. Riel con ▲ / ▼ cuando las capas no entran (X32 en celular). CONTROL TOTAL con la lista de lo que trae en vez del hueco.
- **Íconos dibujados** (Icons.kt / Icons.swift, grilla 24, trazo 2): candado, copiar, estrella, notas, auriculares, idioma, sol / luna, ruteo, engranaje. Toman el color del texto.
- **Accesibilidad (parte):** faders (canal y dB, ajustables con el lector), MUTE / SOLO con su canal, perillas del EQ y del rack, candado, wifi, engranaje y flechas; botones prendidos = "seleccionado". Sin asignaciones nuevas en onDraw (los textos de las perillas se miden al cambiar el valor).
- **Idiomas:** textos nuevos en es/en/fr/de/pt; capturas en inglés y alemán (MEZCLA, AJUSTES, EFECTOS, ESCENAS, ENVÍOS, elegir modo). En iOS, elegir modo no se traducía: arreglado.
- Capturas nuevas en CI: ajustes, envios-siguiente, inglés y alemán.
- Privacidad y Términos: no se sumaron (falta que Joaquín apruebe el texto).

## Hecho en 0.6.5 (22/12/2026, pedido de Joaquín: "Lo otro de aspecto hacelo, y revisate todo el aspecto de la app")
- **Canal abierto (o último abierto) resaltado** con su color de la consola (stripView `open` / StripView `open`).
- **Tema OSCURO / CLARO** en ESCENAS (C.light / Theme.shared): cambia en el lugar, como el idioma. Tutorial, rack de EFECTOS y reloj gigante quedan oscuros a propósito.
- **Repaso del aspecto:**
  - franja de corte: ya no tapa reloj, nombres ni faders, y se saca con un toque;
  - celular: riel con las 8 capas de la XR12, cabecera del detalle sin desplazar, CONFIG con MUTE/SOLO a la vista, EQ entero con gráfico más alto;
  - iPhone: el botón ✎ NOTAS había quedado con ancho 0, vuelve a verse; panel de NOTAS a todo el ancho;
  - MEDIDORES y EQ: rótulos que no entran se saltean; faders de DCA a la altura del MAIN;
  - escala del fader más legible (TICK); FX en dos renglones en el panel de envíos; estrella de FAVS visible con el botón prendido; colores de CONFIG sin el borde cortado (Android);
  - RUTEO en dos columnas en tablet; salidas de SALA en varios renglones en X32.
- Capturas nuevas en CI: canal abierto, eq y todas las pantallas en claro.

## Hecho en 0.6.4 (15/12/2026, "compilá" de Joaquín)
- **Medidores con escala propia en dBFS** (MeterDraw.scale + MeterView(scaleW) / MeterView(scaleW:compact:)): marcas verdes (C.METER_SCALE / C.meterScale #4F9E78) a la derecha de la barra, alineadas con MeterDraw.bar (-60 abajo, 0 arriba). Tablet 0/-6/-12/-20/-30/-40, celular 0/-12/-30. Textos fijos, sin asignaciones. MEDIDORES (AllMetersView) con escala a la izquierda y líneas tenues.
  - Motivo: el medidor iba al lado de la escala del fader y Joaquín leyó "+2.5" con el MAIN en ~-8 dBFS.
- **DINÁMICA de a 3 perillas por fila** (Panels.kt `dyn()` / Panels.swift DynPanel): con 4, GAIN y MIX se cortaban en el detalle del MAIN en la Tab A8 (1280 dp).
- **GAIN de entradas de línea X Air: -12…+20 dB** (Console.micPreamps / gainMaxDb): XR12 CH 5-12, XR16 CH 9-16. Fuentes: foros Gearspace (Behringer: las Hi-Z 11/12 son de línea, +20 dB máx.; X-Air Edit muestra +20) y thegearpage (X-Air Edit offline: 5-12 de -12 a +18). Se tomó +20.
- Capturas nuevas en CI: main-dyn y medidores (Android e iOS).

## Hecho en 0.6.3 (14/12/2026)
- **DCA de vuelta en el riel** (capa DCA; Model.kt `buildLayers` / Model.swift).
- **MAIN LR con CONFIG** (nombre, color, mute, solo) + DYN + EQ 6 bandas; sin key source (el MAIN no tiene).
- **dB de pico** por tira (Clip.peak: sostiene 2 s y cae ~12 dB/s; PeakView con textos precalculados) y rayita de pico en MeterView.
- **EFECTOS con la cara de cada equipo** (FxLook: 17 caras por familia de efecto; franja de color, display, perillas y rótulo "DIGITAL REVERB", "STEREO DELAY", "PROGRAM EQ"…).
- **⇄ RUTEO** en ESCENAS (Routing.kt / Routing.swift): X Air: insrc por canal, `/routing/main/01|02/src`, AUX OUT; XR18: `/ch/NN/preamp/rtnsw` + `/config/rtnsrc`, `/routing/usb/01..18`, `/routing/p16/01..16`. X32: `/config/routing/IN/…` y `/ch/NN/config/source`. Fuentes: behringer.world X-Air OSC, XAirSetScene.h y X32CmdList.csv.
- **Idiomas** es/en/fr/de/pt (Lang.kt / Lang.swift + i18n.tsv idéntico; "{}" para partes variables). ESCENAS → 🌐; se rearma la pantalla sin cortar la conexión. Por defecto, el idioma del sistema si está en la lista.
- **DEMO a medida:** elegir XR12 / XR16 / XR18 / X32 (Demo.start(model)); nombres genéricos (VOZ 1, VOZ 2, GUITARRA…, MON 1, MON 2). Sin nombres del dúo en demo ni capturas.
- **Orden compresor/EQ:** X32/M32 `/…/dyn/pos` (COMP → EQ / EQ → COMP); en X Air, aviso de que es fijo.
- Capturas nuevas en CI: ruteo, ruteo-xr18, demo-x32, dca, main-config e inglés.

## Hecho en 0.6.2 (07/12/2026)
- **MAIN LR con recuadro** (Panels.kt `stripView(framed)` / Panels.swift `StripView(framed:)`): la tira maestra de la derecha lleva un borde de 1,5 dp por dentro (no le quita ancho al fader ni al MUTE), esquinas de 6, y fondo un toque más claro que los canales.
  - MAIN LR: blanco del sector apagado (65 %). En MEZCLA y en el detalle del MAIN.
  - SENDS ON FADER: el bus elegido con su color (cambia en vivo si cambia el color en la consola); un FX, ámbar de FX SEND.
  - MÚSICO: la tira de su monitor con el color del bus.
  - No choca con el recuadro coral del tutorial (paso MAIN LR): el coral queda por fuera.
- Novedades 0.6.2 (tarjeta celeste) y capturas nuevas en CI: sends-bus y detalle-main.

## Hecho en 0.6.1 (30/11/2026)
- **Tutorial y novedades** (Guide.kt / Guide.swift, diseño del lienzo "Tutorial y novedades"):
  - instalación nueva: después de CONTROL TOTAL, bienvenida (EMPEZAR / OMITIR TUTORIAL) + 8 pasos por MEZCLA con recuadro coral, tarjeta al lado con miniatura, "PASO N DE 8", puntitos, OMITIR TODO / ANTERIOR / SIGUIENTE (LISTO ✓);
  - recorridos cortos la primera vez en EFECTOS (2), MEDIDORES (3), SALA (2), ESCENAS (3) y MÚSICO (3);
  - después de actualizar: tarjeta celeste "NOVEDADES · AIRMIX X.Y.Z", una vez por versión (tabla `NEWS` / `Guide.news` + `NEWS_VERSION`: completarla en cada update junto con LEEME.md);
  - a mano: ESCENAS → "? VER TUTORIAL" (arriba a la derecha; en celular "? TUTORIAL"), ACERCA DE → "▶ VER TUTORIAL" y "★ VER NOVEDADES";
  - las partes se marcan por posición real de cada vista (Android: tags "tour:…"; iOS: `.tourAnchor`), así sirve en tablet y celular. VOLVER de Android = OMITIR.
- **Conexión sin repetidos:** una tarjeta por consola (IP normalizada sin espacios ni puerto, y por nombre); la última usada, si contesta, arriba con "última usada"; si no, línea chica "Última vez: … · probar".
- Capturas nuevas en CI: inicio-repetida, inicio-ultima, escenas, tutorial, tutorial-paso, tutorial-main, novedades.

## Hecho en 0.6.0 (26/11/2026)
- **Pantalla de inicio** (StartScreen.kt / Start.swift), siempre al abrir: 1) conexión (radar, encontradas + última usada, IP a mano, BUSCAR DE NUEVO, DEMO — el demo salió de ESCENAS); 2) ¿CÓMO VAS A USAR AIRMIX HOY?: CONTROL TOTAL / MÚSICO con los monitores de la consola (MONITOR N + nombre, color del bus, ÚLTIMO). Diseño aprobado: lienzo https://claude.ai/artifact/XXZz3B3Gnu6fXggrDWBKtV.
- **MODO MÚSICO** (Mode.musicianBus / Core.musicianBus): faders = envío a su bus (CH, AUX, FX RTN); a la derecha su monitor (volumen y mute, sin EQ); mute de canales; EQ/GATE/COMPRESOR de canales con aviso "cambia también lo que suena en la sala"; sin MAIN, faders de sala, paneo, GAIN/48V/ENTRADA, efectos, TAP, MUTE FX, escenas, SALA, COPIAR/PEGAR, LINE CHECK, LINK, SOLO ni envíos a otros monitores. Chip "🎧 MONITOR N · NOMBRE" arriba y CAMBIAR MONITOR.
- **Celular compacto:** sin fila de arriba en MEZCLA (salvo SENDS ON FADER / MÚSICO / FAVS), TAP y SENDS en el riel (2 × 2 con NOTAS y MUTE FX), rótulo de la tira en la fila del S, MUTE más bajo, cap del fader 24 × 30 (no tapa la escala). Android: letra del sistema > 1 se lleva a 1 en celular. Captura extra en CI: celular-letra-grande-mezcla.
- **GR** de gate y compresor (X Air /meters/6), solo con GATE o COMPRESOR en pantalla.
- **Salidas físicas AUX OUT** en CONFIG del bus (X Air): fuente y punto.
- **Presets de canal** (📋 → ★) y **de efectos** (EFECTOS → ★ PRESETS), guardados en el dispositivo.
- CI: las ramas que no son main compilan y sacan capturas pero no publican versión.

## Para probar en la XR12 (0.5.7)
- **Calidad del wifi:** con la consola conectada, la luz al lado del loguito de wifi tiene que estar verde (tocala: muestra los ms). Alejarse con la tablet o cargar la red y ver que vaya hacia amarillo/rojo. Sin consola: gris.
- **Envíos manteniendo apretado:** mantener apretado el nombre de un canal → panel con MON 1/2 y FX 1-4; mover un envío y ver que cambie en la consola (y en X-Air Edit). Tocar afuera cierra. Confirmar que mover el fader del canal no abre el panel.
- **MODO DEMO:** ESCENAS → ▶ MODO DEMO con la consola conectada: no tiene que cambiar nada en la consola mientras movés cosas. Al salir (MODO DEMO ✕ arriba), vuelve a la XR12 real con sus valores.
- **SALA guardar por lugar:** medir, GUARDAR SALA con un nombre, salir de la app, volver y abrirla en SALAS GUARDADAS.

## Para probar en la XR12 (0.5.5)
- **Fader del MAIN:** que un roce no lo mueva, que al mantener ~0,6 s se agarre y se mueva sin saltos, y que el doble toque no haga nada.
- **SALA** (a volumen moderado, micrófonos en su lugar, tablet apoyada cerca):
  - que el ruido rosa de la tablet se escuche en el RTA de cada micrófono (si no, subir el volumen de la tablet);
  - que durante la medición el MAIN (o el monitor) suba 3 dB y al terminar vuelva exacto a donde estaba;
  - que después la consola muestre el RTA como antes;
  - comparar las alertas con lo que acopla de verdad y ajustar los umbrales (hoy: medio 2 dB, ALTO 4 dB, corte de seguridad 12 dB);
  - verificar si la XR12 tiene generador de ruido propio (si lo tiene, se puede usar en vez del parlante).

## Para probar en la XR12 (0.5.3)
- **RTA del canal:** al abrir el EQ de un canal, el espectro tiene que ser el de ese canal ("RTA: CH 01" arriba). Al salir, la consola vuelve a mostrar el RTA de antes.
  - Dirección usada: `/-stat/rta/source` (X Air, 0-32 = Ch01..16, Aux, Fx1..4, Bus1..6, Send1..4, LR, MON).
  - En X32 no se toca.
- **Acople:** que ahora marque en el canal que acopla, y en el EQ del MAIN el acople general.
- **COPIAR / PEGAR:**
  - copiar un EQ y pegarlo en otro canal;
  - copiar un canal entero;
  - "ENVÍOS AL BUS" de un bus a otro (monitor de Garko → Palmito).
  - Confirmar que no toca nombre, entrada, GAIN ni 48V.

## Para probar en la XR12 (0.5.0)
- **Cargar escena:** que los links y el 48V queden como la escena (y apagados si no los trae). Si el 48V sigue sin cambiar, mandar las dos .scn.
- **TAP:** que el delay siga el tempo. Va en negras; si el efecto tiene FACTOR, se respeta.
- **Detector de acople:** ajustar la sensibilidad con uso real (hoy: 12 dB sobre las bandas vecinas, sostenido ~0,7 s, arriba de -45 dB).
- **LINE CHECK:** "señal" = más de -50 dB en el último 1,5 s.
- **Candado:** se mantiene apretado ~0,5 s para bloquear y para desbloquear.

## Para confirmar con Joaquín / probar en la XR12 (0.4.7)
- **Desmutear el MAIN LR con un toque:** lo asumimos así, falta que lo confirme.
- **LINK STEREO:** probar que la consola copia fader, mute y EQ al par, y que el link hecho desde la consola o desde otra app aparece solo en AirMix.
- **Escenas .scn:** el cargador no aplica el bloque `config`, así que el link de canales puede no restaurarse al cargar una escena.
- **Chip SOLO:** usa `/-stat/solo`. Si la XR12 no lo manda, el chip no aparece nunca (CLR SOLO sigue en MEDIDORES igual).

## Hecho en 0.5.7 (23/11/2026)
- **MODO DEMO sin consola** (Demo.kt / Demo.swift): botón ▶ MODO DEMO en ESCENAS, al lado de ACERCA DE.
  - XR12 simulada: nombres, colores, faders, mutes, paneos, envíos a MON 1/2 y FX, EQ, efectos; lo que no está en la tabla toma un valor neutro.
  - Medidores (y RTA del EQ) con señal simulada desde el tick de 30 fps, sin asignaciones.
  - MixerClient.demo descarta todo envío y lo que llega de la red; arriba dice "▶ MODO DEMO ✕" (tocarlo = salir).
  - SALA, escenas a la consola y el aviso de actualización: como sin conexión. Sin franja roja de corte al entrar.
- **Calidad del wifi en la barra de arriba** (WifiView / WifiQualityView): loguito de wifi + luz en gradiente verde→amarillo→rojo.
  - /xinfo cada 1 s mientras hay conexión; respuesta suavizada (70/30); sin respuesta en 1 s = 400 ms.
  - Verde ≤ 20 ms, rojo ≥ 300 ms; gris sin conexión o en demo. Tocarla muestra los ms.
- **Mantener apretado el nombre (o el título) de una tira → envíos** (StripSends): canales, AUX y FX RTN.
  - Panel con un fader por bus (nombre y color del bus) y por FX (tipo de efecto); se cierra tocando afuera (o VOLVER en Android).
  - El gesto va sobre el nombre/título, no sobre el fader: no choca con el fader protegido del MAIN.
- **SALA: guardar por lugar:** GUARDAR SALA (nombre; si existe, se reemplaza) y SALAS GUARDADAS (VER / BORRAR), hasta 30, en el dispositivo.
- Capturas nuevas en CI: demo y envios.
- **A confirmar:** el ping de calidad usa /xinfo (la consola siempre lo contesta); si Joaquín nota algo raro en la conexión, se puede espaciar.

## Hecho en 0.5.6 (20/11/2026) — revisión X32 antes del show del sábado
- ENTRADA X32 = lista real de /ch/NN/config/source (0-64).
- Preamp X32 según /config/routing/IN/1-8…25-32 (AN → 000-031, A → 032-079, B → 080-127, CARD → sin preamp); se escucha el ruteo al conectar.
- Escenas X32: el 48V no se fuerza a OFF si la escena no trae la línea de headamp.
- Direcciones X32 verificadas contra X32Channel/Bus/Auxin/Fxrtn/Mtx/Dca/CfgMain/PrefStat.h (P.-G. Maillot).
- **Sigue sin tocarse en X32:** fuente del RTA (EQ, detector de acople y SALA usan lo que tenga la consola; SALA avisa que es solo X Air).

## Para probar en la X32 (sábado 21/11)
- Conectar (puerto 10023) y ver que detecta X32.
- Faders, mutes, nombres y medidores de canales, AUX IN, FX RTN, buses, matrices y main.
- CONFIG de un canal: que ENTRADA muestre la fuente correcta y que GAIN/48V muevan el preamp correcto (sobre todo si hay stagebox).
- Envíos a buses (SENDS ON FADER), EQ, gate, compresor.
- Rack de efectos (FX 1-4 y 5-8).

## Hecho en 0.5.5 (17/11/2026)
- **Fader del MAIN LR protegido** (FaderView.guarded en Android e iOS):
  - al tocarlo no se mueve durante 0,6 s (barrita blanca arriba del cap); después se mueve normal hasta soltar;
  - doble toque: no hace nada;
  - MEZCLA, detalle del MAIN y SENDS ON FADER (la tira MAIN siempre muestra el fader del main). Los demás faders, igual.
- **SALA: mapa de riesgo de acople, sin conectar nada** (Room.kt + RoomScreen.kt / Room.swift):
  - pestaña SALA entre MEDIDORES y ESCENAS (en celular las pestañas se angostaron para que entre la barra);
  - pasos: micrófonos (tildados solos los que tienen señal o 48V) → salida (MAIN o bus) → ruido rosa → MEDIR;
  - ruido rosa por el parlante de la tablet (filtro de Paul Kellet, fundido de 0,3 s), con botón PROBAR RUIDO;
  - por cada micrófono: fuente del RTA en ese canal, 0,8 s de espera + 2,2 s de promedio; dos pasadas (nivel actual y salida +3 dB);
  - riesgo = cuánto crece cada banda por encima de la mediana (medio ≥ 2 dB, ALTO ≥ 4 dB); también picos ≥ 10 dB sobre las vecinas; 60 Hz–12 kHz, hasta 5 alertas;
  - seguridad: si en la pasada +3 dB una banda sube 12 dB y pasa -30 dB, corta la prueba al instante y lo marca como ALTO;
  - ✂ CORTAR con OK, en el EQ de la salida medida (mismo corte que el detector: PEQ -6 dB, Q 8);
  - al terminar, cancelar, salir de SALA, perder la conexión o mandar la app a segundo plano: salida, fuente del RTA y ruido vuelven como estaban;
  - solo X Air (en X32 avisa).
  - **A confirmar:** se usa el parlante de la tablet porque no está verificado que la XR12 tenga generador de ruido propio; no se manda ninguna dirección OSC sin verificar.

## Hecho en 0.5.3 (12/11/2026)
- **COPIAR / PEGAR seteos** (Clipboard.kt / Clipboard.swift):
  - botón 📋 en el detalle: copiar la sección visible o la tira entera;
  - en buses, también "ENVÍOS AL BUS";
  - pegar acá o en varios, con confirmación;
  - chip 📋 arriba.
  - Usa las tablas de las escenas (nodeList + fieldsFor).
  - Nunca: nombre, insrc/rtnsrc/source, trim/rtntrim/rtnsw, 48V.
- **RTA con la fuente de la tira abierta** (X Air `/-stat/rta/source`), con el título "RTA: …" y la fuente de antes restaurada al salir. El detector de acople queda por canal y también en el MAIN.

## Hecho en 0.5.2 (09/11/2026)
- **Aviso de actualización:**
  - Consulta el último Release de GitHub al volver a la app, cada 6 h como mucho.
  - No avisa si está conectada a la consola o con el candado puesto.
- **Android:** baja AirMix.apk (solo de los Releases de joaquinnachman/airmix) y abre el instalador (UpdateProvider propio, sin dependencias).
  - La primera vez pide "Permitir de esta fuente".
- **iOS:** avisa y abre la página del Release.
- ACERCA DE → "Buscar actualización".
- `versionCode` / `CFBundleVersion` = número de build del CI.

## Hecho en 0.5.1 (01/11/2026)
- **EFECTOS como rack** (estilo Mixing Station):
  - un frente de equipo por FX, con orejas y tornillos;
  - display ámbar con el nombre (tocar = cambiar efecto);
  - todas las perillas editables ahí;
  - RETORNO y MUTE.
- **ENTRADA física del canal** en CONFIG → PREAMP (X Air insrc, X32 source) + aviso de entrada repetida.
  - A verificar en la XR12: que la lista IN 01–12 coincida con las entradas reales.
- DCA fuera del riel (se puede sumar a FAVS).
- FAVORITOS → **FAVS ⭐️**.

## Hecho en 0.5.0 (31/10/2026)
1. **Cargar escena limpia:**
   - Links de canales y buses y 48V según la escena; lo que no trae, OFF.
   - Aviso de 48V antes de cargar.
   - Las escenas nuevas guardan `/config/chlink` y `/config/buslink`.
2. **Respaldo de escenas (Android):**
   - Las importadas se copian a Descargas/AirMix.
   - Sin escenas en la app: botón RECUPERAR (selector con selección múltiple).
3. **Reloj SHOW gigante:**
   - Se abre manteniendo apretado el reloj.
   - Toque: cierra.
   - Mantener apretado: reset (antes estaba en el reloj chico).
4. **Corte de conexión:** franja roja + vibración (en iOS vibra solo el iPhone); reconecta solo.
5. **Candado** en la barra de arriba.
6. **TAP** en la pantalla principal: va a todos los efectos con TIME (DLY, 3TAP, 4TAP, D/RV, D/CR, D/FL, MODD).
7. **Clip:** marca roja de 3 s en todos los medidores.
8. **Detector de acople** en el EQ (todos los canales):
   - Línea roja en el RTA.
   - "✂ CORTAR" crea un PEQ de -6 dB, Q 8, en una banda libre.
   - Si ya hay un corte cerca, lo baja 3 dB más.
9. **LINE CHECK** en MEDIDORES.
10. **★ FAVORITOS:**
    - Última capa del riel, hasta 8 tiras.
    - ELEGIR TIRAS.
    - Un par linkeado aparece como una sola tira.

## Hecho en 0.4.8 (25/10/2026)
- Arreglo, a partir de un video de Joaquín: el MUTE del MAIN LR se desmuteaba al soltar el dedo después de mantenerlo 2 s, porque el soltar contaba como toque. Ahora queda muteado.

## Hecho en 0.4.7 (25/10/2026)
1. **Vista de celular:**
   - Tiras compactas.
   - La escala de dB muestra solo las marcas que entran.
   - Barra superior más chica, con chip SOLO.
   - Detalle, EQ, FX y CONFIG con scroll horizontal.
   - Textos de tiras angostas en una línea que se achica.
2. **CLR SOLO** salió del riel. Ahora está en MEDIDORES, arriba a la derecha. Cuando hay algún solo prendido aparece un chip SOLO en la barra superior, que también lo limpia.
3. **NOTAS / TEMAS** en tablet corre las tiras en vez de taparlas. En celular el panel sigue tapando, porque no entra de otra forma.
4. **MUTE del MAIN LR:** hay que mantenerlo 2 s; una barra roja se va llenando. Desmutear es un toque.
5. **LINK STEREO** en CONFIG del canal, con el par en una sola tira "CH 07-08":
   - medidor doble;
   - capas dinámicas;
   - el estado se escucha en vivo.
6. **ACERCA DE**, abajo de todo en ESCENAS:
   - "Creada por Joaquín Nachman · 2026", con su Instagram (@joaquinnachman);
   - errores a joaquinnachman@gmail.com, con botones para escribir el mail y abrir Instagram;
   - nota de independencia y créditos técnicos.
   - Sin mencionar Claraboya.

## Hecho en 0.4.6 (23/10/2026)
- Colores por sector. Paleta elegida por Claude porque Joaquín pidió compilar directo:
  - CH coral, AUX violeta, FX RTN turquesa, BUS celeste, MTX lavanda, FX SEND ámbar, DCA rosa, MAIN blanco.
  - Se usan en el riel, el encabezado, el título de cada tira y el fader.
  - Si no le gusta, se cambia en `Sector` (Ui.kt / Theme.swift).
- Ícono: "airmix" de 19 a 30 (escala 240) y más claro (#B9C2CC). El dibujo sube 18. Dentro de la zona segura de Android (el script lo verifica).
- Versión al lado del logo, leída de versionName / CFBundleShortVersionString.

## Hecho en 0.4.5 (21/10/2026)
- Escenas guardadas local, sin internet: Descargas/AirMix en Android, Archivos → AirMix → Escenas en iOS.
- EXPORTAR con opción local o de selector.

## Hecho en 0.4.4 (21/10/2026), confirmado en la XR12 el 24/10/2026
- GAIN y 48V según la fuente del canal, con diagnóstico visible. Joaquín confirmó que se solucionó.
- Reintento automático de pedidos sin respuesta. Se solucionó lo de FX 1 y FX 4 vacíos.
- Pedidos un poco más espaciados (2 ms).

## Hecho en 0.4.3 (21/10/2026)
1. Panel de FX editable.
2. RTA en el EQ.
3. Nombre con OK verificado.
4. Ícono con texto un poco más grande (13 -> 19).
5. Nombres de bus y de efecto en ENVÍOS.
6. RESET del EQ completo.
7. Colores de bus en toda la app.
8. Lista de TEMAS (.txt / .docx / .doc / .rtf).

### Para verificar con la consola real
- Que el RTA siga al canal abierto.
- Los nombres y rangos de los parámetros de cada efecto.
- En X32, la lista reducida de los FX 5-8.
