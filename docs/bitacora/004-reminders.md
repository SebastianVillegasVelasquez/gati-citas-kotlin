# 003 - Recordatorios (motor)

## Qué hicimos
- Requisitos RF-18 a RF-20 y ADR 001 sobre las alarmas.
- `ReminderPlanner` (dominio): qué aviso toca y cuándo suena la próxima alarma.
- Notificaciones: resumen diario y avisos de 1 hora y 30 minutos, en dos canales.
- `ReminderCoordinator`, `AlarmManager`, un `BroadcastReceiver` y preferencias. Los avisos llegan
  con la app cerrada y tras reiniciar.

**El hito no está cerrado:** falta la pantalla de Ajustes (permiso, hora del resumen, prueba,
ayuda del Xiaomi) y la prueba en el teléfono real.

## Por qué (decisiones y alternativas descartadas)
- **Alarmas exactas con `USE_EXACT_ALARM`:** ver ADR 001. Descartado: inexactas y WorkManager.
- **Una sola alarma, la del próximo aviso:** no hay que recordar cuáles cancelar. A cambio, si la
  cadena se rompe no llega nada hasta que algo la reconstruya.
- **Mostrar solo si la alarma pendiente ya venció:** evita que guardar una cita cercana dispare un
  aviso atrasado. Basta con guardar esa hora. Descartado: registrar cada aviso enviado.
- **Observar la base desde `Application`:** descartado llamar a "reprogramar" desde cada pantalla,
  porque tarde o temprano una se olvida.
- **Lógica sin Android, detrás de interfaces pequeñas:** el ciclo completo se prueba con JUnit.
- **El tiempo que falta se calcula al mostrar el aviso:** un aviso tardío sigue diciendo la verdad.

## Concepto aprendido (web vs. Android)
- No hay un cron en un servidor: se le pide al sistema que despierte la app.
- `BroadcastReceiver`: entrada a la app sin pantalla. `goAsync()` pide más tiempo al sistema.
- `PendingIntent`: una acción que la app autoriza al sistema a ejecutar después.
- Canal de notificación: el usuario controla el sonido; el código no puede subir la importancia
  de un canal ya creado.
- Reiniciar el teléfono borra las alarmas.
- Kotlin: `sealed interface`, `Mutex`, `fun interface`, `asSequence`.

## Cómo se verificó
- Pruebas locales del planificador, los textos y el coordinador.
- Emulador (Android 17): resumen con el proceso terminado, alarma restaurada tras reiniciar, aviso
  de 1 hora y su reemplazo por el de 30 minutos. El reloj se adelantó con `adb`.

## Riesgos o deuda
- **Xiaomi sin probar:** el ahorro de batería o el "inicio automático" pueden bloquear los avisos.
- El permiso de notificaciones todavía no se pide en la app.
- El botón "Llamar" no se ha probado en un dispositivo.
- Tras reiniciar no hay avisos hasta el primer desbloqueo.
- Tocar la notificación abre la app, pero no fuerza la agenda si había otra pantalla abierta.
- La app usa todavía el icono de la plantilla.
- `allowBackup` sigue sin decidir (RNF-06).

## Qué repasar
- El recorrido: base de datos → coordinador → `AlarmManager` → receiver → coordinador.
- La diferencia entre `ReminderPlanner` (decide) y `ReminderCoordinator` (actúa).
- Lectura corta: developer.android.com/develop/background-work/services/alarms/schedule
