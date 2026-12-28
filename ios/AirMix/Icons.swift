import SwiftUI

/// Íconos dibujados (vectores propios, mismo trazo) en lugar de los emojis. Se dibujan con el color del texto,
/// así siguen el tema claro / oscuro y el estado prendido / apagado.
/// Grilla de 24 × 24, trazo de 2. Mismas formas que Icons.kt (Android).
enum IconKind { case lock, unlock, copy, star, notes, headphones, globe, sun, moon, routing, gear }

struct IconShape: Shape {
    let kind: IconKind

    private static func pt(_ x: CGFloat, _ y: CGFloat) -> CGPoint { CGPoint(x: x, y: y) }

    /// El dibujo en la grilla de 24 (se arma una vez por forma y después solo se escala).
    static func base(_ k: IconKind) -> Path {
        var p = Path()
        switch k {
        case .lock, .unlock:
            p.addRoundedRect(in: CGRect(x: 5, y: 11, width: 14, height: 10), cornerSize: CGSize(width: 2, height: 2))
            // Arco: abierto = la pata derecha queda arriba, separada del cuerpo.
            p.move(to: pt(8, 11))
            p.addLine(to: pt(8, 7.5))
            p.addArc(center: pt(12, 7.5), radius: 4, startAngle: .degrees(180), endAngle: .degrees(360), clockwise: false)
            p.addLine(to: pt(16, k == .lock ? 11 : 8))
            p.move(to: pt(12, 15))
            p.addLine(to: pt(12, 17))
        case .copy:
            p.addRoundedRect(in: CGRect(x: 9, y: 9, width: 11, height: 11), cornerSize: CGSize(width: 2, height: 2))
            p.move(to: pt(15, 9))
            p.addLine(to: pt(15, 6))
            p.addQuadCurve(to: pt(13, 4), control: pt(15, 4))
            p.addLine(to: pt(6, 4))
            p.addQuadCurve(to: pt(4, 6), control: pt(4, 4))
            p.addLine(to: pt(4, 13))
            p.addQuadCurve(to: pt(6, 15), control: pt(4, 15))
            p.addLine(to: pt(9, 15))
        case .star:
            for i in 0..<10 {
                let r: CGFloat = i % 2 == 0 ? 9.5 : 4
                let a = (-90 + Double(i) * 36) * .pi / 180
                let q = pt(12 + CGFloat(cos(a)) * r, 12.8 + CGFloat(sin(a)) * r)
                if i == 0 { p.move(to: q) } else { p.addLine(to: q) }
            }
            p.closeSubpath()
        case .notes:
            // Lápiz en diagonal.
            p.move(to: pt(4, 20))
            p.addLine(to: pt(5, 15.5))
            p.addLine(to: pt(15.5, 5))
            p.addLine(to: pt(19, 8.5))
            p.addLine(to: pt(8.5, 19))
            p.closeSubpath()
            p.move(to: pt(13, 7.5))
            p.addLine(to: pt(16.5, 11))
        case .headphones:
            p.move(to: pt(4, 15))
            p.addLine(to: pt(4, 12))
            p.addArc(center: pt(12, 12), radius: 8, startAngle: .degrees(180), endAngle: .degrees(360), clockwise: false)
            p.addLine(to: pt(20, 15))
            p.addRoundedRect(in: CGRect(x: 3, y: 14, width: 5, height: 7), cornerSize: CGSize(width: 2, height: 2))
            p.addRoundedRect(in: CGRect(x: 16, y: 14, width: 5, height: 7), cornerSize: CGSize(width: 2, height: 2))
        case .globe:
            p.addEllipse(in: CGRect(x: 3, y: 3, width: 18, height: 18))
            p.addEllipse(in: CGRect(x: 8, y: 3, width: 8, height: 18))
            p.move(to: pt(3, 12))
            p.addLine(to: pt(21, 12))
        case .sun:
            p.addEllipse(in: CGRect(x: 8, y: 8, width: 8, height: 8))
            for i in 0..<8 {
                let a = Double(i) * 45 * .pi / 180
                p.move(to: pt(12 + CGFloat(cos(a)) * 7, 12 + CGFloat(sin(a)) * 7))
                p.addLine(to: pt(12 + CGFloat(cos(a)) * 9.5, 12 + CGFloat(sin(a)) * 9.5))
            }
        case .moon:
            // Medialuna: arco grande por fuera (lado izquierdo), curva por dentro.
            p.move(to: pt(15.08, 3.54))
            p.addArc(center: pt(12, 12), radius: 9, startAngle: .degrees(-70), endAngle: .degrees(-290), clockwise: true)
            p.addCurve(to: pt(15.08, 3.54), control1: pt(13, 19), control2: pt(8, 13))
            p.closeSubpath()
        case .routing:
            p.move(to: pt(4, 8)); p.addLine(to: pt(19, 8))
            p.move(to: pt(15, 4)); p.addLine(to: pt(19, 8)); p.addLine(to: pt(15, 12))
            p.move(to: pt(20, 16)); p.addLine(to: pt(5, 16))
            p.move(to: pt(9, 12)); p.addLine(to: pt(5, 16)); p.addLine(to: pt(9, 20))
        case .gear:
            p.addEllipse(in: CGRect(x: 9, y: 9, width: 6, height: 6))
            // Rueda con 8 dientes.
            var first = true
            for i in 0..<16 {
                let r: CGFloat = i % 2 == 0 ? 9.5 : 7
                let a0 = (Double(i) * 22.5 - 9) * .pi / 180
                let a1 = (Double(i) * 22.5 + 9) * .pi / 180
                let q0 = pt(12 + CGFloat(cos(a0)) * r, 12 + CGFloat(sin(a0)) * r)
                if first { p.move(to: q0); first = false } else { p.addLine(to: q0) }
                p.addLine(to: pt(12 + CGFloat(cos(a1)) * r, 12 + CGFloat(sin(a1)) * r))
            }
            p.closeSubpath()
        }
        return p
    }

    private static let cache: [IconKind: Path] = {
        var d: [IconKind: Path] = [:]
        for k in [IconKind.lock, .unlock, .copy, .star, .notes, .headphones, .globe, .sun, .moon, .routing, .gear] { d[k] = base(k) }
        return d
    }()

    func path(in r: CGRect) -> Path {
        let p = IconShape.cache[kind] ?? IconShape.base(kind)
        return p.applying(CGAffineTransform(translationX: r.minX, y: r.minY).scaledBy(x: r.width / 24, y: r.height / 24))
    }
}

/// Ícono con el trazo de siempre (2 de 24), del tamaño y color pedidos.
struct Icon: View {
    let kind: IconKind
    var size: CGFloat = 18
    var color: Color = C.text
    var body: some View {
        IconShape(kind: kind)
            .stroke(color, style: StrokeStyle(lineWidth: size / 12, lineCap: .round, lineJoin: .round))
            .frame(width: size, height: size)
            .accessibilityHidden(true)
    }
}
