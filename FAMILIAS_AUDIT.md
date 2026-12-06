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

## Verificación del APK fusionado (ejecución GitHub Actions #12)

Se examinó el artefacto `DREAM-CLOCK-FAMILIAS-DEPENDENCY-REPORT` de la ejecución #12, que contiene el manifiesto fusionado de la variante debug y el volcado de permisos del APK.

Permisos efectivos encontrados:
- INTERNET, ACCESS_NETWORK_STATE y com.android.vending.BILLING.
- SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, USE_FULL_SCREEN_INTENT, POST_NOTIFICATIONS, WAKE_LOCK, VIBRATE, FOREGROUND_SERVICE y FOREGROUND_SERVICE_MEDIA_PLAYBACK.
- Permiso interno de AndroidX para receptores no exportados.

No aparecen en el manifiesto fusionado permisos de ubicación (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`) ni `AD_ID). Esto confirma que el APK auditado no solicita esos permisos. No demuestra por sí solo que Google Play Services en el dispositivo nunca trate datos de ubicación por cuenta propia; DREAM CLOCK no solicita acceso a ubicación mediante permisos.

El manifiesto fusionado sí incorpora componentes internos de Google Play Billing y Android Data Transport, incluido `TransportBackendDiscovery` con backend CCT, y el árbol de Billing incluye `transport-backend-cct:3.1.8`, Firebase Encoders y `play-services-location:19.0.0`. El análisis de dependencias muestra que tanto `play-services-location` como `transport-backend-cct` llegan a través de `com.android.billingclient:billing:9.1.0`. La presencia de esos componentes no prueba que se haya enviado información personal ni permite inferir qué eventos se transmiten. Se requiere captura de tráfico en ejecución y revisión de la documentación de privacidad del proveedor antes de cerrar Data safety.

En los árboles runtime debug y production no aparecen `play-services-ads`, `ads-lite`, `ads-identifier`, Firebase Analytics ni Crashlytics. El APK analizado es debug y declara `android:debuggable="true"`; no es el AAB firmado de producción, por lo que el resultado debe repetirse sobre el artefacto final que se pretenda subir a Play.

## Bloqueos pendientes antes de enviar una actualización familiar

1. El responsable debe confirmar el nombre legal que figurará en la política de privacidad. No inventar ni publicar un nombre supuesto.
2. Publicar la versión final de `privacy.html` en la URL de política y comprobar que el texto público coincide con el APK/AAB que se enviará.
3. El manifiesto fusionado del APK debug confirma que no se solicitan permisos de ubicación ni AD_ID. Los componentes Data Transport/CCT y `play-services-location` provienen transitivamente de Billing 9.1.0. Falta una captura de tráfico en ejecución y repetir el análisis sobre el AAB firmado de producción; no inferir recopilación o ausencia de transmisión solo por la presencia de dependencias.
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


## Revisión adicional del código fuente de Billing y de la política (6 de diciembre de 2026)

Se revisaron directamente `DreamClockBilling.java`, `MainActivity.java` y el comienzo de `privacy.html` en esta rama.

Hallazgos concretos:
- `MainActivity.onCreate()` crea `DreamClockBilling` al iniciar la aplicación. El constructor inicia la conexión con Google Play Billing.
- Cuando Billing se conecta correctamente, el código llama a `queryProducts()` y `restore()`. Por lo tanto, aunque las compras nuevas estén bloqueadas, la aplicación sí puede comunicarse con Google Play al iniciarse para consultar el catálogo y comprobar compras anteriores. No describir esta versión como “sin conexiones de red”.
- `buy()` devuelve `false` y no llama a `launchBillingFlow()`; el JSON de productos también informa `canPurchase=false`. Esto confirma que el flujo de compras nuevas está bloqueado en el código revisado.
- La restauración de compras anteriores sí está activa. Si Google Play devuelve una compra previa no reconocida, `process()` puede solicitar su confirmación (acknowledgement) y después registrar el derecho local. Por eso Billing sigue teniendo actividad de red aunque no se puedan iniciar compras nuevas.
- En los fragmentos revisados no se encontró código propio que envíe imágenes, audio o video seleccionados a un servidor. La política indica que esos medios se copian al almacenamiento privado del dispositivo. Esta conclusión se limita al código revisado y no reemplaza una prueba dinámica.
- La política identifica Google Play Billing como servicio de terceros y declara que el acceso a Internet se reserva a Billing y al catálogo. Debe mantenerse explícito que Google procesa sus propias comunicaciones y que todavía falta comprobar el tráfico real y contrastarlo con la documentación vigente de Google.

