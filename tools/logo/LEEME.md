# Logo OnMix (D1, elegido por Joaquín el 01/01/2027)

La "o" es una perilla y las patas de la "n" son dos faders. "mix" va en Sora 800 (SIL OFL) convertido a trazos.
`gen.py` genera todo desde una sola definición (la fuente sale de `npm pack @fontsource/sora`):

    python3 gen.py sora-latin-800-normal.woff2 salida/
    NODE_PATH=$(npm root -g) node render.js '[["salida/icon-1024.svg","salida/icon-1024.png",1024,1024,"#12161B"]]'

Salidas y destino:
- `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `logo_lockup.xml`, `logo_lockup_light.xml`, `logo_mark.xml` → `android/app/src/main/res/drawable/`
- `icon-1024.png` (cuadrado opaco, iOS redondea solo) → `ios/AirMix/Assets.xcassets/AppIcon.appiconset/`
- `logo.svg`, `logo_light.svg` y `mark.svg` → `Logo`, `LogoLight` y `LogoMark` `.imageset/logo.svg`

Colores: fondo #12161B, naranja #FF7A45, blanco #E8EDF2, tapas de fader #FFFFFF.
