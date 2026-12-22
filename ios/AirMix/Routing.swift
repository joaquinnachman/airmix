import SwiftUI

/// RUTEO (pedido de Joaquín, 14/12/2026, como el panel de ruteo de MX-Mix): por si hay que cambiar algún ruteo.
/// Igual que Routing.kt (mismas direcciones y listas):
///  X Air
///   - entrada de cada canal: /ch/NN/config/insrc;
///   - XR18 (USB 18×18): /ch/NN/preamp/rtnsw (0 = preamp, 1 = USB) y /ch/NN/config/rtnsrc (U01-18);
///   - salida MAIN y auriculares: /routing/main/01|02/src (LR, MON, U0102 … U1718; las USB solo en XR18);
///   - AUX OUT: /routing/aux/NN/src y /pos;
///   - XR18: USB SENDS /routing/usb/01..18/src (0-37) y /pos; ULTRANET /routing/p16/01..16/src (0-55) y /pos.
///  X32
///   - bloques de entradas: /config/routing/IN/1-8 … 25-32 (0-19: AN, AES50 A, AES50 B, CARD);
///   - fuente de cada canal: /ch/NN/config/source.
enum Routing {
    static let xairSrcBase: [String] = {
        var l: [String] = []
        for i in 1...16 { l.append("CH " + Fmt.two(i)) }
        l.append("AUX L"); l.append("AUX R")
        for i in 1...4 { l.append("FX\(i) L"); l.append("FX\(i) R") }
        for i in 1...6 { l.append("BUS \(i)") }
        for i in 1...4 { l.append("FX SEND \(i)") }
        l.append("MAIN L"); l.append("MAIN R")
        return l
    }()
    static let xairSrcUsb: [String] = xairSrcBase + (1...18).map { "USB \($0)" }
    static let mainSrcFull: [String] = ["MAIN LR", "MONITOR"] + stride(from: 1, through: 17, by: 2).map { "USB \($0)-\($0 + 1)" }
    static let mainSrcShort: [String] = ["MAIN LR", "MONITOR"]
    static let x32InBlocks: [String] = ["AN 1-8", "AN 9-16", "AN 17-24", "AN 25-32",
                                        "A 1-8", "A 9-16", "A 17-24", "A 25-32", "A 33-40", "A 41-48",
                                        "B 1-8", "B 9-16", "B 17-24", "B 25-32", "B 33-40", "B 41-48",
                                        "CARD 1-8", "CARD 9-16", "CARD 17-24", "CARD 25-32"]
    static let usbReturns: [String] = (1...18).map { "USB " + Fmt.two($0) }

    /// XR18 / X18 / MR18: interfaz USB de 18 canales y salida Ultranet.
    static var hasUsb: Bool {
        let c = Core.shared.console
        return !c.isX32 && c.channels >= 16 && c.buses >= 6
    }
}

struct RoutingView: View {
    let onBack: () -> Void
    @Environment(\.verticalSizeClass) private var vsc

    private var small: Bool { vsc == .compact }

    var body: some View {
        let c = Core.shared.console
        VStack(spacing: 0) {
            HStack(spacing: 12) {
                Pill(text: "‹  VOLVER", style: .outline, size: 16) { onBack() }.frame(width: 120, height: 42)
                Text(L("⇄  RUTEO  ·  \(c.model)")).font(bf(22)).foregroundColor(C.text).lineLimit(1).minimumScaleFactor(0.6)
                Spacer()
            }
            .padding(.horizontal, 10)
            .frame(height: small ? 48 : 60)
            .background(C.panel)
            ScrollView(small ? [.vertical, .horizontal] : .vertical) {
                VStack(alignment: .leading, spacing: 14) {
                    Text(L("Cambiar un ruteo en pleno show puede dejar algo sin sonido: revisalo antes de tocar."))
                        .font(bf(small ? 12 : 14)).foregroundColor(C.yellow)
                    if c.isX32 { x32 } else { xair }
                }
                .padding(.horizontal, small ? 10 : 20)
                .padding(.vertical, small ? 8 : 16)
            }
        }
        .background(C.bg)
    }

    /// En tablet, las filas cortas van de a dos por renglón (si no, media pantalla quedaba vacía).
    private func columns(_ short: Bool) -> [GridItem] {
        let one = GridItem(.flexible(minimum: small ? 380 : 100), spacing: 14, alignment: .leading)
        return short && !small ? [one, one] : [one]
    }

    private func note(_ t: String) -> some View {
        Text(t).font(bf(13)).foregroundColor(C.dim).lineLimit(2).fixedSize(horizontal: false, vertical: true)
    }

    private func rowLabel(_ t: String, _ color: Color) -> some View {
        Text(t).font(bf(15)).foregroundColor(color).lineLimit(1).minimumScaleFactor(0.6)
            .frame(width: small ? 110 : 130, alignment: .leading)
    }

