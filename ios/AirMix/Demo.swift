import Foundation

/// MODO DEMO: simula la consola elegida (XR12, XR16, XR18 o X32) sin conectar nada (igual que Demo.kt).
/// - Nada sale por la red mientras está prendido (MixerClient.demo descarta todo lo que se manda).
/// - Valores de ejemplo: nombres, faders, mutes, envíos, EQ y efectos; lo que no está en la tabla toma un valor neutro.
/// - Medidores (y RTA) con señal simulada desde el tick de 30 fps de Core, sin asignaciones.
/// - Para SALA, escenas y el aviso de actualización es como estar sin conexión (isConnected() sigue en false).
enum Demo {
    static var on = false
    /// Modelos que se pueden probar (pedido de Joaquín, 14/12/2026: "tirá el modelo de consola a probar").
    static let models = ["XR12", "XR16", "XR18", "X32"]
    static let modelLabels = ["XR12  ·  12 canales, 2 buses", "XR16  ·  16 canales, 4 buses",
                              "XR18  ·  16 canales, 6 buses", "X32 / M32  ·  32 canales, 16 buses, DCA"]
    static var model = "XR12"
    private static var ch = 12
    private static let maxCh = 32

    /// Canales de ejemplo con nombres genéricos (sin nombres de músicos). Igual en Demo.kt.
    private struct Role {
        let name: String; let base: Float; let swing: Float; let pan: Float; let color: Int32
        let fader: Float; let mon1: Float; let mon2: Float; let rev: Float
    }
    private static let VOZ1 = Role(name: "VOZ 1", base: -16, swing: 10, pan: 0.45, color: 1, fader: 0.72, mon1: 0.70, mon2: 0.35, rev: 0.45)
    private static let VOZ2 = Role(name: "VOZ 2", base: -18, swing: 10, pan: 0.55, color: 1, fader: 0.70, mon1: 0.35, mon2: 0.70, rev: 0.45)
    private static let VOZ3 = Role(name: "VOZ 3", base: -19, swing: 9, pan: 0.5, color: 1, fader: 0.66, mon1: 0.40, mon2: 0.40, rev: 0.40)
    private static let COROS = Role(name: "COROS", base: -21, swing: 8, pan: 0.6, color: 1, fader: 0.60, mon1: 0.30, mon2: 0.30, rev: 0.40)
    private static let GUIT = Role(name: "GUITARRA", base: -20, swing: 6, pan: 0.3, color: 3, fader: 0.64, mon1: 0.55, mon2: 0.50, rev: 0.30)
    private static let GUIT2 = Role(name: "GUITARRA 2", base: -21, swing: 6, pan: 0.7, color: 3, fader: 0.62, mon1: 0.45, mon2: 0.45, rev: 0.25)
    private static let CAJON = Role(name: "CAJON", base: -14, swing: 9, pan: 0.5, color: 3, fader: 0.60, mon1: 0.50, mon2: 0.55, rev: 0.15)
    private static let BAJO = Role(name: "BAJO", base: -17, swing: 5, pan: 0.5, color: 4, fader: 0.62, mon1: 0.45, mon2: 0.45, rev: 0)
    private static let BOMBO = Role(name: "BOMBO", base: -13, swing: 9, pan: 0.5, color: 2, fader: 0.66, mon1: 0.45, mon2: 0.45, rev: 0)
    private static let REDO = Role(name: "REDOBLANTE", base: -15, swing: 9, pan: 0.5, color: 2, fader: 0.62, mon1: 0.35, mon2: 0.35, rev: 0.20)
    private static let HH = Role(name: "HI-HAT", base: -24, swing: 6, pan: 0.65, color: 2, fader: 0.50, mon1: 0.20, mon2: 0.20, rev: 0)
    private static let TOM1 = Role(name: "TOM 1", base: -26, swing: 9, pan: 0.4, color: 2, fader: 0.55, mon1: 0.15, mon2: 0.15, rev: 0.15)
    private static let TOM2 = Role(name: "TOM 2", base: -26, swing: 9, pan: 0.6, color: 2, fader: 0.55, mon1: 0.15, mon2: 0.15, rev: 0.15)
    private static let OHL = Role(name: "OH L", base: -22, swing: 6, pan: 0.0, color: 2, fader: 0.55, mon1: 0.20, mon2: 0.20, rev: 0)
    private static let OHR = Role(name: "OH R", base: -22, swing: 6, pan: 1.0, color: 2, fader: 0.55, mon1: 0.20, mon2: 0.20, rev: 0)
    private static let TECL = Role(name: "TECLADO L", base: -22, swing: 4, pan: 0.0, color: 5, fader: 0.55, mon1: 0.30, mon2: 0.30, rev: 0.20)
    private static let TECR = Role(name: "TECLADO R", base: -22, swing: 4, pan: 1.0, color: 5, fader: 0.55, mon1: 0.30, mon2: 0.30, rev: 0.20)
    private static let PISL = Role(name: "PISTA L", base: -15, swing: 3, pan: 0.0, color: 6, fader: 0.58, mon1: 0.40, mon2: 0.40, rev: 0)
    private static let PISR = Role(name: "PISTA R", base: -15, swing: 3, pan: 1.0, color: 6, fader: 0.58, mon1: 0.40, mon2: 0.40, rev: 0)
    private static let CLICK = Role(name: "CLICK", base: -12, swing: 2, pan: 0.5, color: 7, fader: 0.0, mon1: 0.65, mon2: 0.65, rev: 0)
    private static let PERC = Role(name: "PERCUSION", base: -24, swing: 8, pan: 0.7, color: 3, fader: 0.50, mon1: 0.30, mon2: 0.30, rev: 0.25)
    private static let AMB = Role(name: "AMBIENTE", base: -32, swing: 3, pan: 0.5, color: 2, fader: 0.45, mon1: 0, mon2: 0, rev: 0)
    private static let AMBL = Role(name: "AMBIENTE L", base: -32, swing: 3, pan: 0.0, color: 2, fader: 0.45, mon1: 0, mon2: 0, rev: 0)
    private static let AMBR = Role(name: "AMBIENTE R", base: -32, swing: 3, pan: 1.0, color: 2, fader: 0.45, mon1: 0, mon2: 0, rev: 0)
    private static let SINTE = Role(name: "SINTE", base: -23, swing: 5, pan: 0.5, color: 5, fader: 0.52, mon1: 0.25, mon2: 0.25, rev: 0.25)
    private static let PIAL = Role(name: "PIANO L", base: -21, swing: 6, pan: 0.0, color: 5, fader: 0.56, mon1: 0.30, mon2: 0.30, rev: 0.20)
    private static let PIAR = Role(name: "PIANO R", base: -21, swing: 6, pan: 1.0, color: 5, fader: 0.56, mon1: 0.30, mon2: 0.30, rev: 0.20)
    private static let LOC = Role(name: "LOCUTOR", base: -20, swing: 10, pan: 0.5, color: 1, fader: 0.60, mon1: 0, mon2: 0, rev: 0)
    private static let VOZ4 = Role(name: "VOZ 4", base: -19, swing: 9, pan: 0.5, color: 1, fader: 0.64, mon1: 0.35, mon2: 0.35, rev: 0.40)
    private static let TOM3 = Role(name: "TOM 3", base: -26, swing: 9, pan: 0.7, color: 2, fader: 0.55, mon1: 0.15, mon2: 0.15, rev: 0.15)
    private static let GUIT3 = Role(name: "GUIT ACUST", base: -20, swing: 6, pan: 0.5, color: 3, fader: 0.60, mon1: 0.40, mon2: 0.40, rev: 0.30)
    private static let EMPTY = Role(name: "CH 32", base: -90, swing: 0, pan: 0.5, color: 0, fader: 0, mon1: 0, mon2: 0, rev: 0)

