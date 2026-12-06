# Auditoría preliminar de DREAM CLOCK para público familiar

Fecha: 2026-12-06  
Rama: `dream-clock-familiar-auditoria`  
Base visual/funcional: `dream-clock-5.2.11-experimento-fondos-publicidad`

## Responsable de la política de privacidad confirmado

El desarrollador indicó que el nombre legal que debe figurar como responsable es **Claudio César Quijano**. El nombre ya se incorporó al archivo `privacy.html` de esta rama. La política continúa siendo preliminar y el cambio todavía no está publicado en la URL pública.

## Decisión de audiencia confirmada por el desarrollador

El desarrollador confirmó que la aplicación está pensada para público general: niños, adolescentes y adultos. Por lo tanto, debe tratarse como una app de audiencia mixta que incluye niños y prepararse para cumplir la Política de Familias de Google Play. No se debe declarar “solo adultos” ni excluir a los niños en Play Console si eso no representa el diseño real.

Esta decisión no equivale a una certificación. Antes de habilitar publicidad, compras u otros servicios de terceros, deben completarse las salvaguardas y verificaciones indicadas abajo.

## Alcance y estado

Esta revisión prepara DREAM CLOCK para decidir correctamente su audiencia y completar las declaraciones de Google Play. No es una certificación legal ni una aprobación de Google. La rama de auditoría está separada de la versión estable usada por los testers.

El APK de auditoría se compiló correctamente y el usuario confirmó en el teléfono que la app abre, que las funciones probadas de galería/música/video funcionan y que la alarma suena con el teléfono bloqueado y la aplicación cerrada, con su botón de apagado visible. Esto acredita esas pruebas manuales concretas, no todos los modelos Android ni todas las condiciones de ahorro de batería.

## Hallazgos técnicos comprobados

- La app tiene ilustraciones, mascotas, animaciones, personalización y recordatorios escolares. Esos elementos pueden influir en la evaluación de Google sobre si la app está dirigida a niños. La edad objetivo debe decidirse según el público real y el diseño, no solo para ampliar disponibilidad.
- La app no es únicamente un sitio web mostrado en WebView: además de cargar HTML local, contiene funciones nativas de alarmas, pantalla de alarma, temporizador, selección de archivos y Google Play Billing.
- La selección de imágenes, videos y audio usa el selector de documentos de Android. Los archivos seleccionados se copian al almacenamiento privado de la app (`files/dream-gallery` y `files/alarm-audio`). En los archivos estáticos revisados no se encontró una función que suba esos medios a un servidor propio.
- El manifiesto declara Internet, alarmas exactas, reinicio, pantalla completa, notificaciones, wakelock, vibración y servicio de primer plano de reproducción multimedia. Cada permiso debe corresponder a una función real y declararse con precisión en Play Console.
- En esta rama, `android:allowBackup="false"` desactiva el respaldo automático de datos de la app. La compilación de auditoría pasó sus controles automáticos y el usuario probó las funciones principales descritas arriba.
- Google Play Billing 9.1.0 está declarado como dependencia directa. Los productos son compras únicas. En el código revisado, `canPurchase=false` y `buy()` no inicia compras nuevas. La restauración consulta compras anteriores y puede volver a reconocer derechos adquiridos previamente; por eso la descripción correcta es “compras nuevas bloqueadas”, no “Billing completamente desconectado”.
- Hay un espacio visual reservado para publicidad, pero no se encontró SDK publicitario en la dependencia directa revisada ni anuncios activos en esta compilación. Mantenerlo como espacio vacío/de demostración y no activar anuncios hasta completar la revisión de Familias y la verificación de SDKs transitivos.
- La política de privacidad incluye tratamiento local de preferencias y archivos elegidos (imágenes, audio y video), Billing, permisos y ausencia declarada de anuncios/analítica en la versión de prueba. Sigue siendo preliminar: falta confirmar el nombre legal del responsable. El cambio de esta rama aún no está publicado en la URL pública.
- La inspección estática del HTML revisado no encontró enlaces externos, iframes, `fetch`/XHR ni WebSockets. El WebView carga un recurso local; el permiso Internet está presente para Billing. Esto no sustituye inspección del APK completo, dependencias transitivas ni captura de tráfico de red.
- Los videos, imágenes y audios elegidos por el usuario pueden tener contenido propio. Si la app se declara dirigida a niños, hay que revisar cómo se presenta esa función, la guía a padres y que la experiencia accesible a menores siga siendo apropiada. El selector de Android limita el acceso a los archivos que el usuario elige, pero no certifica que el contenido elegido sea apto para niños.

## Requisitos de Google Play que aplican

