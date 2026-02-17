# R++ (CrossFitTimer) - CLAUDE.md

## Descripcion del proyecto

App Android de cronometros para CrossFit llamada **R++**, con 5 modos de cronometro (AMRAP, EMOM, For Time, Custom, Contador). Interfaz moderna con tema oscuro y colores vibrantes. Soporte para presets personalizados persistentes.

## Stack tecnologico

- **Lenguaje:** Kotlin 2.0.21
- **UI:** Jetpack Compose + Material 3 (BOM 2024.02.00)
- **Arquitectura:** MVVM con Hilt 2.50 (inyeccion de dependencias)
- **Preferencias:** DataStore 1.0.0 (settings + presets custom en JSON)
- **Navegacion:** Navigation Compose 2.7.7
- **Asincronia:** Coroutines 1.7.3 + StateFlow/Flow
- **Imagenes:** Coil 2.5.0
- **Serializacion:** Kotlinx Serialization 1.6.2
- **SDK:** minSdk 26, targetSdk 34, compileSdk 34, Java 11

## Comandos utiles

```bash
# Compilar el proyecto
./gradlew assembleDebug

# Ejecutar tests unitarios
./gradlew test

# Ejecutar tests de instrumentacion
./gradlew connectedAndroidTest

# Limpiar y compilar
./gradlew clean assembleDebug

# Verificar lint
./gradlew lint
```

## Estructura del proyecto

```
app/src/main/java/com/crossfit/timer/
├── CrossFitTimerApp.kt          # Application class (Hilt entry point)
├── MainActivity.kt              # Single Activity (Compose)
├── data/
│   ├── local/
│   │   └── SettingsDataStore.kt # Preferencias + presets custom (DataStore)
│   └── model/
│       ├── TimerMode.kt         # Enum: AMRAP, EMOM, FOR_TIME, CUSTOM, COUNTER
│       ├── TimerState.kt        # Sealed class: Idle, Ready, Countdown, Running, Paused, Completed
│       ├── TimerConfig.kt       # Config inmutable del timer
│       ├── CustomInterval.kt    # Intervalo trabajo/descanso
│       └── IntervalType.kt      # Enum: WORK, REST
├── di/
│   └── SettingsModule.kt        # Hilt module (provee SettingsDataStore)
├── presentation/
│   ├── SharedConfigViewModel.kt # Comparte config entre Config->Timer
│   ├── navigation/
│   │   ├── NavGraph.kt          # Rutas de navegacion
│   │   └── Screen.kt            # Sealed class con rutas
│   └── screens/
│       ├── home/HomeScreen.kt           # Grid de modos + nav Settings
│       ├── config/ConfigScreen.kt       # Configuracion por modo + presets custom
│       ├── timer/
│       │   ├── TimerScreen.kt           # Pantalla timer (landscape forzado)
│       │   └── TimerViewModel.kt        # Logica timer, ticks, rondas
│       ├── counter/CounterScreen.kt     # Contador fullscreen tap
│       └── settings/
│           ├── SettingsScreen.kt        # Ajustes (sonido, vibracion, pantalla, countdown)
│           └── SettingsViewModel.kt     # Logica settings con DataStore
├── ui/theme/
│   ├── Theme.kt                 # Tema Material 3 oscuro
│   ├── Color.kt                 # Paleta: turquesa, magenta, amarillo
│   └── Type.kt                  # Tipografia
└── util/
    ├── Constants.kt             # Defaults y constantes
    ├── SoundManager.kt          # Audio via ToneGenerator (7 tipos de sonido)
    ├── TimeFormatter.kt         # Formateo MM:SS / HH:MM:SS
    └── VibrationManager.kt      # Vibracion via VibrationEffect (5 patrones)
```

## Arquitectura y flujo de datos

### Patron MVVM
- **Screens** (Composables) observan StateFlow de **ViewModels**
- **ViewModels** gestionan estado y logica de negocio
- **DataStore** para persistencia de preferencias y presets
- **Hilt** inyecta dependencias (SettingsDataStore)