    private static func roles(_ n: Int) -> [Role] {
        if n <= 12 { return [VOZ1, VOZ2, GUIT, CAJON, BAJO, TECL, TECR, PISL, PISR, CLICK, PERC, AMB] }
        if n <= 16 { return [VOZ1, VOZ2, VOZ3, GUIT, GUIT2, BAJO, BOMBO, REDO, OHL, OHR, TECL, TECR, PISL, PISR, CLICK, AMB] }
        return [VOZ1, VOZ2, VOZ3, VOZ4, COROS, GUIT, GUIT2, GUIT3, BAJO, BOMBO, REDO, HH, TOM1, TOM2, TOM3, OHL,
                OHR, PERC, CAJON, TECL, TECR, PIAL, PIAR, SINTE, PISL, PISR, CLICK, AMBL, AMBR, LOC, AMB, EMPTY]
    }

    private static func buf(_ v: Float) -> UnsafeMutablePointer<Float> {
        let p = UnsafeMutablePointer<Float>.allocate(capacity: 32)
        p.initialize(repeating: v, count: 32)
        return p
    }
    private static let base = buf(-90)
    private static let swing = buf(0)
    private static let pans = buf(0.5)
    private static let mon1 = buf(0)
    private static let mon2 = buf(0)
    private static let voiceF = buf(0)
    private static let phase: [Double] = (0..<32).map { (Double($0) * 1.37).truncatingRemainder(dividingBy: 6.2) }
    private static var clickCh = -1
    private static let fxTypes: [Int32] = [0, 5, 10, 13] // Hall, Plate, Delay, Chorus

