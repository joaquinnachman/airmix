#!/usr/bin/env python3
"""Paletas de los SKINS: una sola tabla para Android (Ui.kt) e iOS (Theme.swift).
Uso: python3 tools/skins/gen.py   (reescribe lo que está entre las marcas SKINS:BEGIN / SKINS:END)
Columnas: GRAFITO, CLARO, VINTAGE, BRINDIS, NEON."""
import os, re
ROOT = os.path.join(os.path.dirname(__file__), "..", "..")
T = """
BG 0F1216 E9EDF1 D9C49C 050505 0A0420
TOP 0B0E11 DCE2E8 D1B988 000000 06021A
NAV_BG 0B0E11 DCE2E8 D1B988 000000 06021A
PANEL 161B21 F3F5F8 E6D5B2 0D0C09 120832
SURFACE 1C222A FFFFFF F5EBD3 14120D 1A0D45
SURFACE2 252D37 DDE3EA E3D0A8 1D1A12 261262
LINE 2E3743 AEB9C4 A98A58 5C4A22 5B2FB8
GRAPH 0C0F13 FFFFFF FFF8E6 050505 05021A
STRIP 141920 F8FAFB F0E3C6 0B0A08 100730
STRIP_HI 1C232C FFFFFF FAF1DC 1A160C 200E5C
STRIP_LO 10141A F4F7F9 E4D2AA 000000 0A0420
STRIP_MASTER 181E26 FFFFFF FAF2DF 15120A 1B0C4A
ACCENT FF7A45 C2410C 9E2C14 E3B94F FF2FD0
SENDS 4CC9F0 0A6E94 1D4F85 9CCBE0 19E3FF
MUTE E5484D D3232B C0271D E5484D FF3355
SOLO F5C542 F5B301 F0AE1A FFE45C FFE600
TEXT E8EDF2 161B21 2B1A0E FBF3DC F4EEFF
TEXT_DIM 8A96A3 505B67 55402A A3946F A996DD
GRID 1F262F E0E5EA E2D2AE 1D1A12 1D0F4D
DIVIDER 2E3743 BEC8D1 B99C6A 3A3018 3D2285
GREEN 3DD68C 0F7A47 2A5A1C 3DD68C 2BFF9E
YELLOW F5C542 8A5A00 704500 F5C542 FFE53D
RED E5484D C4212A A52017 E5484D FF3355
METER_GREEN 3DD68C 1FA866 6DBE45 3DD68C 1CFF8F
METER_YELLOW F5C542 E8A600 F2B632 F5C542 FFE53D
METER_RED E5484D D3232B E23B24 E5484D FF3355
METER_BG 0A0D10 CBD3DB 2A1C10 1F1B11 03010F
METER_SCALE 4F9E78 23744C 4A6420 4F9E78 2FB98A
TICK 66727F 697582 75593A 7D6F4C 7E69BE
FILL 5B6775 5B6775 75593A 6B5D3A 5B2FB8
CAP E8EDF2 2B333D 3A322B F6DC8E 0A0420
CAP_SHADE B9C2CC 12161B 0E0B08 A87B22 0A0420
CAP_DRAG FFFFFF 000000 000000 FFF2C0 2A1468
PAN_DOT E8EDF2 161B21 2B1A0E F6DC8E 19E3FF
KNOB_BG 2A323C CFD7DE C9B083 2A2414 2E1778
KNOB_FACE 1C222A EEF1F4 F5EBD3 14120D 120832
CHIP_OFF 2E3743 C6CFD8 CDB78C 3A3018 35208A
BADGE 0C2A36 D3ECF5 D3E0D4 1F2A30 0B2A5A
OK_BG 0F1F17 DDF3E7 E2E8C4 0F1F17 06302B
OK_LINE 1F5A3D 6FBF97 8BA35A 1F5A3D 14A37A
WARM_BG 17130F FFF5EE F8E9D2 120E05 220733
WARM_SUB D9B9A6 8A4522 8A3A1C E6CF94 FF9BE8
WARM_TEXT B9A99D 6A5648 5F4630 B5A47A C9A3D8
COOL_BG 0F171D EFF8FC E6E9DC 0A0D0F 071642
COOL_SUB A9D4E6 1D627F 1D4F85 BFDCE8 8FEFFF
COOL_TEXT 8FA6B2 4A606B 4A5650 8E9FA6 94A9E0
TILE 141C23 FFFFFF FAF2DF 0F0E0A 140A3C
TILE_LINE 24313A B9CCD7 BFA677 4A3C1C 4527A0
TILE_ON 12303D CFEAF5 CFDED2 1B2B33 0B3A66
RADAR_BG 121519 FFFFFF F5EBD3 0D0C09 0E0630
RADAR_GRID 23272F DAE0E6 DCC9A0 2A2414 2A1670
RADAR_EDGE 2A2F38 B9C3CD B99C6A 5C4A22 5B2FB8
"""
S = """
CH FF7A45 C2410C 9E2C14 E3B94F FF2FD0
AUX C764E8 8E2DB0 7B2D6B D59AE0 B26BFF
RTN 2EC4B6 0B776C 155845 7FD1B5 1CFFC4
BUS 4CC9F0 0A6E94 1D4F85 9CCBE0 19E3FF
MTX 8C9EFF 4454C4 4A4A9A B3B4F0 8C9BFF
FXSEND FFB547 965300 754200 F0965A FFB300
DCA F06292 B81F56 9E2350 F08FAE FF7A9E
LR E8EDF2 161B21 2B1A0E FBF3DC F4EEFF
"""
rows = [l.split() for l in T.strip().splitlines()]
sect = [l.split() for l in S.strip().splitlines()]
def camel(n):
    if n == "TEXT_DIM": return "dim"
    a = n.lower().split("_"); return a[0] + "".join(x.capitalize() for x in a[1:])
