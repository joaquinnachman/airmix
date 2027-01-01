import SwiftUI

/// TUTORIAL Y NOVEDADES (diseño aprobado por Joaquín el 29/11/2026, lienzo "Tutorial y novedades").
/// Las tablas (pasos, textos, dibujos y novedades) son iguales en Guide.kt (Android).
///
/// - Instalación nueva: después de elegir CONTROL TOTAL, bienvenida + recorrido de 8 pasos por MEZCLA;
///   cada pantalla grande (EFECTOS, MEDIDORES, SALA, ESCENAS y el modo MÚSICO) tiene su recorrido corto la primera vez.
/// - Después de actualizar: solo las novedades de la versión, una vez (se guarda la última versión vista).
/// - Todo omitible; lo omitido no vuelve a salir solo. A mano: ⚙ AJUSTES → VER TUTORIAL / VER NOVEDADES.
final class Guide: ObservableObject {
    static let shared = Guide()

    struct Step { let target: String; let art: String; let title: String; let text: String }
    struct Tour { let id: String; let name: String; let steps: [Step] }
    struct News { let art: String; let title: String; let text: String }

    /// Versión de las novedades de abajo (= CFBundleShortVersionString). Se completa en cada update junto con LEEME.md.
    static let newsVersion = "0.7.1"
    static let news: [News] = [
        News(art: "herramientas", title: "SENDS, ARRIBA Y CLARO", text: "El botón SENDS dice qué mezcla mueven los faders (MAIN OUT, un monitor o un efecto). En el celular volvió arriba a la derecha, sobre el MAIN."),
        News(art: "musico", title: "TODOS LOS MONITORES A LA VISTA", text: "Al tocar SENDS se abre un panel grande con MAIN OUT, los monitores y los efectos. Entran todos, también en el celular."),
        News(art: "derecha", title: "⚙ EN EL CELULAR, ABAJO", text: "En el celular, AJUSTES está abajo a la izquierda, al lado de TAP. Además, los botones chicos responden mejor y los textos son más grandes."),
    ]

    static let mix = Tour(id: "mix", name: "", steps: [
        Step(target: "mix.capas", art: "capas", title: "CAPAS", text: "Elegí qué tiras ves: canales, AUX, retornos de efectos, buses o tus FAVS. La que está pintada es la que estás viendo."),
        Step(target: "mix.nombre", art: "nombre", title: "NOMBRE DEL CANAL", text: "Tocalo para abrir el detalle (EQ, compresor, gate, config). Mantenelo apretado para ver los envíos de ese canal a cada monitor."),
        Step(target: "mix.fader", art: "fader", title: "FADER, S Y MUTE", text: "Arrastrá el fader para subir o bajar. S es el solo para escuchar ese canal; MUTE lo corta. Las marcas rojas avisan que clipeó."),
        Step(target: "mix.main", art: "main", title: "MAIN LR", text: "El volumen general. El fader está protegido: mantenelo apretado medio segundo y recién ahí se mueve. Para mutearlo hay que mantener MUTE 2 segundos."),
        Step(target: "mix.tabs", art: "tabs", title: "PANTALLAS", text: "MEZCLA es esta. EFECTOS es el rack; MEDIDORES, todos los niveles y el LINE CHECK; SALA mide dónde puede acoplar; ESCENAS guarda y carga."),
        Step(target: "mix.sends", art: "herramientas", title: "SENDS ON FADER", text: "Elegí qué mezcla mueven los faders: MAIN OUT es la sala; los monitores y los efectos tienen la suya. El botón dice siempre cuál estás moviendo."),
        Step(target: "mix.derecha", art: "derecha", title: "CANDADO Y CONEXIÓN", text: "Candado: mantenelo apretado y la pantalla no responde a toques. La luz del wifi va de verde a rojo según la conexión."),
        Step(target: "ajustes", art: "tutorial", title: "⚙ AJUSTES", text: "Idioma, skin, RUTEO, este tutorial, las novedades y buscar actualización."),
        Step(target: "mix.reloj", art: "reloj", title: "RELOJ DEL SHOW", text: "Tocalo para arrancar o pausar. Mantenelo apretado para verlo gigante y mostrárselo a los músicos desde lejos."),
        Step(target: "mix.herramientas", art: "herramientas", title: "TAP Y MUTE FX", text: "TAP marca el tempo de los delays. MUTE FX (abajo a la izquierda) corta todos los efectos entre temas."),
    ])

