# AvisoChoque

Captura: `docs/design/capturas/AvisoChoque.png`

Avisa que la cita se cruza con otra o queda a menos de 15 min. Nunca impide guardar.
- Aparece justo encima del botón de guardar apenas se elige la hora, y el botón pasa a "Guardar de todas formas". Así se ve antes de decidir y no agrega un paso.
- Color `secondary-container`, nunca `error`. Título con el dato: con quién se cruza o cuántos minutos quedan.
- Con varios choques: "Se cruza con 2 citas" y los nombres debajo.
- Las citas canceladas no cuentan. Al editar, la cita no choca consigo misma.
- Marcar el contenedor con `liveRegion = LiveRegionMode.Polite` para que TalkBack lo lea al aparecer.
**No** usar diálogo, icono de error ni palabras como "conflicto" o "inválido".
