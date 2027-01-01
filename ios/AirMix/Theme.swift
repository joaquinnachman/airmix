import SwiftUI

extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 0xff) / 255, green: Double((hex >> 8) & 0xff) / 255, blue: Double(hex & 0xff) / 255)
    }
}

/// Un juego de colores por SKIN. Se crean una sola vez: nada de asignaciones al dibujar.
struct Palette {
    // SKINS:BEGIN paletas (generado por tools/skins/gen.py: no editar a mano)
    let bg: Color
    let top: Color
    let panel: Color
    let surface: Color
    let surface2: Color
    let line: Color
    let graph: Color
    let strip: Color
    let stripHi: Color
    let stripLo: Color
    let stripMaster: Color
    let accent: Color
    let sends: Color
    let mute: Color
    let solo: Color
    let text: Color
    let dim: Color
    let grid: Color
    let green: Color
    let yellow: Color
    let red: Color
    let meterGreen: Color
    let meterYellow: Color
    let meterRed: Color
    let meterBg: Color
    let meterScale: Color
    let tick: Color
    let fill: Color
    let cap: Color
    let capShade: Color
    let capDrag: Color
    let panDot: Color
    let knobBg: Color
    let knobFace: Color
    let chipOff: Color
    let badge: Color
    let okBg: Color
    let okLine: Color
    let warmBg: Color
    let warmSub: Color
    let warmText: Color
    let coolBg: Color
    let coolSub: Color
    let coolText: Color
    let tile: Color
    let tileLine: Color
    let tileOn: Color
    let radarBg: Color
    let radarGrid: Color
    let radarEdge: Color
    let sector: [Color]

