# Implementación en Compose

## Qué va en cada lugar

| Pieza | Dónde | Archivo |
| --- | --- | --- |
| Roles de Material 3 | `ColorScheme` | `ui/theme/Color.kt`, `Theme.kt` |
| Los cuatro estados de cita | `LocalEstadoColors`, propio | `ui/theme/Color.kt` |
| Escala de letra | `Typography` | `ui/theme/Type.kt` |
| Radios | `Shapes` | `ui/theme/Shape.kt` |
| Espacios y tamaños | objeto `Dimen`, propio | `ui/theme/Shape.kt` |
| Gatos e iconos | `res/drawable` | `res/drawable/*.xml` |
| Nunito | `res/font/nunito_variable.ttf` | ya copiado |

Los estados no van en `ColorScheme` porque Material 3 no tiene roles para ellos. Forzarlos en `tertiary` o `error` haría que otros componentes los tomaran sin avisar.


## Tema
- La plantilla de Android Studio trae `dynamicColor = true`. Con eso, en Android 12 o más nuevo los colores salen del fondo de pantalla. `Theme.kt` elimina ese parámetro.
- Se definen **todos** los roles. El que falte toma el morado base de Material 3, y eso aparece tarde: en un diálogo o un selector de fecha.
- `nunito_variable.ttf` tiene como peso inicial 200. Sin `FontVariation` el texto sale delgadísimo. `Type.kt` fija 500, 700 y 800.

## Componentes de Material 3 que alcanzan
`Button`, `OutlinedButton`, `TextButton`, `FilledTonalIconButton`, `ExtendedFloatingActionButton`, `FilterChip`, `OutlinedTextField`, `AlertDialog`, `Snackbar`, `DatePickerDialog`, `TimePicker`, `Scaffold`.

## Componentes propios
| Componente | Se arma con |
| --- | --- |
| `TarjetaProxima` | `Surface` y dos `Path` para las orejas |
| `TarjetaCita` | `Surface(onClick)` y `Row` |
| `ChipEstado` | `Row` con fondo. No usar `AssistChip`: sería táctil |
| `AvisoChoque`, `CitaPorRevisar` | `Surface` con `secondaryContainer` |
| `PasoHora` | dos `FilledTonalIconButton` y un `Text` |
| `GatoAnimado` | `rememberVectorPainter` con grupos `ojos` y `cola` |
| `EstadoVacio` | `Column` con gato, título, apoyo y botón opcional |

`GatoAnimado` se hace con `androidx.compose.ui.graphics.vector`, que ya está en Compose. No hace falta Lottie. Los gatos quietos usan `painterResource`.

## Datos que el diseño necesita
- `EstadoCita`: `PENDIENTE`, `CONFIRMADA`, `COMPLETADA`, `CANCELADA`. Guardarlo como texto, no como número de orden: así reordenar el `enum` no daña las citas viejas.
- **Por revisar** se calcula, no se guarda: `fin < ahora` y estado pendiente o confirmada. Guardarlo crearía dos verdades que se pueden contradecir.
- Choque: `inicioA < finB && inicioB < finA`. Muy pegada: hueco entre 0 y 14 min. Exactamente 15 min no avisa. Es una función pura: va con pruebas unitarias.
- Nombre normalizado, sin tildes y en minúsculas, en columna aparte para la búsqueda.

## Lo que puede fallar
- **Alarmas:** se pierden al reiniciar el teléfono. Reprogramarlas con `BOOT_COMPLETED`, al actualizar la app y al cambiar la hora o la zona horaria.
- **Alarmas exactas:** `SCHEDULE_EXACT_ALARM` viene negado en instalaciones nuevas desde Android 14. Una app de calendario puede declarar `USE_EXACT_ALARM`, que no se le pide a la usuaria.
- **Pérdida del teléfono:** todo vive en un solo aparato. Revisar que la copia automática de Android incluya la base de datos y **probar la restauración** antes de que ella deje el papel.
- **Barras del sistema:** con `targetSdk` 35 o mayor la app dibuja de borde a borde. La barra inferior y el botón de guardar necesitan `WindowInsets`.

## Lista de prueba
- Letra del sistema al 200 % y tamaño de pantalla grande, en 360 dp de ancho.
- TalkBack: crear una cita completa sin mirar.
- Un nombre de 40 letras, un día con 12 citas y dos citas a la misma hora.
- Tema oscuro y "Quitar animaciones".
- Matar la app desde recientes y esperar un aviso en el Xiaomi real.
