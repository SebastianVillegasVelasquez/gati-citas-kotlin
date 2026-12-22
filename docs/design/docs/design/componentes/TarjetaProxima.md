# TarjetaProxima

Captura: `docs/design/capturas/TarjetaProxima.png`

La cita que sigue, arriba de todo en la agenda. Es el único elemento con orejitas: así se reconoce sin leer.
**Recibe** hora, clienta, servicio, duración, estado y teléfono (opcional).
- La hora va en `display-small`, la clienta en `title-large`, sobre `primary-container`.
- Tocar la tarjeta abre el detalle. El botón de llamar abre el marcador con el número listo, sin pedir permisos.
- Sin teléfono no se muestra el botón.
- Las orejas se dibujan con dos `Path` en un `Canvas` de 104 × 32 dp. Son decorativas: sin `contentDescription`.
- "En 50 min" se recalcula una vez por minuto y solo con la pantalla visible.
- TalkBack lee la tarjeta como una frase: "Próxima cita, dos y treinta de la tarde, Carolina Restrepo, press on, confirmada".
**No** usar orejas en otras tarjetas ni mostrar dos próximas citas.