    /// GRAFITO, CLARO, VINTAGE, BRINDIS, NEÓN.
    static let all: [Palette] = [graphite, light, vintage, toast, neon]
    static let graphite = Palette(
        bg: Color(hex: 0x0F1216),
        top: Color(hex: 0x0B0E11),
        panel: Color(hex: 0x161B21),
        surface: Color(hex: 0x1C222A),
        surface2: Color(hex: 0x252D37),
        line: Color(hex: 0x2E3743),
        graph: Color(hex: 0x0C0F13),
        strip: Color(hex: 0x141920),
        stripHi: Color(hex: 0x1C232C),
        stripLo: Color(hex: 0x10141A),
        stripMaster: Color(hex: 0x181E26),
        accent: Color(hex: 0xFF7A45),
        sends: Color(hex: 0x4CC9F0),
        mute: Color(hex: 0xE5484D),
        solo: Color(hex: 0xF5C542),
        text: Color(hex: 0xE8EDF2),
        dim: Color(hex: 0x8A96A3),
        grid: Color(hex: 0x1F262F),
        green: Color(hex: 0x3DD68C),
        yellow: Color(hex: 0xF5C542),
        red: Color(hex: 0xE5484D),
        meterGreen: Color(hex: 0x3DD68C),
        meterYellow: Color(hex: 0xF5C542),
        meterRed: Color(hex: 0xE5484D),
        meterBg: Color(hex: 0x0A0D10),
        meterScale: Color(hex: 0x4F9E78),
        tick: Color(hex: 0x66727F),
        fill: Color(hex: 0x5B6775),
        cap: Color(hex: 0xE8EDF2),
        capShade: Color(hex: 0xB9C2CC),
        capDrag: Color(hex: 0xFFFFFF),
        panDot: Color(hex: 0xE8EDF2),
        knobBg: Color(hex: 0x2A323C),
        knobFace: Color(hex: 0x1C222A),
        chipOff: Color(hex: 0x2E3743),
        badge: Color(hex: 0x0C2A36),
        okBg: Color(hex: 0x0F1F17),
        okLine: Color(hex: 0x1F5A3D),
        warmBg: Color(hex: 0x17130F),
        warmSub: Color(hex: 0xD9B9A6),
        warmText: Color(hex: 0xB9A99D),
        coolBg: Color(hex: 0x0F171D),
        coolSub: Color(hex: 0xA9D4E6),
        coolText: Color(hex: 0x8FA6B2),
        tile: Color(hex: 0x141C23),
        tileLine: Color(hex: 0x24313A),
        tileOn: Color(hex: 0x12303D),
        radarBg: Color(hex: 0x121519),
        radarGrid: Color(hex: 0x23272F),
        radarEdge: Color(hex: 0x2A2F38),
        sector: [Color(hex: 0xFF7A45), Color(hex: 0xC764E8), Color(hex: 0x2EC4B6), Color(hex: 0x4CC9F0), Color(hex: 0x8C9EFF), Color(hex: 0xFFB547), Color(hex: 0xF06292), Color(hex: 0xE8EDF2)]
    )
    static let light = Palette(
        bg: Color(hex: 0xE9EDF1),
        top: Color(hex: 0xDCE2E8),
        panel: Color(hex: 0xF3F5F8),
        surface: Color(hex: 0xFFFFFF),
        surface2: Color(hex: 0xDDE3EA),
        line: Color(hex: 0xAEB9C4),
        graph: Color(hex: 0xFFFFFF),
        strip: Color(hex: 0xF8FAFB),
        stripHi: Color(hex: 0xFFFFFF),
        stripLo: Color(hex: 0xF4F7F9),
        stripMaster: Color(hex: 0xFFFFFF),
        accent: Color(hex: 0xC2410C),
        sends: Color(hex: 0x0A6E94),
        mute: Color(hex: 0xD3232B),
        solo: Color(hex: 0xF5B301),
        text: Color(hex: 0x161B21),
        dim: Color(hex: 0x505B67),
        grid: Color(hex: 0xE0E5EA),
        green: Color(hex: 0x0F7A47),
        yellow: Color(hex: 0x8A5A00),
        red: Color(hex: 0xC4212A),
        meterGreen: Color(hex: 0x1FA866),
        meterYellow: Color(hex: 0xE8A600),
        meterRed: Color(hex: 0xD3232B),
        meterBg: Color(hex: 0xCBD3DB),
        meterScale: Color(hex: 0x23744C),
        tick: Color(hex: 0x697582),
        fill: Color(hex: 0x5B6775),
        cap: Color(hex: 0x2B333D),
        capShade: Color(hex: 0x12161B),
        capDrag: Color(hex: 0x000000),
        panDot: Color(hex: 0x161B21),
        knobBg: Color(hex: 0xCFD7DE),
        knobFace: Color(hex: 0xEEF1F4),
        chipOff: Color(hex: 0xC6CFD8),
        badge: Color(hex: 0xD3ECF5),
        okBg: Color(hex: 0xDDF3E7),
        okLine: Color(hex: 0x6FBF97),
        warmBg: Color(hex: 0xFFF5EE),
        warmSub: Color(hex: 0x8A4522),
        warmText: Color(hex: 0x6A5648),
        coolBg: Color(hex: 0xEFF8FC),
        coolSub: Color(hex: 0x1D627F),
        coolText: Color(hex: 0x4A606B),
        tile: Color(hex: 0xFFFFFF),
        tileLine: Color(hex: 0xB9CCD7),
        tileOn: Color(hex: 0xCFEAF5),
        radarBg: Color(hex: 0xFFFFFF),
        radarGrid: Color(hex: 0xDAE0E6),
        radarEdge: Color(hex: 0xB9C3CD),
        sector: [Color(hex: 0xC2410C), Color(hex: 0x8E2DB0), Color(hex: 0x0B776C), Color(hex: 0x0A6E94), Color(hex: 0x4454C4), Color(hex: 0x965300), Color(hex: 0xB81F56), Color(hex: 0x161B21)]
    )
    static let vintage = Palette(
        bg: Color(hex: 0xD9C49C),
        top: Color(hex: 0xD1B988),
        panel: Color(hex: 0xE6D5B2),
        surface: Color(hex: 0xF5EBD3),
        surface2: Color(hex: 0xE3D0A8),
        line: Color(hex: 0xA98A58),
        graph: Color(hex: 0xFFF8E6),
        strip: Color(hex: 0xF0E3C6),
        stripHi: Color(hex: 0xFAF1DC),
        stripLo: Color(hex: 0xE4D2AA),
        stripMaster: Color(hex: 0xFAF2DF),
        accent: Color(hex: 0x9E2C14),
        sends: Color(hex: 0x1D4F85),
        mute: Color(hex: 0xC0271D),
        solo: Color(hex: 0xF0AE1A),
        text: Color(hex: 0x2B1A0E),
        dim: Color(hex: 0x55402A),
        grid: Color(hex: 0xE2D2AE),
        green: Color(hex: 0x2A5A1C),
        yellow: Color(hex: 0x704500),
        red: Color(hex: 0xA52017),
        meterGreen: Color(hex: 0x6DBE45),
        meterYellow: Color(hex: 0xF2B632),
        meterRed: Color(hex: 0xE23B24),
        meterBg: Color(hex: 0x2A1C10),
        meterScale: Color(hex: 0x4A6420),
        tick: Color(hex: 0x75593A),
        fill: Color(hex: 0x75593A),
        cap: Color(hex: 0x3A322B),
        capShade: Color(hex: 0x0E0B08),
        capDrag: Color(hex: 0x000000),
        panDot: Color(hex: 0x2B1A0E),
        knobBg: Color(hex: 0xC9B083),
        knobFace: Color(hex: 0xF5EBD3),
        chipOff: Color(hex: 0xCDB78C),
        badge: Color(hex: 0xD3E0D4),
        okBg: Color(hex: 0xE2E8C4),
        okLine: Color(hex: 0x8BA35A),
        warmBg: Color(hex: 0xF8E9D2),
        warmSub: Color(hex: 0x8A3A1C),
        warmText: Color(hex: 0x5F4630),
        coolBg: Color(hex: 0xE6E9DC),
        coolSub: Color(hex: 0x1D4F85),
        coolText: Color(hex: 0x4A5650),
        tile: Color(hex: 0xFAF2DF),
        tileLine: Color(hex: 0xBFA677),
        tileOn: Color(hex: 0xCFDED2),
        radarBg: Color(hex: 0xF5EBD3),
        radarGrid: Color(hex: 0xDCC9A0),
        radarEdge: Color(hex: 0xB99C6A),
        sector: [Color(hex: 0x9E2C14), Color(hex: 0x7B2D6B), Color(hex: 0x155845), Color(hex: 0x1D4F85), Color(hex: 0x4A4A9A), Color(hex: 0x754200), Color(hex: 0x9E2350), Color(hex: 0x2B1A0E)]
    )
    static let toast = Palette(
        bg: Color(hex: 0x050505),
        top: Color(hex: 0x000000),
        panel: Color(hex: 0x0D0C09),
        surface: Color(hex: 0x14120D),
        surface2: Color(hex: 0x1D1A12),
        line: Color(hex: 0x5C4A22),
        graph: Color(hex: 0x050505),
        strip: Color(hex: 0x0B0A08),
        stripHi: Color(hex: 0x1A160C),
        stripLo: Color(hex: 0x000000),
        stripMaster: Color(hex: 0x15120A),
        accent: Color(hex: 0xE3B94F),
        sends: Color(hex: 0x9CCBE0),
        mute: Color(hex: 0xE5484D),
        solo: Color(hex: 0xFFE45C),
        text: Color(hex: 0xFBF3DC),
        dim: Color(hex: 0xA3946F),
        grid: Color(hex: 0x1D1A12),
        green: Color(hex: 0x3DD68C),
        yellow: Color(hex: 0xF5C542),
        red: Color(hex: 0xE5484D),
        meterGreen: Color(hex: 0x3DD68C),
        meterYellow: Color(hex: 0xF5C542),
        meterRed: Color(hex: 0xE5484D),
        meterBg: Color(hex: 0x1F1B11),
        meterScale: Color(hex: 0x4F9E78),
        tick: Color(hex: 0x7D6F4C),
        fill: Color(hex: 0x6B5D3A),
        cap: Color(hex: 0xF6DC8E),
        capShade: Color(hex: 0xA87B22),
        capDrag: Color(hex: 0xFFF2C0),
        panDot: Color(hex: 0xF6DC8E),
        knobBg: Color(hex: 0x2A2414),
        knobFace: Color(hex: 0x14120D),
        chipOff: Color(hex: 0x3A3018),
        badge: Color(hex: 0x1F2A30),
        okBg: Color(hex: 0x0F1F17),
        okLine: Color(hex: 0x1F5A3D),
        warmBg: Color(hex: 0x120E05),
        warmSub: Color(hex: 0xE6CF94),
        warmText: Color(hex: 0xB5A47A),
        coolBg: Color(hex: 0x0A0D0F),
        coolSub: Color(hex: 0xBFDCE8),
        coolText: Color(hex: 0x8E9FA6),
        tile: Color(hex: 0x0F0E0A),
        tileLine: Color(hex: 0x4A3C1C),
        tileOn: Color(hex: 0x1B2B33),
        radarBg: Color(hex: 0x0D0C09),
        radarGrid: Color(hex: 0x2A2414),
        radarEdge: Color(hex: 0x5C4A22),
        sector: [Color(hex: 0xE3B94F), Color(hex: 0xD59AE0), Color(hex: 0x7FD1B5), Color(hex: 0x9CCBE0), Color(hex: 0xB3B4F0), Color(hex: 0xF0965A), Color(hex: 0xF08FAE), Color(hex: 0xFBF3DC)]
    )
    static let neon = Palette(
        bg: Color(hex: 0x0A0420),
        top: Color(hex: 0x06021A),
        panel: Color(hex: 0x120832),
        surface: Color(hex: 0x1A0D45),
        surface2: Color(hex: 0x261262),
        line: Color(hex: 0x5B2FB8),
        graph: Color(hex: 0x05021A),
        strip: Color(hex: 0x100730),
        stripHi: Color(hex: 0x200E5C),
        stripLo: Color(hex: 0x0A0420),
        stripMaster: Color(hex: 0x1B0C4A),
        accent: Color(hex: 0xFF2FD0),
        sends: Color(hex: 0x19E3FF),
        mute: Color(hex: 0xFF3355),
        solo: Color(hex: 0xFFE600),
        text: Color(hex: 0xF4EEFF),
        dim: Color(hex: 0xA996DD),
        grid: Color(hex: 0x1D0F4D),
        green: Color(hex: 0x2BFF9E),
        yellow: Color(hex: 0xFFE53D),
        red: Color(hex: 0xFF3355),
        meterGreen: Color(hex: 0x1CFF8F),
        meterYellow: Color(hex: 0xFFE53D),
        meterRed: Color(hex: 0xFF3355),
        meterBg: Color(hex: 0x03010F),
        meterScale: Color(hex: 0x2FB98A),
        tick: Color(hex: 0x7E69BE),
        fill: Color(hex: 0x5B2FB8),
        cap: Color(hex: 0x0A0420),
        capShade: Color(hex: 0x0A0420),
        capDrag: Color(hex: 0x2A1468),
        panDot: Color(hex: 0x19E3FF),
        knobBg: Color(hex: 0x2E1778),
        knobFace: Color(hex: 0x120832),
        chipOff: Color(hex: 0x35208A),
        badge: Color(hex: 0x0B2A5A),
        okBg: Color(hex: 0x06302B),
        okLine: Color(hex: 0x14A37A),
        warmBg: Color(hex: 0x220733),
        warmSub: Color(hex: 0xFF9BE8),
        warmText: Color(hex: 0xC9A3D8),
        coolBg: Color(hex: 0x071642),
        coolSub: Color(hex: 0x8FEFFF),
        coolText: Color(hex: 0x94A9E0),
        tile: Color(hex: 0x140A3C),
        tileLine: Color(hex: 0x4527A0),
        tileOn: Color(hex: 0x0B3A66),
        radarBg: Color(hex: 0x0E0630),
        radarGrid: Color(hex: 0x2A1670),
        radarEdge: Color(hex: 0x5B2FB8),
        sector: [Color(hex: 0xFF2FD0), Color(hex: 0xB26BFF), Color(hex: 0x1CFFC4), Color(hex: 0x19E3FF), Color(hex: 0x8C9BFF), Color(hex: 0xFFB300), Color(hex: 0xFF7A9E), Color(hex: 0xF4EEFF)]
    )
    // SKINS:END paletas
}

