# OnMix (antes AirMix) — control liviano para Behringer XR12 / XR16 / XR18 / X32

## Novedades 0.8.0
- **AirMix ahora se llama OnMix:** nombre, ícono y logo nuevos (la o es una perilla y la n, dos faders). Se instala encima como cualquier actualización: escenas, presets, notas y ajustes siguen igual.
- **Escenas en Descargas/OnMix (Android):** las nuevas copias van ahí; las de antes quedan en Descargas/AirMix. En iPhone y iPad, la carpeta de Archivos pasa a llamarse OnMix.
- **⚙ AJUSTES → PRIVACIDAD Y TÉRMINOS:** qué guarda la app, qué se comunica por la red y las condiciones de uso, en los cinco idiomas. También está en `PRIVACIDAD.md`.

## Novedades 0.7.1
- **SENDS vuelve arriba en el celular:** el botón está arriba a la derecha, encima del MAIN LR, y siempre dice qué mezcla mueven los faders (MAIN, el nombre y color del monitor, o el efecto). La ruedita de ⚙ AJUSTES pasó abajo a la izquierda, al lado de TAP. En tablet, todo sigue en su lugar.
- **Elegir la mezcla en un panel grande:** MAIN OUT, todos los monitores / buses y los efectos, con su nombre y color. Entran todos en el celular, también los 16 buses de una X32.
- **Botones chicos más fáciles de tocar:** S de cada tira, pestañas, candado, flechas y copiar del detalle, y los botones de TEMAS responden en unos 44 puntos.
- **Textos chicos más grandes:** escalas del fader y del medidor, pico, rótulo del canal y ayudas.
- **Sin emojis en los menús:** presets, copiar y editar tema usan los íconos dibujados o solo texto.

## Novedades 0.7.0
- **Cinco skins** (⚙ AJUSTES → SKIN, con muestras dibujadas): no cambia solo el color, también la forma de los faders, los botones, las tiras y los medidores.
  - GRAFITO (el de siempre, con faders con más relieve), CLARO (blanco y redondeado, para el sol), VINTAGE (crema, teclas de baquelita y medidores en segmentos), BRINDIS (negro y dorado, recto) y NEÓN (violeta, con tubos de luz).
  - El rojo del MUTE, el verde / amarillo / rojo de los medidores y los colores que trae la consola significan lo mismo en todos. Quien tenía el tema claro queda en CLARO.
- **Cambios confirmados:** un momento después de mover un fader, un envío, un paneo, MUTE, SOLO o 48V, la app le pregunta a la consola si llegó. Si el wifi perdió el paquete, lo reenvía (hasta 3 veces). Si lo movió otra persona, manda la consola.
- **Recarga completa después de un corte:** se vuelve a leer todo, no solo lo que está en pantalla.
- **Android con los datos del celular prendidos:** si el wifi de la consola aparece después de abrir la app, la conexión pasa sola al wifi.
- **EQ de fábrica:** en el detalle de un canal, COPIAR → "EQ de fábrica…": 8 puntos de partida (voces, guitarras, bajo, teclado, bombo, redoblante). Solo EQ y filtro de graves.

## Novedades 0.6.6
- **⚙ AJUSTES:** un engranajecito arriba a la derecha (tablet y celular), al lado del candado, abre un panel con IDIOMA, TEMA OSCURO / CLARO, ⇄ RUTEO, VER TUTORIAL, VER NOVEDADES, BUSCAR ACTUALIZACIÓN y ACERCA DE. Esas opciones salieron de ESCENAS, que quedó para guardar, cargar y abrir escenas. En MÚSICO no aparece RUTEO; con el candado puesto no abre. Tocar afuera lo cierra.
- **Envíos canal por canal:** en el panel de ENVÍOS (mantener apretado el nombre de una tira) hay flechitas ‹ › arriba a la derecha: pasan al canal anterior / siguiente sin cerrar el panel y sin que se mueva de lugar. Un par linkeado cuenta como una sola tira.
- **Íconos dibujados** en lugar de los emojis: engranaje, candado abierto / cerrado, copiar, estrella de FAVS y NOVEDADES, notas, auriculares de MÚSICO, idioma, sol / luna y ruteo. Toman el color del texto, así siguen el tema claro / oscuro.
- **Textos enteros:**
  - EFECTOS: si un rótulo o un valor no entra ("FEED LO CUT", "32.3 Hz", "BASS MULT"), se achica la letra antes de cortarlo, en todos los efectos;
  - celular con X32: cuando las capas del riel no entran (MATRIX, DCA, FAVS), una flechita ▼ / ▲ con degradé avisa que se desplaza;
  - elegir modo: la tarjeta de CONTROL TOTAL muestra lo que trae, en vez del hueco vacío.
