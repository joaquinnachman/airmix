import SwiftUI

@main
struct AirMixApp: App {
    init() {
        // Antes que nada: instalación nueva (tutorial) o actualización (solo novedades).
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
