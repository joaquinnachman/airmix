import SwiftUI
import UniformTypeIdentifiers

enum Tab: String, CaseIterable {
    case mix = "MEZCLA", fx = "EFECTOS", meters = "MEDIDORES", room = "SALA", scenes = "ESCENAS"
}

struct ContentView: View {
    @ObservedObject private var core = Core.shared
    @Environment(\.horizontalSizeClass) private var hsc
    @Environment(\.verticalSizeClass) private var vsc
    @State private var tab = Tab.mix
    @State private var layerIdx = 0
    @State private var sends = SendTarget.main
    @State private var detail: Strip?
    @State private var section = Section.config
    @State private var showNotes = false
    @State private var showConnect = false
    @State private var confirmReset = false
    @State private var showBigTimer = false
    /// Panel para elegir qué mezcla mueven los faders (SENDS).
    @State private var sendsOpen = false
    @State private var railOffset: CGFloat = 0
    @State private var railContentH: CGFloat = 0
    @State private var railViewH: CGFloat = 0
    @State private var locked = false
    @State private var lockHint: String?
    @State private var lineCheck = false
    @State private var editFavs = false
    @AppStorage("favs") private var favs = ""
    @ObservedObject private var updater = Updater.shared
    @ObservedObject private var stripSends = StripSends.shared
    @ObservedObject private var settings = SettingsPanel.shared
    @State private var confirmDemoExit = false
    @State private var wifiHint = false
    @ObservedObject private var guide = Guide.shared

    /// compact: iPhone angosto (tiras con scroll). small: cualquier pantalla baja (celular en horizontal): interfaz compacta.
    private var compact: Bool { hsc == .compact }
    private var small: Bool { compact || vsc == .compact }

    /// MÚSICO: el monitor elegido (0 = CONTROL TOTAL).
    private var mus: Bool { core.musicianBus > 0 }
    /// En MÚSICO los faders son siempre el envío a su monitor.
    private var eff: SendTarget { mus ? SendTarget(bus: core.musicianBus, fx: 0) : sends }

    private func allLayers() -> [Layer] {
        if mus {
            // MÚSICO: solo canales, AUX y FX RTN (su monitor va fijo a la derecha).
            return buildLayers().filter { $0.kind == .ch || $0.kind == .aux || $0.kind == .rtn }
                .enumerated().map { Layer(id: $0.offset, label: $0.element.label, strips: $0.element.strips) }
        }
        var l = buildLayers()
        l.append(Layer(id: l.count, label: "FAVS", strips: favStrips(favs), fav: true))
        return l
    }

    /// Al cambiar el idioma se rearma toda la pantalla (sin perder la pestaña ni la conexión).
    @ObservedObject private var lang = Lang.shared
    /// Lo mismo con el tema (☾ / ☀ en ESCENAS).
    @ObservedObject private var theme = Theme.shared
    /// Última tira abierta: queda pintada suave con su color al volver a MEZCLA.
    @State private var lastOpen: Strip?

    var body: some View {
        mainBody.id(lang.code + "-skin\(theme.skin)")
    }

