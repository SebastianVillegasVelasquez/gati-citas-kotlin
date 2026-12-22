# 002 - Capa de datos y agenda del día

## Qué hicimos
- Room 3 + KSP + driver SQLite empaquetado; entidades `clients` y `appointments`, DAOs, repositorio con transacción.
- Calidad: Spotless/ktlint con hook de pre-commit; Android Lint como revisión extra.
- Arranque: `GatiCitasApp` crea la base y el repositorio de forma perezosa (una instancia por proceso).
- Tema del agente de diseño (Nunito, colores, gatas, iconos) traducido a identificadores en inglés.
- Pantalla de agenda: próxima cita, citas por revisar con "Deshacer", navegación por día, estados de carga, vacío y error.
- Datos de ejemplo solo en builds de debug.

## Por qué (decisiones y alternativas descartadas)
- **Room 3 y no 2.8:** exige `suspend`/`Flow`, que ya usaba nuestro repositorio; evita migrar de paquete después.
- **Fecha como `Long` "como si fuera UTC":** una cita es hora de reloj, no un instante; no se mueve si cambia la zona horaria. Descartado: texto ISO.
- **`RESTRICT` en la clave foránea:** no se borra una clienta con citas por accidente. Descartado: `CASCADE`.
- **`@Insert`/`@Update` en vez de `@Upsert`:** `@Upsert` falló en pruebas locales; causa sin confirmar.
- **"Por revisar" se calcula, no se guarda:** guardarlo crearía dos verdades que pueden contradecirse.
- **ViewModel con `StateFlow` y reloj por minuto:** el estado sobrevive a la rotación y el reloj solo corre con la pantalla visible.
- **detekt descartado:** ninguna versión estable encajaba con Kotlin 2.2.10 y AGP 9.5.
- **Datos de ejemplo en `src/debug`:** el teléfono real nunca recibe datos falsos.

## Concepto aprendido (web vs. Android)
- No hay servidor de base de datos: SQLite es una librería dentro de la app y el archivo vive en el teléfono.
- `Application` se crea una vez por proceso; Android puede matar y recrear el proceso.
- Pruebas locales (JVM) no ejecutan Android real: Lint encontró `LocalDate.ofInstant`, que solo existe desde Android 14 y habría roto con minSdk 26.
- Kotlin: `StateFlow`, `combine`, `flatMapLatest`, `sealed interface`, `by lazy`.

## Riesgos o deuda
- Probado solo en emulador; falta el Xiaomi real.
- "Por revisar" lee todas las citas de la base.
- La búsqueda no ignora acentos ni escapa `%` y `_`.
- `allowBackup` sin decidir.
- TalkBack lee la hora como "2:30 p. m.", no como el diseño pide.
- No se revisaron `1-contraste.md` ni `3-animaciones.md`.

## Qué repasar
- Cómo fluye el estado: Room → repositorio → ViewModel → pantalla.
- Por qué la base se abre perezosamente.
- La diferencia entre prueba local, Lint y prueba en dispositivo.
