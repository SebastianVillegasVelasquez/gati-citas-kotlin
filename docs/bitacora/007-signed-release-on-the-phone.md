# 007 - La release firmada en el teléfono

## Qué hicimos
Firmamos la versión release, la instalamos en el Redmi 12 y corregimos un cierre al abrirla:
`IllegalAccessError` dentro del arranque de AndroidX.

## Por qué (decisión y alternativas descartadas)
- **Desactivar R8 (`optimization.enable = false`).** R8 es el paso que recorta y ofusca el código.
  Estaba limitado a las librerías (`packageScope`), y el código resultante intentaba heredar de una
  clase a la que no tenía acceso. Que esa limitación sea la causa es una inferencia: no se investigó más.
- **Descartado por ahora:** ajustar las reglas de R8 para conservar la optimización. El APK pesa
  unos 13,5 MB en lugar de 7 MB, algo aceptable para un solo teléfono.

## Concepto aprendido
- **Debug y release no son el mismo programa** (web vs. Android: como el build de desarrollo y el
  minificado, pero aquí el fallo aparece en el teléfono de la usuaria). Compilar y pasar las pruebas
  unitarias no lo detectó.
- **La clave de firma** identifica la app. Las actualizaciones se instalan encima solo si se firman
  con la misma; desinstalar borra las citas.

## Riesgos o deuda
- Ninguna comprobación automática arranca la versión release.
- R8 queda desactivado; reactivarlo exige probar la release en un aparato.
- Falta probar en el teléfono los avisos tras reiniciar y la restauración de la copia de seguridad.

## Qué repasar
- `app/build.gradle.kts`, bloque `buildTypes`.
- https://developer.android.com/build/shrink-code
