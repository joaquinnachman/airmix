# OnMix (antes AirMix) — instrucciones para trabajar en este repo

**Nombre (01/01/2027):** la app se llama **OnMix**. Siguen diciendo "airmix" a propósito, y no hay que cambiarlos: el repo, `ar.joaquin.airmix`
(applicationId / bundle id: cambiarlo sería otra app, sin actualización ni datos), las preferencias `"airmix"`, la clave de firma, las carpetas
`ios/AirMix/` y `.../airmix/`, el asset `AirMix.apk` del Release (lo buscan las apps hasta 0.7.x y la web) y "AirMix X.Y.Z" en el nombre del Release.

App de control para consolas Behringer X Air (XR12/XR16/XR18) y X32/M32 por OSC/UDP.
Dueño: Joaquín Nachman. Uso principal: shows del dúo Garko y Palmito con una XR12 y una Samsung Tab A8.

## Regla principal: paridad Android ↔ iOS
- Hay **dos apps nativas**: `android/` (Kotlin, sin dependencias, vistas propias) e `ios/` (Swift/SwiftUI).
- **Todo cambio de funcionalidad, protocolo o diseño se hace en las dos** en el mismo commit/PR.
- Mantener `FEATURES.md` al día: cada función con su estado en Android e iOS.
- Las tablas de protocolo (direcciones OSC, campos .scn, índices de medidores y solos) tienen que ser idénticas en
  `android/.../Model.kt` + `Scenes.kt` e `ios/AirMix/Model.swift` + `Scenes.swift`.

## Compilación
- No hay SDK de Android ni Xcode local: compila GitHub Actions (`.github/workflows/build.yml`).
  - Job `android` en Ubuntu genera `OnMix.apk` y el mismo archivo como `AirMix.apk`.
  - Job `ios` en macOS genera el proyecto con XcodeGen (`ios/project.yml`) y un `OnMix-unsigned.ipa`.
  - Las dos salen en el mismo Release.
- Antes de cerrar un cambio hay que esperar a que los dos jobs pasen.

## Conexión con la web de Claraboya
- La web (repo `joaquinnachman/claraboya`) ofrece siempre el último Release de este repo:
  `/descargas/airmix.apk` redirige a `releases/latest/download/AirMix.apk`.
- El número de versión que muestra la web sale del nombre del Release ("OnMix (antes AirMix 0.8.0) · build N"),
  que el workflow arma con `versionName` de `android/app/build.gradle.kts`.
- Por eso, cada versión nueva sube `versionName` (y `versionCode`) y agrega sus "Novedades" en `LEEME.md`.
- El repo es público: nada de claves ni datos privados acá.

## Pantallas chicas (regla de Joaquín, 23/10/2026)
- En **cada** update hay que revisar también la versión de celular, no solo la de tablet:
  - pantalla MEZCLA y todas las pantallas que se tocaron;
  - nada de textos encimados o cortados;
  - faders con recorrido usable.
- Antes de entregar, renderizar o capturar en tamaño celular.

## Rendimiento (el motivo de la app)
- Nada de asignaciones en los caminos calientes (medidores, onDraw/Canvas).
- Medidores: un único timer a ~30 fps redibuja solo los visibles.
- Envíos coalescidos por dirección. Suscripciones atadas al ciclo de vida de cada vista.

## Idioma
- La interfaz y los textos al usuario van en castellano rioplatense.

## Pendientes (desde 11/11/2026)
- La lista está en `PENDIENTES.md` (acá) y en el documento `claude/AirMix-pendientes.md` del Proyecto "Duo GYP". Tienen que quedar iguales: al cambiar una, actualizar la otra.
- Todos los lunes 11:32 (Buenos Aires) una tarea programada implementa "Próxima versión", compila, revisa capturas y publica el Release; la app avisa sola del update.
- Nunca solos: "Futuro", "No hacer" y el cambio de clave de firma (obliga a desinstalar y corta el aviso de actualización).

## Copia en Google Drive (desde 29/11/2026)
- Joaquín comparte este link para que otros instalen: carpeta **ONMIX** (antes AIRMIX) de su Google Drive
  (https://drive.google.com/drive/folders/19zihcxQFm5CRmR6PCkPavqhNiU9ryWfY, "cualquiera con el link puede ver").
  - `ANDROID` (id `1Y0fCGKsmh4FOTqdcQvVAn2S7nqYhaf8e`): `OnMix X.Y.Z.apk` + doc "Instrucciones de instalación (Android)".
  - `MAC` (id `147jn7KdD6nnPkalVQYyE91YV7lZo4E25`): `OnMix X.Y.Z (sin firmar).ipa` (iPhone y iPad) + doc "Instrucciones de instalación (iPhone y iPad)".
- **Cada vez que se publica un Release** (la tarea de los lunes o un "compilá"): con el conector de Google Drive,
  1. bajar `OnMix.apk` y `OnMix-unsigned.ipa` del Release nuevo (`gh api` REST, assets con `Accept: application/octet-stream`);
  2. subirlos a `ANDROID` y `MAC` con el nombre de la versión (`disableConversionToGoogleType: true`);
  3. recién después, mandar a la papelera los `.apk` / `.ipa` anteriores de esas carpetas (nunca los docs de instrucciones);
  4. si cambió algo de cómo se instala o se conecta, actualizar los docs de instrucciones.
- Si en la sesión no está el conector de Google Drive, no se saltea en silencio: avisarle a Joaquín que la copia en Drive quedó sin actualizar.
