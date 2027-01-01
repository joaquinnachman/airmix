"""Logo OnMix (D1): la o es una perilla y las patas de la n son dos faders. Ver LEEME.md.
Uso: python3 gen.py sora-latin-800-normal.woff2 salida/"""
import sys
from fontTools.ttLib import TTFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen

FONT, OUT = sys.argv[1], sys.argv[2]
ORANGE, DARK, WHITE, CAP = "#FF7A45", "#12161B", "#E8EDF2", "#FFFFFF"
f = TTFont(FONT); gs = f.getGlyphSet(); cmap = f.getBestCmap(); upm = f["head"].unitsPerEm
n2 = lambda v: ("%.2f" % v).rstrip("0").rstrip(".")

def word(s, size, x, tracking=0.0):
    """Texto a trazos: borde izquierdo en x, línea de base en y=0."""
    def run(x0):
        sc = size / upm; p = SVGPathPen(gs, ntos=n2); b = BoundsPen(gs); cx = 0
        for ch in s:
            g = cmap[ord(ch)]; t = (sc, 0, 0, -sc, x0 + cx * sc, 0)
            gs[g].draw(TransformPen(p, t)); gs[g].draw(TransformPen(b, t)); cx += gs[g].width + tracking * upm
        return p.getCommands(), b.bounds
    return run(x - run(0)[1][0])

def circle(cx, cy, r): return f"M{n2(cx-r)} {n2(cy)} a{r} {r} 0 1 0 {2*r} 0 a{r} {r} 0 1 0 {-2*r} 0 Z"
def rect(cx, cy, w, h, r):
    x, y = cx - w / 2, cy - h / 2
    return (f"M{n2(x+r)} {n2(y)} h{n2(w-2*r)} a{r} {r} 0 0 1 {r} {r} v{n2(h-2*r)} a{r} {r} 0 0 1 {-r} {r} "
            f"h{n2(2*r-w)} a{r} {r} 0 0 1 {-r} {-r} v{n2(2*r-h)} a{r} {r} 0 0 1 {r} {-r} Z")
N = ("M132 -6 V-54 a63 63 0 0 1 126 0 V-6 a6 6 0 0 1 -6 6 H222 a6 6 0 0 1 -6 -6 V-54 a21 21 0 0 0 -42 0 "
     "V-6 a6 6 0 0 1 -6 6 H138 a6 6 0 0 1 -6 -6 Z")
LEGS = ((153, -34), (237, -58))

# Primitivas: ("f", color, path) relleno, ("s", color, ancho, path) trazo. Caja de "on": x 0..258, y -117..0.
def on(caplines=True):
    p = [("f", ORANGE, circle(59, -58, 59)), ("s", DARK, 17, "M59 -58 L86 -85"), ("f", ORANGE, N)]
    for x, y in LEGS:
        p += [("s", DARK, 9, f"M{x} -16 V-72"), ("f", CAP, rect(x, y, 34, 22, 6))]
        if caplines: p.append(("s", DARK, 5, f"M{x-9} {y} H{x+9}"))
    return p

# Un solo color (íconos temáticos de Android): los controles van calados.
MONO = [("f", "#000000", circle(59, -58, 59) + " M53 -64 L80 -91 a8.5 8.5 0 0 1 12 12 L65 -52 a8.5 8.5 0 0 1 -12 -12 Z"),
        ("f", "#000000", N + " " + " ".join(rect(x, y, 30, 18, 5) for x, y in LEGS))]

def svg(p):
    return "".join(f'<path d="{q[2]}" fill="{q[1]}"/>' if q[0] == "f" else
                   f'<path d="{q[3]}" fill="none" stroke="{q[1]}" stroke-width="{q[2]}" stroke-linecap="round"/>' for q in p)
def avd(p, even=False):
    e = ' android:fillType="evenOdd"' if even else ""
    return "\n        ".join(f'<path android:fillColor="{q[1]}"{e} android:pathData="{q[2]}"/>' if q[0] == "f" else
        f'<path android:strokeColor="{q[1]}" android:strokeWidth="{q[2]}" android:strokeLineCap="round" android:pathData="{q[3]}"/>' for q in p)
def write(name, s): open(f"{OUT}/{name}", "w").write(s)
def vector(w, h, vw, vh, tx, ty, sc, body, what):
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generado por tools/logo/gen.py: {what}. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="{n2(w)}dp" android:height="{n2(h)}dp"
    android:viewportWidth="{n2(vw)}" android:viewportHeight="{n2(vh)}">
    <group android:translateX="{n2(tx)}" android:translateY="{n2(ty)}" android:scaleX="{sc}" android:scaleY="{sc}">
        {body}
    </group>
</vector>
'''

# Ícono de iOS (1024, cuadrado opaco: iOS redondea solo) y vista previa.
z = 196 / 258
art = f'<g transform="translate({n2(120-129*z)},{n2(120+58.5*z)}) scale({z:.4f})">{svg(on())}</g>'
for name, rx in (("icon-1024.svg", 0), ("icon-preview.svg", 54)):
    write(name, f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240"><rect width="240" height="240" rx="{rx}" fill="{DARK}"/>{art}</svg>')
# Ícono adaptativo de Android: dentro del círculo seguro de 66 dp.
a = 0.228
assert (129**2 + 58.5**2) ** .5 * a < 33
for name, p, e in (("ic_launcher_foreground.xml", on(), False), ("ic_launcher_monochrome.xml", MONO, True)):
    write(name, vector(108, 108, 108, 108, 54 - 129 * a, 54 + 58.5 * a, a, avd(p, e), "ícono OnMix"))
# Marca "on" sola (bienvenida del tutorial).
write("logo_mark.xml", vector(96, 43.5, 258, 117, 0, 117, 1, avd(on()), 'marca "on"'))
write("mark.svg", f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 -117 258 117" width="258" height="117">{svg(on())}</svg>')
# Logo de la barra: "on" + "mix". Sin la rayita de las tapas, que a ese tamaño ensucia.
xb = word("x", 100, 0)[1]; size = 11400 / (xb[3] - xb[1])
mix, mb = word("mix", size, 272, -.01)
top, W = -mb[1] + 1, mb[2] + 1
for suf, ink in (("", WHITE), ("_light", DARK)):
    p = on(False) + [("f", ink, mix)]
    write(f"logo_lockup{suf}.xml", vector(26 * W / top, 26, W, top, 0, top, 1, avd(p), 'logo de la barra ("onmix")'))
    write(f"logo{suf}.svg", f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 {n2(-top)} {n2(W)} {n2(top)}" width="{n2(W)}" height="{n2(top)}">{svg(p)}</svg>')
print("lockup", round(W), "x", round(top))
