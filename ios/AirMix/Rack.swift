import SwiftUI

/// EFECTOS como un rack de equipos (igual que Rack.kt): cada FX es un frente de 19" con orejas y tornillos,
/// un display con el nombre del efecto (tocarlo cambia el tipo) y todas sus perillas para editar ahí mismo.
enum RackColors {
    static let faceTop = Color(hex: 0x3A4049)
    static let faceBottom = Color(hex: 0x20252B)
    static let ear = Color(hex: 0x2B3037)
    static let edge = Color(hex: 0x4B525C)
    static let screw = Color(hex: 0x14171B)
    static let screwRing = Color(hex: 0x5A626D)
    static let lcdBg = Color(hex: 0x0B1410)
    static let lcdEdge = Color(hex: 0x22382A)
    static let lcdText = Color(hex: 0xFFB04A)
    static let skirt = Color(hex: 0x15181C)
    static let cap = Color(hex: 0x3C434C)
    static let capHi = Color(hex: 0x5B636E)
    static let tick = Color(hex: 0x8A929C)
}


/// Cada efecto con la cara del equipo que emula (pedido de Joaquín, 14/12/2026: "que se vean como el efecto
/// que se importa"). Colores del frente, del display y de las perillas por familia; sin marcas comerciales.
/// MISMA tabla en Rack.kt (FxLook).
struct FxLook {
    let top: Color, bottom: Color, ear: Color, edge: Color
    let lcdBg: Color, lcdEdge: Color, lcdText: Color
    let accent: Color, label: Color, cap: Color, capHi: Color, value: Color
    /// Rótulo chico del equipo (tipo de aparato), arriba del display.
    let tag: String

    private init(_ top: UInt32, _ bottom: UInt32, _ ear: UInt32, _ edge: UInt32, _ lcdBg: UInt32, _ lcdEdge: UInt32, _ lcdText: UInt32,
                 _ accent: UInt32, _ label: UInt32, _ cap: UInt32, _ capHi: UInt32, _ value: UInt32, _ tag: String) {
        self.top = Color(hex: top); self.bottom = Color(hex: bottom); self.ear = Color(hex: ear); self.edge = Color(hex: edge)
        self.lcdBg = Color(hex: lcdBg); self.lcdEdge = Color(hex: lcdEdge); self.lcdText = Color(hex: lcdText)
        self.accent = Color(hex: accent); self.label = Color(hex: label); self.cap = Color(hex: cap); self.capHi = Color(hex: capHi)
        self.value = Color(hex: value); self.tag = tag
    }