Según la documentación oficial de Google Play:
- Si cualquier grupo de edad objetivo incluye niños, aplican los requisitos de la política de Familias; el contenido accesible a niños debe ser apropiado y las respuestas de Target Audience and Content, Data safety e IARC deben ser veraces.
- Si la app incluye niños en su audiencia y muestra anuncios, debe usar SDKs publicitarios autocertificados para Familias y cumplir las restricciones de anuncios. Para público mixto con anuncios, Google indica una pantalla neutral de edad para distinguir a niños y adultos. No tenemos anuncios activos y no se debe añadir uno hasta resolverlo.
- No se deben seleccionar grupos de edad solo para ampliar el alcance. Deben corresponder a los usuarios para quienes la app realmente fue diseñada y es apropiada.
- La política de privacidad debe describir con exactitud el tratamiento real de datos y estar disponible en Play Console.

Fuentes oficiales consultadas:
- https://support.google.com/googleplay/android-developer/answer/9893335
- https://support.google.com/googleplay/android-developer/answer/9867159

## Resultado de dependencias transitivas (ejecución GitHub Actions #9)

Se generaron y descargaron los árboles `debugRuntimeClasspath` y `productionRuntimeClasspath`. Ambos reportes muestran la misma dependencia raíz directa: `com.android.billingclient:billing:9.1.0`.

Dentro del árbol transitivo aparecen, entre otras, estas familias:
- AndroidX Activity, Core, Lifecycle, SavedState y componentes relacionados.
- Google Play Services: `play-services-base`, `play-services-basement`, `play-services-tasks` y `play-services-location:19.0.0`.
- Google Android Data Transport: `transport-api`, `transport-backend-cct` y `transport-runtime`.
- Firebase Encoders: `firebase-encoders`, `firebase-encoders-proto` y `firebase-encoders-json`.
- Kotlin stdlib y coroutines, además de anotaciones y utilidades.

No aparecen en estos árboles los artefactos habituales de anuncios (`play-services-ads`, `ads-lite`, `ads-identifier`) ni los artefactos comunes de Firebase Analytics o Crashlytics. Esto es una señal favorable, pero no demuestra por sí sola que ningún componente transmita telemetría: la presencia de Data Transport/CCT y Firebase Encoders debe investigarse respecto de su uso real. `play-services-location:19.0.0` está presente dentro del árbol transitivo de Billing 9.1.0. La revisión del código fuente de DREAM CLOCK no encontró llamadas a APIs de ubicación ni permisos de ubicación en el manifiesto fuente; aún falta verificar el manifiesto fusionado del APK. Por tanto, no hay evidencia de que DREAM CLOCK solicite ubicación, pero no debe cerrarse esa conclusión hasta revisar el APK fusionado y la ejecución real.

La ejecución #9 terminó correctamente y generó dos artefactos: el APK debug de auditoría y el ZIP con los dos árboles de dependencias. No se ha hecho todavía una captura de tráfico de red ni un análisis del manifiesto fusionado del APK; por tanto, no se debe afirmar aún “sin recopilación” o “sin transmisión de datos” únicamente a partir de Gradle.

## Bloqueos pendientes antes de enviar una actualización familiar

1. El responsable debe confirmar el nombre legal que figurará en la política de privacidad. No inventar ni publicar un nombre supuesto.
2. Publicar la versión final de `privacy.html` en la URL de política y comprobar que el texto público coincide con el APK/AAB que se enviará.
3. Se confirmó que `play-services-location:19.0.0`, Data Transport/CCT y Firebase Encoders llegan transitivamente desde Billing 9.1.0. El código de la app no contiene llamadas de ubicación identificadas y el manifiesto fuente no declara permisos de ubicación. Falta comprobar el manifiesto fusionado y ejecutar una prueba de tráfico de red para determinar qué componentes realizan conexiones en tiempo de ejecución.
4. Decidir con honestidad si la audiencia incluirá niños y qué grupos de edad concretos son adecuados. Si no está diseñada para niños, no seleccionar edades infantiles solo por alcance. Si sí los incluye, completar todos los requisitos de Familias.
5. Completar en Play Console: presencia de anuncios, Target Audience and Content, Data safety e IARC según el comportamiento real de la versión enviada. No adivinar respuestas desde el código parcial.
6. Mantener anuncios apagados hasta resolver la política de Familias, la selección neutral de edad si corresponde y los SDKs publicitarios permitidos.
7. Mantener bloqueadas las compras nuevas hasta diseñar y probar una barrera parental adecuada para acciones comerciales y validar productos/contenido. La restauración de compras existentes puede seguir reconociendo compras previas.
8. Revisar los contenidos, enlaces, permisos y medios seleccionados por usuarios para asegurar que lo accesible a menores sea apropiado.
9. Completar pruebas de regresión en más de un dispositivo/versión Android, incluida actualización sobre instalación existente, alarmas, música, galería, videos y pantalla bloqueada.
10. Enviar primero por un canal de prueba y no promover automáticamente a producción. La rama estable de testers no debe modificarse sin autorización.

## Decisión actual

Estado: **auditoría preliminar; no declarar todavía certificada ni lista para publicación familiar**.

Se verificaron compilación y pruebas manuales principales en el teléfono del usuario. Permanecen pendientes la decisión de audiencia, nombre legal, publicación de la política final, revisión completa de SDKs/tráfico y declaraciones de Play Console. Esta rama no cambia la versión estable ni genera una publicación de producción.
