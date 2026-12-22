# PantallaBusqueda

Captura: `docs/design/capturas/PantallaBusqueda.png`

Busca citas por nombre mientras se escribe.
- Ignorar tildes y mayúsculas: "gomez" encuentra "Gómez". `LIKE` de SQLite no ignora tildes, así que hay que guardar el nombre normalizado en otra columna.
- Primero las próximas, luego las anteriores de la más reciente a la más vieja.
- Sin texto, mostrar las próximas citas en vez de una pantalla vacía.
