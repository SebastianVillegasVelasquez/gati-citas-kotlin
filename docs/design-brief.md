# Brief de diseño: GatiCitas

Documento de contexto para un agente de diseño. Léelo completo antes de proponer nada.
Lo que está marcado como **[Suposición]** no está confirmado con la usuaria.

## 1. Qué es
**GatiCitas** es una app **nativa de Android** (no web, no iOS) para una manicurista
independiente. Hoy anota sus turnos en una agenda de papel. Cuando una clienta cambia la hora
o hay muchas citas en un día, se le olvida qué cita tiene y a qué hora. La app reemplaza esa
agenda y le avisa antes de cada cita.

Es un proyecto familiar: lo construye su hijo, y la usuaria final es su madre. No es un
producto comercial ni tiene cuentas, servidor ni publicidad. Todo se guarda en el teléfono.

## 2. Quién la usa
- **Una sola persona:** la manicurista. No es técnica; usa el teléfono sin problemas básicos
  pero no tolera pantallas recargadas ni flujos largos. **[Suposición]** Puede necesitar letra
  grande.
- **Contexto de uso:** a menudo con las manos ocupadas o con esmalte fresco, de pie, con prisa,
  entre clienta y clienta. Necesita ver "qué sigue" de un vistazo y registrar un cambio en
  segundos.
- **Dispositivo:** un Xiaomi (versión de Android por confirmar). Gama y rendimiento
  desconocidos: diseñar para que funcione bien en un teléfono modesto.
- **Idioma de la interfaz:** español.

## 3. Qué hace la app (alcance de la etapa 1)
Pantallas y piezas que el diseño debe cubrir:

1. **Agenda del día (pantalla principal).** Lista de citas del día ordenadas por hora. Debe
   destacar la **próxima cita**. Navegación a otros días (anterior/siguiente, y ver cualquier
   fecha).
2. **Crear y editar cita.** Campos: nombre de la clienta, servicio (texto libre: manos, pies,
   press on, acrílicas u otros), fecha, hora de inicio, duración (por defecto 60 min
   **[Suposición]**), teléfono (opcional). Meta: **crear una cita en 3 pasos o menos**.
3. **Detalle de una cita.** Ver datos, editar, eliminar, y marcarla como **completada** o
   **cancelada**.
4. **Aviso de choques al guardar.** Si la cita se solapa con otra, o queda a menos de
   15 min de otra **[Suposición]**, se muestra un aviso claro. **Nunca impide guardar**: la
   usuaria decide. Debe leerse como "ojo, mira esto", no como un error.
5. **Citas pasadas sin marcar.** Una cita que ya pasó **no** se marca sola: la usuaria decide
   si se hizo o se canceló. Mostrarlas como "pendientes de revisar" de forma discreta pero
   visible.
6. **Búsqueda por clienta.** Buscar citas por nombre.
7. **Recordatorios (notificaciones).** Resumen al empezar el día con todas las citas, y avisos
   1 hora y 30 minutos antes de cada cita. Diseñar el texto y aspecto de estas notificaciones.
8. **Ajustes mínimos.** Hora del resumen diario y una pantalla de ayuda para que la app no sea
   cerrada por el ahorro de batería del Xiaomi (pasos guiados, con capturas o ilustraciones).

Estados de cita: **pendiente**, **confirmada**, **completada**, **cancelada**. Cada estado
debe distinguirse sin depender solo del color.

Fuera de alcance: cuentas, nube, pagos y precios, estadísticas, varias usuarias.

## 4. Plataforma y tecnología (restricciones duras)
- **Android nativo con Kotlin y Jetpack Compose + Material 3.** Entregar diseño que se pueda
  construir con Compose y Material 3 (`ColorScheme`, `Typography`, `Shapes`). No proponer
  HTML/CSS ni frameworks multiplataforma.
- `minSdk` 26, `targetSdk` 37. Arquitectura UI (Compose) → ViewModel → repositorio → Room
  (SQLite local).
- El tema vive en `app/src/main/java/com/sebastian/gaticitas/ui/theme/` (`Color.kt`,
  `Theme.kt`, `Type.kt`). Es el tema por defecto de la plantilla: verificar si usa color
  dinámico y **desactivarlo**, porque la identidad de color debe ser la nuestra.
- **Sin dependencias nuevas sin justificación.** Cualquier librería (animaciones Lottie,
  fuentes, iconos, imágenes) debe justificarse y aprobarse. Preferir lo que ya trae Compose.
- Las ilustraciones deben entregarse como **vectores** (SVG convertible a `ImageVector` o
  VectorDrawable), no como mapas de bits pesados.

## 5. Identidad visual
- **Tema: gatos.** Referencias suaves y simpáticas: orejitas, patitas, bigotes, siluetas de
  gato, un gato como mascota en estados vacíos y confirmaciones. Sin saturar: el gato acompaña,
  la información manda.
- **Sensación:** suave, cálida, amigable, "bonita sin esfuerzo". Un poco **animada**
  **[Suposición: interpretación de "animado"; podría significar "alegre" o "con vida"]**, pero
  tranquila. Nada estridente.
- **Colores pastel**, con una paleta corta: un color principal, uno secundario, un neutro
  cálido de fondo y colores para los estados de cita. Entregar la paleta mapeada a los roles de
  Material 3 (`primary`, `onPrimary`, `primaryContainer`, `surface`, `error`, etc.) con valores
  hexadecimales.