    static let reverb = FxLook(0x24344D, 0x131C2B, 0x1A2536, 0x3C5272, 0x06101C, 0x1E3550, 0x9FD3FF, 0x6FB8FF, 0xA9BCD6, 0x2E3B50, 0x4D6080, 0x9FD3FF, "DIGITAL REVERB")
    static let plate = FxLook(0xC9CDD2, 0x9EA4AC, 0x8D939B, 0xE2E5E9, 0x101418, 0x3B4148, 0xFFB04A, 0xD9472B, 0x2A2F36, 0x2A2F36, 0x4A5260, 0x2A2F36, "VINTAGE PLATE")
    static let vintage = FxLook(0xE3D9C2, 0xC4B796, 0xAFA27F, 0xF1E9D6, 0x1A1208, 0x4A3A1E, 0xFF8C3A, 0xB5472E, 0x3A2E1C, 0x1E1A14, 0x4A4236, 0x3A2E1C, "VINTAGE REVERB")
    static let roomv = FxLook(0x2A2A2C, 0x151516, 0x3A3A3D, 0x77777C, 0x0A0A0A, 0x333336, 0xE8E8EC, 0xC9C9CF, 0xBDBDC4, 0x3E3E42, 0x7A7A80, 0xE8E8EC, "VINTAGE ROOM")
    static let delay = FxLook(0x26352C, 0x141D17, 0x1C281F, 0x3F5847, 0x041008, 0x1C3A24, 0x7CFC9A, 0x55E07A, 0xA6C9B0, 0x2A3A30, 0x48604F, 0x7CFC9A, "STEREO DELAY")
    static let mod = FxLook(0x3E2948, 0x21152A, 0x2E1F36, 0x62467A, 0x12081A, 0x3A2450, 0xF2A6FF, 0xE27BFF, 0xCDB4DA, 0x3A2A46, 0x5E4772, 0xF2A6FF, "MODULATION")
    static let rotary = FxLook(0x7A4A26, 0x4A2B14, 0x3A2210, 0x9C6436, 0x140B04, 0x4A2E14, 0xFFC266, 0xFFB347, 0xF3D9B5, 0x2A1A0C, 0x5A3A1E, 0xFFC266, "ROTARY SPEAKER")
    static let combo = FxLook(0x1F3A3E, 0x102225, 0x172C2F, 0x3B6268, 0x041214, 0x1B3E42, 0x7FE9F0, 0x3FD3DC, 0xA8CDD0, 0x24403F, 0x3F6466, 0x7FE9F0, "MULTI FX")
    static let geq = FxLook(0xBFC4CA, 0x8F959D, 0x7D838B, 0xDDE1E5, 0x0B140D, 0x2E3B31, 0x5DF08A, 0x2FA65A, 0x23282E, 0x2B3036, 0x555D68, 0x23282E, "GRAPHIC EQ")
    static let tubeEq = FxLook(0x5E7687, 0x3F5161, 0x34444F, 0x8AA2B3, 0x0E1418, 0x34444F, 0xF4E6C4, 0xF4E6C4, 0xEDE2C6, 0x1C1E20, 0x45484C, 0xF4E6C4, "PROGRAM EQ")
    static let varimu = FxLook(0x6F7C70, 0x4A544B, 0x3E473F, 0x98A699, 0x10140F, 0x3A4539, 0xF7E7B0, 0xF7E7B0, 0xECE6CF, 0x1E201E, 0x4A4F4A, 0xF7E7B0, "VARI-MU COMPRESSOR")
    static let opto = FxLook(0xCFD2D6, 0xA4A9AF, 0x8E949B, 0xE6E8EB, 0x151515, 0x3F3F3F, 0xFFD27A, 0xC0392B, 0x2B2B2B, 0x1A1A1A, 0x444444, 0x2B2B2B, "OPTICAL LEVELER")
    static let fet = FxLook(0x1C1D20, 0x0E0F11, 0x2A2C30, 0x55595F, 0x05070A, 0x2E3238, 0x8FD0FF, 0x5DB2FF, 0xC7CCD3, 0x8A9099, 0xC9CED5, 0x8FD0FF, "FET LIMITER")
    static let dyn = FxLook(0x30343A, 0x1A1D21, 0x24272C, 0x4E545C, 0x0B1410, 0x22382A, 0xFFB04A, 0xFFB04A, 0xA9B1BA, 0x3C434C, 0x5B636E, 0xFFB04A, "DYNAMICS")
    static let enh = FxLook(0x2D3F55, 0x18232F, 0x203040, 0x4A6582, 0x07101A, 0x21374F, 0x8CE3FF, 0x42C8F5, 0xB3C6DA, 0x2A3A4D, 0x4A5F78, 0x8CE3FF, "ENHANCER")
    static let amp = FxLook(0x202020, 0x0E0E0E, 0x2C2C2C, 0xC8A24A, 0x120E06, 0x4A3A16, 0xFFD36B, 0xE3B34A, 0xE9D9A6, 0x111111, 0x3A3A3A, 0xFFD36B, "GUITAR AMP")
    static let pitch = FxLook(0x2B2320, 0x16110F, 0x221B18, 0x5A4438, 0x140A04, 0x4A2A14, 0xFF9A4A, 0xFF7A2E, 0xD8C2B2, 0x3A2E28, 0x5E4A40, 0xFF9A4A, "PITCH SHIFTER")

