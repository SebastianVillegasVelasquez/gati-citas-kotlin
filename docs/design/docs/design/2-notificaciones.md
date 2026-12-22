# Notificaciones

La hora de la cita va siempre primero. Si el teléfono entrega tarde el aviso, "2:30 p. m." sigue siendo verdad; "en 1 hora" quizá ya no. Por eso el tiempo que falta se calcula al mostrarlo, no al programarlo.

| Aviso | Título | Texto | Acción |
| --- | --- | --- | --- |
| Resumen | Hoy tienes 3 citas | 2:30 p. m., Carolina, press on (una línea por cita) | Abre la agenda |
| Resumen, una cita | Hoy tienes 1 cita | 2:30 p. m., Carolina, press on | Abre la agenda |
| Resumen, sin citas | Hoy no tienes citas | Día libre | Abre la agenda |
| 1 hora antes | 2:30 p. m., Carolina | Falta 1 hora. Press on | Llamar |
| 30 min antes | 2:30 p. m., Carolina | Faltan 30 min. Press on | Llamar |

## Reglas
- **El resumen llega también los días sin citas.** Así, si una mañana no llega, ella sabe que algo falla. El silencio nunca debe significar dos cosas.
- El aviso de 30 min **reemplaza** al de 1 hora: mismo identificador de notificación. Con ocho citas al día serían 16 avisos apilados.
- Una cita creada con menos de 1 hora de anticipación recibe solo los avisos que todavía caben.
- Al mover, cancelar, completar o eliminar una cita se cancelan sus avisos y se quita el que esté visible.
- "Llamar" aparece solo si hay teléfono. Abre el marcador (`ACTION_DIAL`), que no necesita permiso.
- Con más de 5 citas, el resumen muestra 5 y termina con "y 3 más".

## Aspecto
- Icono pequeño: `notificacion-gatito`, silueta de un color.
- `setColor`: `primary` del tema claro.
- Resumen con `InboxStyle`. Avisos con `BigTextStyle`.
- Dos canales: **Avisos de citas** (importancia alta, suena) y **Resumen del día** (importancia normal). La importancia no se puede subir por código después de crear el canal.

## Si no hay permiso
Desde Android 13 el permiso de notificaciones se pide en pantalla. Primero se muestra la explicación de `PantallaAjustes` y después el diálogo de Android. Si lo rechaza, el recuadro "Los avisos están apagados" queda en Ajustes.
