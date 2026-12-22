# 004 - Recordatorios

## Qué hicimos
- Requisitos RF-18 a RF-20 y ADR 001 sobre las alarmas.
- `ReminderPlanner` (dominio): qué aviso toca y cuándo suena la próxima alarma.
- Notificaciones: resumen diario y avisos de 1 hora y 30 minutos, en dos canales, con "Llamar".
- `ReminderCoordinator`, `AlarmManager`, un `BroadcastReceiver` y preferencias. Los avisos llegan
  con el proceso terminado y tras reiniciar.
- Ajustes: hora del resumen, permiso de avisos, aviso de prueba y ayuda para el Xiaomi.

**El hito no está cerrado:** falta probar en el teléfono real.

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
- **Explicar antes de pedir el permiso:** Android deja de preguntar tras dos negativas; después solo
  queda mandar a los ajustes del sistema.
- **El aviso de prueba usa el mismo camino que los reales** (alarma y receiver), con su propia
  acción para no reemplazar la alarma pendiente.

## Concepto aprendido (web vs. Android)
- No hay un cron en un servidor: se le pide al sistema que despierte la app.
- `BroadcastReceiver`: entrada a la app sin pantalla. `goAsync()` pide más tiempo al sistema.
- `PendingIntent`: una acción que la app autoriza al sistema a ejecutar después.
- Canal de notificación: el usuario controla el sonido; el código no puede subir la importancia
  de un canal ya creado.
- Reiniciar el teléfono borra las alarmas.
- Un permiso puede cambiar mientras la app está en segundo plano: se vuelve a consultar al regresar
  (`LifecycleResumeEffect`).
- Kotlin: `sealed interface`, `Mutex`, `fun interface`, `asSequence`.

## Cómo se verificó
- Pruebas locales del planificador, los textos y el coordinador. Las pantallas y el ViewModel de
  Ajustes no tienen pruebas automáticas.
- Emulador (Android 17): resumen con el proceso terminado, alarma restaurada tras reiniciar, avisos
  de 1 hora y 30 minutos, "Llamar", permiso rechazado y activado desde el sistema, aviso de prueba,
  cambio de hora del resumen y letra al doble. El reloj se adelantó con `adb`.

## Pendiente en el Xiaomi real
1. Anotar modelo y versión de Android y de MIUI o HyperOS.
2. Instalar, aceptar los avisos y usar "Probar un aviso".
3. Seguir la ayuda de batería y **corregir sus textos** con los nombres de menú que aparezcan.
4. Cerrar la app desde recientes y esperar un aviso.
5. Reiniciar, desbloquear y esperar un aviso sin abrir la app.
6. Dejar el teléfono quieto toda la noche y comprobar el resumen de la mañana.
7. Tocar "Llamar" en un aviso.
8. Comprobar que el nombre se ve en la pantalla bloqueada.

## Riesgos o deuda
- El ahorro de batería o el "inicio automático" del Xiaomi pueden bloquear los avisos.
- Tras reiniciar no hay avisos hasta el primer desbloqueo.
- Tocar la notificación abre la app, pero no fuerza la agenda si había otra pantalla abierta.
- La app usa todavía el icono de la plantilla.
- `allowBackup` sigue sin decidir (RNF-06).
- Con letra muy grande, el título de la agenda pasa a dos líneas.

## Qué repasar
- El recorrido: base de datos → coordinador → `AlarmManager` → receiver → coordinador.
- La diferencia entre `ReminderPlanner` (decide) y `ReminderCoordinator` (actúa).
- Lectura corta: developer.android.com/develop/background-work/services/alarms/schedule