/// SKIN (Joaquín, 01/01/2027: "que sean más distintas entre sí, fuerte"): además de los colores cambian las formas
/// (redondeo, botones, tiras, tapa del fader, riel y medidores). Mismos valores que Skin en Ui.kt.
enum Skin {
    static let graphite = 0
    static let light = 1
    static let vintage = 2
    static let toast = 3
    static let neon = 4
    static let names = ["GRAFITO", "CLARO", "VINTAGE", "BRINDIS", "NEÓN"]
    private static let radius: [CGFloat] = [1, 1.7, 0.35, 0.1, 1.4]
    private static let stripRadii: [CGFloat] = [8, 14, 3, 0, 14]
    private static let tracks: [CGFloat] = [6, 9, 5, 2.5, 4]

    static func r(_ v: CGFloat) -> CGFloat { v * radius[C.skin] }
    static var stripRadius: CGFloat { stripRadii[C.skin] }
    /// Ancho del riel del fader.
    static var track: CGFloat { tracks[C.skin] }
    /// Botones apagados con contorno en vez de relleno.
    static var outline: Bool { C.skin >= toast }
    /// Medidores en segmentos (LED).
    static var led: Bool { C.skin == vintage || C.skin == neon }
}

/// Skin elegido (⚙ AJUSTES → SKIN); queda guardado. Al cambiar se rearma la pantalla (ContentView) sin cortar la conexión.
final class Theme: ObservableObject {
    static let shared = Theme()
    @Published private(set) var skin = 0

