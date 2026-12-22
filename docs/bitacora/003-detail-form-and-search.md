# 003 - Detalle, formulario de cita y búsqueda

## Qué hicimos
- **Detalle de cita:** ver datos, cambiar estado, completar, cancelar, reabrir y eliminar con confirmación.
- **Crear y editar cita:** un solo formulario con sugerencias de clienta, servicio por chips (texto libre en "Otro"), día, hora con horas libres sugeridas, duración y teléfono opcional. Avisa de choques sin impedir guardar.
- **Búsqueda por clienta:** sin tildes ni mayúsculas, resultados separados en próximas y anteriores.
- **"Deshacer" compartido** para completar, cancelar y eliminar; la agenda anuncia "Cita guardada" al volver.
- Navegación mínima por estado, sin librería, que sobrevive a la rotación.
- Cuatro PRs apiladas (#2 a #5), integradas en orden.

## Por qué (decisiones y alternativas descartadas)
- **Ramas apiladas, una por funcionalidad:** cada PR muestra solo su diff. Descartado: una PR gigante, difícil de revisar. Costo: hay que integrarlas en orden y cambiar la base.
- **Lógica en funciones puras** (`SlotSuggester`, `resolveClient`, `conflictNotice`, `buildSearchResults`): se prueban en el PC sin Android. La pantalla solo pinta lo que ellas deciden.
- **Cambiar un nombre nunca renombra una clienta compartida:** si no, editar una cita cambiaría el nombre en todas las demás. Se reutiliza otra clienta o se crea una nueva.
- **Deshacer una eliminación** reinserta la cita con el mismo id: `upsert` inserta si el id ya no existe.
- **Acción principal del detalle según la hora:** si la cita empieza en más de una hora, el botón grande es "Editar"; así no se marca como hecha una cita futura por accidente.
- **Búsqueda en memoria con `normalizeName`:** el `LIKE` de SQLite no ignora tildes y una columna normalizada exigiría migrar la base. Con cientos de citas no importa. Descartado: columna extra.
- **Navegación sin librería:** con cuatro pantallas, un `sealed interface` guardado con `rememberSaveable` basta. Una librería sería una dependencia sin requisito que la justifique.
- **El botón de guardar nunca se deshabilita:** si falta algo, enfoca el campo y explica qué falta (guía del diseño).

## Concepto aprendido (web vs. Android)
- **ViewModel + `StateFlow`:** el estado de la pantalla sobrevive a la rotación; en web se perdería al recargar.
- **Cada ViewModel tiene una clave:** si no, el detalle de la cita 1 reutilizaría el de la cita 2 (`viewModel(key = ...)`).
- **El botón "atrás" es del sistema:** hay que interceptarlo (`BackHandler`) o la app se cierra en vez de volver.
- **Ramas apiladas con `gh pr edit --base`:** al integrar una, la siguiente se reasigna a `main`.
- Kotlin: `sealed interface` para estados de pantalla, `combine` y `flatMapLatest` para flujos dependientes.

## Riesgos o deuda
- **Sin pruebas de los ViewModels** (falta la dependencia de pruebas de corrutinas, no añadida).
- **No probado en un teléfono real**; solo emulador.
- El borrador de una cita nueva no sobrevive si Android mata el proceso.
- La búsqueda y "por revisar" leen toda la tabla; deuda si crece a miles.
- Falta la animación de la patita al completar y revisar contraste y movimiento contra los manuales.
- Horario de sugerencias (9:00 a 20:00) y aviso sin "Ella" son suposiciones mías por confirmar.
- `allowBackup` sigue sin decidir.

## Qué repasar
- Cómo `resolveClient` decide entre reutilizar, actualizar o crear una clienta.
- Por qué el aviso de choque prioriza solapes sobre huecos pequeños.
- El camino completo: formulario → ViewModel → repositorio → Room → agenda.
- Qué diferencia hay entre una PR apilada y una rama larga.