## Próxima prueba técnica necesaria: tráfico real

La auditoría estática no permite conocer los dominios, conexiones ni datos de diagnóstico que puedan circular durante la ejecución de Billing/Data Transport. La próxima prueba debe hacerse en un dispositivo de prueba, con una instalación limpia de esta variante, registrando por separado:
1. Inicio de DREAM CLOCK sin abrir la tienda.
2. Consulta/carga del catálogo de Billing.
3. Restauración de compras (con y sin compras anteriores, si hay un entorno de prueba adecuado).
4. Uso de alarmas, galería, música y videos sin seleccionar funciones de tienda.

Registrar destinos, horarios, volumen y procesos asociados mediante una herramienta de captura de tráfico local. El contenido TLS puede permanecer cifrado; no afirmar qué datos viajan si la captura solo muestra dominios y tamaños. No cargar credenciales, tokens de compra ni información personal en capturas compartidas.

La prueba debe repetirse sobre el AAB firmado de producción antes de completar Data safety. El APK debug actual no es sustituto del AAB final.

## Estado actualizado

La revisión del código confirma que “compras nuevas bloqueadas” no significa “Billing desconectado”: el catálogo y la restauración siguen consultándose. No se modificó el código funcional de la aplicación, la política pública ni la versión estable. La auditoría sigue preliminar y no autoriza publicación ni activación de anuncios o compras.


## Confirmación de requisitos vigentes de Google Play (consulta 6 de diciembre de 2026)

Se contrastaron los bloqueos pendientes con la documentación oficial actual de Google Play:

- La política de Familias se aplica cuando al menos un grupo de edad objetivo incluye niños. La app debe tener contenido apropiado para ese grupo y las respuestas de Target Audience and Content, Data safety e IARC deben reflejar el comportamiento real.
- Para una app de audiencia mixta que muestre anuncios, Google exige medidas de selección neutral de edad y que los anuncios servidos a niños/usuarios de edad desconocida provengan de SDKs autocertificados para Familias. Como la versión auditada no tiene anuncios activos, mantenerlos apagados hasta decidir si se implementarán y diseñar el flujo compatible.
- La sección Data safety incluye datos transmitidos fuera del dispositivo por bibliotecas y SDKs de terceros, incluso si el destino es un servidor de terceros. La revisión no puede limitarse al código propio de DREAM CLOCK.
- La edad objetivo debe reflejar para quién se diseñó realmente la app; no se deben seleccionar grupos de edad por conveniencia de disponibilidad.
- La política de privacidad es requisito para completar Data safety y debe coincidir con las prácticas reales de la app y de sus SDKs.

Fuentes oficiales consultadas el 6 de diciembre de 2026:
- Google Play Families Policy: https://support.google.com/googleplay/android-developer/answer/9893335
- Target Audience and Content: https://support.google.com/googleplay/android-developer/answer/9867159
- Data safety: https://support.google.com/googleplay/android-developer/answer/10787469

## Logo oficial elegido por el desarrollador

El desarrollador entregó una imagen de reloj redondo de madera con ovejas numeradas en un paisaje nocturno y confirmó que será el logo de DREAM CLOCK. La imagen queda designada como referencia visual oficial para la identidad de la aplicación. No se debe sustituir por otro diseño ni alterar su concepto. La integración en los recursos Android (icono adaptable, icono de Play Store y pantalla de inicio, según corresponda) queda para después de completar las comprobaciones técnicas y requiere preparar variantes y tamaños específicos; la imagen original no se ha integrado todavía en el repositorio.