    private init() {
        let d = UserDefaults.standard
        // Hasta 0.6.6 había solo oscuro / claro ("light").
        let s = d.object(forKey: "skin") != nil ? d.integer(forKey: "skin") : (d.bool(forKey: "light") ? Skin.light : Skin.graphite)
        skin = min(max(s, 0), Skin.names.count - 1)
        C.use(skin)
    }

    func set(_ s: Int) {
        UserDefaults.standard.set(s, forKey: "skin")
        C.use(s)
        if s != skin { skin = s }
    }
}

/// Paleta AirMix según el tema (mismos valores que C en Ui.kt).
enum C {
    static var p = Palette.graphite
    private(set) static var skin = 0
    static func use(_ s: Int) { skin = s; p = Palette.all[s] }
    /// Dibuja algo con los colores y formas de otro skin (las muestras del selector). Solo en el hilo principal.
    static func with(_ s: Int, _ draw: () -> Void) {
        let keep = skin
        use(s)
        draw()
        use(keep)
    }
    /// Skins de fondo claro (texto oscuro): CLARO y VINTAGE.
    static var isLight: Bool { skin == Skin.light || skin == Skin.vintage }
    static var scheme: ColorScheme { isLight ? .light : .dark }
    /// Tinta oscura para escribir sobre los colores de la consola (igual en los dos temas).
    static let ink = Color(hex: 0x0B0E11)

