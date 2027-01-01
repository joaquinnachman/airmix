"""Privacidad y términos: de textos.tsv salen Legal.kt, Legal.swift, las filas de i18n.tsv (las dos copias) y PRIVACIDAD.md.
Columnas: tipo (H título, h subtítulo, p párrafo, b ítem, u link), es, en, fr, de, pt. Correr desde la raíz: python3 tools/legal/gen.py"""
rows = [l.rstrip("\n").split("\t") for l in open("tools/legal/textos.tsv", encoding="utf-8") if l.strip()]
for r in rows: assert len(r) == (2 if r[0] == "u" else 6) and "{}" not in r[1], r
q = lambda s: s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")
note = "Generado por tools/legal/gen.py (no editar a mano): privacidad y términos, igual en las dos apps."
open("android/app/src/main/java/ar/joaquin/airmix/Legal.kt", "w", encoding="utf-8").write(
    f"package ar.joaquin.airmix\n\n/** {note} */\nobject Legal {{\n    class Item(val kind: Char, val text: String)\n\n    val TEXT = listOf(\n"
    + "".join(f"        Item('{r[0]}', \"{q(r[1])}\"),\n" for r in rows) + "    )\n}\n")
qs = lambda s: s.replace("\\", "\\\\").replace('"', '\\"')
open("ios/AirMix/Legal.swift", "w", encoding="utf-8").write(
    f"/// {note}\nenum Legal {{\n    struct Item {{ let kind: Character; let text: String }}\n\n    static let text: [Item] = [\n"
    + "".join(f"        Item(kind: \"{r[0]}\", text: \"{qs(r[1])}\"),\n" for r in rows) + "    ]\n}\n")
A, B = "# LEGAL:BEGIN (tools/legal/gen.py)\n", "# LEGAL:END\n"
for p in ("android/app/src/main/assets/i18n.tsv", "ios/AirMix/i18n.tsv"):
    s = open(p, encoding="utf-8").read()
    if A in s: s = s[:s.index(A)] + s[s.index(B) + len(B):]
    if not s.endswith("\n"): s += "\n"
    open(p, "w", encoding="utf-8").write(s + A + "".join("\t".join(r[1:]) + "\n" for r in rows if r[0] != "u") + B)
md = {"H": "# %s", "h": "## %s", "p": "%s", "b": "- %s", "u": "<%s>"}
open("PRIVACIDAD.md", "w", encoding="utf-8").write("\n\n".join(md[r[0]] % r[1] for r in rows) + "\n")