- **Accesibilidad:** el lector de pantalla (TalkBack / VoiceOver) dice el canal y los dB de cada fader, MUTE y SOLO con su canal, el nombre y valor de cada perilla, el candado, el wifi, el engranaje y las flechas; los botones prendidos se anuncian como "seleccionado" (no solo por el color). Con el lector, deslizar arriba / abajo mueve faders y perillas de a poco (el fader del MAIN sigue protegido).
- **Nombre de escena sugerido:** solo la fecha ("28-12").
- **Android 16:** targetSdk 36, apaisado fijo también en tablets y VOLVER como siempre. Repaso de traducciones.

## Novedades 0.6.5
- **Canal abierto pintado:** la tira del canal cuyo detalle está abierto (o el último que abriste) queda con un fondo suave de su color de la consola, para encontrarlo enseguida al volver a MEZCLA.
- **Tema claro, para shows de día al sol:** en ESCENAS, abajo a la izquierda, "☾ OSCURO" / "☀ CLARO". Cambia toda la app sin cortar la conexión y queda guardado. El oscuro sigue siendo el de siempre.
- **Repaso del aspecto:**
  - la franja de "SE CORTÓ LA CONEXIÓN" ya no tapa el reloj, los nombres ni los faders, y se saca con un toque;
  - celular: entran todas las capas (también FAVS) y todas las pestañas del detalle con 📋 y las flechas; MUTE y SOLO a la vista en CONFIG;
  - celular: el EQ entra entero (bandas, RTA, RESET y perillas) y el gráfico es más alto;
  - iPhone: volvió el botón de NOTAS (✎), que había quedado sin lugar, y las NOTAS ocupan todo el panel;
  - MEDIDORES: los rótulos de abajo ya no se enciman; los faders de los DCA quedan a la misma altura que el MAIN;
  - los números de la escala del fader se leen mejor; los envíos a FX dicen el nombre del efecto en dos renglones;
  - RUTEO en tablet va en dos columnas, y en SALA las salidas de una X32 se leen (varios renglones).

## Novedades 0.6.4
- **Medidores con su propia escala en dBFS:** al lado de cada medidor, marcas en verde (0, -6, -12, -20, -30, -40; en celular 0, -12, -30). La escala gris del lado del fader es la del fader, no la del medidor. También en MEDIDORES.
- **Compresor entero:** la DINÁMICA va de a 3 perillas por fila (THRESHOLD · RATIO · KNEE / ATTACK · HOLD · RELEASE / GAIN · MIX). En el detalle del MAIN ya no se cortan GAIN y MIX.
- **GAIN de las entradas de línea:** en la XR12 (CH 5-12) y la XR16 (CH 9-16) muestra el rango real, de -12 a +20 dB (antes decía hasta +60, como si fueran preamps de micrófono).

## Novedades 0.6.3
- **DCA de vuelta en el panel de la izquierda** (capa DCA, abajo de los buses).
- **MAIN LR con las mismas funciones que un canal:** CONFIG (nombre, color, mute, solo) además del compresor y el EQ de 6 bandas.
- **dB de pico** de cada tira, abajo del dB del fader (verde; amarillo desde -12, rojo desde -3), y una rayita de pico en el medidor.
- **EFECTOS con la cara de cada equipo:** reverbs, placa, delays, modulación, EQ a válvulas, compresores, amps… cada uno con sus colores.
- **⇄ RUTEO** (en ESCENAS): entradas, MAIN OUT y auriculares, AUX OUT; en XR18 también USB y Ultranet; en X32, bloques de entrada.
- **Idiomas:** español, inglés, francés, alemán y portugués (ESCENAS → 🌐).
- **DEMO a medida:** elegís XR12, XR16, XR18 o X32; nombres de canal genéricos (VOZ 1, VOZ 2…).
- **Orden compresor / EQ** en X32/M32 (en X Air lo fija la consola).

