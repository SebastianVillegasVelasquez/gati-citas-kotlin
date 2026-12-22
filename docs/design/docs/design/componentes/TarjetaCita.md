# TarjetaCita

Captura: `docs/design/capturas/TarjetaCita.png`

Una cita en la lista del día o en la búsqueda. Toda la tarjeta es táctil y abre el detalle.
**Recibe** hora, clienta, servicio, duración y estado.
- Fondo `surface-container`, radio `radius-md`, alto mínimo `tarjeta-min`. El alto crece con la letra del sistema: nunca fijarlo.
- El nombre puede ocupar varias líneas. No recortarlo con puntos suspensivos: dos clientas pueden llamarse casi igual.
- La cancelada tacha hora y nombre.
- En la búsqueda, la fecha reemplaza el "a. m." y la hora pasa a la línea de apoyo.
**No** agregar botones dentro ni gestos de deslizar: con esmalte fresco se activan sin querer.
