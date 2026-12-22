# ChipEstado

Captura: `docs/design/capturas/ChipEstado.png`

Dice el estado de una cita con icono, palabra y color, en ese orden de importancia.
| Estado | Icono | Fondo |
| --- | --- | --- |
| Pendiente | reloj | `estado-pendiente` |
| Confirmada | visto | `estado-confirmada` |
| Completada | patita | `estado-completada` |
| Cancelada | círculo tachado | `estado-cancelada` |
- Es informativo, no táctil. Para cambiar el estado se usan los botones del detalle.
- El icono lleva `contentDescription = null` porque la palabra ya lo dice.
- "Por revisar" **no** es un quinto estado. Es una condición calculada: la cita ya terminó y sigue pendiente o confirmada.
