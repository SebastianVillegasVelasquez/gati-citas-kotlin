# ChipSeleccion

Captura: `docs/design/capturas/ChipSeleccion.png`

Una opción de un grupo corto: servicio, día, hora sugerida o duración.
- Base: `FilterChip`. Alto mínimo `tacto-min`: el de Material 3 es más bajo y hay que subirlo.
- La elegida lleva visto, borde `primary` y fondo `primary-container`. El visto es lo que la distingue sin color.
- "Otro" en servicio abre un campo de texto. El servicio se guarda como texto libre.
- Si no caben, pasan a otra línea con `FlowRow`. No usar desplazamiento horizontal: esconde opciones.
