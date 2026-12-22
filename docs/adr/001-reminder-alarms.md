# ADR 001 - Cómo se programan los recordatorios

Fecha: 2026-12-22. Estado: aceptada.

## Contexto
Los avisos (RF-13 a RF-20) deben salir a su hora aunque Android haya terminado el proceso de
la app y seguir vigentes tras reiniciar (RNF-03). No hay servidor.

## Decisiones
1. **`AlarmManager` con alarmas exactas** (`setExactAndAllowWhileIdle`).
2. **Permiso `USE_EXACT_ALARM`** (Android 13+) y `SCHEDULE_EXACT_ALARM` con
   `maxSdkVersion="32"` (Android 12). El primero se concede solo y no se puede revocar.
3. **Una sola alarma pendiente: la del próximo aviso.** Al sonar, muestra lo que corresponde
   y programa la siguiente. Se recalcula al cambiar una cita o la hora del resumen, al abrir la
   app, al reiniciar el teléfono, al actualizar la app y al cambiar la hora o la zona horaria.
4. **Sin dependencias nuevas.** La hora del resumen va en `SharedPreferences`.

## Alternativas descartadas
- **Alarmas inexactas:** pueden llegar hasta una hora tarde, o más con ahorro de batería.
- **WorkManager:** no garantiza la hora de ejecución.
- **Servicio en primer plano permanente:** gasta batería y muestra una notificación fija.
- **Una alarma por aviso:** obliga a registrar cuáles existen para poder cancelarlas.

## Consecuencias
- Si la cadena se rompe, no llega ningún aviso más hasta que algo la reconstruya.
- `USE_EXACT_ALARM` está limitado a ciertos tipos de app: revisar la política de Google Play
  si algún día se publica.
- En Xiaomi el ahorro de batería o la falta de "inicio automático" pueden impedir los avisos.
  **Sin verificar en el aparato.**

## Referencia
developer.android.com/develop/background-work/services/alarms/schedule