    @ViewBuilder private var mainBody: some View {
        let layers = allLayers()
        ZStack(alignment: .top) {
        VStack(spacing: 0) {
            topBar
            HStack(spacing: 0) {
                rail(layers)
                if small {
                    // Celular: no hay lugar para correr las tiras; el panel va encima.
                    ZStack(alignment: .trailing) {
                        content(layers)
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                        if showNotes {
                            NotesPanel { showNotes = false }
                                .frame(width: 350)
                                .padding(6)
                                .transition(.move(edge: .trailing))
                        }
                    }
                } else {
                    // Tablet: el panel ocupa su lugar y las tiras se angostan hacia la izquierda (no quedan tapadas).
                    content(layers)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    if showNotes {
                        NotesPanel { showNotes = false }
                            .frame(width: 420)
                            .padding(8)
                            .transition(.move(edge: .trailing))
                    }
                }
            }
            // Candado: todo deja de responder (menos el candado), pero se sigue viendo.
            .allowsHitTesting(!locked)
        }
            if core.lost {
                Text(L("⚠  SE CORTÓ LA CONEXIÓN CON LA CONSOLA  ·  reconectando…"))
                    .font(bf(small ? 14 : 19)).foregroundColor(.white).lineLimit(1).minimumScaleFactor(0.6)
                    .padding(.horizontal, 12)
                    .frame(maxWidth: .infinity).frame(height: small ? 42 : 54)
                    .background(C.red)
                    // No tapa el reloj, los nombres ni los faders: en tablet va sobre la fila de arriba de MEZCLA; en celular,
                    // sobre las pestañas (entre el logo y el candado). Un toque la saca (arriba sigue diciendo SIN CONEXIÓN).
                    .onTapGesture { if !locked { core.lost = false } }
                    .padding(.top, small ? 0 : 58)
                    .padding(.leading, small ? 134 : 120)
                    .padding(.trailing, small ? 300 : 0)
            }
            // Envíos de una tira (mantener apretado el nombre): panel encima de todo; tocar afuera lo cierra.
            if stripSends.strip != nil {
                StripSendsOverlay(small: small).allowsHitTesting(!locked)
            }
            // ⚙ AJUSTES: panel arriba a la derecha; tocar afuera lo cierra. Con el candado puesto no abre.
            if sendsOpen && !locked && !mus {
                SendsPicker(small: small, current: sends, pick: { t in
                    sends = t
                    tab = .mix
                    detail = nil
                    sendsOpen = false
                }, close: { sendsOpen = false })
            }
            if settings.skins && !locked { SkinOverlay(small: small) }
            if settings.open && !locked {
                SettingsOverlay(small: small, musician: mus, tab: $tab, detail: $detail)
            }
            if showBigTimer {
                BigTimerView(onClose: { showBigTimer = false }, onReset: { confirmReset = true })
                    .allowsHitTesting(!locked)
            }
            if let h = lockHint {
                Text(h).font(bf(15)).foregroundColor(C.text).padding(12)
                    .background(RoundedRectangle(cornerRadius: Skin.r(12)).fill(C.surface2))
                    .padding(.top, small ? 50 : 70)
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2) { if lockHint == h { lockHint = nil } } }
            }
            // Pantalla de inicio: conexión y elegir modo (CONTROL TOTAL / MÚSICO). Siempre al abrir.
            if core.startPage > 0 {
                StartView(small: small).transition(.opacity)
            }
        }
        // Tutorial y novedades: encima de todo; marca las vistas registradas con .tourAnchor.
        .overlayPreferenceValue(TourAnchorKey.self) { anchors in
            GuideOverlay(anchors: anchors, small: small)
        }
        .background(C.bg.ignoresSafeArea())
        .preferredColorScheme(C.scheme)
        .confirmationDialog(L("¿Poner el cronómetro en cero?"), isPresented: $confirmReset, titleVisibility: .visible) {
            Button(L("Reset"), role: .destructive) { ShowTimer.reset() }
        }
        .sheet(isPresented: $editFavs) { FavoritesEditor(favs: $favs) }
        .sheet(isPresented: $settings.about) { AboutView() }
        .background(Color.clear.sheet(isPresented: $settings.legal) { LegalView() })
        .alert(item: Binding(get: { updater.available.map { UpdateItem(r: $0) } }, set: { if $0 == nil { updater.available = nil } })) { it in
            Alert(title: Text(L("Hay una versión nueva de OnMix (\(it.r.version))")),
                  message: Text((it.r.notes.isEmpty ? "" : it.r.notes + "\n\n") + "En iPhone/iPad se baja desde la página del Release."),
                  primaryButton: .default(Text(L("VER"))) { UIApplication.shared.open(it.r.page) },
                  secondaryButton: .cancel(Text(L("Más tarde"))))
        }
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.didBecomeActiveNotification)) { _ in
            DispatchQueue.main.asyncAfter(deadline: .now() + 3) {
                updater.check { !core.connected && !locked }
            }
        }
        .statusBarHidden(true)
        .sheet(isPresented: $showConnect) { ConnectSheet() }
        .confirmationDialog(L("¿Salir del modo demo?"), isPresented: $confirmDemoExit, titleVisibility: .visible) {
            Button(L("Salir del demo")) { core.stopDemo() }
        } message: {
            Text(L("Se vuelve a la consola real (si está en la red)."))
        }
        .alert(wifiHintText, isPresented: $wifiHint) { Button(L("OK"), role: .cancel) {} }
        .onAppear {
            debugSetup()
        }
        .onChange(of: core.layoutVersion) { _ in
            layerIdx = 0
            detail = nil
            sends = .main
            stripSends.strip = nil
        }
        .onChange(of: core.demo) { on in
            if on { tab = .mix }
        }
        .onChange(of: core.musicianBus) { _ in
            tab = .mix
            detail = nil
            layerIdx = 0
            sends = .main
            stripSends.strip = nil
        }
        // Después de elegir CONTROL TOTAL o MÚSICO: novedades o tutorial (si corresponde).
        .onChange(of: core.startPage) { p in
            if p == 0 && !locked {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { guide.afterMode(musician: mus) }
            }
        }
        // El recorrido por MEZCLA arranca en la capa 1, sin detalle ni SENDS ON FADER.
        .onChange(of: guide.mixReset) { _ in
            tab = .mix
            detail = nil
            layerIdx = 0
            if !mus { sends = .main }
            showNotes = false
            showBigTimer = false
            stripSends.strip = nil
        }
        // Primera vez en una pantalla grande: su recorrido corto.
        .onChange(of: tab) { t in
            // ⇄ RUTEO se cierra al cambiar de pestaña (como en Android).
            if t != .scenes { SettingsPanel.shared.routing = false }
            let id: String? = t == .fx ? "fx" : t == .meters ? "meters" : t == .room ? "room" : t == .scenes ? "scenes" : nil
            if let id = id, core.startPage == 0, !locked, guide.pending(id) {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { if tab == t && !locked { guide.screenEntered(id) } }
            }
        }
    }

    private var wifiHintText: String {
        let rtt = core.client.rttMs
        if core.demo { return "Modo demo: no hay consola." }
        if !core.connected || rtt < 0 { return "Sin datos del wifi: no hay conexión con la consola." }
        return "La consola responde en \(Int(rtt)) ms (verde ≤ \(Int(WifiQualityView.goodMs)) ms, rojo ≥ \(Int(WifiQualityView.badMs)) ms o respuestas perdidas)."
    }

    // MARK: barra superior

    private var topBar: some View {
        HStack(spacing: small ? 4 : 10) {
            // Logo D1 (perilla y faders + "mix"), mismo vector que el ícono. Generado por tools/logo/gen.py.
            Image(C.isLight ? "LogoLight" : "Logo")
                .resizable()
                .scaledToFit()
                .frame(height: small ? 20 : 28)
                .accessibilityLabel("OnMix")
            // Versión instalada (sale de CFBundleShortVersionString, así siempre coincide).
            Text(Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "")
                .font(bf(small ? 9 : 11)).foregroundColor(C.dim).padding(.top, small ? 6 : 8)
            Spacer().frame(width: small ? 2 : 18)
            ForEach(Tab.allCases.filter { !mus || $0 == .mix }, id: \.self) { t in
                Pill(text: t.rawValue, active: tab == t, style: .tab, size: small ? 11 : 15, hit: HitShape(up: 6, down: 6)) { tab = t }
                    .frame(minWidth: small ? 46 : 90, maxWidth: small ? 70 : 112).frame(height: small ? 32 : 38)
                    .allowsHitTesting(!locked)
                    .tourAnchor("mix.tabs")
            }
            Spacer(minLength: 0)
            if mus {
                MusicianChip(bus: core.musicianBus, small: small) { core.startPage = 2 }.allowsHitTesting(!locked)
            }
            SoloChip(small: small).allowsHitTesting(!locked)
            ClipChip(small: small).allowsHitTesting(!locked)
            // ⚙ AJUSTES: en celular está abajo del riel; arriba a la derecha va SENDS.
            if !small { gearButton }
            lockButton
                .tourAnchor("mix.derecha")
            // Calidad del wifi: loguito + luz de rojo a verde según el tiempo de respuesta de la consola.
            WifiQualityView(small: small)
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(L("Calidad del wifi"))
                .accessibilityAddTraits(.isButton)
                .onTapGesture { wifiHint = true }
                .allowsHitTesting(!locked)
                .tourAnchor("mix.derecha")
            Button { if core.demo { confirmDemoExit = true } else { core.startPage = core.connected ? 2 : 1 } } label: {
                Text(core.demo ? L("▶ MODO DEMO  ✕") : core.connected ? (small ? "●  \(core.console.model)" : "●  \(core.console.model)  \(core.client.host ?? "")") : L("●  SIN CONEXIÓN"))
                    .font(bf(small ? 11 : 14))
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                    .foregroundColor(core.demo ? C.yellow : core.connected ? C.green : C.red)
                    .padding(.horizontal, small ? 8 : 12)
                    .frame(height: small ? 32 : 38)
                    .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(C.line))
            }
            .buttonStyle(.plain)
            .layoutPriority(1)
            .allowsHitTesting(!locked)
            .tourAnchor("mix.derecha")
            if small && !mus {
                SendsChip(target: sends) { sendsOpen = true }
                    .id("\(sends.bus)-\(sends.fx)")
                    .allowsHitTesting(!locked)
                    .tourAnchor("mix.sends")
            }
        }
        .padding(.horizontal, small ? 8 : 12)
        .frame(height: small ? 42 : 58)
        .background(C.top)
    }

    /// ⚙ AJUSTES: arriba a la derecha en tablet, abajo del riel en celular.
    private var gearButton: some View {
        Button { if !locked { settings.open = true } } label: {
            Icon(kind: .gear, size: small ? 17 : 20, color: C.text)
                .frame(maxWidth: small ? .infinity : 52).frame(height: small ? 30 : 38)
                .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(C.line))
                .contentShape(HitShape(up: small ? 0 : 6, down: 6))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(L("Ajustes"))
        .allowsHitTesting(!locked)
        .tourAnchor("ajustes")
    }

    /// CANDADO: mantener apretado para bloquear / desbloquear. La pantalla sigue prendida y mostrando todo.
    private var lockButton: some View {
        Icon(kind: locked ? .lock : .unlock, size: small ? 17 : 20, color: locked ? C.on(C.accent) : C.text)
            .frame(width: small ? 38 : 52, height: small ? 32 : 38)
            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(locked ? C.accent : Color.clear))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(locked ? C.accent : C.line))
            .contentShape(HitShape(side: 3, up: 6, down: 6))
            .accessibilityElement()
            .accessibilityLabel(L(locked ? "Candado puesto: mantené apretado para desbloquear" : "Candado: mantené apretado para bloquear la pantalla"))
            .accessibilityAddTraits(.isButton)
            .onTapGesture { lockHint = locked ? "Mantené apretado el candado para desbloquear" : "Mantené apretado el candado para bloquear la pantalla" }
            .onLongPressGesture(minimumDuration: 0.6) {
                locked.toggle()
                UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                lockHint = locked ? "Pantalla bloqueada. Mantené el candado para desbloquear." : "Pantalla desbloqueada"
            }
    }

    // MARK: riel izquierdo

    private func rail(_ layers: [Layer]) -> some View {
        VStack(spacing: small ? 4 : 8) {
            TimelineView(.periodic(from: .now, by: 1)) { _ in
                let t = ShowTimer.elapsed()
                VStack(spacing: 0) {
                    if !small { Text(L("SHOW")).font(bf(10)).foregroundColor(C.dim) }
                    Text(ShowTimer.format(t)).font(.system(size: small ? 17 : 22, weight: .bold, design: .monospaced))
                        .foregroundColor(ShowTimer.running ? C.green : (t > 0 ? C.yellow : C.dim))
                    if !small { Text(L("tocá: ▶ / ❚❚")).font(bf(9)).foregroundColor(C.tick) }
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, small ? 3 : 6)
                .background(RoundedRectangle(cornerRadius: Skin.r(12)).fill(C.surface))
            }
            .onTapGesture { ShowTimer.toggle() }
            // Mantener apretado: reloj gigante para mostrarle al dúo (el reset quedó adentro, manteniendo apretado).
            .onLongPressGesture { showBigTimer = true }
            .tourAnchor("mix.reloj")

            ScrollView(showsIndicators: false) {
                VStack(spacing: small ? 2 : 6) {
                    ForEach(layers) { l in
                        // La estrella de emoji es amarilla: sobre el botón prendido (amarillo) no se veía.
                        // FAVS con la estrella dibujada: toma el color del texto (se ve también con el botón prendido).
                        Pill(text: l.fav ? "FAVS" : l.label, active: tab == .mix && layerIdx == l.id, activeColor: l.fav ? C.yellow : Sector.of(l.kind), style: .nav, size: small ? 11 : 14, idleColor: l.fav ? C.yellow : Sector.of(l.kind), trailingIcon: l.fav ? .star : nil) {
                            layerIdx = l.id
                            tab = .mix
                            detail = nil
                        }
                        .frame(height: small ? 24 : 48)
                    }
                }
                .tourAnchor("mix.capas")
                .background(GeometryReader { g in
                    let f = g.frame(in: .named("rail"))
                    Color.clear
                        .onAppear { railOffset = f.minY; railContentH = f.height }
                        .onChange(of: f.minY) { railOffset = $0 }
                        .onChange(of: f.height) { railContentH = $0 }
                })
            }
            .coordinateSpace(name: "rail")
            .background(GeometryReader { g in Color.clear.onAppear { railViewH = g.size.height }.onChange(of: g.size.height) { railViewH = $0 } })
            // Si las capas no entran (X32 en el celular), una flechita con degradé avisa que hay más arriba / abajo.
            .overlay(alignment: .top) { if railOffset < -1 { RailMore(up: true, small: small) } }
            .overlay(alignment: .bottom) { if railContentH + railOffset > railViewH + 8 { RailMore(up: false, small: small) } }

            if small && !mus {
                // Celular: 2 × 2 chiquito (NOTAS · MUTE FX / TAP · ⚙). SENDS está arriba a la derecha, sobre el MAIN.
                HStack(spacing: 3) {
                    Pill(text: "", active: showNotes, style: .outline, size: 14, icon: .notes) {
                        withAnimation(.easeOut(duration: 0.2)) { showNotes.toggle() }
                    }
                    .accessibilityLabel(L("NOTAS"))
                    .frame(width: 26, height: 32)
                    FxMuteButton(small: true).id(core.layoutVersion).frame(height: 32)
                }
                .tourAnchor("mix.herramientas")
                HStack(spacing: 3) {
                    TapButton(small: true).tourAnchor("mix.herramientas")
                    gearButton
                }
            } else {
                Pill(text: small ? "" : "NOTAS", active: showNotes, style: .outline, size: small ? 14 : 14, icon: .notes) {
                    withAnimation(.easeOut(duration: 0.2)) { showNotes.toggle() }
                }
                .accessibilityLabel(L("NOTAS"))
                .frame(height: small ? 32 : 42)
                if small { gearButton }
                if !mus { FxMuteButton().id(core.layoutVersion).frame(height: 74) }
            }
        }
        .padding(small ? 6 : 10)
        .frame(width: small ? 90 : 120)
        .background(C.top)
    }

    // MARK: contenido

    @ViewBuilder
    private func content(_ layers: [Layer]) -> some View {
        switch tab {
        case .mix:
            if let d = detail { detailView(d) } else { mixView(layers) }
        case .fx: RackView()
        case .meters:
            VStack(spacing: 0) {
                HStack {
                    Pill(text: "LINE CHECK", active: lineCheck, activeColor: C.green, style: .outline, size: small ? 12 : 14) { lineCheck.toggle() }
                        .frame(width: small ? 116 : 140, height: small ? 32 : 40)
                        .tourAnchor("meters.lc")
                    if lineCheck {
                        Text(L("Verde = llega señal · gris = no llega nada · borde rojo = clip"))
                            .font(bf(small ? 11 : 14)).foregroundColor(C.dim).lineLimit(1).minimumScaleFactor(0.6)
                            .padding(.leading, 10)
                    }
                    Spacer()
                    Pill(text: "CLR SOLO", style: .outline, size: small ? 12 : 14) { clearSolos() }
                        .frame(width: small ? 100 : 120, height: small ? 32 : 40)
                        .tourAnchor("meters.clr")
                }
                .padding(.horizontal, 16).padding(.top, 6)
                Group { if lineCheck { LineCheckView() } else { AllMetersView() } }.tourAnchor("meters.all")
            }
        case .room: RoomView(small: small)
        case .scenes: ScenesView()
        }
    }

    private func mixView(_ layers: [Layer]) -> some View {
        let layer = layerIdx < layers.count ? layers[layerIdx] : layers.first
        let strips = layer?.strips ?? []
        let sends = eff
        let master: Strip = mus ? Strip(kind: .bus, idx: core.musicianBus) : sends.bus > 0 ? Strip(kind: .bus, idx: sends.bus) : sends.fx > 0 ? Strip(kind: .fxsend, idx: sends.fx) : Strip(kind: .lr)
        // Celular: la fila de arriba solo aparece si dice algo que no está en otro lado
        // (SENDS ON FADER, MÚSICO o elegir FAVS). La capa ya está marcada en el riel; TAP y SENDS están abajo del riel.
        let showHeader = !small || sends != .main || mus || layer?.fav == true
        return VStack(spacing: 0) {
            if showHeader {
            HStack(spacing: 10) {
                if mus {
                    // MÚSICO: el encabezado es su monitor, con el color del bus. Los faders son lo que le llega.
                    BusNameText(bus: core.musicianBus).font(bf(small ? 13 : 20)).lineLimit(1).minimumScaleFactor(0.7)
                    Text(L("lo que te llega")).font(bf(small ? 11 : 15)).foregroundColor(C.on(C.sends)).opacity(0.8).lineLimit(1)
                    Spacer()
                    Button { core.startPage = 2 } label: {
                        Text(L("CAMBIAR MONITOR")).font(bf(small ? 11 : 14)).foregroundColor(C.text).padding(.horizontal, 14).frame(height: small ? 30 : 38)
                            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.surface2))
                    }.buttonStyle(.plain)
                } else if sends != .main {
                    SendTargetName(target: sends, prefix: "SENDS ON FADER  →  ", inkOnColor: true).font(bf(small ? 13 : 20)).lineLimit(1).minimumScaleFactor(0.7)
                    Spacer()
                    sendsMenu(label: "CAMBIAR ▾", dark: true)
                    Button { self.sends = .main } label: {
                        Text(L("SALIR ✕")).font(bf(14)).foregroundColor(C.text).padding(.horizontal, 14).frame(height: 38)
                            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.surface2))
                    }.buttonStyle(.plain)
                } else {
                    let sc = layer?.fav == true ? C.yellow : Sector.of(layer?.kind ?? .ch)
                    RoundedRectangle(cornerRadius: Skin.r(3)).fill(sc).frame(width: 6, height: 26)
                    Text(layer?.label ?? "").font(bf(small ? 14 : 20)).foregroundColor(sc).lineLimit(1)
                    Spacer()
                    if layer?.fav == true {
                        Pill(text: "ELEGIR TIRAS", style: .outline, size: small ? 11 : 14) { editFavs = true }
                            .frame(width: small ? 112 : 150, height: small ? 30 : 38)
                    }
                    if !small {
                        HStack(spacing: 10) {
                            TapButton(small: small).tourAnchor("mix.herramientas")
                            sendsMenu(label: "SENDS: MAIN OUT ▾", dark: false).tourAnchor("mix.sends")
                        }
                    }
                }
            }
            .padding(.horizontal, small ? 10 : 16)
            .frame(height: small ? 34 : 54)
            .background(SendTargetBackground(target: sends))
            .tourAnchor("mix.header")
            }

            HStack(spacing: 4) {
                if compact {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 4) {
                            ForEach(strips, id: \.self) { s in
                                StripView(strip: s, target: sends, compact: true, tour: s == strips.first, open: isOpen(s)) { openDetail($0) }.frame(width: 104)
                            }
                        }
                    }
                } else {
                    if layer?.fav == true && strips.isEmpty {
                        VStack(spacing: 10) {
                            Text(L("Todavía no elegiste favoritos.")).font(bf(small ? 15 : 20)).foregroundColor(C.text)
                            Text(L("Armá tu propia capa con las tiras que más usás (hasta \(maxFavs)): por ejemplo las voces, las pistas y un bus."))
                                .font(bf(small ? 12 : 15)).foregroundColor(C.dim).multilineTextAlignment(.center)
                            Pill(text: "ELEGIR TIRAS", active: true, activeColor: C.yellow, size: 16) { editFavs = true }.frame(width: 220, height: 50)
                        }
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                    // Capas de canales y favoritos: tantas tiras como haya (un par linkeado ocupa un lugar). El resto: 8 lugares fijos.
                    let slots = (layer?.kind == .ch || layer?.fav == true) ? strips.count : 8
                    ForEach(0..<slots, id: \.self) { i in
                        if i < strips.count {
                            StripView(strip: strips[i], target: sends, compact: small, tour: i == 0, open: isOpen(strips[i])) { openDetail($0) }.frame(maxWidth: .infinity)
                        } else {
                            Color.clear.frame(maxWidth: .infinity)
                        }
                    }
                }
                // MÚSICO: su monitor (volumen y mute) a la derecha; sin EQ del monitor.
                StripView(strip: master, target: .main, compact: small, framed: true) { if !mus { openDetail($0) } }
                    .frame(width: compact ? 104 : nil)
                    .frame(maxWidth: compact ? 104 : .infinity)
                    .tourAnchor("mix.main")
                    .padding(.leading, 8)
            }
            .padding(4)
        }
    }

    /// Abre el panel para elegir qué mezcla mueven los faders (antes era un menú, y en el celular no entraban los monitores).
    private func sendsMenu(label: String, dark: Bool) -> some View {
        Button { sendsOpen = true } label: {
            Text(L(label)).font(bf(14)).foregroundColor(C.text).lineLimit(1).minimumScaleFactor(0.6)
                .padding(.horizontal, 14).frame(height: 38)
                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(dark ? C.surface2 : Color.clear))
                .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(dark ? Color.clear : C.line))
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private func isOpen(_ s: Strip) -> Bool { lastOpen.map { $0.kind == s.kind && $0.idx == s.idx } ?? false }

    private func openDetail(_ s: Strip) {
        detail = s
        lastOpen = s
    }

    /// CLR SOLO: apaga todos los solos (vive en MEDIDORES y en el aviso "● SOLO" de arriba).
    private func clearSolos() {
        let n = core.console.isX32 ? 80 : 36
        for i in 1...n { Store.shared.set("/-stat/solosw/\(Fmt.two(i))", .i(0)) }
        Store.shared.set("/-stat/solo", .i(0))
    }

    /// Solo para las capturas automáticas de CI: argumento de lanzamiento -debugScreen (mezcla / notas / link / config).
    private func debugSetup() {
        guard var screen = UserDefaults.standard.string(forKey: "debugScreen") else { return }
        // "claro-…": la misma captura en el tema claro.
        let light = screen.hasPrefix("claro-")
        if light { screen = String(screen.dropFirst(6)) }
        // "vintage-…", "brindis-…" y "neon-…": la misma captura con ese skin.
        var skin = light ? Skin.light : Skin.graphite
        for (pre, k) in [("vintage-", Skin.vintage), ("brindis-", Skin.toast), ("neon-", Skin.neon)] where screen.hasPrefix(pre) {
            skin = k
            screen = String(screen.dropFirst(pre.count))
        }
        Theme.shared.set(skin)
        if light || screen == "abierto" { lastOpen = Strip(kind: .ch, idx: 3) }
        // Las capturas van en castellano salvo la de inglés y las "en-…" / "de-…" (inglés y alemán, los textos más largos).
        var code = "es"
        if screen == "ingles" { code = "en" }
        for (pre, c) in [("en-", "en"), ("de-", "de")] where screen.hasPrefix(pre) {
            code = c
            screen = String(screen.dropFirst(pre.count))
        }
        Lang.shared.set(code)
        let names = ["VOZ 1", "VOZ 2", "GUITARRA", "BAJO", "TECLADO L", "TECLADO R", "PISTA L", "PISTA R"]
        for i in 1...8 {
            Store.shared.incoming("/ch/\(Fmt.two(i))/config/name", .s(names[i - 1]))
            Store.shared.incoming("/ch/\(Fmt.two(i))/config/color", .i(Int32(i % 7 + 1)))
            Store.shared.incoming("/ch/\(Fmt.two(i))/mix/fader", .f(0.55 + Float(i) * 0.03))
            Store.shared.incoming("/ch/\(Fmt.two(i))/mix/on", .i(1))
        }
        Store.shared.incoming("/lr/mix/fader", .f(0.75))
        Store.shared.incoming("/lr/mix/on", .i(1))
        // Las capturas de siempre van sin la pantalla de inicio, ni tutorial ni novedades (tienen sus propias capturas).
        Guide.shared.markAllSeen()
        core.startPage = 0
        switch screen {
        case "inicio-repetida":
            // Última consola usada también encontrada (el caso del arreglo de 0.6.1), y la misma IP escrita distinto.
            UserDefaults.standard.set("192.168.1.1", forKey: "ip")
            core.discovered = [MixerInfo(ip: "192.168.1.1", port: 10024, name: "XR12-2F-41-8C", model: "XR12", firmware: "1.17"),
                               MixerInfo(ip: " 192.168.1.1:10024", port: 10024, name: "XR12-2F-41-8C", model: "XR12", firmware: "1.17"),
                               MixerInfo(ip: "192.168.1.20", port: 10024, name: "XR18-7A-03-D1", model: "XR18", firmware: "1.17")]
            core.startPage = 1
        case "inicio-ultima":
            UserDefaults.standard.set("192.168.1.1", forKey: "ip")
            core.discovered = []
            core.startPage = 1
        case "escenas": tab = .scenes
        // 0.6.6: ⚙ AJUSTES abierto (SettingsPanel lo abre solo con este debugScreen).
        case "ajustes", "legal": tab = .mix
        // 0.7.0: RUTEO (XR12 y XR18 de demo), demo de X32, capa DCA y CONFIG del MAIN.
        case "ruteo": tab = .scenes
        case "ruteo-xr18":
            core.startDemo("XR18")
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { tab = .scenes }
        case "demo-x32": core.startDemo("X32")
        case "dca": layerIdx = max(0, buildLayers().firstIndex { $0.strips.first?.kind == .dca } ?? 0)
        case "eq": section = .eq; detail = Strip(kind: .ch, idx: 3)
        case "main-config": section = .config; detail = Strip(kind: .lr)
        // 0.6.4: compresor del MAIN (que no se corte a la derecha) y escala dBFS de los medidores.
        case "main-dyn": section = .dyn; detail = Strip(kind: .lr)
        // 0.7.0: la app en inglés (MEZCLA).
        case "ingles": Lang.shared.set("en")
        case "tutorial": DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { guide.startMix() }
        case "tutorial-paso", "tutorial-main":
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { guide.debugTour(step: screen == "tutorial-paso" ? 2 : 3) }
        case "novedades": DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { guide.showNews() }
        case "inicio":
            UserDefaults.standard.set("192.168.1.1", forKey: "ip")
            core.discovered = [MixerInfo(ip: "192.168.1.20", port: 10024, name: "XR18-7A-03-D1", model: "XR18", firmware: "1.17")]
            core.startPage = 1
        case "modo", "musico":
            Store.shared.incoming("/bus/1/config/name", .s("MON 1"))
            Store.shared.incoming("/bus/2/config/name", .s("MON 2"))
            Store.shared.incoming("/bus/1/config/color", .i(4))
            Store.shared.incoming("/bus/2/config/color", .i(3))
            UserDefaults.standard.set(1, forKey: "musicianBus")
            if screen == "modo" { core.startPage = 2 } else { core.musicianBus = 1 }
        case "sends-bus":
            // 0.6.2: la tira de la derecha (BUS 1) con el recuadro del color del bus.
            Store.shared.incoming("/bus/1/config/name", .s("MON 1"))
            Store.shared.incoming("/bus/1/config/color", .i(4))
            sends = SendTarget(bus: 1, fx: 0)
        case "detalle-main": detail = Strip(kind: .lr)
        case "notas": showNotes = true
        case "link": Store.shared.incoming(chLinkAddr(7), .i(1))
        case "config": detail = Strip(kind: .ch, idx: 1)
        case "favoritos":
            favs = "CH:1;CH:2;CH:7;CH:8;BUS:1"
            layerIdx = buildLayers().count
        case "linecheck":
            let now = Date().timeIntervalSince1970 + 3600
            for i in [0, 1, 2, 6, 7] { Clip.signalAt[i] = now }
            Clip.at[2] = now
            tab = .meters
            lineCheck = true
        case "medidores": tab = .meters; lineCheck = false
        case "reloj": showBigTimer = true
        case "efectos":
            for (n, t) in [0, 10, 13, 21].enumerated() { Store.shared.incoming("/fx/\(n + 1)/type", .i(Int32(t))) }
            for n in 1...4 { for k in 1...12 { Store.shared.incoming("/fx/\(n)/par/\(Fmt.two(k))", .f(Float(k * 7 % 10) / 10)) } }
            tab = .fx
        case "sala":
            Room.shared.demo()
            tab = .room
        case "corte":
            core.lost = true
            locked = true
        case "demo":
            core.startDemo()
        // 0.7.1: elegir qué mezcla mueven los faders (XR12 y X32, que tiene 16 buses).
        case "sends-menu", "sends-menu-x32":
            core.startDemo(screen == "sends-menu" ? "XR12" : "X32")
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { sendsOpen = true }
        case "envios":
            core.startDemo()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { stripSends.strip = Strip(kind: .ch, idx: 1) }
        // 0.6.6: el panel de envíos después de tocar › (pasa al CH 02 en el mismo lugar).
        case "envios-siguiente":
            core.startDemo()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { stripSends.strip = StripSends.neighbor(Strip(kind: .ch, idx: 1), 1) }
        default: break
        }
    }

    private func detailView(_ s: Strip) -> some View {
        // MÚSICO: del canal, solo GATE, COMPRESOR y EQ (sin CONFIG ni envíos a otros monitores).
        let all = sectionsFor(s)
        let filtered = all.filter { $0 == .gate || $0 == .dyn || $0 == .eq }
        let secs = mus ? (filtered.isEmpty ? [Section.eq] : filtered) : all
        let sec = secs.contains(section) ? section : secs[0]
        return VStack(spacing: 0) {
            // Celular: todo más angosto para que entren las pestañas, 📋 y las flechas sin desplazar.
            HStack(spacing: small ? 3 : 6) {
                Pill(text: "‹  VOLVER", style: .outline, size: small ? 11 : 15) { detail = nil }.frame(width: small ? 72 : 110, height: small ? 34 : 40)
                DetailTitle(strip: s).frame(maxWidth: small ? .infinity : 230, alignment: .leading).padding(.leading, small ? 4 : 8)
                ForEach(secs, id: \.self) { x in
                    SectionTab(strip: s, section: x, active: x == sec) { section = x }.frame(width: small ? 56 : 96, height: small ? 34 : 40)
                }
                if !small { Spacer(minLength: 0) }
                if mus {
                    Text(L("⚠ cambia también lo que suena en la sala")).font(bf(small ? 11 : 13)).foregroundColor(C.yellow).lineLimit(2).minimumScaleFactor(0.7).padding(.leading, small ? 4 : 12)
                } else {
                    ClipMenu(strip: s, section: sec, small: small).padding(.leading, small ? 0 : 12)
                }
                Pill(text: "‹", style: .outline, size: 20) { step(s, -1) }.accessibilityLabel(L("Canal anterior")).frame(width: small ? 42 : 50, height: small ? 40 : 44).padding(.leading, small ? 0 : 6)
                Pill(text: "›", style: .outline, size: 20) { step(s, 1) }.accessibilityLabel(L("Canal siguiente")).frame(width: small ? 42 : 50, height: small ? 40 : 44)
            }
            .padding(.horizontal, small ? 6 : 10)
            .frame(height: small ? 44 : 56)
            .background(C.panel)

            HStack(spacing: 4) {
                StripView(strip: s, target: eff, compact: small, framed: s.kind == .lr, open: true) { _ in }.frame(width: small ? 96 : 130)
                DetailPanel(strip: s, section: sec)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(RoundedRectangle(cornerRadius: Skin.r(14)).fill(C.panel))
                    .id("\(s.prefix)-\(sec.rawValue)")
            }
            .padding(4)
        }
    }

    private func step(_ s: Strip, _ dir: Int) {
        let list = stripsOfKind(s.kind)
        guard let i = list.firstIndex(of: Strip(kind: s.kind, idx: s.idx)), !list.isEmpty else { return }
        openDetail(list[(i + dir + list.count) % list.count])
    }
}