    // SKINS:BEGIN accesos (generado por tools/skins/gen.py: no editar a mano)
    static var bg: Color { p.bg }
    static var top: Color { p.top }
    static var panel: Color { p.panel }
    static var surface: Color { p.surface }
    static var surface2: Color { p.surface2 }
    static var line: Color { p.line }
    static var graph: Color { p.graph }
    static var strip: Color { p.strip }
    static var stripHi: Color { p.stripHi }
    static var stripLo: Color { p.stripLo }
    static var stripMaster: Color { p.stripMaster }
    static var accent: Color { p.accent }
    static var sends: Color { p.sends }
    static var mute: Color { p.mute }
    static var solo: Color { p.solo }
    static var text: Color { p.text }
    static var dim: Color { p.dim }
    static var grid: Color { p.grid }
    static var green: Color { p.green }
    static var yellow: Color { p.yellow }
    static var red: Color { p.red }
    static var meterGreen: Color { p.meterGreen }
    static var meterYellow: Color { p.meterYellow }
    static var meterRed: Color { p.meterRed }
    static var meterBg: Color { p.meterBg }
    static var meterScale: Color { p.meterScale }
    static var tick: Color { p.tick }
    static var fill: Color { p.fill }
    static var cap: Color { p.cap }
    static var capShade: Color { p.capShade }
    static var capDrag: Color { p.capDrag }
    static var panDot: Color { p.panDot }
    static var knobBg: Color { p.knobBg }
    static var knobFace: Color { p.knobFace }
    static var chipOff: Color { p.chipOff }
    static var badge: Color { p.badge }
    static var okBg: Color { p.okBg }
    static var okLine: Color { p.okLine }
    static var warmBg: Color { p.warmBg }
    static var warmSub: Color { p.warmSub }
    static var warmText: Color { p.warmText }
    static var coolBg: Color { p.coolBg }
    static var coolSub: Color { p.coolSub }
    static var coolText: Color { p.coolText }
    static var tile: Color { p.tile }
    static var tileLine: Color { p.tileLine }
    static var tileOn: Color { p.tileOn }
    static var radarBg: Color { p.radarBg }
    static var radarGrid: Color { p.radarGrid }
    static var radarEdge: Color { p.radarEdge }
    // SKINS:END accesos