    static let screens: [String: Tour] = [
        "fx": Tour(id: "fx", name: "EFECTOS", steps: [
            Step(target: "fx.unit1", art: "rack", title: "EL RACK DE EFECTOS", text: "Cada efecto de la consola es un equipo del rack. Tocá el display ámbar para cambiar el efecto; las perillas se mueven arrastrando para arriba o abajo."),
            Step(target: "fx.presets", art: "rack", title: "PRESETS Y RETORNO", text: "PRESETS guarda un efecto tal como está para cargarlo en otro FX. A la derecha de cada equipo, el RETORNO y el MUTE del efecto."),
        ]),
        "meters": Tour(id: "meters", name: "MEDIDORES", steps: [
            Step(target: "meters.all", art: "medidores", title: "TODOS LOS NIVELES", text: "Canales, buses y main de un vistazo. Si algo clipea, queda una marca roja 3 segundos."),
            Step(target: "meters.lc", art: "medidores", title: "LINE CHECK", text: "Para la prueba de línea: cada entrada se pinta verde si llega señal y gris si no llega nada."),
            Step(target: "meters.clr", art: "medidores", title: "CLR SOLO", text: "Apaga todos los solos de una. Si quedó alguno prendido, también lo avisa el ● SOLO de arriba."),
        ]),
        "room": Tour(id: "room", name: "SALA", steps: [
            Step(target: "room.left", art: "sala", title: "PREPARAR LA MEDICIÓN", text: "Elegí los micrófonos y la salida (MAIN o un monitor), poné el ruido rosa y tocá MEDIR. Usalo a volumen moderado."),
            Step(target: "room.right", art: "sala", title: "DÓNDE PUEDE ACOPLAR", text: "Por cada micrófono aparecen las frecuencias con riesgo. ✂ CORTAR baja esa banda en el EQ de la salida (te pide OK). Al terminar, todo vuelve como estaba."),
        ]),
        "scenes": Tour(id: "scenes", name: "ESCENAS", steps: [
            Step(target: "scenes.save", art: "escenas", title: "GUARDAR LA MEZCLA", text: "LEER CONSOLA Y GUARDAR copia toda la mezcla en el dispositivo, sin internet. Se abre también en X-Air Edit."),
            Step(target: "scenes.list", art: "escenas", title: "CARGAR UNA ESCENA", text: "Tocá CARGAR para mandarla a la consola. Antes te avisa qué entradas quedan con 48V."),
            Step(target: "ajustes", art: "tutorial", title: "VOLVER A VER EL TUTORIAL", text: "En ⚙ AJUSTES → VER TUTORIAL repasás todo cuando quieras."),
        ]),
        "mus": Tour(id: "mus", name: "MÚSICO", steps: [
            Step(target: "mix.header", art: "musico", title: "TU MONITOR", text: "Los faders son lo que te llega a vos: subí o bajá cada canal en tu monitor. La sala no se toca. CAMBIAR MONITOR te lleva a elegir otro."),
            Step(target: "mix.main", art: "fader", title: "VOLUMEN DE TU MONITOR", text: "A la derecha, el volumen general de tu monitor y su MUTE."),
            Step(target: "mix.nombre", art: "nombre", title: "EQ DEL CANAL", text: "Tocá el nombre de un canal para su EQ y compresor. Ojo: eso cambia también lo que suena en la sala."),
        ]),
    ]

    private static let all = ["mix", "fx", "meters", "room", "scenes", "mus"]
    private let d = UserDefaults.standard

    enum Kind { case none, welcome, tour, news }
    @Published private(set) var kind = Kind.none
    @Published private(set) var tour: Tour?
    @Published private(set) var step = 0
    @Published private(set) var newsIdx = 0
    /// Cambia cuando hay que llevar la pantalla a MEZCLA (capa 1, sin detalle) para el recorrido.
    @Published private(set) var mixReset = 0
    private var onSkip: (() -> Void)?
    private var onDone: (() -> Void)?

    var active: Bool { kind != .none }
    var currentTarget: String? { kind == .tour ? tour?.steps[safe: step]?.target : nil }

    /// Primera vez que corre esta versión del tutorial: instalación nueva → tutorial; actualización → solo novedades.
    func setup() {
        if d.bool(forKey: "guideInit") { return }
        let fresh = (d.persistentDomain(forName: Bundle.main.bundleIdentifier ?? "") ?? [:]).isEmpty
        d.set(true, forKey: "guideInit")
        if fresh { d.set(Guide.newsVersion, forKey: "newsSeen") } else { for t in Guide.all { d.set(true, forKey: "tour_\(t)") } }
    }

    func pending(_ id: String) -> Bool { !d.bool(forKey: "tour_\(id)") }
    private func done(_ id: String) { d.set(true, forKey: "tour_\(id)") }
    private func skipAll() { for t in Guide.all { d.set(true, forKey: "tour_\(t)") } }
    var newsPending: Bool { !Guide.news.isEmpty && d.string(forKey: "newsSeen") != Guide.newsVersion }

    /// Solo para las capturas de CI: nada sale solo.
    func markAllSeen() {
        d.set(true, forKey: "guideInit")
        d.set(Guide.newsVersion, forKey: "newsSeen")
        skipAll()
    }

    // MARK: qué mostrar

    /// Después de elegir CONTROL TOTAL o MÚSICO: novedades (si se actualizó) o el tutorial (si es la primera vez).
    func afterMode(musician: Bool) {
        if active { return }
        if newsPending { showNews(); return }
        if musician { screenEntered("mus") } else if pending("mix") { startMix() }
    }