    // Direcciones precalculadas (el tick no arma strings).
    private static let faderAddr = (1...32).map { "/ch/\(Fmt.two($0))/mix/fader" }
    private static let onAddr = (1...32).map { "/ch/\(Fmt.two($0))/mix/on" }
    private static var lrFaderAddr = "/lr/mix/fader"
    private static var lrOnAddr = "/lr/mix/on"
    private static let lvl = buf(-90)
    private static var seedN: UInt32 = 12345

    private static func put(_ a: String, _ v: OscArg) { Store.shared.incoming(a, v) }

    /// Carga los valores de ejemplo para la consola ya elegida (Core.applyModel(Demo.model) antes).
    static func seed() {
        let c = Core.shared.console
        ch = min(c.channels, maxCh)
        for i in 0..<32 { lvl[i] = -90 }
        let rs = roles(ch)
        clickCh = -1
        let main = Strip(kind: .lr)
        lrFaderAddr = main.faderAddr
        lrOnAddr = main.onAddr
        for i in 0..<ch {
            let r = rs[i]
            base[i] = r.base; swing[i] = r.swing; pans[i] = r.pan; mon1[i] = r.mon1; mon2[i] = r.mon2
            let voice = r.name.hasPrefix("VOZ")
            voiceF[i] = voice ? 1 : 0
            let click = r.name == "CLICK"
            if click { clickCh = i }
            let s = Strip(kind: .ch, idx: i + 1)
            let p = s.prefix
            put(s.nameAddr, .s(r.name))
            put(s.colorAddr, .i(r.color))
            put(s.sourceAddr, .i(Int32(c.isX32 ? i + 1 : i)))
            put("\(p)/mix/fader", .f(r.fader))
            put("\(p)/mix/on", .i(click ? 0 : 1)) // el CLICK no va al PA
            put("\(p)/mix/pan", .f(r.pan))
            put(s.lrAssignAddr, .i(click ? 0 : 1))
            put("\(p)/mix/01/level", .f(r.mon1))
            put("\(p)/mix/02/level", .f(r.mon2))
            if c.fxSends > 0 {
                put("\(p)/mix/07/level", .f(r.rev))
                put("\(p)/mix/08/level", .f(r.rev * 0.6))
                put("\(p)/mix/09/level", .f(voice ? 0.35 : 0))
                put("\(p)/mix/10/level", .f(i == 2 ? 0.3 : 0))
            }
            put("\(p)/dyn/on", .i(voice || r.name == "BAJO" || r.name == "BOMBO" ? 1 : 0))
            put("\(p)/gate/on", .i(r.name.hasPrefix("TOM") ? 1 : 0))
        }
        put("/headamp/01/phantom", .i(0))
        if c.buses > 0 {
            for n in 1...c.buses {
                let b = Strip(kind: .bus, idx: n)
                put(b.nameAddr, .s(n <= 4 ? "MON \(n)" : "BUS \(n)"))
                put(b.colorAddr, .i(Int32(3 + n % 4)))
            }
        }
        let fxNames = ["REVERB", "PLACA", "DELAY", "CHORUS"]
        for n in 1...min(4, c.fxUnits) {
            put("/fx/\(n)/type", .i(fxTypes[n - 1]))
            for k in 1...12 { put("/fx/\(n)/par/\(Fmt.two(k))", .f(Float(k * 7 % 10) / 10)) }
            if c.fxSends > 0 { put("/fxsend/\(n)/config/name", .s(fxNames[n - 1])) }
            let rtn = Strip(kind: .rtn, idx: c.isX32 ? 2 * n - 1 : n)
            put(rtn.nameAddr, .s(fxNames[n - 1]))
            put(rtn.colorAddr, .i(6))
            put(rtn.faderAddr, .f(0.6))
        }
        put(main.nameAddr, .s("MAIN"))
        put(main.faderAddr, .f(0.75))
        put(main.onAddr, .i(1))
        put("/-stat/solo", .i(0))
    }

    /// Valor neutro para una dirección que no está en la tabla (igual que Demo.valueFor en Android).
    /// Las consolas X Air usan 0..1 para casi todo: 0,5 queda en el medio (EQ en 0 dB, paneo al centro).
    static func valueFor(_ a: String) -> OscArg {
        if a.hasSuffix("/name") { return .s("") }
        if a.hasSuffix("/on") { return .i(a.contains("/gate/") ? 0 : 1) }
        if a.hasSuffix("/mix/lr") || a.hasSuffix("/mix/st") { return .i(1) }
        if a.hasSuffix("/fader") { return .f(0.75) }
        if a.hasSuffix("/level") { return .f(0.4) }
        if a.hasPrefix("/-stat/") || a.hasPrefix("/config/") { return .i(0) }
        if let r = a.range(of: "/eq/") {
            let rest = a[r.upperBound...]
            if let band = Int(rest.split(separator: "/").first ?? "") {
                let last = (a.hasPrefix("/ch/") || a.hasPrefix("/rtn/")) ? 4 : 6
                if a.hasSuffix("/type") { return .i(band == 1 ? 1 : (band == last ? 4 : 2)) }
                if a.hasSuffix("/f") { return .f(min(max(Float(band) / Float(last + 1), 0.05), 0.95)) }
            }
        }
        return .f(0.5)
    }