    /// Texto legible encima de un color de relleno (botones prendidos).
    static func on(_ bg: Color) -> Color {
        if bg == mute { return .white }
        return isLight && bg != solo ? .white : ink
    }

    static let scribble: [Color] = [
        Color(hex: 0x2E3743), Color(hex: 0xE5484D), Color(hex: 0x3DD68C), Color(hex: 0xF5C542),
        Color(hex: 0x4C8DF6), Color(hex: 0xC764E8), Color(hex: 0x4CC9F0), Color(hex: 0xE8EDF2)
    ]
    /// Los mismos colores para usar como texto, borde o fader en el tema claro (se leen sobre blanco).
    static let scribbleOnLight: [Color] = [
        Color(hex: 0x505B67), Color(hex: 0xC4212A), Color(hex: 0x0F7A47), Color(hex: 0x8A5A00),
        Color(hex: 0x1F5BC4), Color(hex: 0x8E2DB0), Color(hex: 0x0A6E94), Color(hex: 0x3A4450)
    ]
    /// Los mismos, aclarados, para la letra de los nombres en NEÓN.
    static let scribbleTube: [Color] = [Color(hex: 0x81878E), Color(hex: 0xEF9194), Color(hex: 0x8AE6BA), Color(hex: 0xF9DC8D), Color(hex: 0x93BAF9), Color(hex: 0xDDA2F1), Color(hex: 0x93DEF6), Color(hex: 0xF1F4F7)]
    /// Color de la consola legible sobre el fondo de la app (texto, borde, fader), según el tema.
    static func scribbleText(_ c: Int) -> Color { isLight ? scribbleOnLight[c % 8] : scribble[c % 8] }
    /// Relleno de un nombre con ese color ("Apagado" cambia con el tema).
    static func scribbleFill(_ c: Int) -> Color { c % 8 == 0 ? chipOff : scribble[c % 8] }
    /// Texto encima de scribbleFill.
    static func scribbleInk(_ c: Int) -> Color { c % 8 == 0 ? text : [1, 4, 5].contains(c % 8) ? .white : ink }
}

/// Acento de color por sector. Mismo mapa que Sector en Ui.kt.
enum Sector {
    static func of(_ k: Kind) -> Color {
        let s = C.p.sector
        switch k {
        case .ch: return s[0]      // coral
        case .aux: return s[1]     // violeta
        case .rtn: return s[2]     // turquesa
        case .bus: return s[3]     // celeste
        case .mtx: return s[4]     // lavanda
        case .fxsend: return s[5]  // ámbar
        case .dca: return s[6]     // rosa
        case .lr: return s[7]      // blanco (en claro, negro)
        }
    }
}

func bf(_ size: CGFloat) -> Font { .system(size: size, weight: .bold) }

enum PillStyle { case nav, tab, light, mute, small, outline }

/// Zona de toque que se pasa del dibujo hacia los costados, arriba o abajo.
struct HitShape: Shape {
    var side: CGFloat = 0
    var up: CGFloat = 0
    var down: CGFloat = 0
    func path(in r: CGRect) -> Path { Path(CGRect(x: r.minX - side, y: r.minY - up, width: r.width + side * 2, height: r.height + up + down)) }
}

