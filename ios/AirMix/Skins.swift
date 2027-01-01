import SwiftUI

/// Riel y tapa del fader, con una forma por SKIN. Igual que FaderArt en Skins.kt.
enum FaderArt {
    private static let bakelite = Gradient(stops: [
        .init(color: Color(hex: 0x6A5D50), location: 0), .init(color: Color(hex: 0x2A231C), location: 0.2),
        .init(color: Color(hex: 0x080604), location: 0.5), .init(color: Color(hex: 0x2E261F), location: 0.85),
        .init(color: Color(hex: 0x100C09), location: 1)])
    private static let gold = Gradient(stops: [
        .init(color: Color(hex: 0xFFF6D0), location: 0), .init(color: Color(hex: 0xE3B94F), location: 0.3),
        .init(color: Color(hex: 0x8A6420), location: 0.52), .init(color: Color(hex: 0xF3D683), location: 0.62),
        .init(color: Color(hex: 0xB98A2C), location: 1)])
    private static let silver = Gradient(stops: [
        .init(color: .white, location: 0), .init(color: Color(hex: 0xE8EDF2), location: 0.45), .init(color: Color(hex: 0xB9C2CC), location: 1)])
    private static let cream = Color(hex: 0xF5EBD3)

    private static func box(_ ctx: GraphicsContext, _ x0: CGFloat, _ y0: CGFloat, _ x1: CGFloat, _ y1: CGFloat, _ r: CGFloat, _ s: GraphicsContext.Shading) {
        guard x1 > x0 && y1 > y0 else { return }
        ctx.fill(Path(roundedRect: CGRect(x: x0, y: y0, width: x1 - x0, height: y1 - y0), cornerRadius: r), with: s)
    }

    static func track(_ ctx: GraphicsContext, cx: CGFloat, top: CGFloat, bottom: CGFloat, y: CGFloat, fill: Color, filled: Bool, k: CGFloat = 1) {
        let h = Skin.track * k / 2
        let r = C.skin == Skin.vintage || C.skin == Skin.toast ? 0 : h
        box(ctx, cx - h, top, cx + h, bottom, r, .color(C.skin == Skin.toast ? C.line : C.meterBg))
        guard filled else { return }
        if C.skin == Skin.neon {
            box(ctx, cx - h - 5 * k, y, cx + h + 5 * k, bottom + 3 * k, 7 * k, .color(fill.opacity(0.18)))
            box(ctx, cx - h - 2 * k, y, cx + h + 2 * k, bottom + k, 4 * k, .color(fill.opacity(0.35)))
        }
        box(ctx, cx - h, y, cx + h, bottom, r, .color(fill))
    }