    static func of(_ abbr: String?) -> FxLook {
        switch abbr ?? "" {
        case "HALL", "AMBI", "ROOM", "CHAM", "GATE", "RVRS": return reverb
        case "PLAT", "RPLT": return plate
        case "VREV": return vintage
        case "VRM": return roomv
        case "DLY", "3TAP", "4TAP": return delay
        case "CRS", "FLNG", "PHAS", "DIMC", "FILT", "PAN", "SUB": return mod
        case "ROTA": return rotary
        case "D/RV", "CR/R", "FL/R", "D/CR", "D/FL", "MODD": return combo
        case "GEQ2", "GEQ", "TEQ2", "TEQ": return geq
        case "P1A", "P1A2", "PQ5", "PQ5S": return tubeEq
        case "FAC", "FAC1M", "FAC2": return varimu
        case "LEC", "LEC2": return opto
        case "ULC", "ULC2": return fet
        case "CMB", "CMB2", "LIM", "DES", "DES2", "WAVD": return dyn
        case "ENH", "ENH2", "EXC", "EXC2", "IMG", "EDI", "SON": return enh
        case "AMP", "AMP2", "DRV", "DRV2": return amp
        case "PIT", "PIT2": return pitch
        default: return dyn
        }
    }
}

/// Frente de rack: degradé metálico (con la cara del equipo cargado) + orejas con tornillos.
struct RackFace: View {
    let ear: CGFloat = 26
    var look: FxLook? = nil
    var body: some View {
        Canvas { ctx, size in
            let full = Path(roundedRect: CGRect(origin: .zero, size: size), cornerRadius: 6)
            ctx.fill(full, with: .linearGradient(Gradient(colors: [look?.top ?? RackColors.faceTop, look?.bottom ?? RackColors.faceBottom]),
                                                 startPoint: .zero, endPoint: CGPoint(x: 0, y: size.height)))
            // franja fina del color del equipo arriba del frente
            if let l = look { ctx.fill(Path(CGRect(x: ear, y: 3, width: size.width - 2 * ear, height: 2)), with: .color(l.accent)) }
            ctx.fill(Path(roundedRect: CGRect(x: 0, y: 0, width: ear, height: size.height), cornerRadius: 6), with: .color(look?.ear ?? RackColors.ear))
            ctx.fill(Path(roundedRect: CGRect(x: size.width - ear, y: 0, width: ear, height: size.height), cornerRadius: 6), with: .color(look?.ear ?? RackColors.ear))
            for x in [ear / 2, size.width - ear / 2] {
                for y in [CGFloat(18), size.height - 18] {
                    ctx.fill(Path(ellipseIn: CGRect(x: x - 6.5, y: y - 6.5, width: 13, height: 13)), with: .color(RackColors.screwRing))
                    ctx.fill(Path(ellipseIn: CGRect(x: x - 5, y: y - 5, width: 10, height: 10)), with: .color(RackColors.screw))
                    ctx.fill(Path(CGRect(x: x - 3, y: y - 0.75, width: 6, height: 1.5)), with: .color(RackColors.screwRing))
                }
            }
            ctx.stroke(full, with: .color(look?.edge ?? RackColors.edge), lineWidth: 1)
        }
    }
}

/// Perilla de equipo: nombre arriba, perilla con marcas y puntero, valor abajo en "display".
struct RackKnob: View {
    let spec: Spec
    var accent = C.accent
    var look: FxLook? = nil
    /// Rótulo cuando no hay look (RETORNO): el color de la cara del equipo, así se lee en todas.
    var labelColor = RackColors.tick
    @ObservedObject var p: Param
    @State private var start: Float?
    @State private var lastTap = Date.distantPast
    @State private var lastSent = -1

    init(_ spec: Spec, accent: Color = C.accent, look: FxLook? = nil, labelColor: Color = RackColors.tick) {
        self.spec = spec
        self.accent = accent
        self.look = look
        self.labelColor = labelColor
        _p = ObservedObject(wrappedValue: Store.shared.param(spec.addr))
    }