## Nota sobre el alcance de esta revisión

La auditoría técnica estática, los árboles de dependencias y el manifiesto fusionado son evidencia parcial. No se ha capturado tráfico dinámico ni inspeccionado el AAB firmado final. No completar ni afirmar como definitivo el formulario Data safety hasta cerrar esas verificaciones y contrastar las prácticas de Google Play Billing.


## Verificación del artefacto de auditoría de dependencias y manifiesto fusionado

Se descargó y examinó el artefacto generado por GitHub Actions en la ejecución 13 (commit base `a6f69833c6c37b429dcf4d75beeaa78d41d3d7bd`). La ejecución terminó correctamente y produjo un APK debug y reportes de dependencias.

Resultados comprobados en el artefacto:
- El árbol de dependencias de producción y debug incluye `com.android.billingclient:billing:9.1.0`.
- Billing incorpora transitivamente `com.google.android.datatransport:transport-backend-cct:3.1.8`, además de `transport-runtime` y `transport-api`. Esto confirma que la biblioteca de transporte está empaquetada en el grafo de ejecución; por sí solo no prueba que haya enviado información en una sesión.
- Billing también incorpora transitivamente `com.google.android.gms:play-services-location:19.0.0`. Sin embargo, el manifiesto fusionado del APK y el listado de permisos del APK auditado no incluyen `ACCESS_FINE_LOCATION` ni `ACCESS_COARSE_LOCATION`. Por tanto, la evidencia disponible no muestra que DREAM CLOCK solicite permiso Android de ubicación. La presencia de una biblioteca de ubicación en el árbol de dependencias no demuestra que la app obtenga o transmita la ubicación.
- El manifiesto fusionado incluye `INTERNET`, `ACCESS_NETWORK_STATE` y `com.android.vending.BILLING`, además de permisos propios de alarmas/notificaciones/audio. El acceso a red es coherente con el uso de Play Billing, pero requiere captura dinámica para caracterizar los destinos y los datos realmente transmitidos.
- En el manifiesto fusionado revisado no aparecen permisos de cámara, micrófono, contactos, almacenamiento compartido ni ubicación precisa/aproximada.
- La ejecución de auditoría solo compila y verifica un APK debug. No constituye verificación de un AAB de producción firmado ni prueba de tráfico en ejecución.

## Hallazgo de identidad visual: icono de aplicación aún no integrado

La revisión del `AndroidManifest.xml` de esta rama encontró que el elemento `<application>` no declara `android:icon` ni `android:roundIcon`. Tampoco existe todavía un directorio `android/app/src/main/res/mipmap-*` en el repositorio revisado. Por eso, aunque el logo oficial ya está definido en este informe, aún no está configurado como icono de lanzamiento de Android. La imagen original del desarrollador debe convertirse a recursos Android adecuados y verificarse visualmente en el APK antes de darlo por integrado. No sustituirla por un icono improvisado.

## Estado de evidencia

El análisis del grafo de dependencias y permisos estático está respaldado por el artefacto de Actions. Permanecen pendientes la inspección dinámica del tráfico, la evaluación de los datos que Billing/Transport pueda transmitir, la revisión del AAB firmado de producción y la integración real del logo. No completar todavía la declaración final de Data safety ni publicar.


## Integración del logo oficial en los recursos Android

Se preparó una versión cuadrada del logo suministrado por el desarrollador, conservando el reloj de madera y las ovejas como elemento central. Se añadió como recurso de icono de lanzamiento en `android/app/src/main/res/mipmap-xxxhdpi/ic_launcher.jpg`, y el manifiesto declara tanto `android:icon` como `android:roundIcon` apuntando a `@mipmap/ic_launcher`. El cambio se limita a la rama `dream-clock-familiar-auditoria`; no toca la versión estable ni altera la lógica de alarmas, audio, Billing o galería.

