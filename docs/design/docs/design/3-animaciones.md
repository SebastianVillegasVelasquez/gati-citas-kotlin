# Animaciones

Todas corren una vez y se detienen. Ninguna bloquea los toques. Las curvas son las de `androidx.compose.animation.core`.

| Qué | Duración | Curva | Propiedad | Por qué es barata |
| --- | --- | --- | --- | --- |
| Cambio de día | 200 ms | `FastOutSlowInEasing` | opacidad (`Crossfade`) | No mueve ni mide cada tarjeta |
| Cambio de pantalla | 250 ms | `FastOutSlowInEasing` | opacidad y desplazamiento de 24 dp | Transforma una capa entera |
| Botón al tocarlo | 150 ms | `FastOutSlowInEasing` | escala de 1 a 0.97 | Una capa, sin recomponer el texto |
| Aviso de choque al aparecer | 200 ms | `LinearOutSlowInEasing` | opacidad y desplazamiento de 12 dp | El espacio cambia una sola vez, no en cada cuadro |
| Aviso de choque al irse | 150 ms | `FastOutLinearInEasing` | opacidad | Una capa |
| Patita al completar | 300 ms | `LinearOutSlowInEasing` | escala 0.6, 1.15, 1 y opacidad | Solo el chip tocado |
| Parpadeo | 200 ms | `FastOutSlowInEasing` | escala vertical del grupo `ojos` | Redibuja un vector pequeño unos 12 cuadros |
| Cola | 300 ms | `FastOutSlowInEasing` | rotación del grupo `cola`, 9 grados | Igual que el parpadeo |

## Reglas
- La gata se mueve una vez al entrar a la pantalla, tras 400 ms. Usar `rememberSaveable` para no repetir al girar el teléfono.
- Los cambios de escala, opacidad y desplazamiento van en `Modifier.graphicsLayer { }`, leyendo el valor **dentro** del bloque. Leerlo fuera recompone en cada cuadro.
- No animar tarjetas al hacer scroll ni usar `animateContentSize` en la lista.
- La carga es un relleno quieto. Un brillo que se repite sería una animación infinita.

## Quitar animaciones
Al activar ese ajuste, Android pone en 0 la escala de duración y Compose lleva sus animaciones al estado final de inmediato. Lo que **no** respeta el ajuste es un `delay()` propio: la pausa de 400 ms hay que saltarla a mano.

Para probarlo: activar "Quitar animaciones" en Accesibilidad y recorrer los ocho casos de la tabla.