def lum(h):
    f = lambda v: v/12.92 if v <= .03928 else ((v+.055)/1.055)**2.4
    r, g, b = (f(int(h[i:i+2], 16)/255) for i in (0, 2, 4)); return .2126*r+.7152*g+.0722*b
def contrast(a, b):
    a, b = sorted((lum(a), lum(b)), reverse=True); return (a+.05)/(b+.05)
def put(path, tag, body):
    p = os.path.join(ROOT, path); s = open(p, encoding="utf-8").read()
    s, n = re.subn(r"(// SKINS:BEGIN " + tag + r"[^\n]*\n).*?([ \t]*// SKINS:END " + tag + r")", lambda m: m.group(1) + body + m.group(2), s, flags=re.S)
    assert n == 1, (path, tag); open(p, "w", encoding="utf-8").write(s)
if __name__ == "__main__":
    k = lambda r: "    val %s get() = c(%s)\n" % (r[0], ", ".join("0xFF" + x for x in r[1:]))
    ui = "android/app/src/main/java/ar/joaquin/airmix/Ui.kt"
    put(ui, "colores", "".join(map(k, rows))); put(ui, "sectores", "".join(map(k, sect)))
    sw = [r for r in rows if r[0] not in ("NAV_BG", "DIVIDER")]
    out = "".join("    let %s: Color\n" % camel(r[0]) for r in sw) + "    let sector: [Color]\n\n    /// GRAFITO, CLARO, VINTAGE, BRINDIS, NEÓN.\n    static let all: [Palette] = [graphite, light, vintage, toast, neon]\n"
    for i, n in enumerate(("graphite", "light", "vintage", "toast", "neon")):
        out += "    static let %s = Palette(\n" % n + "".join("        %s: Color(hex: 0x%s),\n" % (camel(r[0]), r[i+1]) for r in sw)
        out += "        sector: [%s]\n    )\n" % ", ".join("Color(hex: 0x%s)" % r[i+1] for r in sect)
    put("ios/AirMix/Theme.swift", "paletas", out)
    put("ios/AirMix/Theme.swift", "accesos", "".join("    static var %s: Color { p.%s }\n" % (camel(r[0]), camel(r[0])) for r in sw))
    d = {r[0]: r[1:] for r in rows + sect}
    for i, n in enumerate(("GRAFITO", "CLARO", "VINTAGE", "BRINDIS", "NEON")):
        for fg in ("TEXT", "TEXT_DIM", "ACCENT", "SENDS", "GREEN", "YELLOW", "RED", "CH", "AUX", "RTN", "BUS", "MTX", "FXSEND", "DCA"):
            for bg in ("TOP", "BG", "STRIP_LO", "SURFACE"):
                c = contrast(d[fg][i], d[bg][i])
                if c < 3.6: print("contraste bajo", n, fg, "sobre", bg, round(c, 2))
