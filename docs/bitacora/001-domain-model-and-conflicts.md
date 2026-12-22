# 001 - Modelo de dominio y detección de choques

## Qué hicimos
- Ajustamos `Appointment` y `Client` a los requisitos de la etapa 1 (`docs/requisitos.md`).
- Creamos `AppointmentConflictDetector`: dice si una cita se solapa (`OVERLAP`) o queda muy cerca (`TOO_CLOSE`) de otras. Solo avisa, nunca bloquea.
- Cambiamos el contrato del repositorio a `getAppointmentsBetween(from, to)` con `LocalDateTime`.
- Quitamos la dependencia de Firebase (`protolite-well-known-types`) que se coló por el autocompletado.
- 12 pruebas JUnit del dominio, todas en verde.

## Por qué (decisiones y alternativas descartadas)
- **Rango `[from, to)` en vez de una fecha exacta:** la pantalla pregunta "qué hay hoy", que es un rango. Con el fin excluido no se pierden ni duplican citas en la medianoche. Descartado: `DateTime` de Google, un tipo de protocolos de servidor que no pertenece a una app offline.
- **`LocalDateTime` y no `Instant`:** una cita es hora de reloj ("martes 10:00"), no un instante absoluto. Solo al programar la alarma se convertirá a instante con la zona del teléfono. (Recomendación mía, a revisar en recordatorios.)
- **`Client` como tabla aparte:** decisión del usuario, para reutilizar clientas y buscar por nombre. Descartado: guardar nombre y teléfono dentro de la cita (más simple, pero duplica datos).
- **Servicio en texto libre:** la manicurista añade servicios nuevos. Descartado: enum, que obligaría a publicar una versión por cada servicio nuevo.
- **Sin `price` ni `isNotified`:** el precio no es requisito. Un solo booleano no sirve con dos avisos por cita; las alarmas se derivan de la hora de la cita.
- **Duración obligatoria (60 min por defecto, suposición):** sin ella no se pueden calcular solapes. Invariante con `require`: un objeto inválido no puede existir.
- **Extremos exclusivos:** 10:00-11:00 y 11:00-12:00 no se solapan, pero sí están "muy cerca". Regla: `a.inicio < b.fin && b.inicio < a.fin`.
- **Lógica en `domain/`, funciones puras:** es una regla del negocio sin Android. Se prueba en el PC en milisegundos.

## Concepto aprendido (web vs. Android)
- Pruebas locales (`src/test`, corren en la JVM del PC) frente a instrumentadas (`src/androidTest`, requieren teléfono o emulador). En web un solo runner suele cubrir ambas.
- Kotlin: `data class` (genera `equals`, `copy`, `toString`), `enum class`, `object` (singleton), `init` con `require`.

## Riesgos o deuda
- `durationMinutes = 60` y el umbral de 15 min son suposiciones sin confirmar con la usuaria.
- No hay prueba de citas que crucen la medianoche.
- `getAppointmentsByClientName` se revisará cuando `Client` sea tabla.
- `agp` quedó en 9.5.3 sin commitear (actualización accidental de Android Studio).

## Qué repasar
- La regla de solape y por qué el hueco igual al mínimo no cuenta como conflicto.
- Por qué el detector ignora la cita que se está editando y las canceladas.
- Diferencia entre `LocalDateTime` e `Instant`.
