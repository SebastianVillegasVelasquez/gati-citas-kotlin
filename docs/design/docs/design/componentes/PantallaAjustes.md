# PantallaAjustes

Captura: `docs/design/capturas/PantallaAjustes.png`

Hora del resumen, permiso de avisos, prueba y ayuda del Xiaomi. Nada más.
- El permiso de avisos se explica con una pantalla propia y luego se abre el diálogo de Android. Si se rechaza, el recuadro de Ajustes queda visible hasta activarlo.
- **Probar un aviso** programa uno a 10 segundos por el mismo camino que los reales. Es la única forma de saber que el teléfono no los bloquea.
- Los nombres de los menús cambian según la versión de MIUI o HyperOS. **Verificar los pasos en el teléfono real** y reemplazar los textos por los que ella ve.
- "Abrir ajustes" usa `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`. No usar pantallas internas de Xiaomi: no son públicas y cambian.
