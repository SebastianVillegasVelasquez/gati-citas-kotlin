# PantallaNuevaCita

Captura: `docs/design/capturas/PantallaNuevaCita.png`

Crear y editar usan la misma pantalla. Los tres pasos son: escribir la clienta, tocar el servicio y revisar la hora. Después se guarda.
- Día, hora y duración llegan puestos: hoy (o el día que se estaba viendo), la próxima hora libre y 1 h.
- El teléfono está plegado porque es opcional.
- El botón de guardar queda fijo abajo y sube con el teclado (`imePadding`).
- Si se sale con cambios, se guarda un borrador. No preguntar nada.
- Una cita nueva nace **Pendiente**.
- Al guardar vuelve a la agenda en el día de la cita, con el mensaje "Cita guardada".