/// Fondo oscuro + panel de envíos de la tira; tocar afuera lo cierra.
struct StripSendsOverlay: View {
    let small: Bool
    @ObservedObject private var sends = StripSends.shared
    var body: some View {
        ZStack {
            Color.black.opacity(0.43).ignoresSafeArea()
                .onTapGesture { sends.strip = nil }
            if let s = sends.strip {
                StripSendsPanel(strip: s, small: small)
                    .frame(width: min(CGFloat(StripSends.targets(s).count) * (small ? 66 : 82) + 24, UIScreen.main.bounds.width - 32))
                    .frame(height: small ? 270 : 380)
                    .id(s)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

/// Aviso de solo prendido: aparece solo si la consola dice que hay algún solo; tocarlo los apaga todos.
struct SoloChip: View {
    let small: Bool
    @ObservedObject var p = Store.shared.param("/-stat/solo")
    var body: some View {
        if (p.int ?? 0) != 0 {
            Pill(text: "● SOLO", active: true, activeColor: C.solo, size: small ? 11 : 14) {
                let n = Core.shared.console.isX32 ? 80 : 36
                for i in 1...n { Store.shared.set("/-stat/solosw/\(Fmt.two(i))", .i(0)) }
                Store.shared.set("/-stat/solo", .i(0))
            }
            .frame(width: small ? 70 : 96, height: small ? 32 : 38)
        }
    }
}

/// "1-JUANCITO" (número de bus + nombre de la consola) o "FX1 · Hall Reverb" (efecto cargado).
struct SendTargetName: View {
    let target: SendTarget
    var prefix = ""
    var inkOnColor = false
    /// FX en dos renglones: "FX1" / "Hall Reverb".
    var twoLines = false
    @ObservedObject var name: Param
    @ObservedObject var color: Param
    init(target: SendTarget, prefix: String = "", inkOnColor: Bool = false, twoLines: Bool = false) {
        self.target = target
        self.prefix = prefix
        self.inkOnColor = inkOnColor
        self.twoLines = twoLines
        if target.fx > 0 {
            _name = ObservedObject(wrappedValue: Store.shared.param("/fx/\(target.fx)/type"))
        } else {
            _name = ObservedObject(wrappedValue: target.nameAddr.map { Store.shared.param($0) } ?? Param("-"))
        }
        _color = ObservedObject(wrappedValue: target.bus > 0 ? Store.shared.param(Strip(kind: .bus, idx: target.bus).colorAddr) : Param("-"))
    }
    var body: some View {
        let t = target.fx > 0 ? Fx.label(target.fx, name.int) : target.display(name.value?.stringValue ?? "")
        if twoLines && target.fx > 0 {
            Text("FX\(target.fx)\n" + (name.int.map { Fx.typeName(target.fx, $0) } ?? "—"))
        } else if inkOnColor {
            Text(prefix + t).foregroundColor(target.bus > 0 ? BusColor.ink(color.int ?? 0) : C.on(C.accent))
        } else {
            Text(prefix + t)
        }
    }
}

/// Fondo del encabezado: color del bus en "sends on fader", naranja para FX, panel normal en MAIN.
struct SendTargetBackground: View {
    let target: SendTarget
    @ObservedObject var color: Param
    init(target: SendTarget) {
        self.target = target
        _color = ObservedObject(wrappedValue: target.bus > 0 ? Store.shared.param(Strip(kind: .bus, idx: target.bus).colorAddr) : Param("-"))
    }
    var body: some View {
        if target.bus > 0 { BusColor.fill(color.int ?? 0) } else if target.fx > 0 { C.accent } else { C.panel }
    }
}

struct DetailTitle: View {
    let strip: Strip
    @Environment(\.verticalSizeClass) private var vsc
    @ObservedObject var name: Param
    init(strip: Strip) {
        self.strip = strip
        _name = ObservedObject(wrappedValue: Store.shared.param(strip.nameAddr))
    }
    var body: some View {
        let n = name.value?.stringValue ?? ""
        Text(n.isEmpty ? strip.title : "\(strip.title)  ·  \(n)").font(bf(vsc == .compact ? 14 : 20)).foregroundColor(C.text).lineLimit(1).minimumScaleFactor(0.65)
    }
}

struct SectionTab: View {
    let section: Section
    let active: Bool
    let action: () -> Void
    @ObservedObject var on: Param
    let hasOn: Bool
    @Environment(\.verticalSizeClass) private var vsc

    init(strip: Strip, section: Section, active: Bool, action: @escaping () -> Void) {
        self.section = section
        self.active = active
        self.action = action
        let addr: String?
        switch section {
        case .gate: addr = "\(strip.prefix)/gate/on"
        case .dyn: addr = "\(strip.prefix)/dyn/on"
        case .eq: addr = "\(strip.prefix)/eq/on"
        default: addr = nil
        }
        hasOn = addr != nil
        _on = ObservedObject(wrappedValue: addr.map { Store.shared.param($0) } ?? Param("-"))
    }

    var body: some View {
        let lit = hasOn && (on.int ?? 0) != 0
        Pill(text: (lit ? "● " : "") + section.rawValue, active: active, style: .tab, size: vsc == .compact ? 11 : 15, action: action)
    }
}

/// MUTE FX: mutea todos los efectos y restaura los que estaban abiertos.
struct FxMuteButton: View {
    var small = false
    @StateObject private var group = ParamGroup(FxMute.targets())
    var body: some View {
        let all = group.params.allSatisfy { ($0.int ?? 1) == 0 }
        Pill(text: all ? (small ? "FX OFF" : "FX\nMUTEADOS") : (small ? "MUTE FX" : "MUTE\nFX"), active: all, activeColor: C.mute, style: .mute, size: small ? 11 : 16) {
            FxMute.toggle()
        }
    }
}

// MARK: notas

struct NotesPanel: View {
    let close: () -> Void
    @AppStorage("notes") private var notes = ""
    @AppStorage("notesTab") private var tab = 0
    @State private var confirmClear = false
    /// Celular: botones más angostos (si no, el panel se ensanchaba más que la pantalla).
    @Environment(\.verticalSizeClass) private var vsc

    var body: some View {
        let small = vsc == .compact
        VStack(spacing: 8) {
            HStack(spacing: small ? 4 : 6) {
                Pill(text: "NOTAS", active: tab == 0, style: .tab, size: small ? 12 : 15) { tab = 0 }.frame(width: small ? 62 : 80, height: 38)
                Pill(text: "TEMAS", active: tab == 1, style: .tab, size: small ? 12 : 15) { tab = 1 }.frame(width: small ? 62 : 80, height: 38)
                Spacer(minLength: 0)
                if tab == 0 {
                    Pill(text: "+ MARCA", size: small ? 12 : 13) { mark() }.frame(width: small ? 70 : 82, height: 38)
                    Pill(text: "BORRAR", style: .outline, size: 12) { confirmClear = true }.frame(width: small ? 62 : 70, height: 38)
                }
                Pill(text: "✕", style: .outline, size: 15, action: close).frame(width: small ? 34 : 40, height: 38)
            }
            if tab == 0 {
                TextEditor(text: $notes)
                    .font(.system(size: 17))
                    .foregroundColor(C.text)
                    .scrollContentBackground(.hidden)
                    .padding(8)
                    .background(RoundedRectangle(cornerRadius: Skin.r(12)).fill(C.bg))
            } else {
                SongsView()
            }
        }
        .padding(14)
        // La sombra va solo en el panel (puesta afuera, también la tomaban los botones y el cuadro de texto).
        .background(RoundedRectangle(cornerRadius: Skin.r(16)).fill(C.surface).shadow(color: .black.opacity(C.isLight ? 0.25 : 0.5), radius: 12))
        .overlay(RoundedRectangle(cornerRadius: Skin.r(16)).stroke(C.line))
        .confirmationDialog(L("¿Borrar todas las notas?"), isPresented: $confirmClear, titleVisibility: .visible) {
            Button(L("Borrar"), role: .destructive) { notes = "" }
        }
    }

    /// Agrega "[12:34] " con el tiempo del show (o la hora si el cronómetro está en cero).
    private func mark() {
        let t = ShowTimer.elapsed()
        let stamp: String
        if t > 0 {
            stamp = ShowTimer.format(t)
        } else {
            let f = DateFormatter()
            f.dateFormat = "HH:mm"
            stamp = f.string(from: Date())
        }
        if !notes.isEmpty && !notes.hasSuffix("\n") { notes += "\n" }
        notes += "[\(stamp)] "
    }
}

/// Pestaña TEMAS: lista de temas editable, cargable desde .txt / .docx / .doc / .rtf.
struct SongsView: View {
    @ObservedObject private var list = Setlist.shared
    @State private var importing = false
    @State private var editing: Int?        // índice a editar; -1 = nuevo
    @State private var editTitle = ""
    @State private var editNote = ""
    @State private var pending: [Song] = []
    @State private var pendingName = ""
    @State private var confirmReplace = false
    @State private var confirmEmpty = false
    @State private var error = ""

    private static let types: [UTType] = [
        .plainText, .rtf, UTType("org.openxmlformats.wordprocessingml.document") ?? .data,
        UTType("com.microsoft.word.doc") ?? .data, .data
    ]

    var body: some View {
        VStack(spacing: 6) {
            HStack(spacing: 6) {
                Pill(text: "CARGAR ARCHIVO…", size: 13) { importing = true }.frame(height: 40)
                Pill(text: "+ TEMA", size: 13) { startEdit(-1) }.frame(height: 40)
                Pill(text: "VACIAR", style: .outline, size: 12) { if !list.songs.isEmpty { confirmEmpty = true } }.frame(width: 76, height: 40)
            }
            Text(info).font(bf(11)).foregroundColor(error.isEmpty ? C.dim : C.red).lineLimit(2)
                .frame(maxWidth: .infinity, alignment: .leading)
            ScrollView {
                VStack(spacing: 6) {
                    ForEach(Array(list.songs.enumerated()), id: \.element.id) { i, s in
                        row(i, s)
                    }
                }
            }
            HStack(spacing: 6) {
                Pill(text: "◀  ANTERIOR", style: .outline, size: 14) { list.step(-1) }.frame(height: 46)
                Pill(text: "SIGUIENTE  ▶", active: true, size: 14) { list.step(1) }.frame(height: 46)
            }
        }
        .fileImporter(isPresented: $importing, allowedContentTypes: SongsView.types) { result in
            guard case .success(let url) = result else { return }
            let ok = url.startAccessingSecurityScopedResource()
            defer { if ok { url.stopAccessingSecurityScopedResource() } }
            guard let data = try? Data(contentsOf: url) else { error = "No se pudo leer el archivo."; return }
            let songs = DocText.extract(data).map { Setlist.parse($0) } ?? []
            if songs.isEmpty { error = "No encontré temas en ese archivo. Probá con un .txt o .docx, un tema por línea."; return }
            error = ""
            pending = songs
            pendingName = url.lastPathComponent
            if list.songs.isEmpty { applyPending() } else { confirmReplace = true }
        }
        .confirmationDialog(L("¿Reemplazar la lista actual (\(list.songs.count) temas) por los \(pending.count) de \"\(pendingName)\"?"),
                            isPresented: $confirmReplace, titleVisibility: .visible) {
            Button(L("Reemplazar"), role: .destructive) { applyPending() }
        }
        .confirmationDialog(L("¿Vaciar la lista de temas?"), isPresented: $confirmEmpty, titleVisibility: .visible) {
            Button(L("Vaciar"), role: .destructive) {
                list.songs = []
                list.current = -1
                list.source = ""
                list.save()
            }
        }
        .alert(editing == -1 ? "Agregar tema" : "Editar tema", isPresented: Binding(get: { editing != nil }, set: { if !$0 { editing = nil } })) {
            TextField(L("Tema"), text: $editTitle)
            TextField(L("Nota (tono, quién arranca, cambios…)"), text: $editNote)
            Button(L("Guardar")) { saveEdit() }
            Button(L("Cancelar"), role: .cancel) { editing = nil }
        }
    }

    private var info: String {
        if !error.isEmpty { return error }
        let n = list.songs.count
        if n == 0 { return "Sin temas. Cargá un .txt / .doc / .docx (un tema por línea) o agregalos a mano." }
        return list.source.isEmpty ? "\(n) temas" : "\(n) temas · \(list.source)"
    }

    private func row(_ i: Int, _ s: Song) -> some View {
        let cur = i == list.current
        return HStack(spacing: 4) {
            Text("\(i + 1)").font(bf(15)).foregroundColor(cur ? C.accent : C.dim).frame(width: 28)
            VStack(alignment: .leading, spacing: 2) {
                Text(s.title).font(bf(16)).foregroundColor(C.text).lineLimit(2)
                if !s.note.isEmpty {
                    Text(s.note).font(.system(size: 13, weight: .medium)).foregroundColor(C.dim).lineLimit(3)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .contentShape(Rectangle())
            .onTapGesture {
                list.current = cur ? -1 : i
                list.save()
            }
            Pill(text: "▲", style: .small, size: 14) { list.move(i, -1) }.accessibilityLabel(L("Subir")).frame(width: 38, height: 44)
            Pill(text: "▼", style: .small, size: 14) { list.move(i, 1) }.accessibilityLabel(L("Bajar")).frame(width: 38, height: 44)
            Pill(text: "", style: .small, size: 14, icon: .notes) { startEdit(i) }.accessibilityLabel(L("Editar")).frame(width: 38, height: 44)
            Pill(text: "✕", style: .small, size: 14) { list.remove(i) }.accessibilityLabel(L("Borrar")).frame(width: 38, height: 44)
        }
        .padding(.vertical, 4)
        .padding(.leading, 6)
        .padding(.trailing, 4)
        .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(cur ? C.surface2 : C.bg))
        .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(cur ? C.accent : Color.clear))
    }

    private func startEdit(_ i: Int) {
        if i >= 0 && i < list.songs.count {
            editTitle = list.songs[i].title
            editNote = list.songs[i].note
        } else {
            editTitle = ""
            editNote = ""
        }
        editing = i
    }

    private func saveEdit() {
        let t = editTitle.trimmingCharacters(in: .whitespaces)
        defer { editing = nil }
        guard !t.isEmpty, let i = editing else { return }
        let n = editNote.trimmingCharacters(in: .whitespaces)
        if i >= 0 && i < list.songs.count {
            list.songs[i].title = t
            list.songs[i].note = n
        } else {
            list.songs.append(Song(title: t, note: n))
        }
        list.save()
    }

    private func applyPending() {
        list.songs = pending
        list.current = -1
        list.source = pendingName
        list.save()
    }
}

// MARK: conexión

struct ConnectSheet: View {
    @ObservedObject private var core = Core.shared
    @Environment(\.dismiss) private var dismiss
    @State private var ip = UserDefaults.standard.string(forKey: "ip") ?? "192.168.1.1"
    @State private var error = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(L("Conectar a la consola")).font(bf(22)).foregroundColor(C.text)
            Text(L("Consolas encontradas en la red:")).font(bf(14)).foregroundColor(C.dim)
            if core.discovered.isEmpty {
                Text(L("Buscando…")).font(bf(15)).foregroundColor(C.dim)
            }
            ForEach(core.discovered) { d in
                Pill(text: "\(d.model)  ·  \(d.name)  ·  \(d.ip)", size: 16) {
                    UserDefaults.standard.set(d.model, forKey: "model")
                    core.applyModel(d.model)
                    _ = core.connect(ip: d.ip, port: d.port)
                    dismiss()
                }
                .frame(height: 50)
            }
            Text(L("O escribí la IP (XR12 / XR16 / XR18 / X32):")).font(bf(14)).foregroundColor(C.dim)
            TextField("192.168.1.1", text: $ip)
                .keyboardType(.numbersAndPunctuation)
                .font(bf(18))
                .foregroundColor(C.text)
                .padding(12)
                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.bg))
            if !error.isEmpty { Text(error).foregroundColor(C.red).font(bf(14)) }
            HStack {
                Pill(text: "BUSCAR DE NUEVO", style: .outline, size: 15) { core.discovered.removeAll(); core.client.discover() }.frame(width: 180, height: 46)
                Spacer()
                Pill(text: "Cancelar", style: .outline, size: 15) { dismiss() }.frame(width: 120, height: 46)
                Pill(text: "Conectar", active: true, size: 15) {
                    if core.connect(ip: ip, port: 0) { dismiss() } else { error = "IP inválida" }
                }
                .frame(width: 130, height: 46)
            }
            Spacer()
        }
        .padding(24)
        .background(C.panel.ignoresSafeArea())
        .preferredColorScheme(C.scheme)
        .onAppear { core.client.discover() }
    }
}