    /// Bienvenida + recorrido por MEZCLA (también a mano, desde ⚙ AJUSTES → VER TUTORIAL).
    func startMix() {
        mixReset += 1
        onSkip = { [weak self] in self?.skipAll() }
        onDone = nil
        tour = nil
        kind = .welcome
    }

    func begin() {
        tour = Guide.mix
        step = 0
        onDone = { [weak self] in self?.done("mix") }
        onSkip = { [weak self] in self?.skipAll() }
        kind = .tour
    }

    func showNews() {
        newsIdx = 0
        onDone = { [weak self] in self?.d.set(Guide.newsVersion, forKey: "newsSeen") }
        onSkip = onDone
        kind = .news
    }

    /// VER TUTORIAL en MÚSICO (⚙ AJUSTES): el recorrido corto de su pantalla, aunque ya se haya visto.
    func showScreenTour(_ id: String) {
        guard !active, let t = Guide.screens[id] else { return }
        tour = t
        step = 0
        onDone = { [weak self] in self?.done(id) }
        onSkip = nil
        kind = .tour
    }

    /// Recorrido corto de una pantalla grande, la primera vez que se entra.
    func screenEntered(_ id: String) {
        guard !active, pending(id), let t = Guide.screens[id] else { return }
        tour = t
        step = 0
        onDone = { [weak self] in self?.done(id) }
        onSkip = { [weak self] in self?.skipAll() }
        kind = .tour
    }

    func next() {
        switch kind {
        case .tour:
            if let t = tour, step < t.steps.count - 1 { step += 1 } else { finish(onDone) }
        case .news:
            if newsIdx < Guide.news.count - 1 { newsIdx += 1 } else { finish(onDone) }
        default: break
        }
    }

    func prev() {
        if kind == .tour, step > 0 { step -= 1 }
        if kind == .news, newsIdx > 0 { newsIdx -= 1 }
    }

    func skip() { finish(onSkip) }

    /// Solo para las capturas de CI.
    func debugTour(step s: Int) {
        tour = Guide.mix
        step = s
        onDone = nil
        onSkip = nil
        kind = .tour
    }

    private func finish(_ f: (() -> Void)?) {
        kind = .none
        tour = nil
        f?()
    }
}

extension Array {
    subscript(safe i: Int) -> Element? { i >= 0 && i < count ? self[i] : nil }
}

// MARK: - partes que marca el tutorial

/// Cada vista que el tutorial puede marcar se registra con `.tourAnchor("mix.capas")`; varias con la misma clave se unen.
struct TourAnchorKey: PreferenceKey {
    static var defaultValue: [String: [Anchor<CGRect>]] = [:]
    static func reduce(value: inout [String: [Anchor<CGRect>]], nextValue: () -> [String: [Anchor<CGRect>]]) {
        value.merge(nextValue()) { $0 + $1 }
    }
}

extension View {
    func tourAnchor(_ key: String) -> some View {
        anchorPreference(key: TourAnchorKey.self, value: .bounds) { key.isEmpty ? [:] : [key: [$0]] }
    }

    /// La misma vista marcada para varias partes del tutorial (el ⚙ es parte de "mix.derecha" y también "ajustes").
    func tourAnchors(_ keys: [String]) -> some View {
        anchorPreference(key: TourAnchorKey.self, value: .bounds) { a in
            var d: [String: [Anchor<CGRect>]] = [:]
            for k in keys { d[k] = [a] }
            return d
        }
    }
}

// MARK: - dibujos (miniaturas)

/// Miniaturas del tutorial: figuras simples en una caja de w × h (como los SVG del diseño). Igual en Guide.kt.
enum GuideArt {
    enum Op {
        case r(CGFloat, CGFloat, CGFloat, CGFloat, CGFloat, UInt32)            // rectángulo lleno (x, y, w, h, radio, color)
        case s(CGFloat, CGFloat, CGFloat, CGFloat, CGFloat, UInt32, CGFloat)   // rectángulo con borde
        case c(CGFloat, CGFloat, CGFloat, UInt32)                              // círculo lleno
        case o(CGFloat, CGFloat, CGFloat, UInt32, CGFloat)                     // círculo con borde
        case l([CGFloat], UInt32, CGFloat)                                     // línea quebrada
        case t(CGFloat, CGFloat, String, CGFloat, UInt32)                      // texto centrado
    }
    struct Art { let w: CGFloat; let h: CGFloat; let ops: [Op] }

    private static let coral: UInt32 = 0xFFEF8A5A
    private static let cyan: UInt32 = 0xFF5FC4EC
    private static let txt: UInt32 = 0xFFEEF0F3
    private static let grey: UInt32 = 0xFFB9C0CA

