# PantallaAgenda

Captura: `docs/design/capturas/PantallaAgenda.png`

La pantalla principal. Responde "¿qué sigue?" en la primera mirada.
Orden: próxima cita, citas por revisar, **Después** y **Más temprano**. Cada grupo va por hora.
- En otros días no hay próxima cita: se muestra una sola lista por hora.
- La barra de abajo tiene día anterior, calendario, día siguiente y "Nueva cita". Todo lo frecuente queda al alcance del pulgar.
- Con letra del sistema de 150 % o más, "Nueva cita" pasa a mostrar solo el icono, con su `contentDescription`.
- Al fallar no se ofrece borrar datos ni reinstalar: eso perdería la agenda.