    static func cap(_ ctx: GraphicsContext, cx: CGFloat, y: CGFloat, hw: CGFloat, ch: CGFloat, fill: Color, drag: Bool, k d: CGFloat = 1) {
        let a = y - ch / 2
        let b = y + ch / 2
        func grad(_ g: Gradient, _ t: CGFloat, _ u: CGFloat) -> GraphicsContext.Shading {
            .linearGradient(g, startPoint: CGPoint(x: cx, y: t), endPoint: CGPoint(x: cx, y: u))
        }
        switch C.skin {
        case Skin.light:
            // Píldora lisa con aro blanco.
            box(ctx, cx - hw - d, a + 2 * d, cx + hw + d, b + 4 * d, ch / 2, .color(.black.opacity(0.18)))
            box(ctx, cx - hw - d, a - d, cx + hw + d, b + d, ch / 2 + d, .color(.white))
            box(ctx, cx - hw + d, a + d, cx + hw - d, b - d, ch / 2, .color(drag ? C.capDrag : C.cap))
            box(ctx, cx - hw * 0.5, y - 1.5 * d, cx + hw * 0.5, y + 1.5 * d, 1.5 * d, .color(.white))
        case Skin.vintage:
            // Tecla de baquelita, hundida en el medio.
            box(ctx, cx - hw + d, a + 4 * d, cx + hw + 2 * d, b + 4 * d, 2 * d, .color(.black.opacity(0.35)))
            box(ctx, cx - hw, a, cx + hw, b, 2 * d, grad(bakelite, a, b))
            for i in 1...2 {
                let o = ch * (0.13 + 0.13 * CGFloat(i))
                for s in [y - o, y + o] { box(ctx, cx - hw + 3 * d, s - 0.5 * d, cx + hw - 3 * d, s + 0.5 * d, 0, .color(cream.opacity(drag ? 0.5 : 0.27))) }
            }
            box(ctx, cx - hw, y - 1.5 * d, cx + hw, y + 1.5 * d, 0, .color(cream))
        case Skin.toast:
            // Lingote dorado.
            let h = ch * 0.34
            box(ctx, cx - hw - d, y - h - d, cx + hw + d, y + h + 3 * d, 0, .color(.black.opacity(0.63)))
            box(ctx, cx - hw, y - h, cx + hw, y + h, 0, grad(gold, y - h, y + h))
            box(ctx, cx - hw, y - 0.75 * d, cx + hw, y + 0.75 * d, 0, .color(.black))
            if drag { box(ctx, cx - hw, y - h, cx + hw, y + h, 0, .color(.white.opacity(0.35))) }
        case Skin.neon:
            let r = 9 * d
            box(ctx, cx - hw - 5 * d, a - 5 * d, cx + hw + 5 * d, b + 5 * d, r + 5 * d, .color(fill.opacity(drag ? 0.43 : 0.2)))
            box(ctx, cx - hw - 2 * d, a - 2 * d, cx + hw + 2 * d, b + 2 * d, r + 2 * d, .color(fill.opacity(0.39)))
            box(ctx, cx - hw, a, cx + hw, b, r, .color(fill))
            box(ctx, cx - hw + 2 * d, a + 2 * d, cx + hw - 2 * d, b - 2 * d, r - 2 * d, .color(drag ? C.capDrag : C.cap))
            box(ctx, cx - hw + 7 * d, y - 1.5 * d, cx + hw - 7 * d, y + 1.5 * d, 1.5 * d, .color(.white))
        default:
            let r = 6 * d
            box(ctx, cx - hw, a + 3 * d, cx + hw, b + 4 * d, r, .color(.black.opacity(0.43)))
            box(ctx, cx - hw, a, cx + hw, b, r, drag ? .color(C.capDrag) : grad(silver, a, b))
            let o = ch * 0.27
            for s in [y - o, y + o] { box(ctx, cx - hw + 6 * d, s - 0.5 * d, cx + hw - 6 * d, s + 0.5 * d, 0, .color(C.ink.opacity(0.24))) }
            box(ctx, cx - hw, y - 1.5 * d, cx + hw, y + 1.5 * d, 0, .color(fill))
        }
    }
}

/// Muestra de un skin para el selector: una mini mezcla dibujada con los colores y las formas de ese skin.
struct SkinPreview: View {
    let skin: Int
    private static let pos: [CGFloat] = [0.62, 0.45, 0.72]
    private static let lvl: [Float] = [0.7, 0.5, 0.84]

    var body: some View {
        Canvas { ctx, size in C.with(skin) { SkinPreview.draw(ctx, size) } }
    }