## Novedades 0.6.2
- **MAIN LR con recuadro.** La tira del MAIN LR (a la derecha en MEZCLA y en su detalle) tiene un borde fino blanco, apenas apagado, y un fondo un toque más claro que el de los canales, para encontrarla de un vistazo. No le quita lugar al fader ni al MUTE. En SENDS ON FADER la tira de la derecha es el bus o el FX elegido y el recuadro toma el color de ese bus (ámbar en los FX); en MÚSICO, el de su monitor.

## Novedades 0.6.1
- **Tutorial y novedades.** La primera vez que se instala la app, después de elegir CONTROL TOTAL aparece una bienvenida (EMPEZAR / OMITIR TUTORIAL) y un recorrido de 8 pasos por MEZCLA: la pantalla se oscurece, un recuadro coral marca cada parte (capas, nombre del canal, fader/S/MUTE, MAIN LR, pantallas, candado/wifi/conexión, reloj del show, TAP/SENDS/MUTE FX) y al lado aparece una tarjeta con un dibujo y un texto corto. EFECTOS, MEDIDORES, SALA, ESCENAS y el modo MÚSICO tienen su recorrido corto la primera vez que se entra. Después de cada actualización aparecen solo las **novedades** de esa versión, en una tarjeta celeste, una sola vez. Todo se puede omitir y lo omitido no vuelve a salir solo. A mano: "? VER TUTORIAL" arriba a la derecha en ESCENAS, y en ACERCA DE "▶ VER TUTORIAL" y "★ VER NOVEDADES".
- **Pantalla de conexión sin repetidos.** En grande aparecen solo las consolas que contestan en la red, una vez cada una (aunque la consola conteste dos veces o la IP esté escrita distinto). Si la última usada contesta, es una de esas tarjetas con la etiqueta chiquita "última usada"; si no contesta, queda una línea chiquita abajo: "Última vez: XR12 · 192.168.1.1 · probar".

## Novedades 0.6.0
- **Pantalla de inicio, como en MX-MIX.** Al abrir la app aparece primero la de **conexión**: un radar busca consolas en la red y las que encuentra aparecen en una lista (modelo, nombre e IP) para conectar con un toque. La última consola usada aparece marcada. Si no aparece, "CONECTÁ A MANO" con la IP. Abajo: BUSCAR DE NUEVO y **PROBAR SIN CONSOLA (DEMO)** (el modo demo se mudó acá desde ESCENAS).
- **¿Cómo vas a usar AirMix hoy?** Después de conectar: arriba la consola con su nombre e IP (y CAMBIAR CONSOLA), y dos paneles:
  - **CONTROL TOTAL** (operador · sonidista · técnico): la app de siempre, sin cambios.
  - **MÚSICO** (monitores · asistente · solo mezclas): los monitores de la consola conectada ya listados ("MONITOR 1 · GARKO"…), con el nombre y el color que tienen en la consola (XR12 2, XR16 4, XR18 6, X32 16). Un toque y entrás directo en ese. El último usado queda marcado.
- **MODO MÚSICO.** Los faders son lo que le llega a su monitor (envío de cada canal, AUX y FX RTN a ese bus); a la derecha, el volumen y el MUTE de su monitor. Puede mutear canales (sirve en ensayos) y tocar EQ, compresor y gate de los canales (con un aviso de que eso cambia también la sala). No aparecen: el MAIN LR, los faders de sala, GAIN/48V/ENTRADA, efectos, TAP, MUTE FX, escenas, SALA, COPIAR/PEGAR, el EQ del monitor ni el SOLO. Arriba dice en qué monitor estás; tocándolo (o con CAMBIAR MONITOR) se vuelve a elegir. Es una guía, no una protección: desde X-Air Edit u otra app se puede tocar todo igual.
- **Celular más cómodo.** En la pantalla chica la fila de arriba de MEZCLA desaparece (la capa ya está marcada a la izquierda) y TAP y SENDS pasan abajo del riel, junto con NOTAS y MUTE FX en chiquito; el rótulo "CH 01" va dentro de la tira, el MUTE es más bajo y el cap del fader es más angosto (ya no tapa los números de la escala). Resultado: el fader tiene bastante más recorrido. Todas las capas entran a la izquierda. Si el celular tiene la letra del sistema agrandada, la app no se rompe. En la tablet no cambia nada.
- **Medidor de reducción (GR)** del gate y del compresor, al lado del gráfico: cuánto está cerrando o comprimiendo cada canal, bus o el main (X Air).
- **Salidas físicas AUX OUT.** En CONFIG de cada bus (X Air): qué sale por el conector AUX OUT con ese número y desde qué punto (por ejemplo BUS 1 desde POST FADER).
- **Presets de canal.** En 📋 del detalle: "★ Guardar como preset…" guarda EQ, compresor, gate y filtro con un nombre; "★ Cargar preset…" lo pone en cualquier tira del mismo tipo (no toca nombre, entrada, GAIN, 48V ni envíos).
- **Presets de efectos.** En EFECTOS, "★ PRESETS" debajo de cada display: guardar el efecto tal como está (tipo + todas las perillas) y cargarlo después en cualquier FX, sin cargar la escena.

