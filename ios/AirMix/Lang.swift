import Foundation

/// Idioma de la interfaz (pedido de Joaquín, 14/12/2026): español, inglés, francés, alemán y portugués.
/// Igual que Lang.kt: se elige en ESCENAS → 🌐 IDIOMA; la tabla es i18n.tsv (IDÉNTICA a android/app/src/main/assets/i18n.tsv),
/// una fila por texto con columnas es / en / fr / de / pt. La clave es el texto en castellano; "{}" marca una parte
/// que cambia (un número, un nombre) y se respeta en la traducción. Si un texto no está, queda en castellano.
final class Lang: ObservableObject {
    static let shared = Lang()
    static let codes = ["es", "en", "fr", "de", "pt"]
    static let names = ["Español", "English", "Français", "Deutsch", "Português"]

    @Published private(set) var code = "es"
    private var map: [String: String] = [:]
    private var templates: [(NSRegularExpression, String)] = []

    private init() {
        let sys = Locale.preferredLanguages.first.map { String($0.prefix(2)) } ?? "es"
        // Quien ya usaba la app (guideInit) sigue en castellano; una instalación nueva toma el idioma del sistema.
        let d = UserDefaults.standard
        let c = d.string(forKey: "lang") ?? (!d.bool(forKey: "guideInit") && Lang.codes.contains(sys) ? sys : "es")
        if d.string(forKey: "lang") == nil { d.set(c, forKey: "lang") }
        apply(c)
    }

    func set(_ c: String) {
        UserDefaults.standard.set(c, forKey: "lang")
        apply(c)
    }

    private func apply(_ c: String) {
        let lang = Lang.codes.contains(c) ? c : "es"
        var m: [String: String] = [:]
        var tpl: [(NSRegularExpression, String)] = []
        var tplLen: [Int] = []
        if let col = Lang.codes.firstIndex(of: lang), col > 0,
           let url = Bundle.main.url(forResource: "i18n", withExtension: "tsv"),
           let text = try? String(contentsOf: url, encoding: .utf8) {
            for line in text.split(separator: "\n", omittingEmptySubsequences: true) {
                if line.hasPrefix("#") { continue }
                let f = line.split(separator: "\t", omittingEmptySubsequences: false).map(String.init)
                if f.count <= col || f[col].isEmpty { continue }
                let k = Lang.unescape(f[0]), v = Lang.unescape(f[col])
                if k.contains("{}") {
                    let parts = k.components(separatedBy: "{}").map { NSRegularExpression.escapedPattern(for: $0) }
                    if let re = try? NSRegularExpression(pattern: "^" + parts.joined(separator: "(.*?)") + "$", options: [.dotMatchesLineSeparators]) {
                        tpl.append((re, v))
                        tplLen.append(k.replacingOccurrences(of: "{}", with: "").count)
                    }
                } else {
                    m[k] = v
                }
            }
        }
        map = m
        // Los más específicos (más texto fijo) primero.
        templates = tpl.indices.sorted { tplLen[$0] > tplLen[$1] }.map { tpl[$0] }
        cache = [:]
        code = lang
    }

    private static func unescape(_ s: String) -> String {
        s.contains("\\") ? s.replacingOccurrences(of: "\\n", with: "\n").replacingOccurrences(of: "\\t", with: "\t") : s
    }

    /// Texto traducido; si no está en la tabla, el original.
    /// Resultados ya calculados (también los que no tienen traducción): sin regex al repetir.
    private var cache: [String: String] = [:]

    func t(_ s: String) -> String {
        if code == "es" || s.isEmpty { return s }
        if let v = map[s] { return v }
        if let v = cache[s] { return v }
        if cache.count > 3000 { cache.removeAll() }
        let r = template(s)
        cache[s] = r
        return r
    }

    private func template(_ s: String) -> String {
        let ns = s as NSString
        for (re, v) in templates {
            guard let m = re.firstMatch(in: s, range: NSRange(location: 0, length: ns.length)) else { continue }
            var out = ""
            var rest = Substring(v)
            var i = 1
            while let r = rest.range(of: "{}") {
                out += rest[..<r.lowerBound]
                out += i < m.numberOfRanges ? ns.substring(with: m.range(at: i)) : ""
                rest = rest[r.upperBound...]
                i += 1
            }
            return out + rest
        }
        return s
    }
}

/// Atajo: texto de la interfaz en el idioma elegido.
func L(_ s: String) -> String { Lang.shared.t(s) }