    private static func draw(_ ctx: GraphicsContext, _ size: CGSize) {
        let d: CGFloat = 0.62
        let w = size.width, h = size.height
        func rect(_ r: CGRect, _ rad: CGFloat, _ c: Color) { ctx.fill(Path(roundedRect: r, cornerRadius: rad), with: .color(c)) }
        rect(CGRect(x: 0, y: 0, width: w, height: h), 0, C.bg)
        rect(CGRect(x: 0, y: 0, width: w, height: h * 0.13), 0, C.top)
        rect(CGRect(x: w * 0.05, y: h * 0.035, width: w * 0.29, height: h * 0.06), Skin.r(4 * d), C.accent)
        let gap = w * 0.03
        let sw = (w - gap * 4) / 3
        for i in 0..<3 {
            let x = gap + CGFloat(i) * (sw + gap)
            let st = CGRect(x: x, y: h * 0.17, width: sw, height: h * 0.8)
            rect(st, Skin.stripRadius * d, C.strip)
            if C.skin != Skin.graphite {
                let e = C.skin == Skin.neon ? Sector.of(.ch).opacity(0.69) : C.line
                ctx.stroke(Path(roundedRect: st, cornerRadius: Skin.stripRadius * d), with: .color(e), lineWidth: 1.5 * d)
            }
            let chip = CGRect(x: x + sw * 0.1, y: h * 0.2, width: sw * 0.8, height: h * 0.09)
            let col = C.scribble[i + 2]
            rect(chip, Skin.r(5 * d), col)
            if C.skin == Skin.neon {
                rect(chip.insetBy(dx: 2 * d, dy: 2 * d), Skin.r(4 * d), C.bg)
                rect(chip.insetBy(dx: 2 * d, dy: 2 * d), Skin.r(4 * d), col.opacity(0.24))
            }
            let top = h * 0.38, bottom = h * 0.8
            let cx = x + sw * 0.42
            let y = bottom - pos[i] * (bottom - top)
            let m = CGRect(x: x + sw * 0.84 - 3 * d, y: top, width: 6 * d, height: bottom - top)
            rect(m, 0, C.meterBg)
            MeterDraw.bar(ctx, m, lvl[i] * 60 - 60)
            MeterDraw.segments(ctx, m)
            FaderArt.track(ctx, cx: cx, top: top, bottom: bottom, y: y, fill: C.accent, filled: true, k: d)
            FaderArt.cap(ctx, cx: cx, y: y, hw: sw * 0.27, ch: 22 * d, fill: C.accent, drag: false, k: d)
            rect(CGRect(x: x + sw * 0.1, y: h * 0.86, width: sw * 0.8, height: h * 0.08), Skin.r(5 * d), i == 1 ? C.mute : C.line)
        }
    }
}

/// ⚙ AJUSTES → SKIN: las cinco muestras; tocar una la aplica en el momento (sin cortar la conexión) y deja elegir otra.
struct SkinOverlay: View {
    let small: Bool
    @ObservedObject private var panel = SettingsPanel.shared
    @ObservedObject private var theme = Theme.shared
    var body: some View {
        ZStack {
            Color.black.opacity(0.43).ignoresSafeArea().onTapGesture { panel.skins = false }
            VStack(spacing: small ? 6 : 12) {
                HStack {
                    Text(L("ELEGÍ EL SKIN")).font(bf(small ? 15 : 18)).foregroundColor(C.text)
                    Spacer()
                    Text(L("Tocá afuera para cerrar")).font(bf(small ? 10 : 11)).foregroundColor(C.dim)
                }
                HStack(spacing: small ? 6 : 10) {
                    ForEach(0..<Skin.names.count, id: \.self) { i in
                        let on = i == theme.skin
                        Button { theme.set(i) } label: {
                            VStack(spacing: 2) {
                                SkinPreview(skin: i)
                                Text((on ? "✓ " : "") + L(Skin.names[i])).font(bf(small ? 12 : 16)).foregroundColor(on ? C.accent : C.text)
                                    .lineLimit(1).minimumScaleFactor(0.6).frame(height: small ? 24 : 32)
                            }
                            .padding(4)
                            .background(RoundedRectangle(cornerRadius: Skin.r(8)).fill(C.panel))
                            .overlay(RoundedRectangle(cornerRadius: Skin.r(8)).strokeBorder(on ? C.accent : C.line, lineWidth: on ? 3 : 1))
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("SKIN " + L(Skin.names[i]))
                        .accessibilityAddTraits(on ? .isSelected : [])
                    }
                }
                .frame(height: small ? 214 : 300)
            }
            .padding(small ? 10 : 16)
            .frame(maxWidth: small ? 700 : 980)
            .background(RoundedRectangle(cornerRadius: Skin.r(14)).fill(C.surface))
            .overlay(RoundedRectangle(cornerRadius: Skin.r(14)).stroke(C.line))
            .padding(.horizontal, 8)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
