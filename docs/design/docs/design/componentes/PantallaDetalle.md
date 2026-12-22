# PantallaDetalle

Captura: `docs/design/capturas/PantallaDetalle.png`

Todo sobre una cita y qué hacer con ella.
- La acción principal es **Marcar completada**. Cancelar va debajo, con contorno.
- Editar y eliminar están arriba, lejos del pulgar. Eliminar no debe tocarse sin querer.
- Una cita cancelada o completada cambia sus botones por "Volver a pendiente".
- Al completar vuelve enseguida a la agenda: la patita del chip da un pulso y sale "Cita completada" con Deshacer. La gata celebra solo cuando era la última del día. Una pantalla de felicitación en cada cita estorbaría.
- Una cita futura no se puede marcar completada por accidente: si falta más de una hora, el botón principal es "Editar cita".