La compilación de auditoría debe verificar que el recurso existe y que el manifiesto lo referencia. La apariencia final debe confirmarse en un dispositivo Android real, ya que los launchers pueden aplicar máscaras distintas. El archivo original del desarrollador permanece como referencia de identidad visual; el recurso de launcher es solo una adaptación cuadrada para el sistema.


## Inspección del APK generado en la compilación 17

Se descargó el artefacto `DREAM-CLOCK-FAMILIAR-AUDIT-DEBUG-APK` de la ejecución 17 y se inspeccionó el ZIP del APK resultante, no solo el estado verde de Actions.

Comprobaciones realizadas sobre `app-debug.apk`:
- El APK contiene `AndroidManifest.xml`.
- El recurso `res/mipmap-xxxhdpi-v4/ic_launcher.jpg` está empaquetado (5.218 bytes), confirmando que el icono configurado en el manifiesto llegó al APK.
- El APK contiene las clases/recursos de Billing.
- Conserva los recursos de ilustración del pescador y perrito en `assets/`.
- Tamaño del APK inspeccionado: 13.371.512 bytes.
- El artefacto proviene de la ejecución GitHub Actions 17, commit `4464c75680cf98321534bf3f5339bfcea9016866`, que terminó con resultado `success`.

Alcance: esta inspección confirma presencia de recursos y empaquetado. No es una prueba visual del icono en distintos lanzadores/dispositivos, ni prueba dinámica de alarmas o tráfico de red. El archivo es un APK debug de auditoría, no un AAB firmado de producción. No instalarlo como actualización de la versión estable ni distribuirlo al público.


## Revisión de privacidad ampliada del artefacto de dependencias (6 de diciembre de 2026)

Se volvió a inspeccionar el ZIP de informes de la ejecución 17, especialmente `datatransport-dependency-insight.txt`, `debug-runtime-dependencies.txt`, `production-runtime-dependencies.txt`, `apk-permissions.txt` y `merged-AndroidManifest.xml`.

Evidencia precisa:
- La ruta de dependencia comprobada es `com.android.billingclient:billing:9.1.0 -> com.google.android.datatransport:transport-backend-cct:3.1.8`. El mismo grafo incluye `transport-runtime:3.1.8`, `transport-api:3.0.0` y codificadores de Firebase. Esto demuestra inclusión transitiva en el APK; no demuestra por sí solo que haya transmisión de datos ni qué campos se envían.
- El manifiesto/permisos del APK incluye `INTERNET`, `ACCESS_NETWORK_STATE` y `com.android.vending.BILLING`; no incluye permisos Android de ubicación, cámara, micrófono ni contactos. La ausencia de permisos de ubicación no descarta inferencia de ubicación aproximada por IP, que debe considerarse si la prueba de red muestra que se transmite información identificable.
- El código propio revisado no contiene llamadas explícitas a Firebase Analytics ni Crashlytics. La dependencia de Data Transport no debe etiquetarse automáticamente como Firebase Analytics o Crashlytics; son componentes distintos. Tampoco permite afirmar que no exista ningún diagnóstico de Google Play Billing.
- `DreamClockBilling` inicia la conexión con Google Play al construirse en `MainActivity.onCreate()`. Tras conectar, consulta el catálogo y restaura compras anteriores. El método `buy()` está bloqueado y no abre el flujo de compra nuevo. Por lo tanto, la aplicación puede generar tráfico de Billing durante el arranque incluso cuando no se ofrecen compras nuevas.
- La política actual es preliminar. Su frase sobre Internet reservado a Billing/catálogo describe el propósito previsto del código propio, pero no es una declaración completa de los datos que puedan transmitir Billing o sus dependencias. No publicar la política ni completar Data safety como definitivos hasta contrastar la documentación específica del SDK y el tráfico observado.

## Contraste con documentación oficial de Google