## Novedades 0.5.7
- **MODO DEMO sin consola.** (Desde 0.6.0 está en la pantalla de conexión.) En ESCENAS, abajo al lado de ACERCA DE: "▶ MODO DEMO". Simula una XR12 con nombres, faders, mutes, envíos, EQ, efectos y medidores que se mueven, para probar la app o mostrarla sin la consola. Mientras está prendido no sale nada por la red; arriba a la derecha dice "▶ MODO DEMO ✕" (tocalo para salir). SALA, cargar/guardar escenas y el aviso de actualización se comportan como sin conexión.
- **Calidad del wifi** en la barra de arriba, al lado de la conexión: el loguito de wifi con una luz que va de verde a rojo en gradiente según cuánto tarda la consola en responder (verde hasta 20 ms, rojo desde 300 ms o si se pierden respuestas). Tocala para ver los milisegundos. Gris = sin conexión.
- **Envíos de un canal manteniendo apretado su nombre.** En MEZCLA, mantené apretado el nombre (o el título) de un canal, AUX o FX RTN: aparece un panel con sus envíos a cada bus (con el nombre y el color del bus) y a los FX, con un fader para cada uno. Se cierra tocando afuera. No choca con mover el fader ni con el fader protegido del MAIN.
- **SALA: guardar por lugar.** Después de medir, "GUARDAR SALA" guarda el resultado con el nombre de la sala; "SALAS GUARDADAS" los muestra otra vez (con sus ✂ CORTAR) o los borra.

## Novedades 0.5.6 (revisión para X32 / M32)
- **ENTRADA en X32:** la lista ahora es la real de la X32 (OFF, In 01-32, Aux 1-6, USB L/R, FX 1L-4R, Bus 01-16). Antes mostraba nombres de AES50/tarjeta que no correspondían.
- **GAIN y 48V en X32:** el preamp se calcula según el ruteo de entradas de la consola (local, AES50 A o B / stagebox). Antes, un canal con fuente Aux/USB/FX podía mostrar el preamp de un stagebox. Fuentes sin preamp (Aux, USB, FX, Bus, tarjeta) muestran "SIN PREAMP".
- **Escenas en X32:** al cargar, el 48V solo cambia en las entradas que trae la escena; nunca se apaga "por las dudas" (en X32 suele haber stageboxes y condensadores).
- Revisadas contra la documentación de OSC de X32 todas las direcciones que usa la app (faders, mutes, paneo, envíos, EQ, gate, compresor, DCA, mute groups, links, headamps, main st, matrices, medidores, solos).

## Novedades 0.5.5
- **Fader del MAIN LR protegido.** Para que un roce no suba ni baje todo el PA: al tocarlo no se mueve durante ~0,6 s (arriba del fader se llena una barrita blanca); recién ahí queda agarrado y se mueve normal hasta que soltás. El doble toque ya no lo lleva a 0 dB. Vale en MEZCLA y en el detalle del MAIN. Los demás faders siguen igual.
- **SALA: mapa de riesgo de acople, sin conectar nada.** Pestaña nueva arriba. Elegís qué canales son micrófonos (vienen tildados los que tienen señal o 48V), la salida a probar (MAIN o un monitor), apoyás la tablet cerca de los micrófonos y tocás MEDIR. La tablet tira ruido rosa por su parlante y la app escucha cada micrófono con el RTA de la consola, primero al nivel actual y después con la salida +3 dB. Las frecuencias que crecen mucho más que el resto son las que están cerca de acoplar: aparecen como "Riesgo ALTO en 2.51 kHz (sobre todo en VOZ GARKO)", con ✂ CORTAR (pide OK) en el EQ de esa salida. Si con +3 dB algo empieza a dispararse, la prueba se corta sola. Al terminar, cancelar o salir de SALA, la salida y el RTA vuelven como estaban. Usalo a volumen moderado y con los micrófonos en su lugar de show. Por ahora solo en X Air.

