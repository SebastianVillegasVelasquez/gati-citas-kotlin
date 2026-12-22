# CampoTexto

Captura: `docs/design/capturas/CampoTexto.png`

Campo con la etiqueta siempre visible encima. Solo se usa para nombre, otro servicio, teléfono y búsqueda.
- Base: `OutlinedTextField` sin etiqueta flotante. La etiqueta va fuera, en `title-small`.
- Borde `outline`; con foco, `primary` de 3 dp.
- Nombre: teclado con mayúscula inicial por palabra. Sugerir clientas anteriores desde la segunda letra.
- Teléfono: teclado `Phone`. Aceptar espacios y no validar formato.
- El error dice qué hacer y se asocia al campo con `isError` y `supportingText`.