// MARK: escenas

struct ScnDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.data, .plainText] }
    var text: String
    init(text: String) { self.text = text }
    init(configuration: ReadConfiguration) throws {
        let d = configuration.file.regularFileContents ?? Data()
        text = String(data: d, encoding: .isoLatin1) ?? ""
    }
    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: text.data(using: .isoLatin1, allowLossyConversion: true) ?? Data())
    }
}

struct ScenesView: View {
    @ObservedObject private var scenes = Scenes.shared
    @ObservedObject private var core = Core.shared
    @State private var confirmDemo = false
    @State private var name: String = { let f = DateFormatter(); f.dateFormat = "dd-MM"; return f.string(from: Date()) }()
    @State private var notes = ""
    @State private var importing = false
    @State private var exporting = false
    @State private var exportDoc = ScnDocument(text: "")
    @State private var exportName = "escena"
    @State private var pending: Scenes.SceneFile?
    @State private var confirmLoad = false
    @State private var toDelete: URL?
    /// ⇄ RUTEO abierto (se abre desde ⚙ AJUSTES; las capturas de CI lo abren con debugScreen "ruteo…").
    @ObservedObject private var panel = SettingsPanel.shared

    private var phantomWarning: String {
        guard let p = pending else { return "" }
        let ph = Scenes.phantomOn(p)
        return ph.isEmpty ? "\n\n48V: apagado en todas las entradas."
            : "\n\n⚠ ESTA ESCENA PRENDE 48V EN: entrada \(ph.map(String.init).joined(separator: ", ")). El resto queda apagado."
    }