## Novedades 0.5.4
- La barra del detalle de canal entra entera en la tablet: las pestañas quedan más a la izquierda, el botón 📋 COPIAR es más chico y vuelven a verse las flechas ‹ › para pasar de canal.

## Novedades 0.5.3
- **COPIAR / PEGAR seteos.** En el detalle de cada tira, el botón 📋 copia la sección que estás viendo (CONFIG, GATE, COMPRESOR, EQ o ENVÍOS) o la tira entera; en un bus también "ENVÍOS AL BUS" (lo que cada canal le manda), para pegarlo en otro bus. Después: "Pegar acá" o "Pegar en varios…", siempre con confirmación. Nunca se copian el nombre, la entrada física, el GAIN ni el 48V. Lo copiado se ve arriba en un chip 📋.
- **RTA del canal (X Air).** Al abrir el EQ, el espectro es el de esa tira (canal, bus o MAIN) y no siempre el MAIN LR; arriba dice "RTA: CH 01". Al salir, la fuente del RTA vuelve a como estaba. El detector de acople ahora marca en el canal implicado, y en el EQ del MAIN detecta el acople general.

## Novedades 0.5.2
- **Aviso de actualización.** Al abrir la app con internet, si hay una versión nueva aparece "Hay una versión nueva de AirMix · ACTUALIZAR". En Android la baja y abre el instalador: tocás "Actualizar" y se instala encima. La primera vez Android pide habilitar "Permitir de esta fuente". Nunca avisa conectada a la consola ni con el candado puesto. También: ⚙ AJUSTES → "BUSCAR ACTUALIZACIÓN" (hasta 0.6.5: ESCENAS → ACERCA DE). En iPhone/iPad avisa y abre la página del Release.

## Novedades 0.5.1
- **EFECTOS como rack.** Cada efecto es un equipo de rack, con un display con el nombre (tocalo para cambiar el efecto) y todas sus perillas para editar ahí mismo, más RETORNO y MUTE.
- **Entrada física de cada canal.** En CONFIG → PREAMP, "ENTRADA" elige qué entrada de la consola usa el canal. GAIN y 48V pasan solos al preamp nuevo. Si otro canal usa la misma entrada, avisa.
- **DCA** ya no está en el riel (se puede sumar a FAVS).
- **FAVORITOS** ahora se llama **FAVS ⭐️**.

## Novedades 0.5.0
- **Escenas sin arrastrar la anterior.** Al cargar una escena, los LINK STEREO (canales y buses) y el 48V quedan como dice la escena; lo que la escena no trae queda apagado. Antes de cargar, la app avisa en qué entradas va a prender 48V. Las escenas nuevas guardan también los links.
- **Respaldo de escenas (Android).** Las escenas que abrís con ABRIR .scn también se copian a Descargas/AirMix. Si la app arranca sin escenas (por ejemplo después de reinstalar), aparece "RECUPERAR ESCENAS DE DESCARGAS/AIRMIX".
- **Reloj gigante.** Mantené apretado el reloj SHOW: pantalla completa, solo el tiempo. Un toque lo cierra; mantener apretado ahí lo pone en cero.
- **Corte de conexión.** Si se pierde la consola, aparece una franja roja arriba y la tablet vibra; la app se reconecta sola.
- **Candado** en la barra de arriba, al lado de la conexión: mantenelo apretado y la pantalla queda congelada (se sigue viendo todo, no se apaga). Para desbloquear, mantenelo apretado otra vez.
- **TAP tempo** en la pantalla principal: tocalo al ritmo del tema (en negras) y el tiempo pasa a todos los efectos cargados que tengan delay.
- **Clip:** si algo satura, el medidor queda marcado en rojo 3 segundos (canales, retornos, buses, efectos y main).
- **Detector de acople** en el EQ: con el RTA prendido, marca en rojo la frecuencia que está acoplando y te sugiere "✂ CORTAR"; al tocarlo crea un corte angosto (-6 dB) en una banda libre. Si sigue, tocá de nuevo y corta 3 dB más.
- **LINE CHECK** en MEDIDORES: una ficha por entrada, verde si llega señal y gris si no.
- **★ FAVORITOS** en el riel: tu propia capa con hasta 8 tiras (ELEGIR TIRAS).