    private var pos: Float {
        if spec.steps > 1 { return min(max(Float(p.int ?? 0) / Float(spec.steps - 1), 0), 1) }
        return min(max(p.float ?? 0, 0), 1)
    }

    private func send(_ v: Float) {
        if spec.steps > 1 {
            let i = Int((v * Float(spec.steps - 1)).rounded())
            if i != lastSent { lastSent = i; Store.shared.set(spec.addr, .i(Int32(i))) }
        } else {
            Store.shared.set(spec.addr, .f(v))
        }
    }

    var body: some View {
        let pos = self.pos
        let text = spec.steps > 1 ? spec.fmt((pos * Float(spec.steps - 1)).rounded()) : spec.fmt(pos)
        VStack(spacing: 2) {
            // Si no entra, se achica la letra antes de cortar ("FEED LO CUT", "32.3 Hz", "BASS MULT" enteros).
            Text(L(spec.label)).font(bf(10)).foregroundColor(look?.label ?? labelColor).lineLimit(1).minimumScaleFactor(0.5)
                .allowsTightening(true).frame(maxWidth: .infinity).padding(.horizontal, 1)
            Canvas { ctx, size in
                let c = CGPoint(x: size.width / 2, y: size.height / 2)
                let r = min(size.width, size.height) / 2 - 2
                for k in 0...10 {
                    let a = (135 + Double(k) * 27) * .pi / 180
                    var t = Path()
                    t.move(to: CGPoint(x: c.x + CGFloat(cos(a)) * r * 0.86, y: c.y + CGFloat(sin(a)) * r * 0.86))
                    t.addLine(to: CGPoint(x: c.x + CGFloat(cos(a)) * r, y: c.y + CGFloat(sin(a)) * r))
                    ctx.stroke(t, with: .color(Float(k) / 10 <= pos + 0.001 ? (look?.accent ?? accent) : (look.map { $0.label.opacity(0.4) } ?? RackColors.tick)), style: StrokeStyle(lineWidth: 1.5, lineCap: .round))
                }
                func circle(_ rr: CGFloat, _ col: Color, dx: CGFloat = 0, dy: CGFloat = 0) {
                    ctx.fill(Path(ellipseIn: CGRect(x: c.x + dx - rr, y: c.y + dy - rr, width: rr * 2, height: rr * 2)), with: .color(col))
                }
                circle(r * 0.74, RackColors.skirt)
                circle(r * 0.6, look?.cap ?? RackColors.cap)
                circle(r * 0.3, look?.capHi ?? RackColors.capHi, dx: -r * 0.12, dy: -r * 0.14)
                circle(r * 0.42, look?.cap ?? RackColors.cap)
                let a = (135 + Double(pos) * 270) * .pi / 180
                var ptr = Path()
                ptr.move(to: CGPoint(x: c.x + CGFloat(cos(a)) * r * 0.2, y: c.y + CGFloat(sin(a)) * r * 0.2))
                ptr.addLine(to: CGPoint(x: c.x + CGFloat(cos(a)) * r * 0.66, y: c.y + CGFloat(sin(a)) * r * 0.66))
                ctx.stroke(ptr, with: .color(.white), style: StrokeStyle(lineWidth: 3, lineCap: .round))
            }
            Text(text).font(.system(size: 11, weight: .bold, design: .monospaced)).foregroundColor(look?.value ?? RackColors.lcdText)
                .lineLimit(1).minimumScaleFactor(0.5).allowsTightening(true).frame(maxWidth: .infinity)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(L(spec.label))
        .accessibilityValue(text)
        .accessibilityAdjustableAction { dir in
            let step: Float = spec.steps > 1 ? 1 / Float(spec.steps - 1) : 0.02
            lastSent = -1
            send(min(max(pos + (dir == .increment ? step : -step), 0), 1))
        }
        .padding(.vertical, 4)
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { g in
                    if start == nil { start = pos; lastSent = -1 }
                    send(min(max((start ?? 0) - Float(g.translation.height / 220), 0), 1))
                }
                .onEnded { g in
                    if abs(g.translation.height) < 4 {
                        if Date().timeIntervalSince(lastTap) < 0.35 {
                            lastSent = -1
                            send(spec.def)
                            lastTap = .distantPast
                        } else {
                            lastTap = Date()
                        }
                    }
                    start = nil
                }
        )
    }
}