    static let arts: [String: Art] = [
        "capas": Art(w: 70, h: 62, ops: [
            .r(4, 2, 62, 12, 4, coral), .r(14, 20, 42, 6, 3, 0xB3EF8A5A),
            .r(20, 32, 30, 6, 3, 0xFFC58AF9), .r(16, 44, 38, 6, 3, 0xFF3DD6C6), .r(18, 56, 34, 6, 3, cyan),
        ]),
        "nombre": Art(w: 86, h: 60, ops: [
            .r(4, 8, 78, 22, 6, 0xFF3DDC84), .r(18, 16, 50, 6, 3, 0xFF14161A),
            .o(56, 40, 10, txt, 2), .c(56, 40, 4, txt),
        ]),
        "fader": Art(w: 60, h: 74, ops: [
            .r(27, 2, 6, 52, 3, 0xFF22262D), .r(27, 24, 6, 30, 3, coral),
            .r(14, 16, 32, 14, 4, 0xFFDFE2E6), .r(6, 58, 48, 14, 5, 0xFFEF6F6C),
        ]),
        "main": Art(w: 74, h: 74, ops: [
            .r(22, 2, 6, 52, 3, txt), .r(9, 12, 32, 14, 4, 0xFFDFE2E6), .r(9, 8, 32, 3, 1.5, 0xFFFFFFFF),
            .r(2, 58, 48, 14, 5, 0xFF232831), .r(2, 70, 30, 3, 0, 0xFFEF6F6C), .t(63, 35, "2 s", 14, 0xFFF2C14E),
        ]),
        "tabs": Art(w: 96, h: 40, ops: [
            .s(2, 8, 26, 24, 6, coral, 2), .r(34, 17, 16, 6, 3, grey), .r(56, 17, 16, 6, 3, grey), .r(78, 17, 16, 6, 3, grey),
        ]),
        "derecha": Art(w: 96, h: 40, ops: [
            .r(2, 10, 14, 12, 2, 0xFFF2C14E), .l([5, 10, 5, 7, 7, 3.5, 9, 3, 11, 3.5, 13, 7, 13, 10], 0xFFF2C14E, 2),
            .l([26, 16, 30, 12.5, 35, 11, 40, 12.5, 44, 16], grey, 2),
            .l([30, 20, 35, 17.5, 40, 20], grey, 2),
            .c(50, 22, 3, 0xFF3DDC84), .r(58, 8, 36, 24, 6, 0xFF0F1F17), .s(58, 8, 36, 24, 6, 0xFF1F5A3D, 1),
        ]),
        "reloj": Art(w: 86, h: 56, ops: [
            .r(2, 4, 82, 48, 10, 0xFF171A20), .t(43, 29, "42:10", 26, txt),
        ]),
        "herramientas": Art(w: 96, h: 56, ops: [
            .s(2, 4, 44, 22, 6, 0xFF2C313A, 2), .t(24, 15, "TAP", 12, txt),
            .r(50, 4, 44, 22, 6, 0xFF232831), .t(72, 15, "MUTE FX", 11, txt),
            .r(2, 30, 92, 22, 6, cyan), .t(48, 41, "SENDS ON FADER", 11, 0xFF06222F),
        ]),
        "rack": Art(w: 96, h: 56, ops: [
            .r(0, 8, 96, 40, 4, 0xFF3A3F47), .r(6, 8, 84, 40, 4, 0xFF1D222A),
            .r(12, 14, 40, 16, 3, 0xFF2A1D08), .t(32, 22, "PLATE", 9, 0xFFF2C14E),
            .o(64, 22, 6, grey, 2), .o(80, 22, 6, grey, 2), .o(64, 38, 5, grey, 2), .o(80, 38, 5, coral, 2),
            .r(12, 36, 40, 5, 2.5, 0xFF3A3F47),
        ]),
        "medidores": Art(w: 96, h: 56, ops: [
            .r(6, 22, 7, 30, 2, 0xFF3DDC84), .r(17, 12, 7, 40, 2, 0xFF3DDC84), .r(28, 30, 7, 22, 2, 0xFF3DDC84),
            .r(39, 10, 7, 42, 2, 0xFF3DDC84), .r(39, 4, 7, 4, 1, 0xFFEF6F6C), .r(50, 18, 7, 34, 2, 0xFF3DDC84),
            .r(61, 34, 7, 18, 2, 0xFF3DDC84), .r(72, 14, 7, 38, 2, 0xFFF2C14E), .r(83, 26, 7, 26, 2, 0xFF3DDC84),
        ]),
        "sala": Art(w: 96, h: 56, ops: [
            .r(12, 8, 14, 24, 7, grey), .l([19, 32, 19, 46], grey, 2), .l([12, 46, 26, 46], grey, 2),
            .l([36, 16, 40, 22, 41, 28, 40, 34, 36, 40], coral, 2),
            .l([44, 10, 50, 19, 52, 28, 50, 37, 44, 46], coral, 2),
            .r(62, 34, 5, 16, 1, 0xFF3A3F47), .r(69, 28, 5, 22, 1, 0xFF3A3F47), .r(76, 12, 5, 38, 1, 0xFFEF6F6C),
            .r(83, 30, 5, 20, 1, 0xFF3A3F47), .r(90, 36, 5, 14, 1, 0xFF3A3F47),
        ]),
        "escenas": Art(w: 96, h: 56, ops: [
            .r(4, 4, 88, 13, 4, 0xFF1D222A), .r(10, 8.5, 36, 4, 2, txt), .r(66, 7, 22, 7, 3, cyan),
            .r(4, 21, 88, 13, 4, 0xFF1D222A), .r(10, 25.5, 28, 4, 2, txt), .r(66, 24, 22, 7, 3, cyan),
            .r(4, 38, 88, 13, 4, 0xFF1D222A), .r(10, 42.5, 32, 4, 2, txt), .r(66, 41, 22, 7, 3, cyan),
        ]),
        "musico": Art(w: 96, h: 56, ops: [
            .l([24, 32, 25, 22, 30, 14, 38, 9, 48, 7, 58, 9, 66, 14, 71, 22, 72, 32], txt, 4),
            .r(16, 28, 13, 20, 5, cyan), .r(67, 28, 13, 20, 5, cyan),
            .c(85, 40, 3, 0xFF8FD3EF), .r(87, 24, 2, 16, 0, 0xFF8FD3EF), .r(87, 24, 7, 3, 0, 0xFF8FD3EF),
        ]),
        "tutorial": Art(w: 96, h: 56, ops: [
            .r(2, 2, 92, 52, 6, 0xFF1D222A), .r(8, 10, 10, 38, 3, 0xFF3A3F47), .r(22, 10, 10, 38, 3, 0xFF3A3F47),
            .s(20, 7, 14, 44, 4, coral, 2),
            .r(40, 14, 50, 28, 5, 0xFF14171C), .s(40, 14, 50, 28, 5, 0xFF3A3F47, 1),
            .r(45, 19, 18, 3, 1.5, coral), .r(45, 26, 38, 3, 1.5, grey), .r(45, 32, 28, 3, 1.5, grey),
        ]),
        "inicio": Art(w: 96, h: 56, ops: [
            .c(24, 28, 20, 0xFF121519), .o(24, 28, 20, 0xFF2A2F38, 1.5), .l([24, 28, 24, 9], coral, 1.5),
            .c(34, 19, 2.5, cyan),
            .r(50, 12, 44, 18, 4, 0xFF161A20), .s(50, 12, 44, 18, 4, cyan, 1.5),
            .r(53, 16, 12, 10, 2, 0xFF0C2A36), .r(68, 19.5, 22, 3, 1.5, txt),
            .r(50, 40, 44, 3, 1.5, 0xFF8A919C),
        ]),
    ]
}