    private func files() -> [URL] {
        _ = scenes.libraryVersion
        let dir = Scenes.libraryURL()
        let list = (try? FileManager.default.contentsOfDirectory(at: dir, includingPropertiesForKeys: [.contentModificationDateKey])) ?? []
        return list.filter { $0.pathExtension.lowercased() == "scn" }.sorted { a, b in
            let da = (try? a.resourceValues(forKeys: [.contentModificationDateKey]).contentModificationDate) ?? .distantPast
            let db = (try? b.resourceValues(forKeys: [.contentModificationDateKey]).contentModificationDate) ?? .distantPast
            return da > db
        }
    }

    var body: some View {
        if panel.routing { RoutingView { panel.routing = false } } else { scenesBody }
    }

    @Environment(\.verticalSizeClass) private var vsc

    private var scenesBody: some View {
        HStack(alignment: .top, spacing: 14) {
            // Celular: la columna de la izquierda se desplaza (si no, el estado queda fuera de la pantalla).
            ScrollView(.vertical, showsIndicators: false) {
            VStack(spacing: 14) {
                Card(title: "GUARDAR LA MEZCLA ACTUAL") {
                    TextField(L("Nombre de la escena"), text: $name)
                        .font(bf(17)).foregroundColor(C.text).padding(12)
                        .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.bg))
                    TextField(L("Nota (opcional): lugar, fecha…"), text: $notes)
                        .font(bf(15)).foregroundColor(C.text).padding(12)
                        .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.bg))
                    Pill(text: "LEER CONSOLA Y GUARDAR", active: true, size: 16) { scenes.save(name: name, notes: notes) }
                        .frame(height: 52)
                    Text(L("Se guarda en el dispositivo, sin internet: app Archivos → En mi iPad/iPhone → OnMix → Escenas. EXPORTAR la copia a otra carpeta. Se abre en X-Air Edit / X32-Edit."))
                        .font(bf(12)).foregroundColor(C.dim)
                }
                .tourAnchor("scenes.save")
                Card(title: "ESTADO") {
                    Text(L(scenes.status)).font(bf(15)).foregroundColor(C.text)
                }
                // ACERCA DE, RUTEO, idioma, tema y tutorial pasaron a ⚙ AJUSTES (arriba a la derecha): acá queda guardar, cargar y abrir.
                Spacer(minLength: 0)
            }
            .frame(minHeight: vsc == .compact ? 0 : 560)
            }
            .frame(maxWidth: .infinity)

            Card(title: "ESCENAS EN EL DISPOSITIVO") {
                HStack {
                    Spacer()
                    Pill(text: "ABRIR .scn…", style: .outline, size: 14) { importing = true }.frame(width: vsc == .compact ? 110 : 140, height: 40)
                }
                ScrollView {
                    VStack(spacing: 8) {
                        let list = files()
                        if list.isEmpty {
                            Text(L("Todavía no hay escenas guardadas.")).font(bf(15)).foregroundColor(C.dim)
                        }
                        ForEach(list, id: \.self) { url in
                            HStack(spacing: 8) {
                                Text(url.deletingPathExtension().lastPathComponent).font(bf(16)).foregroundColor(C.text).lineLimit(1)
                                Spacer()
                                Pill(text: "CARGAR", active: true, activeColor: C.sends, size: 14) {
                                    let text = (try? Data(contentsOf: url)).flatMap { String(data: $0, encoding: .isoLatin1) } ?? ""
                                    pending = Scenes.parse(text, fallbackName: url.deletingPathExtension().lastPathComponent)
                                    confirmLoad = true
                                }.frame(width: 92, height: 38)
                                Pill(text: "EXPORTAR", style: .outline, size: 12) {
                                    let text = (try? Data(contentsOf: url)).flatMap { String(data: $0, encoding: .isoLatin1) } ?? ""
                                    exportDoc = ScnDocument(text: text)
                                    exportName = url.deletingPathExtension().lastPathComponent
                                    exporting = true
                                }.frame(width: 86, height: 38)
                                Pill(text: "✕", style: .outline, size: 14) { toDelete = url }.frame(width: 40, height: 38)
                            }
                            .padding(.horizontal, 12)
                            .frame(height: 54)
                            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.surface2))
                        }
                    }
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .tourAnchor("scenes.list")
        }
        .padding(14)
        .background(C.bg)
        .fileImporter(isPresented: $importing, allowedContentTypes: [.item]) { result in
            guard case .success(let url) = result else { return }
            let ok = url.startAccessingSecurityScopedResource()
            defer { if ok { url.stopAccessingSecurityScopedResource() } }
            guard let data = try? Data(contentsOf: url), let text = String(data: data, encoding: .isoLatin1) else { return }
            let scene = Scenes.parse(text, fallbackName: url.deletingPathExtension().lastPathComponent)
            guard !scene.lines.isEmpty else { scenes.status = "Ese archivo no parece una escena .scn"; return }
            try? data.write(to: Scenes.libraryURL().appendingPathComponent(Scenes.safeName(scene.name) + ".scn"))
            scenes.libraryVersion += 1
            pending = scene
            confirmLoad = true
        }
        .fileExporter(isPresented: $exporting, document: exportDoc, contentType: .data, defaultFilename: exportName + ".scn") { _ in }
        .onChange(of: scenes.exportText) { t in
            if let t = t {
                exportDoc = ScnDocument(text: t)
                exportName = scenes.exportName
                exporting = true
                scenes.exportText = nil
            }
        }
        .confirmationDialog(
            "Cargar \"\(pending?.name ?? "")\"",
            isPresented: $confirmLoad,
            titleVisibility: .visible
        ) {
            Button(L("Cargar en la consola")) { if let p = pending { scenes.load(p) } }
        } message: {
            Text(L("Esto reemplaza la mezcla actual (\(pending?.lines.count ?? 0) bloques). Los links stereo y el 48V quedan como dice la escena; lo que no trae, apagado.\(phantomWarning)\n\nAntes se verifica el formato con la consola; lo que no se pueda verificar queda como está."))
        }
        .confirmationDialog("¿Borrar \(toDelete?.lastPathComponent ?? "")?", isPresented: Binding(get: { toDelete != nil }, set: { if !$0 { toDelete = nil } }), titleVisibility: .visible) {
            Button(L("Borrar"), role: .destructive) {
                if let u = toDelete { try? FileManager.default.removeItem(at: u) }
                toDelete = nil
                scenes.libraryVersion += 1
            }
        }
    }
}

