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
- El manifiesto declara permisos de Internet, alarmas exactas, reinicio, pantalla completa, notificaciones, wakelock, vibración y servicio de primer plano de reproducción multimedia. Deben justificarse y revisarse todos antes del lanzamiento familiar. Se detectó `android:allowBackup="true"`; en esta rama se cambió a `false` para evitar la copia automática de datos privados de la galería y preferencias. La compilación APK de depuración de auditoría terminó correctamente y pasó los controles automáticos; las pruebas funcionales en un teléfono siguen pendientes.
- Se encontró Google Play Billing para productos de compra única. En el estado revisado, `canPurchase` está fijado en `false` y el método `buy()` no inicia compras: las compras están bloqueadas en esta compilación.
- La interfaz incluye un espacio publicitario de demostración. En el archivo Gradle revisado no aparece una dependencia de SDK publicitario y el espacio visible está marcado como reservado/de demostración. No habilitar anuncios hasta completar la revisión de Familias.
- Se confirmó que la política pública `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html` abre correctamente en el teléfono del usuario. En esta rama, el archivo está en la raíz como `privacy.html`; no existe `docs/privacy.html`. La política estaba marcada como preliminar y no describía expresamente los videos elegidos por el usuario. Se actualizó en esta rama para documentar que los videos seleccionados se copian al almacenamiento privado y se usan como fondos dentro de la app. La URL pública confirmada corresponde al sitio que el usuario abrió; la actualización de esta rama todavía no implica que la URL pública haya cambiado.
- No se encontró una pantalla neutral de edad ni una barrera parental para acceder a acciones comerciales. Las compras nuevas están bloqueadas por código (`canPurchase=false` y `buy()` devuelve `false`); la restauración de compras existentes sigue consultando Google Play y puede reconocer derechos ya comprados. No se detectó un SDK de anuncios en las dependencias directas revisadas. Mantener las compras nuevas y los anuncios desactivados hasta diseñar y probar las protecciones requeridas.
- En el HTML revisado no se encontraron enlaces externos, ventanas web externas, iframes, solicitudes `fetch`/XHR ni WebSockets. La página cargada por el WebView es un recurso local (`file:///android_asset/index.html`); el acceso a Internet del manifiesto se utiliza por la integración de Google Play Billing. Esto es una revisión estática del código inspeccionado, no una captura de tráfico de red del APK.

## Bloqueos antes de declarar público mixto en Play Console

1. Confirmar el nombre legal del responsable que debe figurar en la política y mantener la URL pública; verificar después de publicar la versión final que el texto visible coincida con el comportamiento real, los SDKs y los datos. La actualización redactada en esta rama aún no está publicada en la URL pública.\n2. Revisar el APK/AAB final y sus dependencias transitivas, además de hacer una prueba de tráfico de red; la inspección estática no reemplaza esas verificaciones.
3. Revisar el proyecto completo y el manifiesto final del APK/AAB para identificar SDKs y tráfico de red, incluyendo dependencias transitivas.
4. Completar Data safety, anuncios, clasificación IARC y Target audience and content con respuestas veraces.
5. Mantener los anuncios desactivados para el lanzamiento familiar hasta definir y probar un diseño compatible con Familias (incluida la selección neutral de edad si corresponde y SDKs certificados).
6. Diseñar y probar una barrera parental para compras y acciones comerciales; mantener compras desactivadas hasta validar la barrera y los productos. Si la audiencia es mixta y se habilitan anuncios, resolver también la selección neutral de edad y los requisitos de SDK publicitario.
7. Revisar contenido, enlaces externos, videos, permisos, texto libre, voz/TTS y contenido elegido por el usuario para que la experiencia accesible a niños sea apropiada.
8. Ejecutar pruebas funcionales y de regresión de alarmas, música, galería, videos, pantalla bloqueada y actualización sobre instalación existente.
9. Publicar primero en un canal de prueba; no promover automáticamente a producción ni modificar la versión estable.

## Cambios técnicos de esta auditoría\n\n- Política `privacy.html`: se amplió la explicación del selector de Android y del almacenamiento local de imágenes, audio y videos. El cambio está en esta rama y todavía no se publicó en la URL pública.\n- `AndroidManifest.xml`: `android:allowBackup` se cambió de `true` a `false` en esta rama para proteger archivos y preferencias privadas frente a copias automáticas. Pendiente de compilación y prueba.\n- La configuración Gradle revisada declara directamente Google Play Billing como dependencia. Esto no sustituye la inspección de dependencias transitivas ni la prueba de tráfico de red.
- No se modificó la versión estable ni se generó una compilación de producción o un AAB para Play Store.\n\n## Decisión de seguridad

Esta rama es de auditoría/preparación. No representa una certificación de cumplimiento ni autoriza todavía cambiar la audiencia en Play Console. La clasificación final y el envío a revisión deben esperar a cerrar los bloqueos anteriores y comprobar la política vigente de Google Play.