- La ayuda oficial de Data safety define la recopilación como la transmisión de datos fuera del dispositivo y exige incluir datos transmitidos por bibliotecas/SDKs, aunque lleguen a servidores de terceros: https://support.google.com/googleplay/android-developer/answer/10787469
- La guía Android de declaración de uso de datos enumera el uso de Google Play Billing Library como indicador que debe revisarse para información financiera, incluida la categoría historial de compras; la decisión final depende del comportamiento real de la app y del SDK: https://developer.android.com/privacy-and-security/declare-data-use
- Las notas oficiales confirman que la dependencia de esta rama es Billing Library 9.1.0: https://developer.android.com/google/play/billing/release-notes

Estas fuentes no establecen por sí solas qué datos exactos transmite esta instancia de DREAM CLOCK. La determinación requiere combinar documentación específica del proveedor, código/configuración y una captura de tráfico reproducible.

## Próxima prueba dinámica, pendiente del dispositivo del desarrollador

No se puede completar la captura de tráfico únicamente desde el repositorio. Para avanzar sin exponer datos personales:
1. Usar un teléfono de prueba y una instalación de auditoría separada de la versión estable.
2. Registrar tráfico desde antes del primer arranque; repetir una sesión con pantalla de tienda nunca abierta y otra al abrir la sección de tienda.
3. Guardar dominios, horarios, tamaños, proceso/UID y eventos de la app; mantener el contenido TLS cifrado salvo que exista un entorno de laboratorio controlado.
4. No compartir capturas que contengan tokens de compra, cuentas, identificadores persistentes, contenido personal o credenciales.
5. Comparar las conexiones de la sesión base con las que aparecen solo al abrir la tienda. Si no se puede atribuir una conexión con certeza, registrarla como no atribuida y no adivinar el contenido.

## Corrección de notas anteriores del propio informe

Algunas secciones previas del archivo quedaron desactualizadas por el avance posterior: el logo sí está ahora configurado en el manifiesto y empaquetado en el APK de la ejecución 17; por tanto, las notas anteriores que decían que aún no estaba integrado deben leerse como hallazgos históricos, no como estado actual. La integración del logo está verificada a nivel de empaquetado; falta la comprobación visual en un launcher real. La versión estable y el código de alarma no se modificaron en estos commits documentales.


## Actualización de política de privacidad: Billing e historial de compras

Se revisó la guía oficial de Google para Data safety y la guía Android de declaración de uso de datos. La guía de Android enumera el uso de Google Play Billing Library como un indicador que requiere revisar la categoría de información financiera, incluida la categoría “historial de compras”. La ayuda de Play aclara que deben considerarse los datos transmitidos por SDKs y bibliotecas, incluso cuando se envían a servidores de terceros.

Por ello se actualizó el borrador `privacy.html` en esta rama para explicar con más precisión:
- Billing se conecta al iniciar la app.
- Consulta el catálogo y comprueba compras anteriores.
- Las compras nuevas siguen bloqueadas.
- La app puede recibir identificador y estado de una compra para restaurar el acceso.
- El código utiliza el token para el acknowledgement cuando corresponde, pero no lo guarda en las preferencias locales.
- Google Play procesa los datos de pago; el código propio no accede al número completo de tarjeta ni a credenciales de pago.
- La declaración final de Data safety sigue pendiente de revisión del SDK, documentación específica y prueba dinámica.

Fuentes oficiales consultadas:
- Data safety, alcance de SDKs y bibliotecas: https://support.google.com/googleplay/android-developer/answer/10787469
- Guía Android de indicadores de uso de datos, incluida Billing Library bajo información financiera: https://developer.android.com/privacy-and-security/declare-data-use
- Integración y conexión de BillingClient: https://developer.android.com/google/play/billing/integrate

Esta modificación solo actualiza el borrador de privacidad en la rama de auditoría. No se publicó en la URL pública, no se modificó la rama estable y no se habilitaron compras ni anuncios.

## Estado vigente al 6 de diciembre de 2026

