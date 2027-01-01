# Paridad de funciones

| Función | Android | iOS |
|---|---|---|
| SENDS ON FADER con panel grande (MAIN OUT, buses, FX); en celular, botón arriba a la derecha con la mezcla actual y ⚙ abajo del riel — showSendsPopup / SendsPicker, SendsChip | ✅ | ✅ |
| Zonas de toque de ~44 en botones chicos — Btn.vInset, TouchDelegate / HitShape | ✅ | ✅ |
| SKINS: GRAFITO, CLARO, VINTAGE, BRINDIS, NEÓN (colores y formas; paletas generadas por tools/skins/gen.py) — Skin, FaderArt, SkinPreview | ✅ | ✅ |
| Cambios confirmados: se pregunta y se reenvía si se perdió el paquete (fader, envío, paneo, MUTE, SOLO, 48V) — Store.confirmTick | ✅ | ✅ |
| Al reconectar se vuelve a pedir todo lo conocido, con reintentos — requeryObserved / requeryWanted | ✅ | ✅ |
| El socket se vuelve a atar al wifi si aparece después de abrir la app | ✅ | — (iOS elige la red sola) |
| EQ de fábrica para canales (8) — Presets.factory | ✅ | ✅ |
| ⚙ AJUSTES (arriba a la derecha): idioma, tema, RUTEO, tutorial, novedades, buscar actualización, ACERCA DE; sin RUTEO en MÚSICO; no abre con candado — showSettings() / SettingsOverlay | ✅ | ✅ |
| Panel de ENVÍOS con ‹ › para pasar de canal sin cerrarlo (par linkeado = una tira) — StripSends.neighbor | ✅ | ✅ |
| Íconos dibujados (engranaje, candado, copiar, estrella, notas, auriculares, idioma, sol/luna, ruteo) que siguen el tema — Icons.kt / Icons.swift | ✅ | ✅ |
| Rótulos y valores de EFECTOS enteros (se achica la letra antes de cortar) — RackKnobView / RackKnob | ✅ | ✅ |
| Riel con flechita ▲ / ▼ cuando las capas no entran (X32 en celular) — railMore / RailMore | ✅ | ✅ |
| Elegir modo: CONTROL TOTAL con la lista de lo que trae — FULL_FEATURES / fullFeatures | ✅ | ✅ |
| Lector de pantalla: faders (canal y dB, ajustable), MUTE, SOLO, perillas, candado, wifi, engranaje, flechas; botones prendidos = "seleccionado" | ✅ | ✅ |
| Nombre de escena sugerido: solo la fecha | ✅ | ✅ |
| Android 16 (targetSdk 36, apaisado fijo en tablets) | ✅ | — |
| Tema OSCURO / CLARO (⚙ AJUSTES → TEMA; guardado, sin cortar la conexión) — C.light / Theme.shared | ✅ | ✅ |
| Canal abierto (o último abierto) con fondo suave de su color de la consola — stripView(open) / StripView(open:) | ✅ | ✅ |
| Franja de corte de conexión sin tapar reloj, nombres ni faders; un toque la saca | ✅ | ✅ |
| Rótulos de MEDIDORES que no se enciman (se saltean los que no entran) | ✅ | ✅ |
| Medidores con escala propia en dBFS (verde, al lado de la barra; tablet 0/-6/-12/-20/-30/-40, celular 0/-12/-30) y en MEDIDORES — MeterDraw.scale | ✅ | ✅ |
| DINÁMICA de a 3 perillas por fila (no se corta en el detalle del MAIN) | ✅ | ✅ |
| GAIN de entradas de línea X Air con su rango real -12…+20 dB (XR12 CH 5-12, XR16 CH 9-16) — Console.gainMaxDb | ✅ | ✅ |
| MAIN LR con CONFIG como un canal (nombre, color, mute, solo) + compresor y EQ de 6 bandas | ✅ | ✅ |
| dB de pico de cada tira (abajo del dB del fader; sostiene 2 s) y rayita de pico en el medidor — Clip.peak / PeakView | ✅ | ✅ |
| RUTEO (⚙ AJUSTES → RUTEO): entradas de canal, MAIN OUT / auriculares, AUX OUT; XR18: retornos USB, USB a la compu y Ultranet; X32: bloques de entrada y fuente por canal — Routing.kt / Routing.swift | ✅ | ✅ |
| EFECTOS: cada equipo con la cara del efecto que emula (FxLook: reverb, placa, delay, modulación, EQ a válvulas, vari-mu, óptico, FET, amp…) | ✅ | ✅ |
| Orden compresor/EQ (X32/M32 `/…/dyn/pos`); en X Air se avisa que es fijo | ✅ | ✅ |
| Idiomas: español, inglés, francés, alemán y portugués (⚙ AJUSTES → IDIOMA; tabla i18n.tsv idéntica en las dos apps) — Lang.kt / Lang.swift | ✅ | ✅ |
| Pantalla de inicio: conexión (radar, consolas encontradas, última usada, IP a mano, DEMO) | ✅ | ✅ |
| MAIN LR con recuadro fino (blanco apagado, fondo un toque más claro); en SENDS ON FADER / MÚSICO, la tira de la derecha con el color de su bus (stripView framed / StripView framed) | ✅ | ✅ |
| Conexión sin repetidos: una tarjeta por consola (IP normalizada y nombre); la última usada, si no contesta, en una línea chica "Última vez … probar" | ✅ | ✅ |
| Tutorial de primera vez: bienvenida + 8 pasos por MEZCLA (recuadro coral, tarjeta con miniatura, OMITIR TODO / ANTERIOR / SIGUIENTE) | ✅ | ✅ |
| Recorridos cortos la primera vez en EFECTOS, MEDIDORES, SALA, ESCENAS y MÚSICO | ✅ | ✅ |
| Novedades después de actualizar (una vez por versión, tabla en Guide.kt / Guide.swift) | ✅ | ✅ |
| Tutorial y novedades a mano: ⚙ AJUSTES → VER TUTORIAL / VER NOVEDADES | ✅ | ✅ |
| Elegir modo al conectar: CONTROL TOTAL / MÚSICO con los monitores de la consola (nombre y color) | ✅ | ✅ |
| MODO MÚSICO: envíos a su monitor, volumen y mute del monitor, mute y EQ/comp/gate de canales; sin main, sala, ganancia, efectos, escenas ni solo | ✅ | ✅ |
| Celular: MEZCLA compacta (sin fila de arriba, TAP/SENDS en el riel, cap angosto) y letra del sistema grande controlada | ✅ | ✅ |
| Medidor de reducción (GR) de gate y compresor (X Air /meters/6) | ✅ | ✅ |
| Salidas físicas AUX OUT (X Air /routing/aux/NN/src y pos) en CONFIG del bus | ✅ | ✅ |
| Presets de canal (guardar / cargar / borrar, en el dispositivo) | ✅ | ✅ |
| Presets de efectos (tipo + parámetros) | ✅ | ✅ |
| Conexión OSC (X Air 10024 / X32 10023, detección de modelo y puerto) | ✅ | ✅ |
| Búsqueda de consolas en la red | ✅ broadcast | ✅ barrido de la subred (iOS no permite broadcast sin permiso especial de Apple) |
| Capas: canales, aux, FX returns, buses, matrices (X32), FX sends (XR), DCA | ✅ | ✅ |
| Tiras: nombre/color, paneo, solo, fader con escala, medidor, mute | ✅ | ✅ |
| Sends on fader (buses y FX) | ✅ | ✅ |
| MUTE FX global con restauración | ✅ | ✅ |
| Detalle: CONFIG / GATE / DYN / EQ (gráfico arrastrable) / ENVÍOS | ✅ | ✅ |
| CONFIG: GAIN / 48V según la fuente del canal (insrc / source), con aviso si la consola no responde | ✅ | ✅ |
| Reintento automático de pedidos sin respuesta (cada 1,5 s, hasta 6 veces) | ✅ | ✅ |
| CONFIG: nombre con botón OK y verificación contra la consola (3 intentos) | ✅ | ✅ |
| CONFIG: paleta de 16 colores (canales y buses); el color del bus se ve en envíos, selector, encabezado y fader | ✅ | ✅ |
| EQ: RTA de la consola de fondo (X Air /meters/4, X32 /meters/15) con botón RTA | ✅ | ✅ |
| EQ: RESET con confirmación (0 dB + tipo/frecuencia/Q de fábrica) | ✅ | ✅ |
| ENVÍOS: nombre de cada bus ("1-JUANCITO") y nombre del efecto ("FX1 · Hall Reverb") | ✅ | ✅ |
| EFECTOS: cambiar tipo, todos los parámetros con unidades reales (tabla FX_TABLE idéntica), retorno, send master, mute | ✅ | ✅ |
| MEDIDORES (todos) | ✅ | ✅ |
| ESCENAS .scn: guardar (/node), cargar con verificación, lista local, exportar/importar | ✅ | ✅ |
| ESCENAS: guardado local sin internet (Android: Descargas/OnMix; iOS: Archivos → OnMix → Escenas) | ✅ | ✅ |
| Cronómetro de show persistente | ✅ | ✅ |
| Notas con marcas de tiempo | ✅ | ✅ |
| TEMAS: lista editable (orden, notas, tema que suena), carga desde .txt / .docx / .doc / .rtf | ✅ | ✅ |
| Layout iPhone (tiras con scroll horizontal) | — | ✅ |
| Ícono 8C (curva EQ) + logo en la barra superior, mismo vector | ✅ | ✅ |
| Versión instalada al lado del logo | ✅ | ✅ |
| Interfaz compacta para celular (tiras, escala sin encimar, barra y riel chicos, paneles con scroll horizontal) | ✅ | ✅ |
| CLR SOLO en MEDIDORES + aviso "● SOLO" en la barra (/-stat/solo) | ✅ | ✅ |
| NOTAS/TEMAS corre las tiras en tablet (encima en celular) | ✅ | ✅ |
| MUTE del MAIN LR manteniendo 2 s (desmutear: un toque) | ✅ | ✅ |
| LINK STEREO de canales (/config/chlink/N-M), par en una sola tira, capas dinámicas | ✅ | ✅ |
| ACERCA DE (⚙ AJUSTES) | ✅ | ✅ |
| PRIVACIDAD Y TÉRMINOS (⚙ AJUSTES), en los cinco idiomas; textos en tools/legal/textos.tsv — Legal.kt / Legal.swift | ✅ | ✅ |
| Capturas automáticas en CI (Robolectric / simulador) adjuntas al Release | ✅ | ✅ |
| Acentos de color por sector (Sector en Ui.kt / Theme.swift) | ✅ | ✅ |
| Cargar escena: links (chlink/buslink) y 48V según la escena, lo que falta en OFF; aviso de 48V | ✅ | ✅ |
| Copia de escenas importadas a Descargas/OnMix + RECUPERAR ESCENAS | ✅ | — (iOS: Archivos → OnMix ya sobrevive a los updates) |
| Reloj SHOW gigante (mantener apretado) | ✅ | ✅ |
| Franja roja + vibración al perder la consola | ✅ | ✅ (vibra solo en iPhone) |
| Candado de pantalla (mantener apretado) | ✅ | ✅ |
| TAP tempo a todos los delays cargados | ✅ | ✅ |
| Marca de clip 3 s en todos los medidores | ✅ | ✅ |
| Detector de acople en el RTA + corte sugerido | ✅ | ✅ |
| LINE CHECK en MEDIDORES | ✅ | ✅ |
| Capa FAVS ⭐️ (hasta 8 tiras) | ✅ | ✅ |
| EFECTOS como rack (Rack.kt / Rack.swift) | ✅ | ✅ |
| Elegir la entrada física del canal (insrc / source) + aviso de entrada repetida | ✅ | ✅ |
| DCA de vuelta en el riel (capa DCA, también en X32) | ✅ | ✅ |
| Aviso de actualización desde GitHub Releases (Android: baja e instala; iOS: avisa y abre la página) | ✅ | ✅ |
| COPIAR / PEGAR seteos (sección, tira entera, envíos al bus; pegar en varios) — Clipboard.kt / Clipboard.swift | ✅ | ✅ |
| RTA con la fuente de la tira abierta (X Air `/-stat/rta/source`; X32 sin cambios) | ✅ | ✅ |
| Fader del MAIN LR protegido: mantener ~0,6 s para moverlo (barrita), sin doble toque a 0 dB | ✅ | ✅ |
| SALA: mapa de riesgo de acople sin conectar nada (RTA por micrófono, pasada normal y +3 dB, ruido rosa del parlante, ✂ CORTAR en MAIN/monitor) — Room.kt + RoomScreen.kt / Room.swift | ✅ | ✅ (solo X Air) |
| MODO DEMO sin consola (elegís XR12 / XR16 / XR18 / X32; nombres genéricos VOZ 1, VOZ 2…; nada sale por la red) — Demo.kt / Demo.swift | ✅ | ✅ |
| Calidad del wifi en la barra (luz verde→rojo según respuesta a /xinfo, 20–300 ms) — WifiView / WifiQualityView | ✅ | ✅ |
| Mantener apretado el nombre de una tira → panel de envíos a buses y FX con faders (StripSends) | ✅ | ✅ |
| SALA: guardar el resultado por lugar y volver a verlo (SALAS GUARDADAS) | ✅ | ✅ |