## Novedades 0.4.8
- Arreglo: el MUTE del MAIN LR se desmuteaba solo al soltar el dedo después de mantenerlo 2 s. Ahora queda muteado.

## Novedades 0.4.7
- **Vista de celular.** La interfaz se compacta en pantallas bajas:
  - tiras más bajas arriba, así el fader tiene más recorrido;
  - escala de dB sin números encimados (solo muestra los que entran);
  - medidor más ancho;
  - barra superior y riel más chicos, y "SIN CONEXIÓN" ya no se corta;
  - en el detalle de canal y en EFECTOS se puede desplazar hacia el costado, así no queda nada cortado.
- **CLR SOLO** se fue de la pantalla principal y ahora está en MEDIDORES, arriba a la derecha. Si queda un solo prendido, aparece "● SOLO" en amarillo en la barra de arriba; tocándolo se apagan todos.
- **NOTAS / TEMAS** en tablet ya no tapa las tiras: se angostan hacia la izquierda y seguís viendo y manejando todo. En celular, por falta de lugar, sigue encima.
- **MUTE del MAIN LR**: para mutear hay que mantenerlo apretado 2 segundos (se llena una barra roja; si soltás antes, no pasa nada). Para desmutear alcanza con un toque.
- **LINK STEREO**: en CONFIG de cada canal, "LINK STEREO 1-2" (3-4, etc.) une el canal con su par. En MEZCLA el par se ve como una sola tira "CH 01-02", con un fader, un mute y medidor doble, y la capa se reacomoda sola. Si linkeás desde la consola u otra app, AirMix también se actualiza.
- **ACERCA DE**, abajo de todo en ESCENAS.

## Novedades 0.4.6
- **Colores por sector.** Cada sección tiene su color en el riel, el encabezado, el título de cada tira y el fader:
  - canales: coral
  - AUX: violeta
  - FX returns: turquesa
  - buses: celeste
  - matrices: lavanda
  - FX sends: ámbar
  - DCA: rosa
  - main: blanco
  - El color de scribble de cada canal y el color del bus en los envíos se mantienen.
- **Ícono** con "airmix" bastante más grande y más claro.
- **Versión** al lado del logo, arriba a la izquierda.

## Novedades 0.4.5
- **Escenas guardadas en la tablet, sin internet.** Al tocar "LEER CONSOLA Y GUARDAR", la escena queda en la app y además en **Descargas/AirMix** (se ve en "Mis archivos"). Ya no se abre Google Drive.
  - El botón EXPORTAR de cada escena ofrece "Guardar en Descargas/AirMix (tablet)" o "Elegir carpeta o app…".
  - En iPad/iPhone queda en Archivos → En mi iPad → AirMix → Escenas.

## Novedades 0.4.4
- **GAIN según la fuente del canal.** La perilla GAIN y el 48V ahora van al preamp de la entrada que tiene asignada el canal ("Fuente"), no al número de canal. Si la fuente no tiene preamp (USB, AUX), lo dice en lugar de mostrar una perilla muerta.
  - Debajo se ve qué preamp se está usando, y si la consola no contesta aparece "la consola no responde" en amarillo. Si te pasa, pasame lo que dice esa línea.
- **Reintento de pedidos.** Si la consola no contestó algo (por ejemplo, el efecto cargado en un FX), la app lo vuelve a pedir cada 1,5 s, hasta 6 veces. Los pedidos salen un poco más espaciados para no saturar la consola.

## Novedades 0.4.3
- **EFECTOS editables.** Elegís el FX a la izquierda y a la derecha cambiás el tipo de efecto y todos sus parámetros, con valores reales (ms, s, Hz, dB…). También el retorno, el send master y el mute.
  - Los rangos salen de las mismas tablas que usan X-Air Edit y las escenas .scn.
  - Verificar en la consola: en X32, los FX 5-8 usan la lista reducida de efectos (sin reverbs).
