import SwiftUI

extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 0xff) / 255, green: Double((hex >> 8) & 0xff) / 255, blue: Double(hex & 0xff) / 255)
    }
}

/// Un juego de colores (oscuro o claro). Se crean una sola vez: nada de asignaciones al dibujar.
struct Palette {
    let bg: Color
    let top: Color
    let panel: Color
    let surface: Color
    let surface2: Color
    let line: Color
    let graph: Color
    let strip: Color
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

    static let dark = Palette(
        bg: Color(hex: 0x0F1216),
        top: Color(hex: 0x0B0E11),
        panel: Color(hex: 0x161B21),
        surface: Color(hex: 0x1C222A),
        surface2: Color(hex: 0x252D37),
        line: Color(hex: 0x2E3743),
        graph: Color(hex: 0x0C0F13),
        strip: Color(hex: 0x141920),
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
        // canales, AUX, FX RTN, buses, matrices, FX sends, DCA, MAIN
        sector: [Color(hex: 0xFF7A45), Color(hex: 0xC764E8), Color(hex: 0x2EC4B6), Color(hex: 0x4CC9F0),
                 Color(hex: 0x8C9EFF), Color(hex: 0xFFB547), Color(hex: 0xF06292), Color(hex: 0xE8EDF2)]
    )

    /// Para shows de día al sol: los mismos tonos, más oscuros, sobre blanco.
    static let light = Palette(
        bg: Color(hex: 0xE9EDF1),
        top: Color(hex: 0xDCE2E8),
        panel: Color(hex: 0xF3F5F8),
        surface: Color(hex: 0xFFFFFF),
        surface2: Color(hex: 0xDDE3EA),
        line: Color(hex: 0xAEB9C4),
        graph: Color(hex: 0xFFFFFF),
        strip: Color(hex: 0xF8FAFB),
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
        sector: [Color(hex: 0xC2410C), Color(hex: 0x8E2DB0), Color(hex: 0x0B776C), Color(hex: 0x0A6E94),
                 Color(hex: 0x4454C4), Color(hex: 0x965300), Color(hex: 0xB81F56), Color(hex: 0x161B21)]
    )
}

/// Tema (Joaquín, 22/12/2026): OSCURO (por defecto) o CLARO. Se elige en ESCENAS (☾ / ☀) y queda guardado.
/// Al cambiar se rearma la pantalla (ContentView) sin cortar la conexión.
final class Theme: ObservableObject {
    static let shared = Theme()
    @Published private(set) var light = false

    private init() {
        light = UserDefaults.standard.bool(forKey: "light")
        C.p = light ? .light : .dark
    }

    func set(_ on: Bool) {
        UserDefaults.standard.set(on, forKey: "light")
        C.p = on ? .light : .dark
        if on != light { light = on }
    }
}

/// Paleta AirMix según el tema (mismos valores que C en Ui.kt).
enum C {
    static var p = Palette.dark
    static var isLight: Bool { Theme.shared.light }
    static var scheme: ColorScheme { isLight ? .light : .dark }
    /// Tinta oscura para escribir sobre los colores de la consola (igual en los dos temas).
    static let ink = Color(hex: 0x0B0E11)

    static var bg: Color { p.bg }
    static var top: Color { p.top }
    static var panel: Color { p.panel }
    static var surface: Color { p.surface }
    static var surface2: Color { p.surface2 }
    static var line: Color { p.line }
    static var graph: Color { p.graph }
    static var strip: Color { p.strip }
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
        switch style {
        case .light, .mute, .small: return C.surface2
        default: return .clear
        }
    }

    private var stroke: Color {
        if active { return style == .tab ? activeColor : .clear }
        switch style {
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
                .background(RoundedRectangle(cornerRadius: style == .tab ? 8 : 10).fill(bg))
                .overlay(RoundedRectangle(cornerRadius: style == .tab ? 8 : 10).stroke(stroke, lineWidth: 1))
                .contentShape(Rectangle())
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

    init(_ text: String, addr: String, invert: Bool = false, color: Color = C.accent, style: PillStyle = .light, size: CGFloat = 15) {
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
        Pill(text: text, active: active, activeColor: color, style: style, size: size) {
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
        .background(RoundedRectangle(cornerRadius: 10).fill(C.surface2))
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
            .background(RoundedRectangle(cornerRadius: 10).fill(C.surface2))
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
        let n = name.value?.stringValue ?? ""
        Text(n.isEmpty ? fallback : n)
            .font(bf(height < 30 ? 12 : 14))
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .padding(.horizontal, 4)
            .frame(maxWidth: .infinity, minHeight: height, maxHeight: height)
            .foregroundColor(filled ? C.scribbleInk(c) : (c == 8 ? C.text : base))
            .background(RoundedRectangle(cornerRadius: 8).fill(filled ? C.scribbleFill(c) : Color.clear))
            .overlay(RoundedRectangle(cornerRadius: 8).stroke(filled ? (C.isLight && c == 7 ? C.line : Color.clear) : (c == 8 ? C.dim : base), lineWidth: 1.5))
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
        .background(RoundedRectangle(cornerRadius: 14).fill(C.surface))
    }
}
