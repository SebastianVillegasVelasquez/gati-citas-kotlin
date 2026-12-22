# SelectorFechaHora

Captura: `docs/design/capturas/SelectorFechaHora.png`

Elige día, hora y duración con toques grandes, sin teclado.
- **Día:** Hoy, Mañana y Otro. "Otro" abre el `DatePickerDialog` de Material 3.
- **Hora:** llega puesta en la próxima hora libre. Los botones suman o restan 15 min. Debajo van hasta tres horas libres del día elegido.
- **Elegir otra hora** abre el `TimePicker` de Material 3 en 12 horas.
- **Duración:** 1 h por defecto.
- "Libre" quiere decir que cabe la duración elegida y sobran 15 min con las vecinas. Al cambiar la duración se recalcula.
- Los botones de hora se anuncian como "15 minutos antes" y "15 minutos después".
**No** usar la rueda giratoria ni el reloj como primera opción: piden precisión.
