# CrossFitTimer - CLAUDE.md

## Descripcion del proyecto

App Android para CrossFit con 5 modos de cronometro (AMRAP, EMOM, For Time, Custom, Contador) y funcionalidades de registro de entrenamientos. Interfaz moderna con tema oscuro y colores vibrantes.

## Stack tecnologico

- **Lenguaje:** Kotlin 2.0.21
- **UI:** Jetpack Compose + Material 3 (BOM 2024.02.00)
- **Arquitectura:** MVVM con Hilt 2.50 (inyeccion de dependencias)
- **Base de datos:** Room 2.6.1 (SQLite)
- **Preferencias:** DataStore 1.0.0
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
│   │   ├── dao/
│   │   │   ├── WorkoutHistoryDao.kt   # CRUD historial
│   │   │   └── SavedWodDao.kt         # CRUD WODs guardados
│   │   ├── database/
│   │   │   └── CrossFitDatabase.kt    # Room DB (2 tablas)
│   │   └── entity/
│   │       ├── WorkoutHistory.kt      # Entidad historial
│   │       └── SavedWod.kt            # Entidad WODs guardados
│   └── model/
│       ├── TimerMode.kt         # Enum: AMRAP, EMOM, FOR_TIME, CUSTOM, COUNTER
│       ├── TimerState.kt        # Sealed class: Idle, Ready, Countdown, Running, Paused, Completed
│       ├── TimerConfig.kt       # Config inmutable del timer
│       ├── CustomInterval.kt    # Intervalo trabajo/descanso
│       └── IntervalType.kt      # Enum: WORK, REST
├── di/
│   └── DatabaseModule.kt        # Hilt module (provee DB y DAOs)
├── presentation/
│   ├── SharedConfigViewModel.kt # Comparte config entre Config->Timer
│   ├── navigation/
│   │   ├── NavGraph.kt          # Rutas de navegacion
│   │   └── Screen.kt            # Sealed class con rutas
│   └── screens/
│       ├── home/HomeScreen.kt           # Grid de modos + nav History/Settings
│       ├── config/
│       │   ├── ConfigScreen.kt          # Configuracion por modo
│       │   └── ConfigViewModel.kt
│       ├── timer/
│       │   ├── TimerScreen.kt           # Pantalla timer (landscape forzado)
│       │   └── TimerViewModel.kt        # Logica timer, ticks, rondas
│       ├── counter/CounterScreen.kt     # Contador fullscreen tap
│       ├── history/
│       │   ├── HistoryScreen.kt         # Lista historial
│       │   └── HistoryViewModel.kt
│       ├── settings/SettingsScreen.kt   # Ajustes (sonido, vibracion, pantalla)
│       └── manual_entry/ManualEntryScreen.kt  # Entrada manual de WODs
├── ui/theme/
│   ├── Theme.kt                 # Tema Material 3 oscuro
│   ├── Color.kt                 # Paleta: turquesa, magenta, amarillo
│   └── Type.kt                  # Tipografia
└── util/
    ├── Constants.kt             # Defaults y constantes
    └── TimeFormatter.kt         # Formateo MM:SS / HH:MM:SS
```

## Arquitectura y flujo de datos

### Patron MVVM
- **Screens** (Composables) observan StateFlow de **ViewModels**
- **ViewModels** gestionan estado y logica de negocio
- **Room DAOs** para persistencia
- **Hilt** inyecta dependencias (DB, DAOs)

### Flujo de navegacion
```
Home -> Config(mode) -> Timer(mode)  [landscape forzado]
Home -> Counter                       [fullscreen tap]
Home -> History                       [lista de entrenamientos]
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

## Base de datos (Room)

### Tabla: workout_history
| Campo | Tipo | Nota |
|-------|------|------|
| id | Int (PK auto) | |
| date | Long | Timestamp |
| mode | String | AMRAP/EMOM/FOR_TIME/CUSTOM |
| wodName | String? | |
| durationSeconds | Int | |
| roundsCompleted | Int | Default 0 |
| notes | String? | |
| photoUri | String? | |
| configJson | String | TimerConfig serializado |

### Tabla: saved_wods
| Campo | Tipo | Nota |
|-------|------|------|
| id | Int (PK auto) | |
| name | String | |
| mode | String | |
| description | String? | |
| photoUri | String? | |
| configJson | String | |
| createdAt | Long | |
| lastUsed | Long? | |

## Modos de timer

| Modo | Comportamiento | Default |
|------|---------------|---------|
| AMRAP | Cuenta atras, rondas manuales | 20 min |
| EMOM | Ronda auto cada minuto | 10 rondas |
| FOR_TIME | Cuenta ascendente, time cap opcional | 30 min cap |
| CUSTOM | Intervalos trabajo/descanso configurables | 8 rondas, 40s/20s |
| COUNTER | Tap fullscreen, sin timer | Colores ciclicos (6) |

## Localizacion

- Español (values-es) - principal
- Gallego (values-gl)
- Ingles (values/) - default/fallback
- Nota: la mayoria del texto UI esta hardcodeado en español dentro de los Composables

## Estado actual y funcionalidades pendientes

### Implementado
- Navegacion completa entre pantallas
- Logica de timer para AMRAP, EMOM, For Time, Custom
- Contador de rondas fullscreen
- Tema oscuro con paleta vibrante
- Arquitectura MVVM + Hilt + Room
- Orientacion landscape forzada en TimerScreen
- Keep screen on en Timer y Counter

### Pendiente / Sin implementar
- **Sonido/vibracion**: UI de settings lista, constantes definidas, pero NO hay implementacion de audio ni archivos de sonido en res/raw/
- **Historial**: Estructura DB existe, pantalla existe, pero NO se guarda automaticamente al completar un WOD
- **Entrada manual**: Pantalla existe pero NO tiene ViewModel ni esta conectada a la DB
- **WODs guardados/favoritos**: Tabla DB existe, DAO existe, pero NO hay pantalla/UI
- **Settings con DataStore**: UI existe pero preferencias NO se persisten (TODOs en codigo)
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
- VIBRATE (vibracion, sin implementar)
- POST_NOTIFICATIONS (futuro)
- CAMERA (reservado)
- READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE (fotos)