- Logo oficial: configurado en el manifiesto y presente dentro del APK de auditoría 17; falta inspección visual en un launcher real.
- Compilación: APK debug de auditoría 17 verificado; ejecución 18 también terminó correctamente con el workflow de comprobación.
- Compras nuevas: bloqueadas en el método `buy()`.
- Billing: conexión, consulta de catálogo y restauración de compras anteriores activas.
- Privacidad: borrador actualizado con mayor claridad sobre Billing e historial de compras; todavía no es política final pública.
- Data safety: no completar como definitiva hasta validar las prácticas de todos los SDKs y el tráfico real.
- Tráfico de red: no capturado; requiere dispositivo de prueba.
- AAB de producción: no generado ni verificado.
- Rama estable: sin cambios en este trabajo.


## Corrección de coherencia: público familiar en la política (6 de diciembre de 2026)

El responsable confirmó que DREAM CLOCK se dirige al público general y familiar: niños, adolescentes y adultos. La sección 9 del borrador `privacy.html` todavía describía a los menores como un escenario futuro, lo que no coincidía con el público previsto. Se reemplazó por una descripción coherente con el alcance familiar y se aclaró que:
- La app no requiere cuenta propia ni incluye perfiles públicos, chat o mensajería entre usuarios en la versión revisada.
- Las preferencias de alarmas, recordatorios y personalización se guardan localmente en el dispositivo.
- Se recomienda acompañamiento de madres, padres o tutores para configuración del dispositivo y operaciones de Google Play.
- Las compras nuevas siguen bloqueadas; Billing puede consultar y restaurar compras anteriores.
- Antes de distribuir, aún se deben completar las verificaciones de Google Play Families, clasificación por edades y Data safety según el comportamiento real.

Esta corrección alinea el borrador con la audiencia prevista; no equivale a una certificación de cumplimiento. La política sigue siendo preliminar y no se publicó en la URL pública.


## Inspección del APK de la compilación 22 (6 de diciembre de 2026)

Se descargó el artefacto `DREAM-CLOCK-FAMILIAR-AUDIT-DEBUG-APK` de la ejecución 22 (run ID `47699037071`, commit `e303e99501da46d10f3fb61bbe0290b2400387a8`) y se inspeccionó el APK contenido en el ZIP.

Comprobaciones observadas:
- El APK se generó y el workflow terminó con `success`; también terminaron correctamente los pasos de dependencias, compilación debug y verificaciones familiares del workflow.
- El APK contiene `AndroidManifest.xml`.
- El recurso del logo `res/mipmap-xxxhdpi-v4/ic_launcher.jpg` está empaquetado (5.218 bytes).
- Se incluyen los recursos de galería `dream-clock-pescador-q32.jpg`, `dream-clock-perrito-q32(1).jpg` y tres imágenes adicionales `image_*.jpg`.
- Se incluyen recursos/metadatos de Google Play Billing.
- Tamaño del APK inspeccionado: 13.371.512 bytes.

Límites: esta comprobación confirma el empaquetado de recursos, no el aspecto visual del icono en un launcher, la ejecución real de alarmas, ni el contenido exacto de las comunicaciones de red. El artefacto sigue siendo un APK debug de auditoría y no un AAB firmado para producción. No se debe instalar encima de la versión estable ni distribuir al público.

## Estado de la compilación 22

Ejecución 22 completada correctamente. Artefactos: `DREAM-CLOCK-FAMILIAR-AUDIT-DEBUG-APK` y `DREAM-CLOCK-FAMILIAS-DEPENDENCY-REPORT`. La rama de auditoría contiene cambios documentales posteriores a este APK, por lo que esta compilación valida el commit indicado, no los commits posteriores del informe.


## Inspección independiente de artefactos de la ejecución 24 (6 de diciembre de 2026)

Se descargó el artefacto `DREAM-CLOCK-FAMILIAS-DEPENDENCY-REPORT` de GitHub Actions run ID `47699382596` (compilación 24, commit `44436bfd7d422485721acb7900c16f92214ac985`). El ZIP contiene seis archivos: árboles runtime debug y production, dos informes `dependencyInsight`, manifiesto Android fusionado y listado de permisos del APK.

