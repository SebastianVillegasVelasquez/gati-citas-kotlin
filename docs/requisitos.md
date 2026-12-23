# Requisitos - Etapa 1

Fuente: `docs/decisions.md` y respuestas del 2026-12-15.
Marca **[Suposición]** = lo deduje yo y falta que se confirme con la usuaria.

## Contexto
Usuaria: manicurista independiente. Hoy anota sus citas en una agenda de papel y se le
olvidan cuando una clienta cambia la hora o hay muchas citas en el día.

## Funcionales

### Citas
- **RF-01** Crear una cita con: nombre de la clienta, servicio (texto libre), fecha, hora de inicio y duración.
- **RF-02** Editar y eliminar una cita.
- **RF-03** Ver las citas del día, ordenadas por hora.
- **RF-04** Ver las citas de otros días (navegar por fecha).
- **RF-05** El servicio es texto libre escrito por la usuaria (ej. manos, pies, press on, acrílicas u otros). Sin lista cerrada.
- **RF-06** Teléfono de la clienta: opcional. **[Suposición]**
- **RF-07** Sin precio: la app no registra dinero en la etapa 1.

### Clientas
- **RF-22** Al escribir el nombre, sugerir clientas ya registradas con su último servicio. Al elegir una, completar su teléfono y repetir ese servicio y su duración, sin reemplazar un servicio ya elegido.

### Estado
- **RF-08** Una cita pasada **no** cambia de estado sola. Solo la usuaria la marca como completada o cancelada (porque pudo cancelarla ella o la clienta).
- **RF-09** Las citas pasadas sin marcar se muestran como "pendientes de revisar" para que no se pierdan. **[Suposición]**

### Horas libres
- **RF-23** En el día de hoy y en los futuros, ver los huecos libres de 30 minutos o más entre citas, dejando 15 minutos entre ellas. No hay jornada fija porque es independiente (confirmado el 2026-12-22). El mínimo de 30 minutos es **[Suposición]**.

### Contacto
- **RF-21** Desde el detalle de una cita con teléfono, llamar o abrir el chat de WhatsApp de la clienta. Los celulares de 10 dígitos se toman como de Colombia (+57). **[Suposición]**

### Avisos de choques
- **RF-10** Al guardar una cita, si se solapa con otra, la app lo avisa.
- **RF-11** Si queda muy cerca de otra (menos de 15 min entre el fin de una y el inicio de otra), la app lo avisa. El umbral de 15 min es una **[Suposición]**.
- **RF-12** Los avisos **nunca impiden guardar**: la usuaria decide. Las citas canceladas no cuentan para choques.

### Recordatorios
- **RF-13** Resumen al inicio del día con todas las citas de ese día. Hora por defecto: 8:00 **[Suposición]**; debe poder cambiarla.
- **RF-14** Recordatorio 1 hora antes de cada cita.
- **RF-15** Recordatorio 30 minutos antes de cada cita.
- **RF-16** Al editar, mover o cancelar una cita, sus recordatorios se actualizan o se cancelan.
- **RF-17** Las citas canceladas o completadas no generan recordatorios.
- **RF-18** El resumen llega también los días sin citas ("Hoy no tienes citas"), para que su ausencia signifique que algo falla. (Confirmado el 2026-12-22)
- **RF-19** Los avisos muestran el nombre de la clienta también en la pantalla bloqueada. (Confirmado el 2026-12-22)
- **RF-20** Si un aviso no pudo salir a su hora (teléfono apagado), sale al recuperarse solo si sigue siendo útil: la cita no ha empezado, o el resumen es de hoy. **[Suposición]**

## No funcionales
- **RNF-01** Funciona sin internet. No hay servidor ni cuentas.
- **RNF-02** Abrir la lista del día y guardar una cita responden en menos de 200 ms (medido en el celular real).
- **RNF-03** Los recordatorios se disparan a su hora aunque la app esté cerrada o el sistema haya terminado su proceso, y siguen vigentes tras reiniciar el teléfono. Reformula el "la app no puede morir en segundo plano", que Android no garantiza.
- **RNF-04** Debe funcionar en el Xiaomi de la usuaria. Pendiente: verificar la versión de Android en el aparato (ver Pendientes).
- **RNF-05** Accesibilidad: texto grande, buen contraste, botones de al menos 48 dp, y crear una cita en 3 pasos o menos.
- **RNF-06** Privacidad: la app no envía datos a ningún servidor propio. La copia de seguridad de Android queda activa, así que las citas pueden guardarse en la cuenta de Google de la usuaria, para no perder la agenda si pierde el teléfono. (Decidido el 2026-12-22; la restauración falta por probar.)
- **RNF-07** Permisos mínimos: solo los necesarios para notificaciones y alarmas.

## Pendientes
- Versión de Android y modelo del Xiaomi (define permisos de alarma exacta y guía de "inicio automático"). Se verifica cuando se tenga el aparato.
- Confirmar con la usuaria: RF-06, RF-09, el umbral de RF-11 y la hora de RF-13.
- Probar los recordatorios en el Xiaomi real, con la app cerrada y tras reiniciar (ver `docs/adr/001-reminder-alarms.md`).
