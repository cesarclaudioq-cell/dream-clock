> **AVISO DE VIGENCIA — 11/12/2026:** el contenido histórico que sigue fue redactado para una candidata anterior 5.2.14 / versionCode 20, con compras y anuncios apagados y sin pantalla de fecha de nacimiento. **No usar estas secciones antiguas para completar Seguridad de los datos de la versión 5.2.14 / versionCode 29.** La candidata code 29 de la rama dream-clock-5.2.14-release-readiness inyecta Billing y AdMob en su variante production; los builds normales usan IDs de anuncios de prueba, y la publicidad solo puede solicitarse para adultos tras UMP. La pantalla actual calcula el grupo de edad en el dispositivo a partir de la fecha de nacimiento y solo conserva la categoría. La fuente operativa vigente es RELEASE-STATUS-2026-12-11.md y la declaración debe verificarse contra el AAB y el tráfico real antes de enviarse.

# DREAM CLOCK — Auditoría previa de Seguridad de los datos

> Estado técnico actualizado: 9 de diciembre de 2026. Esta auditoría es estática e histórica; para la arquitectura actual usar `RELEASE-STATUS-2026-12-09.md`. La candidata ahora incluye el backend elegido Cloudflare Workers + D1 en `backend/premium-cloudflare/`, aún no desplegado. Las compras siguen apagadas y no se debe completar el formulario con suposiciones; revisar el binario final y el tráfico real después de la integración.

Fecha de revisión: 8 de diciembre de 2026  
Rama: `dream-clock-release-prep-no-ads`  
Alcance: revisión estática de la candidata 5.2.14 / versionCode 20. Este documento NO es una declaración final ni reemplaza la revisión del titular en Play Console.

## 1. Evidencia revisada en el código

- `android/app/build.gradle`: dependencias directas visibles: Google Play Billing 9.1.0, Google Mobile Ads SDK 25.5.0 y Google UMP 4.0.0.
- `AndroidManifest.xml`: permiso INTERNET, permisos de alarmas/notificaciones/audio y metadatos de AdMob. No se declara permiso ACCESS_COARSE_LOCATION ni ACCESS_FINE_LOCATION.
- `DreamClockAds.java`: `ADS_ENABLED_BY_OWNER=false`; el método `mayRequestAds()` también exige preferencia local habilitada. La inicialización de Mobile Ads y la carga del banner están detrás de esas compuertas. UMP puede actualizar el estado de consentimiento para grupos de edad elegibles incluso mientras los anuncios siguen apagados.
- `DreamClockBilling.java`: `PURCHASES_ENABLED=false`. El cliente consulta el catálogo y estado de compras de Google Play y contiene integración con un endpoint HTTPS de verificación remota (`/v1/verify`). En esta candidata `PREMIUM_BACKEND_URL` sigue vacío; por lo tanto no se otorgan derechos Premium y las compras comerciales no están habilitadas. El backend Cloudflare elegido está preparado en `backend/premium-cloudflare`, pero aún no desplegado; el backend anterior `backend/premium` (Cloud Run/Firestore) queda como alternativa histórica no seleccionada.
- Alarmas, horarios, grupo de edad elegido, preferencias visuales y archivos elegidos por el usuario se guardan localmente según el código y la política de privacidad existente.

## 2. Datos que permanecen localmente según el diseño actual

- Horarios y repetición de alarmas, volumen, sonidos y preferencias de reloj.
- Grupo de edad elegido en la pantalla neutral (no se solicita fecha de nacimiento).
- Preferencias de mascotas, escenarios, accesorios y fondos.
- Copias privadas de imágenes, audio y videos seleccionados por el usuario.

El acceso o almacenamiento local no equivale por sí solo a “recopilación” para el formulario de Play; Google define recopilación como transmisión fuera del dispositivo. Sin embargo, hay que revisar también cada SDK y cada solicitud de red real.

## 3. Datos de terceros que requieren consideración

### Google Mobile Ads SDK 25.5.0
La guía oficial de Google para la versión 25.5.0 indica que, cuando el SDK recopila/transmite datos, las categorías automáticas incluyen:
- Dirección IP, que puede utilizarse para estimar ubicación general.
- Interacciones con el producto (por ejemplo, apertura de app, toques y visualizaciones).
- Información de diagnóstico (por ejemplo, fallos y rendimiento).
- Identificadores de dispositivo/cuenta (por ejemplo, Advertising ID y App Set ID).

Google indica que estos datos se transmiten cifrados mediante TLS y que la recopilación del Advertising ID es opcional. En esta candidata las solicitudes de anuncios y la inicialización de Mobile Ads están bloqueadas por código; no asumir que el comportamiento de una versión con anuncios activos es igual al de esta candidata. Verificar el binario final y el tráfico real antes de completar el formulario.