Resultados comprobados:
- La ejecución terminó con estado `success`; el job `family-audit-debug` terminó correctamente y GitHub generó dos artefactos: APK debug de auditoría e informe de dependencias.
- En ambos árboles runtime, la dependencia directa relevante sigue siendo `com.android.billingclient:billing:9.1.0`.
- El informe `dependencyInsight` confirma que `transport-backend-cct:3.1.8` y `play-services-location:19.0.0` llegan transitivamente a través de Billing 9.1.0. Su presencia no demuestra por sí misma transmisión de datos ni uso efectivo de ubicación.
- El manifiesto fusionado de esta compilación declara `INTERNET`, `ACCESS_NETWORK_STATE`, `com.android.vending.BILLING`, alarmas exactas, reinicio, pantalla completa, notificaciones, wakelock, vibración y servicio de primer plano de reproducción multimedia.
- En ese manifiesto fusionado no aparecen `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `ACCESS_BACKGROUND_LOCATION`, `AD_ID`, permisos de cámara, micrófono ni contactos. Por tanto, la app no solicita esos permisos Android en este APK auditado. Esto no descarta inferencia aproximada por IP ni tratamiento que pueda realizar el propio servicio de Google.
- Los árboles de dependencias examinados no muestran los artefactos habituales `play-services-ads`, `ads-lite`, `ads-identifier`, Firebase Analytics ni Crashlytics. Es evidencia estática favorable, no una prueba de ausencia de toda telemetría o comunicación del SDK.
- El código `DreamClockBilling.java` vuelve a confirmar conexión al iniciar, consulta de catálogo y restauración de compras anteriores. `buy()` retorna `false` y no inicia un flujo de compra nuevo.

Límites y decisiones:
- El workflow solo ejecuta `assembleDebug`; el artefacto no es un AAB firmado de producción.
- La captura de tráfico real sigue pendiente y no puede deducirse el contenido de comunicaciones TLS a partir del grafo de dependencias o del manifiesto.
- No completar todavía Data safety como declaración definitiva; considerar las comunicaciones y datos tratados por Billing y sus dependencias, con documentación del proveedor y prueba dinámica.
- Mantener anuncios apagados y compras nuevas bloqueadas hasta completar revisión familiar, contenido premium y controles parentales.
- La ejecución 24 no altera la rama estable ni constituye una publicación en Google Play.

## Estado después de la ejecución 24

Compilación debug de auditoría: correcta. Manifiesto fusionado: inspeccionado. Árboles runtime y dependencias transitivas: inspeccionados. Permisos de ubicación/AD_ID: ausentes en el manifiesto fusionado. Tráfico dinámico: pendiente. AAB firmado de producción: pendiente. Política pública final y Data safety: pendientes. No se autoriza todavía la publicación familiar.


## Ajuste de precisión de la política de privacidad (6 de diciembre de 2026)

Se revisó el código de `MainActivity.java`, el HTML local `android/app/src/main/assets/index.html`, el árbol de dependencias y la política preliminar. El HTML local no mostró referencias a `fetch`, `XMLHttpRequest`, `WebSocket`, `sendBeacon`, iframes ni URLs HTTP(S) en la búsqueda estática realizada; la WebView carga `file:///android_asset/index.html`. En el código Android propio inspeccionado, las operaciones de archivos seleccionados copian contenido al almacenamiento privado; no se encontró una rutina propia de carga de esos archivos a un servidor. Estos hallazgos son estáticos y no sustituyen una captura de tráfico.

Se modificó la sección 6 de `privacy.html` para evitar una afirmación demasiado amplia de “sin analítica/diagnóstico”: ahora especifica que no se encontraron los SDK habituales de publicidad, Firebase Analytics o Crashlytics en el árbol runtime revisado, pero que Billing 9.1.0 incluye componentes transitivos Data Transport/CCT y que todavía no se ha determinado mediante captura qué información técnica podría transmitirse durante su uso. La política sigue siendo un borrador, no publicado como versión final.

La modificación no cambia permisos, código de alarma, Billing, compras, anuncios ni recursos de la aplicación. No toca la rama estable. La declaración Data safety continúa pendiente de la prueba dinámica y del AAB firmado final.
