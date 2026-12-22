import SwiftUI

@main
struct AirMixApp: App {
    init() {
        // Idioma antes que nada (decide según si ya se usaba la app), después tutorial o novedades.
        _ = Lang.shared
        // Tema claro / oscuro guardado.
        _ = Theme.shared
        // Instalación nueva (tutorial) o actualización (solo novedades).
        Guide.shared.setup()
        Core.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .persistentSystemOverlays(.hidden)
                .onAppear { UIApplication.shared.isIdleTimerDisabled = true } // pantalla siempre encendida en el show
        }
    }
}