/// Pantalla EFECTOS: un frente de rack por FX, uno abajo del otro.
struct RackView: View {
    @Environment(\.verticalSizeClass) private var vsc
    var body: some View {
        let small = vsc == .compact
        ScrollView {
            VStack(spacing: 10) {
                ForEach(1...max(Core.shared.console.fxUnits, 1), id: \.self) { n in
                    RackUnit(n: n, small: small).frame(height: small ? 128 : 150).tourAnchor(n == 1 ? "fx.unit1" : "")
                }
                Text(L("Tocá el display para cambiar el efecto. Arrastrá una perilla hacia arriba o abajo; doble toque = valor inicial."))
                    .font(bf(small ? 11 : 13)).foregroundColor(C.dim).frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(10)
        }
        .background(C.bg)
    }
}

struct RackUnit: View {
    let n: Int
    let small: Bool
    @ObservedObject var type: Param
    @State private var naming = false
    @State private var presetName = ""
    @State private var msg: String?

    init(n: Int, small: Bool) {
        self.n = n
        self.small = small
        _type = ObservedObject(wrappedValue: Store.shared.param("/fx/\(n)/type"))
    }

    var body: some View {
        let abbr = type.int.flatMap { Fx.abbrOf(n, $0) }
        let pars = Fx.params(abbr)
        let rtn = Fx.returnPrefix(n)
        let kw: CGFloat = small ? 66 : 78
        let lk = FxLook.of(abbr)
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 4) {
                Text(L("FX \(n)  ·  \(lk.tag)")).font(bf(small ? 11 : 13)).foregroundColor(lk.accent).lineLimit(1).minimumScaleFactor(0.6)
                Menu {
                    ForEach(Array(Fx.typeOptions(n).enumerated()), id: \.offset) { i, name in
                        Button(name) { setType(i) }
                    }
                } label: {
                    Text((type.int.map { Fx.typeName(n, $0) } ?? "—").uppercased() + "  ▾")
                        .font(.system(size: small ? 13 : 16, weight: .bold, design: .monospaced))
                        .foregroundColor(lk.lcdText)
                        .lineLimit(2).minimumScaleFactor(0.6)
                        .padding(.horizontal, 12)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                        .background(RoundedRectangle(cornerRadius: 6).fill(lk.lcdBg))
                        .overlay(RoundedRectangle(cornerRadius: 6).stroke(lk.lcdEdge))
                }
                // PRESETS de efecto: guardar el efecto tal como está y recuperarlo sin cargar la escena.
                Menu {
                    Button { naming = true } label: { Label(L("Guardar FX \(n) como preset…"), systemImage: "star") }
                    let list = Presets.fxPresets().filter { $0.type >= 0 && $0.type < Fx.typeOptions(n).count }
                    ForEach(list) { p in
                        Button(L("Cargar: \(p.name)  ·  \(p.kind)")) { loadPreset(p) }
                    }
                    if !list.isEmpty {
                        Menu(L("Borrar un preset…")) {
                            ForEach(list) { p in Button(p.name, role: .destructive) { Presets.deleteFx(p) } }
                        }
                    }
                } label: {
                    HStack(spacing: 5) {
                        Icon(kind: .star, size: small ? 12 : 14, color: lk.label)
                        Text("PRESETS").font(bf(small ? 11 : 13)).foregroundColor(lk.label).lineLimit(1)
                    }
                        .frame(maxWidth: .infinity).frame(height: small ? 24 : 30)
                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(C.line))
                }
                .tourAnchor(n == 1 ? "fx.presets" : "")
            }
            .frame(width: small ? 150 : 200)
            .alert(L("Guardar FX \(n) como preset"), isPresented: $naming) {
                TextField(L("Ej.: REVERB VOZ"), text: $presetName)
                Button(L("Guardar")) {
                    let name = presetName.trimmingCharacters(in: .whitespaces).isEmpty ? "FX \(n)" : presetName.trimmingCharacters(in: .whitespaces)
                    Presets.saveFx(n, name: String(name.prefix(32))) { k in
                        msg = k > 0 ? "Preset \"\(name)\" guardado" : "No se pudo leer el efecto: ¿está conectada la consola?"
                    }
                    presetName = ""
                }
                Button(L("Cancelar"), role: .cancel) {}
            }
            // Si entran todas angostándolas un poco (hasta 52), se angostan: así no queda la última cortada.
            // Si no, el borde derecho se esfuma para que se note que se desplaza. Igual que Rack.kt.
            GeometryReader { g in
                let c = CGFloat(max(pars.count, 1))
                let minW: CGFloat = small ? 50 : 52
                let fit = c * kw <= g.size.width ? kw : (c * minW <= g.size.width ? floor(g.size.width / c) : kw)
                let scrolls = c * fit > g.size.width + 1
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 0) {
                        ForEach(0..<pars.count, id: \.self) { i in
                            RackKnob(Fx.spec(n, i, pars[i]), look: lk).frame(width: fit)
                        }
                    }
                    .frame(height: g.size.height)
                    .id(abbr ?? "?")
                }
                .mask(
                    HStack(spacing: 0) {
                        Rectangle()
                        if scrolls { LinearGradient(colors: [.black, .black.opacity(0)], startPoint: .leading, endPoint: .trailing).frame(width: 26) }
                    }
                )
            }
            if let r = rtn {
                RackKnob(Spec(label: "RETORNO", addr: "\(r)/mix/fader", def: 0.75) { Fmt.faderDb($0) + " dB" }, accent: Color(hex: 0x4CC9F0), labelColor: lk.label).frame(width: kw)
                ParamToggle("MUTE", addr: "\(r)/mix/on", invert: true, color: C.mute, style: .mute, size: small ? 12 : 15)
                    .frame(width: small ? 64 : 78, height: small ? 38 : 46)
            } else {
                Text(L("INSERT")).font(bf(14)).foregroundColor(lk.label).frame(width: kw)
            }
        }
        .padding(.vertical, 8)
        .padding(.horizontal, 26 + 12)
        .background(RackFace(look: lk))
        .overlay(alignment: .bottomLeading) {
            if let m = msg {
                Text(m).font(bf(12)).foregroundColor(C.text).padding(8)
                    .background(RoundedRectangle(cornerRadius: 8).fill(C.surface2))
                    .padding(.leading, 40)
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) { if msg == m { msg = nil } } }
            }
        }
    }

    private func loadPreset(_ p: Presets.Preset) {
        Presets.applyFx(p, n)
        // Los parámetros cambian con el tipo: se vuelven a pedir.
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.9) {
            for k in 1...64 { Store.shared.forget("/fx/\(n)/par/\(Fmt.two(k))") }
            for k in 1...16 { Core.shared.client.query("/fx/\(n)/par/\(Fmt.two(k))") }
        }
        msg = "✓ FX \(n): \(p.name)"
    }

    /// Cambia el tipo y vuelve a pedir los parámetros (cambian con el tipo).
    private func setType(_ i: Int) {
        Store.shared.set("/fx/\(n)/type", .i(Int32(i)))
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            for k in 1...64 { Store.shared.forget("/fx/\(n)/par/\(Fmt.two(k))") }
            for k in 1...16 { Core.shared.client.query("/fx/\(n)/par/\(Fmt.two(k))") }
        }
    }
}