- **Regla crítica de contraste:** el pastel va en **fondos y superficies**, nunca en el texto.
  Texto y botones deben cumplir **contraste mínimo 4.5:1** (WCAG AA); 3:1 para elementos
  grandes. Comprobar cada par color de texto/fondo y reportar la razón. Un pastel que se ve
  lindo pero no se lee no sirve: la usuaria trabaja con prisa y quizá con poca vista.
- **Modo oscuro:** **[Suposición]** deseable pero no prioritario. Proponer una versión sobria
  si no complica el sistema de color.
- **Tipografía:** redondeada y legible, tamaño base **generoso** (cuerpo ≥ 18sp). Debe seguir
  escalando si la usuaria aumenta el tamaño de fuente del sistema. Preferir una fuente del
  sistema o una sola familia; si propones una fuente de Google Fonts, justificar el peso y el
  costo de incluirla.

## 6. Usabilidad y accesibilidad (obligatorio)
- **Objetivos táctiles de al menos 48 dp**, mejor 56 dp en acciones principales; con
  separación suficiente para no tocar el botón vecino.
- **Una acción principal por pantalla**, clara y siempre en el mismo lugar (por ejemplo, un
  botón flotante "Nueva cita" abajo a la derecha).
- Flujos cortos, lenguaje cotidiano, mensajes claros. Evitar jerga ("sincronizar", "entidad",
  "error 500"). Los avisos dicen qué pasó y qué puede hacer.
- **No depender solo del color** para el estado: usar también icono o etiqueta de texto.
- **Acciones destructivas** (eliminar cita) con confirmación y posibilidad de deshacer.
- Los selectores de fecha y hora deben ser fáciles con una mano. Priorizar valores sugeridos
  (hoy, mañana, la próxima hora libre) sobre teclear.
- Descripciones de contenido (`contentDescription`) en iconos e ilustraciones relevantes, para
  TalkBack.
- Pantallas pensadas para uso a una mano en un teléfono de pantalla grande: lo importante a
  alcance del pulgar.

## 7. Animaciones: suaves y baratas
La usuaria tiene un teléfono de gama desconocida y el sistema puede cerrar apps que consumen
batería. Las animaciones deben dar calidez **sin costo**.

**Sí:**
- Transiciones cortas (150-300 ms) con curvas suaves, usando las APIs nativas de Compose
  (`animate*AsState`, `AnimatedVisibility`, `updateTransition`, `Crossfade`).
- Animar **propiedades baratas**: opacidad, desplazamiento y escala (transformaciones de capa),
  no tamaños que fuerzan recalcular el layout de listas enteras.
- Micro-interacciones puntuales: el gato parpadea o mueve la cola **una vez** al abrir un estado
  vacío; una patita que "pulsa" al marcar una cita como completada; un botón que rebota apenas
  al tocarlo.
- Animaciones que **terminan** y se detienen.

**No:**
- Animaciones infinitas o en bucle permanente (consumen CPU/batería y distraen). Si hay algún
  bucle sutil, debe pausarse cuando la pantalla no está visible.
- Sombras difusas, desenfoques (`blur`), partículas, gradientes animados o efectos que fuercen
  mucho redibujado.
- Animaciones largas, o que bloqueen la interacción mientras corren.
- Animar elementos dentro de listas largas al hacer scroll.

**Obligatorio:** respetar el ajuste del sistema "quitar animaciones"; con él activo, las
transiciones se vuelven instantáneas o un simple cambio de opacidad.

Para cada animación propuesta, indicar duración, curva, qué propiedad anima y por qué es barata.

## 8. Qué debe entregar el diseño
1. **Paleta** pastel con hexadecimales mapeados a roles de Material 3, y tabla de contrastes
   texto/fondo.
2. **Tipografía:** familia, tamaños y pesos mapeados a la escala de Material 3.
3. **Forma y espaciado:** radios de esquina (suaves, redondeados), escala de espaciado, alturas
   de tarjetas y botones.
4. **Diseño de las pantallas** de la sección 3, con estados: vacío, con citas, cargando, error,
   y aviso de choque.
5. **Componentes clave:** tarjeta de cita (con su estado), selector de fecha/hora, botón
   principal, chip de estado, aviso de choque, diálogo de confirmación.
6. **Sistema de gatos:** mascota principal y 3-5 variantes (vacío, éxito, aviso, ayuda),
   iconografía con tema felino, todo en vector y de bajo peso.
7. **Notificaciones:** aspecto y texto del resumen diario y de los avisos de 1 hora y 30 min.
8. **Animaciones** según la sección 7.
9. **Notas de implementación** para Compose: qué va en `ColorScheme`, `Typography` y `Shapes`,
   y qué componentes personalizados hacen falta.

## 9. Criterios para decir "está bien"
- Se lee sin esfuerzo con una sola mano, de pie y con prisa.
- Crear una cita toma 3 pasos o menos.
- Ningún par de colores de texto baja del contraste 4.5:1.
- No hay ninguna animación infinita ni costosa.
- Lo más importante (la próxima cita) se ve de un vistazo en la pantalla principal.
- Se siente "de gatitos y suave", sin sacrificar claridad.