/// Botón base de toda la app.
struct Pill: View {
    let text: String
    var active = false
    var activeColor = C.accent
    var style: PillStyle = .light
    var size: CGFloat = 15
    /// Color del texto cuando no está activo (nil = el del estilo).
    var idleColor: Color? = nil
    /// Ícono dibujado antes del texto (o solo, si el texto está vacío). Toma el color del texto.
    var icon: IconKind? = nil
    /// Ícono después del texto (FAVS ★).
    var trailingIcon: IconKind? = nil
    /// Zona de toque más grande que el dibujo (nil = el botón).
    var hit: HitShape? = nil
    let action: () -> Void

    private var fg: Color {
        if !active, let c = idleColor { return c }
        if active {
            if style == .tab { return activeColor }
            return C.on(activeColor)
        }
        switch style {
        case .nav, .tab, .small: return C.dim
        default: return C.text
        }
    }

    private var bg: Color {
        if active { return style == .tab ? .clear : activeColor }
        // BRINDIS y NEÓN: los botones apagados van con contorno, sin relleno.
        if Skin.outline { return .clear }
        switch style {
        case .light, .mute, .small: return C.surface2
        default: return .clear
        }
    }

    private var stroke: Color {
        if active { return style == .tab ? activeColor : .clear }
        switch style {
        case .light, .small: return Skin.outline || C.skin == Skin.vintage ? C.line : .clear
        case .mute, .outline: return C.line
        default: return .clear
        }
    }

    var body: some View {
        Button(action: action) {
            HStack(spacing: size * 0.4) {
                if let i = icon { Icon(kind: i, size: size * 1.15, color: fg) }
                if !text.isEmpty {
                    Text(L(text))
                        .font(bf(size))
                        .multilineTextAlignment(.center)
                        .lineLimit(2)
                        .minimumScaleFactor(0.5)
                        .foregroundColor(fg)
                }
                if let i = trailingIcon { Icon(kind: i, size: size * 1.1, color: fg) }
            }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(RoundedRectangle(cornerRadius: Skin.r(style == .tab ? 8 : 10)).fill(bg))
                .overlay(RoundedRectangle(cornerRadius: Skin.r(style == .tab ? 8 : 10)).stroke(stroke, lineWidth: 1))
                .contentShape(hit ?? HitShape())
        }
        .buttonStyle(.plain)
        // Lector de pantalla: el estado prendido / apagado no depende solo del color.
        .accessibilityAddTraits(active ? .isSelected : [])
    }
}

/// Botón on/off ligado a un parámetro. invert = MUTE (activo cuando mix/on == 0).
struct ParamToggle: View {
    @ObservedObject var p: Param
    let text: String
    var invert = false
    var color = C.accent
    var style: PillStyle = .light
    var size: CGFloat = 15
    var hit: HitShape? = nil

    init(_ text: String, addr: String, invert: Bool = false, color: Color = C.accent, style: PillStyle = .light, size: CGFloat = 15, hit: HitShape? = nil) {
        self.hit = hit
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
        self.text = text
        self.invert = invert
        self.color = color
        self.style = style
        self.size = size
    }

    var body: some View {
        let x = p.int ?? (invert ? 1 : 0)
        let active = invert ? x == 0 : x != 0
        Pill(text: text, active: active, activeColor: color, style: style, size: size, hit: hit) {
            let cur = p.int ?? (invert ? 1 : 0)
            Store.shared.set(p.address, .i(cur != 0 ? 0 : 1))
        }
    }
}

/// ON/OFF para gate/dyn/eq.
struct OnOff: View {
    @ObservedObject var p: Param
    var size: CGFloat = 17
    init(addr: String, size: CGFloat = 17) {
        self.size = size
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
    }
    var body: some View {
        let on = (p.int ?? 0) != 0
        Pill(text: on ? "● ON" : "○ OFF", active: on, size: size) {
            Store.shared.set(p.address, .i(on ? 0 : 1))
        }
    }
}