- **RTA en el EQ.** El analizador de la consola se dibuja detrás de la curva del canal o bus. Se prende y apaga con el botón RTA.
  - Al abrir el EQ, la app selecciona ese canal en la consola, porque el RTA muestra el canal seleccionado.
  - Verificar en la consola: que el RTA siga al canal abierto (si no, revisar la fuente del RTA en X-Air Edit).
- **RESET del EQ** con confirmación. Ahora deja el EQ plano de verdad: 0 dB y tipo, frecuencia y Q de fábrica en todas las bandas. Antes solo ponía las ganancias en 0, así que si una banda era un corte o se había movido la frecuencia, parecía que no hacía nada.
- **Nombre con OK.** El nombre del canal se manda al tocar OK (o "Listo" en el teclado). Después la app se lo vuelve a pedir a la consola para confirmar: muestra ✓ si quedó, reintenta hasta 3 veces y avisa si no pudo.
- **Colores.** Paleta de 16 colores en CONFIG para canales y buses. El color del bus se ve en toda la app:
  - en los envíos de cada canal;
  - en el selector de "sends on fader";
  - en el encabezado y el fader cuando estás mandando a ese bus.
- **ENVÍOS con nombres.** Cada columna muestra el nombre del bus ("1-JUANCITO") con su color, y en FX el efecto cargado ("FX1 · Hall Reverb").
- **TEMAS.** Nueva pestaña en el panel de notas con la lista de temas de la banda.
  - Se carga desde un archivo .txt, .docx, .doc o .rtf, con un tema por línea. La numeración ("1.", "02 -") se ignora sola.
  - Lo que va después de " // " o de una tabulación queda como nota del tema. Ejemplo: `Bésame Mucho // Am, arranca Garko`.
  - Se edita a mano: agregar, ordenar, nota por tema y borrar.
  - Tocando un tema queda marcado como el que suena. ANTERIOR / SIGUIENTE para moverte durante el show.
- **Ícono** con el "airmix" más grande.

## Novedades 0.3
- **ESCENAS (.scn).** Nueva pestaña para guardar y cargar escenas.
  - Guardar lee la consola completa y crea un .scn compatible con X-Air Edit / X32-Edit. Queda en la tablet y te ofrece exportarlo a Drive, Descargas, etc.
  - Cargar abre un .scn (tuyo o de X-Air Edit) y lo manda a la consola. Antes de cargar, la app verifica con la consola que entiende bien cada campo. Lo que no puede verificar queda como estaba y te lo informa.
  - Todavía no carga parámetros internos de los efectos ni el ruteo.
- **Cronómetro de show** arriba en el riel.
  - Tocá para arrancar o pausar. Mantené apretado para ponerlo en cero.
  - Sigue contando aunque cierres la app.
- **NOTAS.** Panel lateral que se abre desde el riel.
  - Se guarda solo.
  - "+ MARCA" inserta el tiempo del show, por ejemplo [42:10], para anotar en qué momento pasó algo.

## Novedades 0.2
- **Multi-consola.** XR12, XR16, XR18/X18/MR18 y X32/M32. La app detecta el modelo y el puerto sola (X Air usa 10024, X32 usa 10023) y arma las capas, buses, matrices, DCAs y envíos que correspondan.
- **MUTE FX** en el riel izquierdo, siempre a mano: mutea todos los efectos de un toque para hablar entre tema y tema, y al volver a tocarlo restaura solo los que estaban abiertos.
  - En X Air mutea los FX SEND masters, así las colas de reverb se apagan naturales.
  - En X32 mutea los FX returns.
- **Diseño propio.** Paleta grafito y coral, tiras más limpias, fader con escala en dB, perillas tipo anillo y detalle de canal con pestañas arriba.


App Android nativa en Kotlin, con la distribución de pantallas de MX-MIX, hecha desde cero.
No usa código ni gráficos de Behringer. Habla directo con la consola por OSC, puerto UDP 10024.

## Por qué no se debería poner lenta