    @ViewBuilder private var xair: some View {
        let c = Core.shared.console
        let usb = Routing.hasUsb
        Card(title: "ENTRADAS") {
            note(usb ? "Qué entra a cada canal: la entrada física (con su preamp) o un retorno USB de la compu."
                 : "Qué entrada física entra a cada canal (GAIN y 48V siguen a la entrada).")
            LazyVGrid(columns: columns(!usb), alignment: .leading, spacing: 10) {
            ForEach(stripsOfKind(.ch), id: \.self) { s in
                HStack(spacing: 10) {
                    RoutingStripName(strip: s).frame(width: small ? 170 : 210, alignment: .leading)
                    ListSelector("ENTRADA", addr: s.sourceAddr, options: sourceOptions()).frame(width: 190, height: 52)
                    if usb {
                        ParamToggle("USB", addr: "\(s.prefix)/preamp/rtnsw", color: C.sends, size: 16).frame(width: 84, height: 52)
                        ListSelector("RETORNO USB", addr: "\(s.prefix)/config/rtnsrc", options: Routing.usbReturns).frame(width: 190, height: 52)
                    }
                    Spacer(minLength: 0)
                }
            }
            }
        }
        Card(title: "SALIDAS") {
            note("MAIN = los conectores MAIN OUT de atrás. AURICULARES = la salida PHONES.")
            HStack(spacing: 14) {
                ListSelector("MAIN OUT", addr: "/routing/main/01/src", options: usb ? Routing.mainSrcFull : Routing.mainSrcShort).frame(width: 220, height: 52)
                ListSelector("AURICULARES", addr: "/routing/main/02/src", options: usb ? Routing.mainSrcFull : Routing.mainSrcShort).frame(width: 220, height: 52)
                Spacer(minLength: 0)
            }
        }
        let nAux = min(6, c.buses)
        if nAux > 0 {
            Card(title: "AUX OUT") {
                note("Lo que sale por cada AUX OUT de atrás. Para un monitor: el BUS del mismo número, desde POST FADER.")
                ForEach(1...nAux, id: \.self) { n in
                    HStack(spacing: 10) {
                        rowLabel("AUX OUT \(n)", Sector.of(.bus))
                        ListSelector("SALE", addr: AuxOut.srcAddr(n), options: AuxOut.src).frame(width: 200, height: 52)
                        ListSelector("DESDE", addr: AuxOut.posAddr(n), options: AuxOut.pos).frame(width: 230, height: 52)
                        Spacer(minLength: 0)
                    }
                }
            }
        }
        if usb {
            Card(title: "USB A LA COMPU") {
                note("Qué graba la compu en cada canal USB.")
                ForEach(1...18, id: \.self) { n in
                    HStack(spacing: 10) {
                        rowLabel("USB \(n)", C.sends)
                        ListSelector("SALE", addr: "/routing/usb/\(Fmt.two(n))/src", options: Routing.xairSrcBase).frame(width: 200, height: 52)
                        ListSelector("DESDE", addr: "/routing/usb/\(Fmt.two(n))/pos", options: AuxOut.pos).frame(width: 230, height: 52)
                        Spacer(minLength: 0)
                    }
                }
            }
            Card(title: "ULTRANET") {
                note("Los 16 canales del conector ULTRANET (monitoreo personal P16).")
                ForEach(1...16, id: \.self) { n in
                    HStack(spacing: 10) {
                        rowLabel("P16 \(n)", Sector.of(.mtx))
                        ListSelector("SALE", addr: "/routing/p16/\(Fmt.two(n))/src", options: Routing.xairSrcUsb).frame(width: 200, height: 52)
                        ListSelector("DESDE", addr: "/routing/p16/\(Fmt.two(n))/pos", options: AuxOut.pos).frame(width: 230, height: 52)
                        Spacer(minLength: 0)
                    }
                }
            }
        }
    }

    @ViewBuilder private var x32: some View {
        let labels = ["IN 1-8", "IN 9-16", "IN 17-24", "IN 25-32"]
        Card(title: "BLOQUES DE ENTRADA") {
            note("De dónde llegan las entradas 1-32 de a 8: AN = locales, A/B = AES50 (stagebox), CARD = tarjeta.")
            ForEach(0..<4, id: \.self) { i in
                HStack(spacing: 10) {
                    rowLabel(labels[i], Sector.of(.ch))
                    ListSelector("DESDE", addr: x32InRouting[i], options: Routing.x32InBlocks).frame(width: 220, height: 52)
                    Spacer(minLength: 0)
                }
            }
        }
        Card(title: "FUENTE DE CADA CANAL") {
            LazyVGrid(columns: columns(true), alignment: .leading, spacing: 10) {
                ForEach(stripsOfKind(.ch), id: \.self) { s in
                    HStack(spacing: 10) {
                        RoutingStripName(strip: s).frame(width: small ? 170 : 210, alignment: .leading)
                        ListSelector("FUENTE", addr: s.sourceAddr, options: sourceOptions()).frame(width: 200, height: 52)
                        Spacer(minLength: 0)
                    }
                }
            }
        }
    }
}

/// "CH 01 · VOZ 1" (el nombre en vivo de la consola).
struct RoutingStripName: View {
    let strip: Strip
    @ObservedObject private var name: Param

    init(strip: Strip) {
        self.strip = strip
        _name = ObservedObject(wrappedValue: Store.shared.param(strip.nameAddr))
    }

    var body: some View {
        let n = name.value?.stringValue ?? ""
        Text(n.isEmpty ? strip.title : "\(strip.title) · \(n)")
            .font(bf(15)).foregroundColor(Sector.of(strip.kind)).lineLimit(1).minimumScaleFactor(0.6)
    }
}
