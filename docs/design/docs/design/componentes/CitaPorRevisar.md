# CitaPorRevisar

Captura: `docs/design/capturas/CitaPorRevisar.png`

Pregunta qué pasó con una cita que ya terminó y nadie marcó. La usuaria decide; la app nunca la marca sola.
- Una sola cita: tarjeta con la pregunta y dos respuestas. Varias: una tira que abre la lista.
- Va debajo de la próxima cita. Lo que sigue importa más que lo que ya pasó.
- "Sí, se hizo" guarda `COMPLETADA`; "Se canceló" guarda `CANCELADA`. Ambas muestran Deshacer.
- Incluye días anteriores. Si no, las citas olvidadas de ayer desaparecen.
**No** convertirla en notificación ni bloquear la agenda hasta responder.