struct UpdateItem: Identifiable {
    let r: Updater.Release
    var id: Int { r.build }
}

/// ⚙ AJUSTES → PRIVACIDAD Y TÉRMINOS (texto aprobado por Joaquín el 01/01/2027; tabla en Legal.swift = Legal.kt).
struct LegalView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Text(L("PRIVACIDAD Y TÉRMINOS")).font(bf(18)).foregroundColor(C.text).lineLimit(1).minimumScaleFactor(0.7)
                Spacer()
                Pill(text: "Cerrar", style: .outline, size: 15) { dismiss() }.frame(width: 110, height: 44)
            }
            .padding(.horizontal, 24).padding(.vertical, 10)
            ScrollView {
                VStack(alignment: .leading, spacing: 8) {
                    ForEach(0..<Legal.text.count, id: \.self) { i in row(Legal.text[i]) }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 24).padding(.bottom, 24)
            }
        }
        .background(C.panel.ignoresSafeArea())
        .preferredColorScheme(C.scheme)
    }

    @ViewBuilder
    private func row(_ it: Legal.Item) -> some View {
        switch it.kind {
        case "H": Text(L(it.text)).font(.system(size: 22, weight: .bold)).foregroundColor(C.text).padding(.top, 14)
        case "h": Text(L(it.text)).font(.system(size: 17, weight: .bold)).foregroundColor(C.text).padding(.top, 8)
        case "b":
            HStack(alignment: .firstTextBaseline, spacing: 8) {
                Text("•")
                Text(L(it.text)).fixedSize(horizontal: false, vertical: true)
            }
            .font(.system(size: 15)).foregroundColor(C.dim)
        case "u":
            Button { if let u = URL(string: it.text) { openURL(u) } } label: {
                Text(it.text).font(.system(size: 14)).foregroundColor(C.accent).multilineTextAlignment(.leading).frame(minHeight: 44)
            }
        default: Text(L(it.text)).font(.system(size: 15)).foregroundColor(C.dim).fixedSize(horizontal: false, vertical: true)
        }
    }
}

/// ACERCA DE: autoría, contacto y créditos.
struct AboutView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @ObservedObject private var updater = Updater.shared
    var body: some View {
        let ver = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? ""
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Image(C.isLight ? "LogoLight" : "Logo").resizable().scaledToFit().frame(height: 34)
                Text(L("OnMix \(ver)")).font(bf(18)).foregroundColor(C.text)
                Text(L("Creada por Joaquín Nachman · 2026")).font(bf(16)).foregroundColor(C.text)
                Button { openURL(URL(string: "https://instagram.com/joaquinnachman")!) } label: {
                    Text(L("Instagram: @joaquinnachman")).font(bf(15)).foregroundColor(C.accent)
                }
                Button { openURL(URL(string: "mailto:joaquinnachman@gmail.com?subject=OnMix%20\(ver)")!) } label: {
                    Text(L("Errores y sugerencias: joaquinnachman@gmail.com")).font(bf(15)).foregroundColor(C.accent)
                }
                Text(L("App independiente, compatible con consolas Behringer X Air y X32. No está afiliada a Behringer ni a Music Tribe."))
                    .font(bf(13)).foregroundColor(C.dim)
                Text(L("Tablas de efectos y formato de escenas basados en el trabajo de Patrick-Gilles Maillot. Tipografía del logo: Sora (SIL OFL)."))
                    .font(bf(13)).foregroundColor(C.dim)
                // Tutorial, novedades y buscar actualización también están en ⚙ AJUSTES.
                HStack(spacing: 12) {
                    Pill(text: "Buscar actualización", style: .outline, size: 15) {
                        updater.check(manual: true) { true }
                    }.frame(width: 220, height: 44)
                    Pill(text: "Cerrar", style: .outline, size: 15) { dismiss() }.frame(width: 120, height: 44)
                }
                if let r = updater.available {
                    Pill(text: "VER VERSIÓN NUEVA (\(r.version))", active: true, activeColor: C.green, size: 15) {
                        openURL(r.page)
                    }.frame(width: 300, height: 44)
                } else if let m = updater.manualResult {
                    Text(m).font(bf(14)).foregroundColor(C.dim)
                }
            }
            .padding(24)
        }
        .background(C.panel.ignoresSafeArea())
        .preferredColorScheme(C.scheme)
    }
}

/// Reloj del show en pantalla completa: solo el tiempo, gigante. Toque = cerrar; mantener = poner en cero.
struct BigTimerView: View {
    let onClose: () -> Void
    let onReset: () -> Void
    var body: some View {
        TimelineView(.periodic(from: .now, by: 0.5)) { _ in
            Text(ShowTimer.format(ShowTimer.elapsed()))
                .font(.system(size: 600, weight: .bold).monospacedDigit())
                .minimumScaleFactor(0.01)
                .lineLimit(1)
                .foregroundColor(.white)
                .padding(24)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .background(Color.black.ignoresSafeArea())
        .contentShape(Rectangle())
        .onTapGesture { onClose() }
        .onLongPressGesture { onReset() }
    }
}

/// TAP tempo: se mide en el momento del toque (no al soltar). Cambia el tiempo de todos los delays cargados.
struct TapButton: View {
    let small: Bool
    @State private var flash = false
    @State private var down = false
    @State private var text = TapTempo.bpm > 0 ? "TAP \(TapTempo.bpm)" : "TAP"
    var body: some View {
        Text(text).font(bf(small ? 11 : 14)).foregroundColor(flash ? C.on(C.accent) : C.text).lineLimit(1).minimumScaleFactor(0.6)
            .frame(maxWidth: small ? .infinity : 110).frame(height: small ? 30 : 38)
            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(flash ? C.accent : Color.clear))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(C.line))
            .contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0)
                .onChanged { _ in
                    guard !down else { return }
                    down = true
                    let n = TapTempo.tap(Date().timeIntervalSince1970)
                    if n >= 0 { text = n == 0 ? "SIN DELAY" : "TAP \(TapTempo.bpm)" }
                    flash = true
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.09) { flash = false }
                }
                .onEnded { _ in down = false })
    }
}

/// Elegir las tiras de FAVORITOS (hasta maxFavs), con su nombre actual.
struct FavoritesEditor: View {
    @Binding var favs: String
    @Environment(\.dismiss) private var dismiss
    @State private var chosen: [String] = []
    @StateObject private var names = ParamGroup(favCandidates().map { $0.nameAddr })

