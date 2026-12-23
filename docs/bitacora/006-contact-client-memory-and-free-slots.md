# 006 - WhatsApp, clientas recordadas y horas libres

## Qué hicimos
Tres funcionalidades, cada una en su PR: abrir el chat de WhatsApp desde el detalle (RF-21),
repetir el último servicio de una clienta (RF-22) y ver las horas libres del día (RF-23).
Antes comprobamos en el Redmi 12 que un aviso llega con la app cerrada.

## Por qué (decisiones y alternativas descartadas)
- **Enlace `wa.me` y no integración con WhatsApp:** no pide permisos ni dependencias. Se descartó
  prellenar un mensaje hasta saber qué escribiría ella.
- **Sin número dudoso:** si no se puede completar el indicativo, no se muestra el botón. Adivinarlo
  podría abrir el chat de una desconocida.
- **Datos derivados, no guardados:** el último servicio y las horas libres se calculan desde las
  citas. No hay cambio de esquema ni migración, y no pueden contradecirse con la agenda.
- **Lógica en `domain/`:** son funciones puras, así que se prueban sin teléfono.
- **Horas libres cerradas por defecto:** las citas siguen siendo lo primero en pantalla.

## Concepto aprendido
- **Intent (web vs. Android):** en web se enlaza una URL; en Android se le pide al sistema que
  alguna app la atienda, y puede no haber ninguna. Por eso se captura `ActivityNotFoundException`.
- **`rememberSaveable`:** como un estado de componente, pero sobrevive a que Android recree la
  pantalla (al girar el teléfono, por ejemplo).

## Riesgos o deuda
- Suposiciones sin confirmar: indicativo +57 y hueco mínimo de 30 min.
- Primero supusimos una jornada de 8:00 a 20:00. Ella es independiente y no la tiene, así que se quitó.
  Lección: confirmar las reglas de negocio antes de fijarlas en el código.
- Sin pruebas de interfaz. Falta probar las tres en el teléfono.

## Qué repasar
- `WhatsAppNumber.kt`, `KnownClient.kt` y `FreeSlot.kt`, junto a sus pruebas.
- Intents: https://developer.android.com/guide/components/intents-filters
