GatiCitas reemplaza la agenda de papel de una manicurista. Ella la mira de pie, con prisa y a veces con esmalte fresco. Cada pantalla responde primero "¿qué sigue?". La gata acompaña; la información manda.

## Palabras
- Hablar de tú, en presente y con frases cortas: "¿Te aviso antes de cada cita?".
- Los botones son verbos y dicen el resultado: "Guardar cita", "Marcar completada", "Sí, eliminar".
- **"Cancelar" solo significa cancelar una cita.** Para salir de un diálogo se usa "No, dejarla" o "Volver".
- Un aviso trae el dato, no un regaño: "Se cruza con Carolina", "Quedan 10 min entre citas".
- Un error dice qué pasó y qué hacer. Nada de "sincronizar", "base de datos" ni códigos.
- Horas en 12 horas con espacio que no se parte: "2:30 p. m.". Días así: "Hoy, lunes 21".
- La gata no habla. Sin emojis ni "miau".

## Color
- El pastel es para fondos. El texto usa siempre el color `on-…` de ese fondo, `on-surface` u `on-surface-variant`.
- `surface` cubre todas las pantallas. Las tarjetas van en `surface-container`.
- `primary-container` queda para la próxima cita y las opciones elegidas. `primary`, para la acción principal.
- `secondary-container` significa "mira esto": choques, citas por revisar, avisos apagados.
- `error` es solo para eliminar y para fallos reales.
- El estado de una cita se entiende sin color: icono y palabra siempre presentes en `ChipEstado`.
- Todos los pares permitidos cumplen 4.5:1 en ambos temas. Están en "Contraste". No inventar pares nuevos.

## Letra
- Una sola familia, Nunito. Datos de cita desde `body-medium` (18 sp).
- La hora es lo más grande de cada tarjeta. Después, el nombre.
- Jerarquía con tamaño y peso (500 y 800), no con más colores.
- Los números tienen el mismo ancho, así que las horas quedan alineadas en columna.
- Con letra del sistema al 200 % nada se recorta: los altos son mínimos, nunca fijos.

## Forma y espacio
- Margen lateral `space-4`; entre tarjetas `space-3`; entre secciones `space-6`.
- Tarjetas `radius-md`, próxima cita y diálogos `radius-xl`, botones `radius-lg`.
- Plano: sin sombras, sin degradados, sin desenfoques. La separación se hace con tono.
- Toques de 48 dp como mínimo y 56 dp en lo principal, con `space-2` entre vecinos.
- Lo frecuente va abajo. Eliminar va arriba, lejos del pulgar.
- Foco visible: borde sólido `primary` de 3 dp.

## Gatos
- **Orejitas:** solo en la tarjeta de la próxima cita. Son la señal para encontrarla.
- **Patita:** solo significa "completada".
- **La gata:** una calicó, una por pantalla como máximo y nunca junto a una lista de citas del día. Seis poses en `res/drawable/gato_*.xml`.
- No cambiarle los colores en modo oscuro.

## Iconos
- Trazo de 2 en cuadrícula de 24, puntas redondas. Están en `res/drawable/ic_*.xml`.
- Un icono sin texto lleva `contentDescription`. Con texto al lado, `null`.
- No mezclar con otras familias ni agregar una librería de iconos.

## Para construir en Compose
El tema está en `ui/theme` y los vectores en `res/drawable`. Las reglas están en `4-compose.md`. Las capturas de `capturas/` muestran cada componente y pantalla.