    /// Señal simulada: la llama el tick de 30 fps. Sin asignaciones.
    static func tick(_ m: UnsafeMutablePointer<Float>, _ rta: UnsafeMutablePointer<Float>, rtaOn: Bool, now: TimeInterval) {
        let t = now.truncatingRemainder(dividingBy: 100_000)
        let x32 = Core.shared.console.isX32
        var sumL = 0.0, sumR = 0.0, m1 = 0.0, m2 = 0.0
        let st = Store.shared
        for i in 0..<ch {
            // Frases: cada tanto el canal "descansa" (voces sobre todo).
            let phr = sin(t * 0.37 + phase[i] * 1.7)
            let rest = voiceF[i] > 0 && phr < -0.35
            let wob = sin(t * (2.3 + Double(i) * 0.41) + phase[i]) * 0.6 + sin(t * (5.1 + Double(i) * 0.27) + phase[i] * 2) * 0.4
            var db = base[i] + swing[i] * 0.5 * Float(wob) + noise() * 2.5
            if i == clickCh { db = (t * 2).truncatingRemainder(dividingBy: 1) < 0.12 ? -12 : -60 } // CLICK: golpes
            if rest { db = -55 + noise() * 3 }
            if base[i] <= -90 { db = -100 }
            db = min(max(db, -100), -3)
            // Caída suave (como un medidor real).
            lvl[i] = db > lvl[i] ? db : max(db, lvl[i] - 1.2)
            m[i] = lvl[i]
            let f = st.float(faderAddr[i], def: 0)
            if st.int(onAddr[i], def: 1) != 0 && f > 0 {
                let p = pow(10.0, Double(lvl[i] + Fmt.faderToDb(f)) / 10)
                let pan = Double(pans[i])
                sumL += p * (1 - pan) * 2
                sumR += p * pan * 2
            }
            let pw = pow(10.0, Double(lvl[i]) / 10)
            m1 += pw * Double(mon1[i])
            m2 += pw * Double(mon2[i])
        }
        let voice = max(lvl[0], lvl[1])
        let lrF = st.float(lrFaderAddr, def: 0.75)
        let lrOn = st.int(lrOnAddr, def: 1) != 0
        let lrDb: Float = lrOn && lrF > 0 ? Fmt.faderToDb(lrF) : -200
        if x32 {
            // X32: 32 ch, 8 aux (32-39), 8 fx rtn (40-47), 16 bus (48-63), 6 mtx (64-69), LR (70-71).
            for i in ch..<40 { m[i] = -100 }
            for k in 0..<8 { m[40 + k] = min(max(voice - 14 - Float(k / 2) * 4 - Float(k % 2) + noise(), -90), -6) }
            m[48] = db(m1) - 4
            m[49] = db(m2) - 4
            for i in 50...69 { m[i] = -100 }
            m[70] = min(max(db(sumL) + lrDb, -100), -2)
            m[71] = min(max(db(sumR) + lrDb, -100), -2)
        } else {
            for i in ch..<16 { m[i] = -100 }
            m[16] = -100; m[17] = -100
            // FX returns (8 medidores, L/R) y FX sends: siguen a las voces.
            for k in 0..<4 {
                let v = min(max(voice - 14 - Float(k) * 4 + noise(), -90), -6)
                m[18 + 2 * k] = v
                m[19 + 2 * k] = v - 1
                m[32 + k] = v + 3
            }
            m[26] = db(m1) - 4
            m[27] = db(m2) - 4
            for i in 28...31 { m[i] = -100 }
            m[36] = min(max(db(sumL) + lrDb, -100), -2)
            m[37] = min(max(db(sumR) + lrDb, -100), -2)
        }
        if rtaOn {
            let ph = t * 0.8
            for b in 0..<MixerClient.rtaBins {
                let d = Double(b)
                let shape = -28 - Float(b) * 0.22 + 7 * Float(sin(d / 6.5 + ph)) + 3 * Float(sin(d / 2.3 - ph * 1.7))
                rta[b] = min(max(shape + noise() * 2, -90), -6)
            }
        }
    }

    private static func db(_ p: Double) -> Float { p > 1e-12 ? Float(10 * log10(p)) : -100 }

    /// Ruido -1..1 (LCG): sin Random ni asignaciones.
    private static func noise() -> Float {
        seedN = seedN &* 1103515245 &+ 12345
        return Float((seedN >> 8) & 0xffff) / 32768 - 1
    }
}