private func argb(_ v: UInt32) -> Color {
    Color(.sRGB, red: Double((v >> 16) & 0xff) / 255, green: Double((v >> 8) & 0xff) / 255, blue: Double(v & 0xff) / 255,
          opacity: Double((v >> 24) & 0xff) / 255)
}

/// Dibuja una miniatura de GuideArt centrada y escalada a su caja.
struct GuideArtView: View {
    let art: String
    var body: some View {
        Canvas { ctx, size in
            guard let a = GuideArt.arts[art] else { return }
            let pad = min(size.width, size.height) * 0.06
            let s = min((size.width - 2 * pad) / a.w, (size.height - 2 * pad) / a.h)
            let ox = (size.width - a.w * s) / 2, oy = (size.height - a.h * s) / 2
            func rect(_ x: CGFloat, _ y: CGFloat, _ w: CGFloat, _ h: CGFloat) -> CGRect { CGRect(x: ox + x * s, y: oy + y * s, width: w * s, height: h * s) }
            for op in a.ops {
                switch op {
                case let .r(x, y, w, h, r, c):
                    ctx.fill(Path(roundedRect: rect(x, y, w, h), cornerRadius: r * s), with: .color(argb(c)))
                case let .s(x, y, w, h, r, c, lw):
                    ctx.stroke(Path(roundedRect: rect(x, y, w, h), cornerRadius: r * s), with: .color(argb(c)), lineWidth: lw * s)
                case let .c(x, y, r, c):
                    ctx.fill(Path(ellipseIn: rect(x - r, y - r, 2 * r, 2 * r)), with: .color(argb(c)))
                case let .o(x, y, r, c, lw):
                    ctx.stroke(Path(ellipseIn: rect(x - r, y - r, 2 * r, 2 * r)), with: .color(argb(c)), lineWidth: lw * s)
                case let .l(pts, c, lw):
                    var p = Path()
                    var i = 0
                    while i + 1 < pts.count {
                        let pt = CGPoint(x: ox + pts[i] * s, y: oy + pts[i + 1] * s)
                        if i == 0 { p.move(to: pt) } else { p.addLine(to: pt) }
                        i += 2
                    }
                    ctx.stroke(p, with: .color(argb(c)), style: StrokeStyle(lineWidth: lw * s, lineCap: .round, lineJoin: .round))
                case let .t(x, y, str, sz, c):
                    ctx.draw(Text(str).font(.system(size: sz * s, weight: .bold)).foregroundColor(argb(c)), at: CGPoint(x: ox + x * s, y: oy + y * s), anchor: .center)
                }
            }
        }
    }
}

// MARK: - la capa del tutorial