    var body: some View {
        let all = favCandidates()
        VStack(spacing: 12) {
            HStack {
                Text(L("Favoritos (hasta \(maxFavs))")).font(bf(20)).foregroundColor(C.text)
                Spacer()
                Text(L("\(chosen.count) / \(maxFavs)")).font(bf(15)).foregroundColor(C.dim)
                Pill(text: "LISTO", active: true, activeColor: C.yellow, size: 15) {
                    favs = chosen.joined(separator: ";")
                    dismiss()
                }.frame(width: 100, height: 40)
            }
            ScrollView {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 180), spacing: 8)], spacing: 8) {
                    ForEach(Array(all.enumerated()), id: \.offset) { i, st in
                        let key = st.favKey
                        let on = chosen.contains(key)
                        let n = i < names.params.count ? (names.params[i].value?.stringValue ?? "") : ""
                        Button {
                            if on { chosen.removeAll { $0 == key } }
                            else if chosen.count < maxFavs { chosen.append(key) }
                        } label: {
                            VStack(spacing: 2) {
                                Text(st.title).font(bf(15))
                                if !n.isEmpty { Text(n).font(bf(12)).lineLimit(1) }
                            }
                            .foregroundColor(on ? C.on(C.yellow) : C.text)
                            .frame(maxWidth: .infinity).frame(height: 54)
                            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(on ? C.yellow : C.surface2))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
        .padding(18)
        .background(C.bg.ignoresSafeArea())
        .onAppear { chosen = favs.split(separator: ";").map(String.init) }
    }
}

/// Lo copiado (COPIAR / PEGAR), en la barra de arriba. Tocarlo: pegar en varios o borrar.
struct ClipChip: View {
    let small: Bool
    @ObservedObject var cb = Clipboard.shared
    @State private var ask = false
    @State private var many = false
    var body: some View {
        if let c = cb.clip {
            HStack(spacing: 6) {
                Icon(kind: .copy, size: small ? 15 : 15, color: C.on(C.sends))
                if !small { Text(L(c.label)).font(bf(13)).foregroundColor(C.on(C.sends)).lineLimit(1) }
            }
                .padding(.horizontal, 10)
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(L("Copiado: \(c.label)"))
                .accessibilityAddTraits(.isButton)
                .frame(maxWidth: small ? 52 : 200).frame(height: small ? 32 : 40)
                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.sends))
                .onTapGesture { ask = true }
                .confirmationDialog(L("Copiado: \(c.label)"), isPresented: $ask, titleVisibility: .visible) {
                    Button(L("Pegar en varios…")) { many = true }
                    Button(L("Borrar lo copiado"), role: .destructive) { cb.clear() }
                } message: { Text(L("Abrí otra tira del mismo tipo y tocá COPIAR → Pegar.")) }
                .sheet(isPresented: $many) { PasteManyView() }
        }
    }
}

/// Botón 📋 del detalle: copiar la sección / la tira entera, pegar acá o en varios.
struct ClipMenu: View {
    let strip: Strip
    let section: Section
    let small: Bool
    @ObservedObject var cb = Clipboard.shared
    @State private var confirmHere = false
    @State private var many = false
    @State private var msg: String?
    @State private var naming = false
    @State private var presetName = ""
    @State private var toLoad: Presets.Preset?
    @State private var toLoadEq: Presets.Preset?
    var body: some View {
        Menu {
            ForEach(cb.options(strip, section), id: \.self) { w in
                Button("Copiar " + (w == .all ? (strip.kind == .ch ? "CANAL ENTERO" : "\(strip.title) ENTERO") : w.rawValue)) {
                    cb.copy(strip, w) { n in
                        msg = n > 0 ? "Copiado: \(cb.clip?.label ?? "") (\(n) valores)" : "No se pudo leer de la consola: ¿está conectada?"
                    }
                }
            }
            if let c = cb.clip {
                if cb.canPaste(strip) { Button(L("Pegar \(c.label) acá")) { confirmHere = true } }
                Button(L("Pegar \(c.label) en varios…")) { many = true }
                Button(L("Borrar lo copiado"), role: .destructive) { cb.clear() }
            }
            // PRESETS de canal: guardados en el dispositivo, se cargan en cualquier tira del mismo tipo.
            Button { naming = true } label: { Label(L("Guardar como preset…"), systemImage: "star") }
            let list = Presets.stripPresets(strip)
            if !list.isEmpty {
                Menu {
                    ForEach(list) { p in Button(p.name) { toLoad = p } }
                } label: { Label(L("Cargar preset…"), systemImage: "star") }
                Menu(L("Borrar un preset…")) {
                    ForEach(list) { p in Button(p.name, role: .destructive) { Presets.deleteStrip(p) } }
                }
            }
            // EQ DE FÁBRICA: punto de partida para un canal (EQ y filtro de graves).
            let fac = Presets.factory(strip)
            if !fac.isEmpty {
                Menu(L("EQ de fábrica…")) { ForEach(fac) { p in Button(L(p.name)) { toLoadEq = p } } }
            }
        } label: {
            HStack(spacing: 6) {
                Icon(kind: .copy, size: 16, color: C.text)
                if !small { Text(L("COPIAR")).font(bf(14)).foregroundColor(C.text).lineLimit(1) }
            }
                .frame(width: small ? 42 : 120, height: small ? 40 : 44)
                .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(C.line))
                .accessibilityLabel(L("COPIAR"))
        }
        .confirmationDialog("Pegar \(cb.clip?.label ?? "") en \(strip.title)", isPresented: $confirmHere, titleVisibility: .visible) {
            Button(L("Pegar")) { cb.paste(strip); msg = "✓ Pegado en \(strip.title)" }
        } message: { Text(L("Reemplaza lo que tiene ahora (no se tocan nombre, entrada, GAIN ni 48V).")) }
        .sheet(isPresented: $many) { PasteManyView() }
        .alert(L("Guardar \(strip.title) como preset"), isPresented: $naming) {
            TextField(L("Ej.: VOZ 1 EN BAR"), text: $presetName)
            Button(L("Guardar")) {
                let t = presetName.trimmingCharacters(in: .whitespaces)
                let name = String((t.isEmpty ? strip.title : t).prefix(32))
                Presets.saveStrip(strip, name: name) { n in
                    msg = n > 0 ? "Preset \"\(name)\" guardado" : "No se pudo leer de la consola: ¿está conectada?"
                }
                presetName = ""
            }
            Button(L("Cancelar"), role: .cancel) {}
        } message: { Text(L("Guarda EQ, compresor, gate y filtro (no nombre, entrada, GAIN, 48V ni envíos).")) }
        .confirmationDialog(toLoad?.name ?? "", isPresented: Binding(get: { toLoad != nil }, set: { if !$0 { toLoad = nil } }), titleVisibility: .visible) {
            Button(L("Cargar en \(strip.title)")) {
                if let p = toLoad { Presets.applyStrip(p, strip); msg = "✓ Cargado en \(strip.title)" }
                toLoad = nil
            }
        } message: { Text(L("Reemplaza la configuración de \(strip.title) (no toca nombre, entrada, GAIN, 48V ni envíos).")) }
        .confirmationDialog(L(toLoadEq?.name ?? ""), isPresented: Binding(get: { toLoadEq != nil }, set: { if !$0 { toLoadEq = nil } }), titleVisibility: .visible) {
            Button(L("Cargar en \(strip.title)")) {
                if let p = toLoadEq { Presets.applyStrip(p, strip); msg = "✓ Cargado en \(strip.title)" }
                toLoadEq = nil
            }
        } message: { Text(L("Reemplaza el EQ y el filtro de graves de \(strip.title). No toca GAIN, compresor, gate ni envíos. Es un punto de partida: ajustalo de oído.")) }
        .overlay(alignment: .bottom) {
            if let m = msg {
                Text(m).font(bf(12)).foregroundColor(C.text).padding(8).fixedSize()
                    .background(RoundedRectangle(cornerRadius: Skin.r(8)).fill(C.surface2))
                    .offset(y: 44)
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) { if msg == m { msg = nil } } }
            }
        }
    }
}

/// Pegar lo copiado en varias tiras a la vez.
struct PasteManyView: View {
    @ObservedObject var cb = Clipboard.shared
    @Environment(\.dismiss) private var dismiss
    @State private var chosen: Set<Int> = []
    @State private var confirm = false
    var body: some View {
        let list = cb.targets()
        VStack(spacing: 12) {
            HStack {
                Text("Pegar \(cb.clip?.label ?? "") en…").font(bf(19)).foregroundColor(C.text)
                Spacer()
                Pill(text: "Cancelar", style: .outline, size: 14) { dismiss() }.frame(width: 110, height: 40)
                Pill(text: "PEGAR", active: !chosen.isEmpty, activeColor: C.sends, size: 15) { if !chosen.isEmpty { confirm = true } }
                    .frame(width: 110, height: 40)
            }
            ScrollView {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 150), spacing: 8)], spacing: 8) {
                    ForEach(list, id: \.idx) { t in
                        let on = chosen.contains(t.idx)
                        Button {
                            if on { chosen.remove(t.idx) } else { chosen.insert(t.idx) }
                        } label: {
                            Text(t.title).font(bf(15)).foregroundColor(on ? C.on(C.sends) : C.text)
                                .frame(maxWidth: .infinity).frame(height: 50)
                                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(on ? C.sends : C.surface2))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
        .padding(18)
        .background(C.bg.ignoresSafeArea())
        .confirmationDialog(L("Pegar en \(chosen.count) tiras"), isPresented: $confirm, titleVisibility: .visible) {
            Button(L("Pegar")) {
                for t in list where chosen.contains(t.idx) { cb.paste(t) }
                dismiss()
            }
        } message: { Text(L("Reemplaza lo que tienen ahora (no se tocan nombre, entrada, GAIN ni 48V).")) }
    }
}


/// MÚSICO: en qué monitor estás (tocar = volver a elegir).
struct MusicianChip: View {
    let bus: Int
    let small: Bool
    let onTap: () -> Void
    @ObservedObject private var name: Param

    init(bus: Int, small: Bool, onTap: @escaping () -> Void) {
        self.bus = bus
        self.small = small
        self.onTap = onTap
        _name = ObservedObject(wrappedValue: Store.shared.param(Strip(kind: .bus, idx: bus).nameAddr))
    }

    var body: some View {
        let n = (name.value?.stringValue ?? "").trimmingCharacters(in: .whitespaces)
        Button(action: onTap) {
            HStack(spacing: 6) {
                Icon(kind: .headphones, size: small ? 13 : 16, color: C.on(C.sends))
                Text(n.isEmpty ? "MONITOR \(bus)" : "MONITOR \(bus) · \(n.uppercased())")
                    .font(bf(small ? 11 : 14)).foregroundColor(C.on(C.sends)).lineLimit(1).minimumScaleFactor(0.7)
            }
                .padding(.horizontal, 10).frame(height: small ? 32 : 38)
                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.sends))
        }
        .buttonStyle(.plain)
    }
}


/// "MONITOR n · NOMBRE" (nombre del bus en la consola), en el color de tinta sobre el color del bus.
struct BusNameText: View {
    let bus: Int
    @ObservedObject private var name: Param
    @ObservedObject private var color: Param

    init(bus: Int) {
        self.bus = bus
        _name = ObservedObject(wrappedValue: Store.shared.param(Strip(kind: .bus, idx: bus).nameAddr))
        _color = ObservedObject(wrappedValue: Store.shared.param(Strip(kind: .bus, idx: bus).colorAddr))
    }

    var body: some View {
        let n = (name.value?.stringValue ?? "").trimmingCharacters(in: .whitespaces)
        Text(n.isEmpty ? "MONITOR \(bus)" : "MONITOR \(bus)  ·  \(n.uppercased())")
            .foregroundColor(BusColor.ink(color.int ?? 0))
    }
}