### Google UMP 4.0.0
UMP está integrado y la app llama a la actualización de información de consentimiento para usuarios que eligieron 13–17 o 18+. UMP sirve para administrar elecciones de privacidad y formularios. La documentación consultada confirma la actualización de consentimiento en cada inicio y la presentación de formularios requeridos. Antes de contestar el formulario de Play, verificar en la documentación de la versión exacta qué datos de dispositivo/red se transmiten y qué mensajes se han configurado en la cuenta AdMob.

### Google Play Billing 9.1.0
Billing consulta productos y compras con Google Play. Los pagos y datos de tarjeta son procesados por Google Play; la app no recibe los datos completos de tarjeta. La candidata mantiene desactivada la compra nueva. Si se activan compras en una versión futura, actualizar la política y la declaración según el flujo real y cualquier backend que se incorpore.

## 4. Borrador de respuestas — NO enviar todavía

No seleccionar respuestas definitivas de “recopila/no recopila”, “comparte/no comparte”, cifrado o eliminación basándose solo en este documento. La responsabilidad de que el formulario sea completo y exacto corresponde al titular.

Antes de responder en Play Console:
1. Confirmar cuál es exactamente el AAB que se pretende publicar y revisar sus dependencias/manifest fusionado.
2. Verificar la guía de Data safety del SDK exacto de Mobile Ads 25.5.0 y de UMP 4.0.0.
3. Confirmar si UMP transmite datos fuera del dispositivo en el flujo actual, aun con anuncios desactivados.
4. Ejecutar una auditoría de tráfico limitada a DREAM CLOCK, sin descifrar TLS ni capturar otras aplicaciones.
5. Decidir si el formulario describe la candidata sin anuncios o una futura versión con anuncios habilitados. No mezclar ambos comportamientos.
6. Hacer coincidir la política pública con el binario que realmente se distribuye.
7. Guardar como borrador en Play Console y revisar la vista previa antes de enviar.

## 5. Bloqueos externos que el código no puede resolver por sí solo

- Confirmar que la URL pública de privacidad abre sin iniciar sesión y coincide con la política vigente.
- El titular debe completar en Play Console Seguridad de los datos, público objetivo, anuncios, clasificación de contenido, acceso a la app y demás declaraciones.
- Configurar mensajes UMP en AdMob y revisar las reglas aplicables a la audiencia infantil/mixta.
- No activar anuncios ni compras hasta completar las revisiones y pruebas correspondientes.
- No subir el AAB, no actualizar la prueba cerrada y no publicar sin autorización expresa.

## 6. Fuentes oficiales consultadas

- Google Play — Seguridad de los datos: https://support.google.com/googleplay/android-developer/answer/10787469?hl=es-419
- Google Play — Política de datos del usuario: https://support.google.com/googleplay/android-developer/answer/10144311
- Google Mobile Ads SDK 25.5.0 — divulgación de datos: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Google UMP — configuración y actualización del consentimiento: https://developers.google.com/admob/android/privacy

## Protección de versiones

Este documento se agrega únicamente a la rama de preparación. No modifica la rama estable 5.2.13, no cambia el APK/AAB de testers, no habilita anuncios ni compras y no envía nada a Play Console.


## 7. Revisión adicional de seguridad local y WebView

- `MainActivity` carga la interfaz empaquetada desde `file:///android_asset/index.html`, habilita JavaScript y expone `DreamClockAndroid` mediante un puente nativo. La navegación HTTP/HTTPS se deriva al navegador externo y se bloquean los esquemas no previstos; esta separación es importante porque una página remota dentro de ese WebView podría intentar invocar el puente.
- La revisión estática encontró `setAllowFileAccess(true)`. Mantenerlo solo si las funciones locales de galería/audio/video lo necesitan; no agregar carga de páginas remotas ni permitir navegación a archivos externos dentro del WebView. Revisar cualquier cambio futuro de `shouldOverrideUrlLoading` antes de distribuir.
- El manifiesto mantiene `android:allowBackup="true"` y no se encontraron reglas de exclusión de backup en las rutas XML habituales consultadas. Android puede respaldar datos internos elegibles; revisar si las copias privadas de medios elegidos por el usuario y las preferencias/alarmas deben incluirse en backup o excluirse mediante reglas explícitas. No cambiarlo automáticamente: puede afectar migración/restauración de datos y debe probarse.
- Los archivos de medios seleccionados se copian al directorio privado `getFilesDir()/dream-gallery`. No se encontró permiso amplio de almacenamiento multimedia en el manifiesto revisado; el selector del sistema entrega acceso al archivo elegido.
- Esta sección es una evaluación estática del código fuente, no una prueba de penetración, auditoría dinámica ni garantía de ausencia de vulnerabilidades.

Acciones pendientes derivadas:
1. Decidir y probar la política de backup para `dream-gallery` y preferencias locales.
2. Confirmar que no se active depuración remota del WebView en builds de producción.
3. Repetir la revisión del límite de confianza del puente nativo si se agregan pantallas web, enlaces embebidos o contenido descargado.


