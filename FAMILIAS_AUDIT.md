# Auditoría preliminar de DREAM CLOCK para público familiar

Fecha: 2026-12-06  
Rama base: `dream-clock-5.2.11-experimento-fondos-publicidad`  
Commit base: `e8a730d08ac1fc9625ad32b28cbe5754575805e2`

## Objetivo

Preparar una versión de DREAM CLOCK apta para público mixto (niños, adolescentes y adultos), sin modificar la versión estable ni la compilación que ya fue probada por el usuario.

## Hallazgos verificados en el código revisado

- La interfaz contiene dibujos, mascotas, animaciones, personalización y recordatorios escolares; por tanto, la inclusión de menores en la audiencia debe tratarse como una decisión real de diseño, no como un simple ajuste de disponibilidad.
- La app carga una página HTML local desde `file:///android_asset/index.html` en un WebView.
- La selección de imágenes, videos y audio usa el selector de documentos de Android y copia los archivos elegidos al almacenamiento privado de la aplicación (`files/dream-gallery` y `files/alarm-audio`). No se encontró en los fragmentos revisados una función de carga de esos archivos a un servidor.
- El manifiesto declara permisos de Internet, alarmas exactas, reinicio, pantalla completa, notificaciones, wakelock, vibración y servicio de primer plano de reproducción multimedia. Deben justificarse y revisarse todos antes del lanzamiento familiar.
- Se encontró Google Play Billing para productos de compra única. En el estado revisado, `canPurchase` está fijado en `false` y el método `buy()` no inicia compras: las compras están bloqueadas en esta compilación.
- La interfaz incluye un espacio publicitario de demostración. En el archivo Gradle revisado no aparece una dependencia de SDK publicitario y el espacio visible está marcado como reservado/de demostración. No habilitar anuncios hasta completar la revisión de Familias.
- Se confirmó que la política pública `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html` abre correctamente en el teléfono del usuario. En esta rama, el archivo está en la raíz como `privacy.html`; no existe `docs/privacy.html`. La política estaba marcada como preliminar y no describía expresamente los videos elegidos por el usuario. Se actualizó en esta rama para documentar que los videos seleccionados se copian al almacenamiento privado y se usan como fondos dentro de la app. La URL pública confirmada corresponde al sitio que el usuario abrió; la actualización de esta rama todavía no implica que la URL pública haya cambiado.
- No se encontró una pantalla neutral de edad en los fragmentos revisados. Si se muestran anuncios no aptos para niños a adultos en una app de audiencia mixta, Google exige medidas neutrales de selección de edad; la alternativa más segura para la primera publicación familiar es mantener desactivada la publicidad.

## Bloqueos antes de declarar público mixto en Play Console

1. Confirmar el titular y mantener la URL pública de la política; verificar después de publicar la versión final que el texto visible coincida con el comportamiento real, los SDKs y los datos. La actualización redactada en esta rama aún no está publicada en la URL pública.
2. Revisar el proyecto completo y el manifiesto final del APK/AAB para identificar SDKs y tráfico de red, incluyendo dependencias transitivas.
3. Completar Data safety, anuncios, clasificación IARC y Target audience and content con respuestas veraces.
4. Mantener los anuncios desactivados para el lanzamiento familiar hasta definir y probar un diseño compatible con Familias (incluida la selección neutral de edad si corresponde y SDKs certificados).
5. Diseñar una barrera parental neutral para compras y cualquier acción comercial; mantener compras desactivadas hasta validar la barrera y los productos.
6. Revisar contenido, enlaces externos, videos, permisos, texto libre, voz/TTS y contenido elegido por el usuario para que la experiencia accesible a niños sea apropiada.
7. Ejecutar pruebas funcionales y de regresión de alarmas, música, galería, videos, pantalla bloqueada y actualización sobre instalación existente.
8. Publicar primero en un canal de prueba; no promover automáticamente a producción ni modificar la versión estable.

## Decisión de seguridad

Esta rama es de auditoría/preparación. No representa una certificación de cumplimiento ni autoriza todavía cambiar la audiencia en Play Console. La clasificación final y el envío a revisión deben esperar a cerrar los bloqueos anteriores y comprobar la política vigente de Google Play.
