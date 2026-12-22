# DialogoConfirmar

Captura: `docs/design/capturas/DialogoConfirmar.png`

Confirma que se va a eliminar una cita. Es el único diálogo de la app.
- Repite clienta y hora para evitar borrar la equivocada.
- Los botones van apilados, con `space-2` entre ellos. Tocar afuera equivale a "No, dejarla".
- Después aparece "Cita eliminada" con **Deshacer** durante 10 s (`SnackbarDuration.Long`).
- Deshacer también vuelve a programar los recordatorios.
**Nunca** usar "Cancelar" para cerrar un diálogo: aquí esa palabra significa cancelar la cita.