## 8. Verificación de Families y audiencia mixta (8 de diciembre de 2026)

- La documentación oficial vigente de Google Play indica que, si la audiencia objetivo incluye niños y adultos, los anuncios mostrados a niños o usuarios de edad desconocida deben provenir de SDKs de anuncios autocertificados para Families. La audiencia objetivo debe declararse según el público real de la aplicación; no debe elegirse solo para ampliar disponibilidad.
- La lista oficial de Google Play incluye Google AdMob (`com.google.android.gms:play-services-ads`) desde la versión 19.0.0. La candidata usa 25.5.0, por lo que la versión está dentro del rango publicado. Confirmar nuevamente el listado vigente al momento de activar publicidad.
- La ayuda oficial de AdMob indica que, para solicitudes de anuncios dirigidas a niños o usuarios de edad desconocida en aplicaciones de público mixto, deben usarse tratamiento `CHILD` y clasificación máxima `G`. La lógica estática revisada actualmente bloquea solicitudes para menores de 13 y para edad no indicada/desconocida; no habilitar publicidad infantil por inferencia ni cambiar esa compuerta sin una revisión específica.
- La certificación del SDK no certifica automáticamente la configuración de la cuenta, los anuncios servidos, la mediación ni el cumplimiento legal local. Si se agregan redes de mediación o fuentes de anuncios, revisar cada SDK/fuente por separado.
- Fuentes oficiales consultadas:
  - Audiencia objetivo y público mixto: https://support.google.com/googleplay/android-developer/answer/9867159?hl=es
  - Lista de SDK Families y versiones: https://support.google.com/googleplay/android-developer/answer/12955712?hl=es
  - Reglas de AdMob para público mixto y tratamiento CHILD/G: https://support.google.com/admob/answer/6223431
  - Divulgación de datos de Google Mobile Ads SDK: https://developers.google.com/admob/android/privacy/play-data-disclosure

Esta verificación no reemplaza el análisis del tráfico real ni autoriza activar anuncios o completar el formulario de Seguridad de los datos.


## 9. Confirmación documental de Google Mobile Ads 25.5.0 (8 de diciembre de 2026)

Se volvió a consultar la página oficial de divulgación de Google para la versión exacta 25.5.0. Google enumera como recopilación/compartición automática del SDK:
- Dirección IP (puede estimar ubicación general).
- Interacciones con el producto (inicio de la app, toques y vistas de video).
- Información de diagnóstico (registros de fallos, tiempo de inicio, bloqueos y consumo de energía).
- Identificadores del dispositivo y de la cuenta (Advertising ID, App Set ID y, cuando corresponda, otros identificadores de cuentas del dispositivo).
- Google declara cifrado TLS en tránsito para los datos recopilados por GMA.
- La recopilación de Android Advertising ID es opcional y puede impedirse mediante cambios en el manifiesto.

Fuente oficial consultada y actualizada el 8/12/2026:
https://developers.google.com/admob/android/privacy/play-data-disclosure

**Aplicación a DREAM CLOCK:** el SDK está incluido, pero el código de esta rama mantiene `ADS_ENABLED_BY_OWNER=false`; la inicialización de Mobile Ads y la carga del banner dependen de esa compuerta y de la preferencia local. Por eso no se debe describir esta candidata como si ya estuviera sirviendo anuncios. Tampoco se debe asumir automáticamente que “SDK incluido” equivale a que se transmitieron todas las categorías: la respuesta final debe corresponder al comportamiento efectivo del AAB, incluidos proveedores/SDKs y cualquier inicialización automática, verificado en el binario y tráfico real.

Google UMP gestiona mensajes y señales de consentimiento; no sustituye la declaración de datos de Mobile Ads ni la revisión de las prácticas propias de la app. La configuración y publicación del mensaje europeo sigue pendiente en la cuenta AdMob del titular. La página oficial indica que los mensajes europeos se configuran en Privacy & messaging, muestran opciones de consentimiento y deben ajustarse a los fines/proveedores reales:
https://support.google.com/admob/answer/10114014

**Conclusión:** esta sección mejora la evidencia técnica del borrador, pero no autoriza marcar el formulario de Seguridad de los datos en Play Console. Falta decidir qué versión/binario se declara, confirmar el comportamiento efectivo del SDK/UMP y completar la auditoría de tráfico acordada.


## 10. Corrección de consistencia documental (8 de diciembre de 2026)

La descripción anterior del apartado 1 sobre Billing quedó desactualizada respecto del código actual. La candidata sí contiene un cliente de verificación remota y un backend fuente preparado; lo que sigue pendiente es el despliegue, la configuración del endpoint HTTPS y las pruebas reales. `PURCHASES_ENABLED=false` y `PREMIUM_BACKEND_URL` vacío siguen siendo los controles efectivos que impiden ventas y concesiones Premium. Esta corrección es documental: no activa compras, no modifica el binario y no altera la rama estable.