- **Sin librerías externas.** Solo usa el SDK de Android, sin Compose ni AndroidX. El APK pesa unos cientos de KB.
- **Medidores sin asignar memoria.** Se leen en un buffer fijo y se dibujan desde un único "tick" a 30 fps, que solo redibuja los que están en pantalla.
- **Envíos coalescidos.** Si movés un fader rápido, a la consola sale solo el último valor y no se acumula una cola.
- **Suscripciones atadas a la pantalla.** Cada control se suscribe al aparecer y se desuscribe al cambiar de pantalla. Este tipo de fuga es la sospechosa de lo que le pasa a MX-MIX.

## Cómo compilarla e instalarla

1. Instalá **Android Studio** (gratis) en la PC.
2. *File → Open* → elegí esta carpeta (`AirMix`). La primera vez descarga Gradle y el SDK, así que tarda unos minutos.
3. Opción A, directo a la tablet:
   - Activá *Opciones de desarrollador → Depuración USB* en la A8 y conectala por USB.
   - Apretá ▶ **Run**.
4. Opción B, un APK para pasar por WhatsApp o Drive:
   - *Build → Build App Bundle(s) / APK(s) → Build APK(s)*.
   - El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`.
   - Instalalo en la tablet. Tenés que permitir "instalar apps de origen desconocido".

Si Android Studio dice que falta algo al sincronizar, aceptá lo que te ofrece instalar (SDK 35, build tools).

## Primer uso

1. Conectá la tablet al WiFi del router de la consola.
2. Abrí AirMix. Aparece "Conectar a la consola", con la lista de las que encontró en la red, o podés escribir la IP a mano.
3. La IP queda guardada y la próxima vez se conecta sola.
4. El ícono de WiFi arriba a la derecha está verde si hay conexión y rojo si no. Tocalo para cambiar de consola.

## Qué tiene esta versión (0.1)

- **HOME.**
  - Capas CH 1-8, CH 9-12, AUX, FX RETURN, BUS y DCA.
  - Por tira: nombre y color del scribble, paneo, M/S, fader, medidor, MUTE y dB.
  - Main Out a la derecha.
  - **SENDS TO**: modo "sends on fader" para Bus 1-2 y FX 1-4. Los faders se ponen cian y la tira de la derecha pasa a ser el master de ese bus.
- **Detalle de canal**, tocando el nombre de la tira:
  - **CONFIG:** nombre, color, mute, solo, gain, trim, low cut, 48V, phase, asignación a LR, DCA y mute groups.
  - **GATE:** tipo, threshold, range, attack, hold, release, key filter y curva.
  - **DYN:** comp/exp, threshold, ratio, knee, gain, attack, hold, release, mix, envelope, detection, filtro y curva.
  - **EQ:** 4 bandas (6 en buses y master) con gráfico arrastrable, tipo, freq, gain, Q, low cut y RST ALL.
  - **SENDS:** faders de envío a cada bus y FX.
  - Las flechas ‹ › pasan de canal y DONE vuelve.
- **EFFECTS:** tipo cargado en cada FX, nivel de retorno, send master y mute del retorno.
- **METERS:** los 40 medidores de la consola en una pantalla.
- **Gestos:**
  - Faders y perillas se mueven arrastrando, no saltan al tocarlos.
  - **Doble tap** vuelve al valor por defecto: 0 dB en faders, centro en paneos.

Todavía no tiene: RECORDER, ROUTING, edición de parámetros de efectos, RTA ni gráficos de GR.

## Para verificar en el primer ensayo (con MX-MIX a mano de respaldo)

Escribí esto según el protocolo público de X Air, pero no lo pude probar contra una XR12 real. Revisá:

1. **Cantidad de canales:** ¿la capa CH 9-12 muestra lo que esperás (click y pista en 11/12)?
2. **Medidores:** ¿cada tira muestra el nivel de su canal? Si están corridos, avisame y ajusto los índices.
3. **SOLO:** ¿el botón S solea el canal correcto?
4. **TRIM** en canales de línea: ¿se mueve el trim real?
5. **Nombres de efectos:** ¿el tipo que muestra EFFECTS coincide con el de la consola?
6. **Prueba de aguante:** dejala conectada una hora o más moviendo cosas, y mirá si sigue fluida.

Cualquier cosa que no ande, pasame captura y qué hiciste, y lo corrijo.
