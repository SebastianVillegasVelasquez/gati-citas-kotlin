# Botones

Captura: `docs/design/capturas/Botones.png`

Botones de 56 dp, redondos y con verbo. Hay un solo botón lleno por pantalla.
| Variante | Compose | Uso |
| --- | --- | --- |
| Lleno | `Button` | La acción principal, siempre abajo |
| Flotante | `ExtendedFloatingActionButton` | "Nueva cita", abajo a la derecha |
| Contorno | `OutlinedButton` | La segunda acción, o salir sin hacer nada |
| Icono tonal | `FilledTonalIconButton` con `surface-container-high` | Más y menos en la hora |
| Texto | `TextButton` | Opcionales |
| Borrar | `Button` con `error` | Solo dentro del diálogo de eliminar |
- Fijar `heightIn(min = 56.dp)`, no `height`. El texto puede crecer y partirse en dos líneas.
- Entre botones vecinos, al menos `space-2`.
- Elevación 0 en todos, también en el flotante.
- El botón de guardar no se deshabilita. Si falta el nombre, al tocarlo se enfoca el campo y dice "Escribe el nombre de la clienta".
