# FarmaTurno

Aplicación móvil de portafolio para gestionar inventario de farmacia por lotes. Funciona sin conexión y se inicia con cinco lotes ficticios.

## Funciones

- Buscar por producto o código de lote y filtrar lotes vigentes, por vencer, vencidos o agotados.
- Registrar una entrada con categoría, código único, cantidad y fecha de vencimiento.
- Previsualizar y confirmar salidas con FEFO (primero vence, primero sale). El sistema excluye lotes vencidos y registra cuántas unidades tomó de cada lote.
- Consultar el historial y conservar los cambios al cerrar y reabrir la aplicación.

## Ejecutar y probar

Requisitos para Android: Android Studio, JDK 17 o 21, Android SDK 36 y un emulador o dispositivo con API 24 o superior. Abre la raíz del repositorio, selecciona `androidApp` y pulsa **Run**. Gradle Wrapper descarga las dependencias la primera vez.

```powershell
.\gradlew.bat :androidApp:assembleDebug :shared:testAndroidHostTest
```

En macOS o Linux usa `./gradlew` para la compilación Android. El APK de depuración se genera en `androidApp/build/outputs/apk/debug/`.

Para probar la regla FEFO con los datos iniciales, entra en **Salida**, selecciona **Guantes de nitrilo** e ingresa **15** unidades. La asignación toma 12 de **GN-042** y 3 de **GN-061**. Después de confirmar, **Historial** muestra esas dos asignaciones dentro del mismo movimiento.

## Arquitectura

| Capa | Responsabilidad |
| --- | --- |
| `shared/commonMain/domain` | Modelos, reglas de vencimiento, validación, asignación FEFO y contrato de almacenamiento. |
| `shared/commonMain/data` | Serializa el inventario y su historial en un mismo estado persistido. |
| `shared/commonMain/presentation` | Pantallas de Compose Multiplatform y estado de UI en el ViewModel. |
| `androidApp`, `shared/iosMain` e `iosApp` | Entrada Android con SharedPreferences y entrada iOS con UserDefaults. |

La compilación, las cinco pruebas automatizadas y la ejecución en emulador se comprobaron en Android. La integración iOS se incluye para validarla en una Mac con JDK 17 o 21, Xcode y XcodeGen. Desde la raíz, ejecuta `xcodegen generate --spec iosApp/project.yml --project iosApp` y abre `iosApp/FarmaTurno.xcodeproj`. El script de Xcode compila el framework Kotlin con la [integración directa](https://kotlinlang.org/docs/multiplatform/multiplatform-direct-integration.html).

El proyecto toma como referencia la arquitectura móvil por capas de [Pharma-Mobil-Lee-V2](https://github.com/LeeBOP12/Pharma-Mobil-Lee-V2).