/// Selector segmentado.
struct Choice: View {
    @ObservedObject var p: Param
    let labels: [String]
    init(addr: String, labels: [String]) {
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
        self.labels = labels
    }
    var body: some View {
        HStack(spacing: 0) {
            ForEach(Array(labels.enumerated()), id: \.offset) { i, l in
                Pill(text: l, active: p.int == i, style: .nav, size: 14) { Store.shared.set(p.address, .i(Int32(i))) }
                    .frame(width: 84, height: 38)
            }
        }
        .padding(3)
        .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.surface2))
    }
}

/// Selector de lista (menú).
struct ListSelector: View {
    @ObservedObject var p: Param
    let title: String
    let options: [String]
    init(_ title: String, addr: String, options: [String]) {
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
        self.title = title
        self.options = options
    }
    var body: some View {
        Menu {
            ForEach(Array(options.enumerated()), id: \.offset) { i, o in
                Button(L(o)) { Store.shared.set(p.address, .i(Int32(i))) }
            }
        } label: {
            VStack(alignment: .leading, spacing: 2) {
                Text(L("\(L(title))  ▾")).font(bf(12)).foregroundColor(C.dim)
                Text(p.int.flatMap { $0 >= 0 && $0 < options.count ? L(options[$0]) : nil } ?? "—").font(bf(16)).foregroundColor(C.text)
            }
            .padding(.horizontal, 14)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: Skin.r(10)).fill(C.surface2))
        }
    }
}

/// Un bit de una máscara (DCA / mute groups).
struct BitToggle: View {
    @ObservedObject var p: Param
    let text: String
    let bit: Int
    var color = C.accent
    init(_ text: String, addr: String, bit: Int, color: Color = C.accent) {
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
        self.text = text
        self.bit = bit
        self.color = color
    }
    var body: some View {
        let v = p.int ?? 0
        Pill(text: text, active: ((v >> bit) & 1) == 1, activeColor: color, size: 16) {
            Store.shared.set(p.address, .i(Int32(v ^ (1 << bit))))
        }
    }
}

/// Chip con el nombre y el color de scribble de la consola.
struct NameChip: View {
    @ObservedObject var name: Param
    @ObservedObject var color: Param
    let fallback: String
    var height: CGFloat = 34
    init(strip: Strip, height: CGFloat = 34) {
        self.height = height
        _name = ObservedObject(wrappedValue: Store.shared.param(strip.nameAddr))
        _color = ObservedObject(wrappedValue: Store.shared.param(strip.colorAddr))
        fallback = strip.title
    }
    var body: some View {
        let c = min(max(color.int ?? 0, 0), 15)
        let base = C.scribbleText(c)
        let filled = c < 8
        let tube = C.skin == Skin.neon && c >= 1 && c <= 7
        let n = name.value?.stringValue ?? ""
        Text(n.isEmpty ? fallback : n)
            .font(bf(height < 30 ? 12 : 14))
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .padding(.horizontal, 4)
            .frame(maxWidth: .infinity, minHeight: height, maxHeight: height)
            // NEÓN: cartel de tubo, borde y letra del color de la consola sobre fondo oscuro.
            .foregroundColor(tube ? C.scribbleTube[c] : filled ? C.scribbleInk(c) : (c == 8 ? C.text : base))
            .background(RoundedRectangle(cornerRadius: Skin.r(8)).fill(tube ? base.opacity(0.24) : filled ? C.scribbleFill(c) : Color.clear))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(8)).stroke(tube ? base : filled ? (C.isLight && c == 7 ? C.line : Color.clear) : (c == 8 ? C.dim : base), lineWidth: tube ? 2 : 1.5))
    }
}

/// dB de un fader, en texto.
struct DbLabel: View {
    @ObservedObject var p: Param
    let color: Color
    init(addr: String, color: Color) {
        _p = ObservedObject(wrappedValue: Store.shared.param(addr))
        self.color = color
    }
    var body: some View {
        Text(Fmt.faderDb(p.float ?? 0)).font(bf(13)).foregroundColor(color).lineLimit(1).minimumScaleFactor(0.3).allowsTightening(true)
    }
}

struct Card<Content: View>: View {
    let title: String
    @ViewBuilder let content: () -> Content
    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(L(title)).font(bf(12)).kerning(1.4).foregroundColor(C.dim)
            content()
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: Skin.r(14)).fill(C.surface))
    }
}