### Flujo de navegacion
```
Home -> Config(mode) -> Timer(mode)  [landscape forzado]
Home -> Counter                       [fullscreen tap]
Home -> Settings                      [preferencias]
```

### Estado del timer (maquina de estados)
```
Idle -> Ready -> Countdown(3,2,1) -> Running <-> Paused
                                        |
                                        v
                                    Completed
```

### SharedConfigViewModel
- ConfigScreen escribe la config via `setConfig()`
- TimerScreen la lee via `sharedConfig`
- Patron compartido entre pantallas via Hilt (activityViewModels)

## Persistencia (DataStore)

### Preferencias (key-value)
| Key | Tipo | Default | Descripcion |
|-----|------|---------|-------------|
| SOUND_ENABLED | Boolean | true | Activar sonidos |
| VIBRATION_ENABLED | Boolean | true | Activar vibracion |
| KEEP_SCREEN_ON | Boolean | true | Pantalla siempre encendida |
| BEEP_LAST_SECONDS | Int | 3 | Segundos de aviso final |
| COUNTDOWN_SECONDS | Int | 10 | Duracion countdown inicial |

### Presets personalizados (JSON)
| Key | Tipo | Descripcion |
|-----|------|-------------|
| CUSTOM_PRESETS | String (JSON) | Lista de CustomPreset serializados |

CustomPreset contiene: name, mode, config (TimerConfig serializado). Se gestionan desde ConfigScreen.

## Modos de timer

| Modo | Comportamiento | Default |
|------|---------------|---------|
| AMRAP | Cuenta atras, rondas manuales | 20 min |
| EMOM | Ronda auto cada minuto | 10 rondas |
| FOR_TIME | Cuenta ascendente, time cap opcional | 30 min cap |
| CUSTOM | Intervalos trabajo/descanso configurables | 8 rondas, 40s/20s |
| COUNTER | Tap fullscreen, sin timer | Colores ciclicos (6) |

## Sonido y vibracion

### SoundManager (ToneGenerator)
- playCountdownTick(), playGoBeep(), playWarningBeep()
- playRoundTransition(), playWorkStart(), playRestStart(), playComplete()
- Usa AudioManager.STREAM_MUSIC, no requiere archivos en res/raw/

### VibrationManager (VibrationEffect)
- vibrateCountdownTick(), vibrateGo(), vibrateWarning()
- vibrateRoundTransition(), vibrateComplete()
- Compatible API 31+ (VibratorManager) y versiones anteriores

## Localizacion

- Español (values-es) - principal
- Gallego (values-gl)
- Ingles (values/) - default/fallback
- Nota: la mayoria del texto UI esta hardcodeado en español dentro de los Composables

## Estado actual y funcionalidades pendientes

### Implementado
- Navegacion completa entre pantallas (5 pantallas)
- Logica de timer para AMRAP, EMOM, For Time, Custom
- Contador de rondas fullscreen
- Tema oscuro con paleta vibrante
- Arquitectura MVVM + Hilt + DataStore
- Orientacion landscape forzada en TimerScreen
- Keep screen on en Timer y Counter
- Sonido con ToneGenerator (7 tipos distintos)
- Vibracion con VibrationEffect (5 patrones)
- Settings persistentes con DataStore (sonido, vibracion, pantalla, countdown)
- Presets personalizados guardados en DataStore (crear, cargar, eliminar desde ConfigScreen)

### Pendiente / Sin implementar
- **Tests**: Solo tests de ejemplo, sin tests reales

## Convenciones de codigo

- Idioma del codigo: ingles (nombres de clases, funciones, variables)
- Idioma de la UI: español (textos hardcodeados en Composables)
- Composables: una funcion @Composable por pantalla principal
- ViewModels: usan StateFlow con `_uiState` privado y `uiState` publico
- Navegacion: rutas definidas como sealed class en Screen.kt
- Package: `com.crossfit.timer`

## Permisos declarados (AndroidManifest)

- WAKE_LOCK (mantener pantalla encendida)
- VIBRATE (vibracion)
- POST_NOTIFICATIONS (futuro)
- CAMERA (reservado)
- READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE (fotos)