/// Colores del diseño del tutorial. Iguales en Guide.kt (G).
enum GC {
    static let coral = Color(hex: 0xEF8A5A)
    static let coralInk = Color(hex: 0x2A140A)
    static let cyan = Color(hex: 0x5FC4EC)
    static let cyanInk = Color(hex: 0x06222F)
    static let card = Color(hex: 0x14171C)
    static let cardLine = Color(hex: 0x3A3F47)
    static let thumb = Color(hex: 0x0B0D10)
    static let thumbLine = Color(hex: 0x2C313A)
    static let text = Color(hex: 0xEEF0F3)
    static let body = Color(hex: 0xB9C0CA)
    static let muted = Color(hex: 0x8A919C)
    static let dot = Color(hex: 0x3A3F47)
    static let dimTour = Color(red: 5 / 255, green: 6 / 255, blue: 8 / 255).opacity(0.74)
    static let dimCard = Color(red: 5 / 255, green: 6 / 255, blue: 8 / 255).opacity(0.8)
}

private struct CardSizeKey: PreferenceKey {
    static var defaultValue: CGSize = .zero
    static func reduce(value: inout CGSize, nextValue: () -> CGSize) { value = nextValue() }
}

/// Oscurece la pantalla, marca con un recuadro coral la parte que se explica y muestra la tarjeta al lado.
/// Se come todos los toques (mientras está, la consola no se toca sin querer).
struct GuideOverlay: View {
    @ObservedObject private var g = Guide.shared
    let anchors: [String: [Anchor<CGRect>]]
    let small: Bool
    @State private var cardSize = CGSize.zero

    var body: some View {
        GeometryReader { geo in
            if g.active {
                let spot = spotRect(geo)
                ZStack(alignment: .topLeading) {
                    dim(spot, geo.size)
                        .contentShape(Rectangle())
                        .onTapGesture {}
                        .gesture(DragGesture(minimumDistance: 0).onChanged { _ in })
                    if g.kind == .tour {
                        // Al lado de lo marcado. Mientras no se midió la tarjeta, se usa un alto estimado.
                        card(geo.size)
                            .fixedSize(horizontal: false, vertical: true)
                            .background(GeometryReader { p in Color.clear.preference(key: CardSizeKey.self, value: p.size) })
                            .offset(place(spot, geo.size))
                    } else {
                        // Bienvenida y novedades: centradas.
                        card(geo.size)
                            .fixedSize(horizontal: false, vertical: true)
                            .frame(width: geo.size.width, height: geo.size.height)
                    }
                }
                .frame(width: geo.size.width, height: geo.size.height, alignment: .topLeading)
                .onPreferenceChange(CardSizeKey.self) { cardSize = $0 }
            }
        }
        .ignoresSafeArea()
        .allowsHitTesting(g.active)
    }

    private func spotRect(_ geo: GeometryProxy) -> CGRect? {
        guard let key = g.currentTarget, let list = anchors[key], !list.isEmpty else { return nil }
        var r = geo[list[0]]
        for a in list.dropFirst() { r = r.union(geo[a]) }
        // Se recorta a la pantalla (la lista de capas puede seguir abajo del scroll).
        r = r.intersection(CGRect(origin: .zero, size: geo.size))
        if r.isNull || r.width < 2 || r.height < 2 { return nil }
        // El recuadro no se sale de la pantalla (si no, el borde coral se corta).
        return r.insetBy(dx: -6, dy: -6).intersection(CGRect(origin: .zero, size: geo.size).insetBy(dx: 2, dy: 2))
    }

    @ViewBuilder
    private func dim(_ spot: CGRect?, _ size: CGSize) -> some View {
        if g.kind == .tour, let s = spot {
            ZStack(alignment: .topLeading) {
                Path { p in
                    p.addRect(CGRect(origin: .zero, size: size))
                    p.addRoundedRect(in: s, cornerSize: CGSize(width: 14, height: 14))
                }
                .fill(GC.dimTour, style: FillStyle(eoFill: true))
                RoundedRectangle(cornerRadius: 14).stroke(GC.coral, lineWidth: 3)
                    .frame(width: s.width, height: s.height)
                    .offset(x: s.minX, y: s.minY)
            }
        } else {
            (g.kind == .tour ? GC.dimTour : GC.dimCard)
        }
    }

    private var cardWidth: CGFloat {
        switch g.kind {
        case .news: return small ? 600 : 760
        case .welcome: return small ? 440 : 560
        default: return small ? 480 : 560
        }
    }

    /// Al lado de lo marcado: derecha, izquierda, abajo o arriba (el primero que entra). Si no, abajo o arriba de la pantalla.
    private func place(_ spot: CGRect?, _ size: CGSize) -> CGSize {
        let cw = min(cardWidth, size.width - 24), ch = cardSize.height > 0 ? cardSize.height : (small ? 170 : 230)
        let W = size.width, H = size.height
        let gap: CGFloat = small ? 10 : 18, m: CGFloat = 8
        guard g.kind == .tour, let s = spot else { return CGSize(width: (W - cw) / 2, height: max(m, (H - ch) / 2)) }
        func cy() -> CGFloat { min(max(m, s.midY - ch / 2), max(m, H - m - ch)) }
        func cx() -> CGFloat { min(max(m, s.midX - cw / 2), max(m, W - m - cw)) }
        if s.maxX + gap + cw <= W - m { return CGSize(width: s.maxX + gap, height: cy()) }
        if s.minX - gap - cw >= m { return CGSize(width: s.minX - gap - cw, height: cy()) }
        if s.maxY + gap + ch <= H - m { return CGSize(width: cx(), height: s.maxY + gap) }
        if s.minY - gap - ch >= m { return CGSize(width: cx(), height: s.minY - gap - ch) }
        return CGSize(width: (W - cw) / 2, height: s.midY < H / 2 ? H - m - ch : m)
    }