/// Aviso de "hay más capas" arriba o abajo del riel: flechita sobre un degradé del color del riel. Igual que railMore() en Android.
struct RailMore: View {
    let up: Bool
    let small: Bool
    var body: some View {
        Text(up ? "▲" : "▼").font(bf(small ? 11 : 13)).foregroundColor(C.text)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: up ? .top : .bottom)
            .frame(height: small ? 16 : 22)
            .background(LinearGradient(colors: [C.top, C.top.opacity(0.8), C.top.opacity(0)], startPoint: up ? .top : .bottom, endPoint: up ? .bottom : .top))
            .allowsHitTesting(false)
            .accessibilityHidden(true)
    }
}

/// ⚙ AJUSTES: si está abierto, si se pidió el RUTEO (lo abre ESCENAS) y la hoja de ACERCA DE.
final class SettingsPanel: ObservableObject {
    static let shared = SettingsPanel()
    @Published var open = UserDefaults.standard.string(forKey: "debugScreen")?.hasSuffix("ajustes") == true
    /// ⇄ RUTEO abierto (las capturas de CI lo abren con debugScreen "ruteo…").
    @Published var routing = UserDefaults.standard.string(forKey: "debugScreen")?.contains("ruteo") == true
    @Published var about = false
    @Published var legal = UserDefaults.standard.string(forKey: "debugScreen") == "legal"
    /// Selector de skins abierto.
    @Published var skins = UserDefaults.standard.string(forKey: "debugScreen")?.hasSuffix("skins") == true
}

/// Panel de ⚙ AJUSTES (arriba a la derecha, tablet y celular): idioma, tema, ⇄ RUTEO, tutorial, novedades,
/// buscar actualización y ACERCA DE. En MÚSICO no está RUTEO. Igual que showSettings() en Android.
struct SettingsOverlay: View {
    let small: Bool
    let musician: Bool
    @Binding var tab: Tab
    @Binding var detail: Strip?
    @ObservedObject private var panel = SettingsPanel.shared
    @ObservedObject private var updater = Updater.shared
    @ObservedObject private var lang = Lang.shared
    @State private var pickLang = false

    private struct Item: Identifiable {
        let id: String
        let icon: IconKind?
        let text: String
        let act: () -> Void
    }

    private func close() { panel.open = false }

    private var items: [Item] {
        let i = max(0, Lang.codes.firstIndex(of: lang.code) ?? 0)
        var l: [Item] = [
            Item(id: "lang", icon: .globe, text: L("IDIOMA") + " · " + Lang.names[i].uppercased()) { pickLang = true },
            Item(id: "theme", icon: C.isLight ? .sun : .moon, text: "SKIN · " + L(Skin.names[C.skin])) { close(); panel.skins = true },
        ]
        if !musician {
            l.append(Item(id: "routing", icon: .routing, text: "RUTEO") { close(); detail = nil; panel.routing = true; tab = .scenes })
        }
        l.append(Item(id: "tutorial", icon: nil, text: "?  VER TUTORIAL") {
            close()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                if musician { Guide.shared.showScreenTour("mus") } else { tab = .mix; detail = nil; Guide.shared.startMix() }
            }
        })
        l.append(Item(id: "news", icon: .star, text: "VER NOVEDADES") { close(); DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { Guide.shared.showNews() } })
        l.append(Item(id: "update", icon: nil, text: "BUSCAR ACTUALIZACIÓN") { updater.check(manual: true) { true } })
        l.append(Item(id: "legal", icon: nil, text: "PRIVACIDAD Y TÉRMINOS") { close(); panel.legal = true })
        l.append(Item(id: "about", icon: nil, text: "ACERCA DE") { close(); panel.about = true })
        return l
    }

    var body: some View {
        ZStack(alignment: .topTrailing) {
            Color.black.opacity(0.43).ignoresSafeArea()
                .onTapGesture { close() }
            VStack(alignment: .leading, spacing: small ? 6 : 10) {
                HStack(spacing: 8) {
                    Icon(kind: .gear, size: small ? 16 : 20, color: C.text)
                    Text(L("AJUSTES")).font(bf(small ? 15 : 18)).foregroundColor(C.text)
                    Spacer(minLength: 4)
                    Text(L("Tocá afuera para cerrar")).font(bf(small ? 12 : 13)).foregroundColor(C.dim).lineLimit(1)
                }
                .frame(height: small ? 28 : 36)
                LazyVGrid(columns: [GridItem(.flexible(), spacing: small ? 6 : 10), GridItem(.flexible(), spacing: small ? 6 : 10)], spacing: small ? 6 : 10) {
                    ForEach(items) { it in
                        Pill(text: it.text, style: .outline, size: small ? 13 : 16, icon: it.icon, action: it.act)
                            .frame(height: small ? 44 : 54)
                    }
                }
                if let m = updater.manualResult {
                    Text(L(m)).font(bf(small ? 11 : 13)).foregroundColor(C.dim).lineLimit(2)
                }
            }
            .padding(.horizontal, small ? 12 : 16).padding(.vertical, small ? 8 : 12)
            .frame(width: small ? 460 : 540)
            .background(RoundedRectangle(cornerRadius: Skin.r(14)).fill(C.surface))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(14)).stroke(C.line))
            .padding(.top, small ? 44 : 60).padding(.trailing, small ? 8 : 12)
            .confirmationDialog(L("Idioma"), isPresented: $pickLang, titleVisibility: .visible) {
                ForEach(0..<Lang.codes.count, id: \.self) { i in
                    Button((Lang.codes[i] == lang.code ? "✓ " : "") + Lang.names[i]) { close(); Lang.shared.set(Lang.codes[i]) }
                }
                Button(L("Cancelar"), role: .cancel) {}
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

/// Celular: SENDS siempre a la vista arriba a la derecha, encima del MAIN LR (pedido de Joaquín, 01/01/2027: "dejalos donde
/// estaban con el main out que era clarísimo"). Dice qué mezcla mueven los faders, con el color del bus.
struct SendsChip: View {
    let target: SendTarget
    let onTap: () -> Void
    @ObservedObject private var name: Param
    @ObservedObject private var color: Param
    init(target: SendTarget, onTap: @escaping () -> Void) {
        self.target = target
        self.onTap = onTap
        _name = ObservedObject(wrappedValue: target.fx > 0 ? Store.shared.param("/fx/\(target.fx)/type") : target.nameAddr.map { Store.shared.param($0) } ?? Param("-"))
        _color = ObservedObject(wrappedValue: target.bus > 0 ? Store.shared.param(Strip(kind: .bus, idx: target.bus).colorAddr) : Param("-"))
    }
    var body: some View {
        let on = target != .main
        let n = (name.value?.stringValue ?? "").trimmingCharacters(in: .whitespaces)
        let t = target.fx > 0 ? Fx.label(target.fx, name.int) : target.bus > 0 ? (n.isEmpty ? target.label : n) : "SENDS: MAIN"
        let fg = !on ? C.text : target.bus > 0 ? BusColor.ink(color.int ?? 0) : C.on(C.accent)
        let bg: Color = !on ? .clear : target.bus > 0 ? BusColor.fill(color.int ?? 0) : C.accent
        Button(action: onTap) {
            Text(t + " ▾").font(bf(11)).foregroundColor(fg).lineLimit(1).minimumScaleFactor(0.6)
                .padding(.horizontal, 5).frame(width: 100, height: 32)
                .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(bg))
                .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(on ? Color.clear : C.line))
                .contentShape(HitShape(up: 6, down: 6))
        }
        .buttonStyle(.plain)
        .accessibilityLabel("SENDS ON FADER: " + t)
    }
}

/// Una opción del panel de SENDS: nombre y color del bus, o el efecto.
private struct SendsCell: View {
    let target: SendTarget
    let active: Bool
    let small: Bool
    let act: () -> Void
    @ObservedObject private var color: Param
    init(target: SendTarget, active: Bool, small: Bool, act: @escaping () -> Void) {
        self.target = target
        self.active = active
        self.small = small
        self.act = act
        _color = ObservedObject(wrappedValue: target.bus > 0 ? Store.shared.param(Strip(kind: .bus, idx: target.bus).colorAddr) : Param("-"))
    }
    var body: some View {
        let c = color.int ?? 0
        let tint = target.bus > 0 ? BusColor.of(c) : target.fx > 0 ? C.accent : C.sends
        let fg = !active ? (target.bus > 0 ? tint : C.text) : target.bus > 0 ? BusColor.ink(c) : C.on(tint)
        Button(action: act) {
            Group {
                if target == .main { Text(L("MAIN OUT  ·  la sala")) } else { SendTargetName(target: target) }
            }
            .font(bf(small ? 14 : 17)).foregroundColor(fg).lineLimit(1).minimumScaleFactor(0.6)
            .padding(.horizontal, 6).frame(maxWidth: .infinity).frame(height: small ? 44 : 58)
            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(active ? (target.bus > 0 ? BusColor.fill(c) : tint) : C.surface2))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(10)).stroke(Skin.outline && !active ? C.line : Color.clear))
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(active ? .isSelected : [])
    }
}

/// SENDS ON FADER: elegir qué mezcla mueven los faders. Panel grande en el medio, con todo a la vista también en el celular.
/// Igual que showSendsPopup() en Android.
struct SendsPicker: View {
    let small: Bool
    let current: SendTarget
    let pick: (SendTarget) -> Void
    let close: () -> Void
    @ObservedObject private var core = Core.shared

    private func grid(_ title: String, _ list: [SendTarget], _ cols: Int) -> some View {
        VStack(alignment: .leading, spacing: small ? 5 : 8) {
            Text(L(title)).font(bf(small ? 11 : 13)).foregroundColor(C.dim)
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: small ? 5 : 8), count: cols), spacing: small ? 5 : 8) {
                ForEach(list, id: \.label) { t in SendsCell(target: t, active: t == current, small: small) { pick(t) } }
            }
        }
    }

    private var panel: some View {
        let n = core.console.buses
        let f = core.console.fxSends
        return VStack(alignment: .leading, spacing: small ? 5 : 8) {
            HStack {
                Text(L("¿QUÉ MEZCLA MUEVEN LOS FADERS?")).font(bf(small ? 15 : 18)).foregroundColor(C.text).lineLimit(1).minimumScaleFactor(0.7)
                Spacer()
                Text(L("Tocá afuera para cerrar")).font(bf(small ? 12 : 13)).foregroundColor(C.dim).lineLimit(1)
            }
            .frame(height: small ? 24 : 34)
            SendsCell(target: .main, active: current == .main, small: small) { pick(.main) }
            if n > 0 { grid("MONITORES / BUSES", (1...n).map { SendTarget(bus: $0, fx: 0) }, n <= 2 ? 2 : n <= 6 ? 3 : 4) }
            if f > 0 { grid("ENVÍOS A EFECTOS", (1...f).map { SendTarget(bus: 0, fx: $0) }, 4) }
        }
        .padding(small ? 10 : 16)
    }

    var body: some View {
        ZStack {
            Color.black.opacity(0.43).ignoresSafeArea().onTapGesture { close() }
            // Si entra entero, sin desplazar; si no (pantalla muy baja), se desplaza.
            ViewThatFits(in: .vertical) {
                panel
                ScrollView { panel }
            }
            .background(RoundedRectangle(cornerRadius: Skin.r(14)).fill(C.surface))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(14)).stroke(C.line))
            .frame(maxWidth: small ? 600 : 640)
            .padding(6)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