    @ViewBuilder
    private func card(_ size: CGSize) -> some View {
        let w = min(cardWidth, size.width - 24)
        switch g.kind {
        case .welcome: welcome.frame(width: w)
        case .news: news.frame(width: w)
        default: stepCard.frame(width: w)
        }
    }

    private func textButton(_ s: String, _ size: CGFloat, _ action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(L(s)).font(bf(size)).kerning(1.2).foregroundColor(GC.muted).lineLimit(1).fixedSize().padding(.vertical, 8).padding(.trailing, 6)
        }.buttonStyle(.plain)
    }

    private func pillButton(_ s: String, fill: Color?, ink: Color, h: CGFloat, size: CGFloat, dimmed: Bool = false, _ action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(L(s)).font(bf(size)).kerning(1).foregroundColor(ink).lineLimit(1).fixedSize()
                .padding(.horizontal, small ? 12 : 16).frame(height: h)
                .background(RoundedRectangle(cornerRadius: 12).fill(fill ?? Color.clear))
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(fill == nil ? GC.thumbLine : Color.clear))
        }
        .buttonStyle(.plain)
        .opacity(dimmed ? 0.4 : 1)
    }

    private func dots(_ n: Int, _ cur: Int, _ color: Color) -> some View {
        HStack(spacing: 4) {
            ForEach(0..<n, id: \.self) { i in
                RoundedRectangle(cornerRadius: 3).fill(i == cur ? color : GC.dot).frame(width: i == cur ? 14 : 6, height: 6)
            }
        }
        .frame(maxWidth: .infinity)
        .layoutPriority(-1)
    }

    private func thumb(_ art: String, w: CGFloat?, h: CGFloat) -> some View {
        GuideArtView(art: art).padding(6)
            .frame(width: w, height: h)
            .frame(maxWidth: w == nil ? .infinity : nil)
            .background(RoundedRectangle(cornerRadius: 12).fill(GC.thumb))
            .overlay(RoundedRectangle(cornerRadius: 12).stroke(GC.thumbLine))
    }

    private var welcome: some View {
        VStack(spacing: small ? 6 : 12) {
            GuideLogo().frame(width: small ? 64 : 96, height: small ? 32 : 50)
            Text(L("BIENVENIDO A AIRMIX")).font(bf(small ? 26 : 40)).kerning(2).foregroundColor(GC.text).lineLimit(1).minimumScaleFactor(0.7)
            Text(L("Te mostramos en un minuto todo lo que hay en pantalla.\nLo podés saltear y volver a verlo cuando quieras desde ⚙ AJUSTES → VER TUTORIAL."))
                .font(.system(size: small ? 12 : 16, weight: .medium)).foregroundColor(GC.body).multilineTextAlignment(.center)
                .lineSpacing(small ? 2 : 4).fixedSize(horizontal: false, vertical: true)
            Button { g.begin() } label: {
                Text(L("EMPEZAR  →")).font(bf(small ? 18 : 24)).kerning(2).foregroundColor(GC.coralInk)
                    .frame(maxWidth: .infinity).frame(height: small ? 44 : 64)
                    .background(RoundedRectangle(cornerRadius: 14).fill(GC.coral))
            }
            .buttonStyle(.plain)
            .padding(.top, small ? 4 : 12)
            textButton("OMITIR TUTORIAL", small ? 14 : 17) { g.skip() }
        }
        .padding(.horizontal, small ? 24 : 40).padding(.top, small ? 16 : 34).padding(.bottom, small ? 10 : 24)
        .background(RoundedRectangle(cornerRadius: 22).fill(GC.card))
        .overlay(RoundedRectangle(cornerRadius: 22).stroke(GC.coral, lineWidth: 2))
    }

    @ViewBuilder
    private var stepCard: some View {
        if let t = g.tour, let st = t.steps[safe: g.step] {
            let n = t.steps.count
            let last = g.step == n - 1
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .top, spacing: small ? 12 : 16) {
                    thumb(st.art, w: small ? 72 : 112, h: small ? 72 : 84)
                    VStack(alignment: .leading, spacing: small ? 2 : 2) {
                        Text(L(t.name.isEmpty ? "PASO \(g.step + 1) DE \(n)" : "\(t.name)  ·  \(g.step + 1) DE \(n)"))
                            .font(bf(small ? 12 : 14)).kerning(2).foregroundColor(GC.coral).lineLimit(1)
                        Text(L(st.title)).font(bf(small ? 21 : 28)).kerning(1).foregroundColor(GC.text).lineLimit(2).minimumScaleFactor(0.8)
                        Text(L(st.text)).font(.system(size: small ? 12 : 15, weight: .medium)).foregroundColor(GC.body)
                            .lineSpacing(small ? 1 : 3).fixedSize(horizontal: false, vertical: true).padding(.top, small ? 2 : 6)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                HStack(spacing: small ? 8 : 10) {
                    textButton("OMITIR TODO", small ? 13 : 16) { g.skip() }
                    dots(n, g.step, GC.coral)
                    pillButton("ANTERIOR", fill: nil, ink: GC.text, h: small ? 38 : 48, size: small ? 14 : 17, dimmed: g.step == 0) { g.prev() }
                    pillButton(last ? "LISTO ✓" : "SIGUIENTE  →", fill: GC.coral, ink: GC.coralInk, h: small ? 38 : 48, size: small ? 15 : 18) { g.next() }
                }
                .padding(.top, small ? 10 : 18)
            }
            .padding(.horizontal, small ? 16 : 22).padding(.top, small ? 14 : 20).padding(.bottom, small ? 10 : 16)
            .background(RoundedRectangle(cornerRadius: small ? 16 : 18).fill(GC.card))
            .overlay(RoundedRectangle(cornerRadius: small ? 16 : 18).stroke(GC.cardLine))
        }
    }

    @ViewBuilder
    private var news: some View {
        let items = Guide.news
        if let it = items[safe: g.newsIdx] {
            let n = items.count
            let last = g.newsIdx == n - 1
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 12) {
                    Text(L("NOVEDADES")).font(bf(small ? 13 : 16)).kerning(2).foregroundColor(GC.cyanInk)
                        .padding(.horizontal, 12).padding(.vertical, 4)
                        .background(RoundedRectangle(cornerRadius: 8).fill(GC.cyan))
                    Text(L("AIRMIX \(Guide.newsVersion)")).font(bf(small ? 14 : 18)).kerning(1).foregroundColor(GC.muted)
                    Spacer()
                    Text(L("\(g.newsIdx + 1) DE \(n)")).font(bf(small ? 12 : 15)).kerning(1.5).foregroundColor(GC.muted)
                }
                thumb(it.art, w: nil, h: small ? 96 : 270).padding(.top, small ? 10 : 18)
                Text(L(it.title)).font(bf(small ? 20 : 32)).kerning(1).foregroundColor(GC.text).lineLimit(1).minimumScaleFactor(0.7)
                    .padding(.top, small ? 10 : 18)
                Text(L(it.text)).font(.system(size: small ? 12 : 16, weight: .medium)).foregroundColor(GC.body)
                    .lineSpacing(small ? 2 : 4).fixedSize(horizontal: false, vertical: true)
                    .frame(minHeight: small ? 0 : 50, alignment: .topLeading).padding(.top, 6)
                HStack(spacing: small ? 8 : 10) {
                    textButton("OMITIR", small ? 13 : 16) { g.skip() }
                    dots(n, g.newsIdx, GC.cyan)
                    pillButton("ANTERIOR", fill: nil, ink: GC.text, h: small ? 38 : 52, size: small ? 14 : 17, dimmed: g.newsIdx == 0) { g.prev() }
                    pillButton(last ? "LISTO ✓" : "SIGUIENTE  →", fill: GC.cyan, ink: GC.cyanInk, h: small ? 38 : 52, size: small ? 15 : 19) { g.next() }
                }
                .padding(.top, small ? 10 : 18)
            }
            .padding(.horizontal, small ? 18 : 30).padding(.top, small ? 14 : 26).padding(.bottom, small ? 10 : 20)
            .background(RoundedRectangle(cornerRadius: 22).fill(GC.card))
            .overlay(RoundedRectangle(cornerRadius: 22).stroke(GC.cyan, lineWidth: 2))
        }
    }
}

/// Curva del logo para la bienvenida (mismo trazo que el diseño).
struct GuideLogo: View {
    var body: some View {
        Canvas { ctx, size in
            let s = min(size.width / 46, size.height / 24)
            let ox = (size.width - 46 * s) / 2, oy = (size.height - 24 * s) / 2
            func pt(_ x: CGFloat, _ y: CGFloat) -> CGPoint { CGPoint(x: ox + x * s, y: oy + y * s) }
            var p = Path()
            p.move(to: pt(2, 20)); p.addLine(to: pt(12, 4)); p.addLine(to: pt(23, 17)); p.addLine(to: pt(32, 11)); p.addLine(to: pt(44, 20))
            ctx.stroke(p, with: .color(GC.coral), style: StrokeStyle(lineWidth: 3 * s, lineCap: .round, lineJoin: .round))
            ctx.fill(Path(ellipseIn: CGRect(x: ox + 9 * s, y: oy + 1 * s, width: 6 * s, height: 6 * s)), with: .color(.white))
            ctx.fill(Path(ellipseIn: CGRect(x: ox + 41.5 * s, y: oy + 17.5 * s, width: 5 * s, height: 5 * s)), with: .color(.white))
        }
    }
}
