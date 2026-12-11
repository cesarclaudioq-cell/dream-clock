# DREAM CLOCK — Estado técnico actualizado al 11 de diciembre de 2026

## Identidad de la candidata

- Versión candidata: **5.2.14**.
- versionCode: **29**.
- targetSdk: **36**.
- Paquete público: com.cesarclaudioq.dreamclock.
- Rama aislada de preparación: dream-clock-5.2.14-release-readiness.
- La versión que tienen los testers es **DREAM CLOCK 5.2.14 (versionCode 27)**, registrada en la rama `dream-clock-5.2.14-alpha-monetization-source`, build de GitHub Actions **#563** (SUCCESS, 11/12/2026). Su AAB de prueba cerrada es artifact ID `16485925571`.
- La candidata de preparación actual también se llama **5.2.14**, pero tiene **versionCode 29**. Es una compilación posterior y todavía no se subió a Play Console.
- No modificar la rama Alpha de testers ni reemplazar su AAB con los artefactos de preparación hasta que se complete la verificación y el titular autorice el cambio.
- No subir AAB, no modificar Alpha y no publicar automáticamente.

Este documento sustituye como referencia operativa a descripciones anteriores de la 5.2.14 que indicaban versionCode 20/25, compras desactivadas o anuncios completamente apagados. Esos datos pertenecían a candidatas previas o a builds locales con valores por defecto.

## Configuración real de compilación

android/app/build.gradle define valores seguros por defecto:
- Compras desactivadas si no se inyecta DREAM_CLOCK_PURCHASES_ENABLED.
- Anuncios desactivados si no se inyecta DREAM_CLOCK_ADS_ENABLED.
- Modo de anuncios de prueba activado por defecto.

El workflow .github/workflows/android-rebuild.yml de esta rama inyecta:
- PREMIUM_BACKEND_URL=https://dream-clock-premium.cesar-claudio-q.workers.dev.
- DREAM_CLOCK_ADS_ENABLED=true.
- DREAM_CLOCK_ADS_TEST_MODE=true en pushes y ejecuciones normales. Solo una ejecución manual con la opción explícita LIVE cambia a los IDs reales de anuncios.
- **Compras bloqueadas por defecto:** los pushes usan DREAM_CLOCK_PURCHASES_ENABLED=false; el precio puede consultarse, pero el botón de compra no inicia Billing.
- Para un build de License Tester, el titular debe ejecutar manualmente el workflow y elegir ENABLE_FOR_LICENSE_TEST_AFTER_WORKER_DEPLOYED. El workflow exige que el Worker responda /ready y que /play-product-check confirme producto activo y precio en Argentina antes de compilar con compras habilitadas.

La variante de prueba release conserva el sufijo .preview2; Billing la bloquea por identificador de paquete. La variante production elimina el sufijo y es la variante que genera el AAB destinado a Google Play. La habilitación de compras en ese AAB no sustituye una compra de licencia completa ni confirma que el backend activo esté correctamente alineado.

## Estado del cliente Android

- Google Play Billing 9.1.0 y producto de compra única pack_premium_dream_clock.
- La tienda consulta producto y precio localizados desde Google Play.
- El cliente envía el token de compra por HTTPS a Cloudflare y solo concede derechos cuando recibe verified=true y el ID de producto esperado.
- Restauración consulta compras activas de Google Play.
- Los derechos previamente verificados se conservan si hay una caída temporal del backend mientras Google Play aún devuelve la compra como PURCHASED.
- Una respuesta del servidor con estado VOIDED retira los derechos locales.
- Una consulta correcta de Google Play sin compra Premium activa limpia derechos locales obsoletos.

Cambios guardados en esta rama:
- Commit 8623630595805c6137c5fa2f597856b1ccecbed2: corrección de restauración, tolerancia a fallos temporales y revocación.
- Commit 41f7f31340b1c3b6d70b377d2fd6e256f39ae8d3: aserciones CI para proteger ese comportamiento.

## Estado del backend Cloudflare

- Código fuente: backend/premium-cloudflare/.
- Worker configurado: dream-clock-premium.
- D1 existente: dream-clock-premium. No crear otra base ni reemplazar la existente.
- Producto: pack_premium_dream_clock.
- El Worker comprueba paquete/producto/token con Google Play Developer API, reconoce compras pendientes sin conceder derechos, confirma compras válidas, reconoce compras anuladas y guarda el hash SHA-256 del token en D1.
- La conciliación de compras anuladas es diaria. No es instantánea.
- El cliente Android usa los cuatro derechos: mascotas, escenarios/temas, accesorios y uso de videos personales.

Mejoras guardadas:
- premium-cloudflare.yml ahora ejecuta validación, pruebas unitarias, comprobación de sintaxis y Wrangler dry-run cuando cambia el backend en esta rama.
- El despliegue manual continúa protegido: valor por defecto DO_NOT_DEPLOY y selección explícita DEPLOY_DREAM_CLOCK_PREMIUM.
- Tras el despliegue, el workflow comprueba /ready y consulta /play-product-check. La comprobación falla si falta el producto, no hay una opción de compra única activa compatible o no hay precio activo para Argentina.
- Commit de integración de estos controles: ac70654c3b69dd7574ab2f0b9a5ac711601f4d80.

**No está verificado en esta sesión:** el estado en vivo de /health, /ready y /play-product-check del Worker. La conexión de red desde el entorno de revisión no pudo resolver el host. La comprobación posterior al despliegue quedó incorporada al workflow, pero requiere ejecutarse con los secretos del titular.

## Publicidad y privacidad

- Google Mobile Ads SDK 25.5.0 (rama Legacy) y UMP 4.0.0 están integrados.
- El App ID y el ID real de banner están en el proyecto.
- Los builds normales del workflow usan el ID de banner de prueba de Google; no son anuncios comerciales ni generan ingresos.
- Solo el grupo de edad adulto (18+) puede continuar al flujo UMP y solicitar banners, después de que UMP permita solicitudes.
- Menores de 18 años, edad no indicada y grupo no definido no generan solicitudes publicitarias.
- No hay anuncios dentro de AlarmActivity ni en la pantalla de alarma.
- La fecha de nacimiento se introduce en una pantalla neutral, se calcula localmente y no se transmite a los servidores de DREAM CLOCK. Solo se conserva el grupo de edad.
- Las opciones de privacidad UMP se exponen desde la app cuando Google indica que son necesarias.
- Auditoría del AAB anterior: su manifiesto fusionado incluía `com.google.android.gms.ads.MobileAdsInitProvider`, además del permiso `AD_ID`. Para evitar que AdMob se inicialice antes de que DREAM CLOCK determine la edad y obtenga el consentimiento, la candidata ahora elimina ese proveedor mediante el manifest merger y conserva la inicialización manual dentro de `DreamClockAds`, después de que UMP habilita anuncios para un usuario adulto. El permiso `AD_ID` se mantiene para que la monetización adulta pueda funcionar; no se debe solicitar/usar el SDK en menores ni en edad desconocida.
- Cambio guardado: commit `ccec90fa30b0734cd3251c3522e43c89477c3bd3`. El workflow ahora inspecciona el manifiesto del AAB production y falla si reaparece el proveedor automático.

La política de privacidad se actualizó en `main/privacy.html` (commit `3ce2dd0b73aff549596ee332b7aa83807adb9336`) y en la copia de la rama candidata (commit `dc01e9d5ade762c08465c8a92066d5dd2b68fb17`) para detallar los datos de GMA Legacy 25.5.0 y la inicialización después del filtro de edad/UMP. El acceso externo a GitHub Pages no pudo verificarse desde este entorno por un error de resolución DNS; por tanto, el archivo fuente sí está actualizado, pero el despliegue público de la URL debe confirmarse desde un navegador normal. Las declaraciones de Seguridad de los datos deben reflejar el AAB y el tráfico real.

La migración a GMA Next-Gen no se considera un bloqueo de esta versión: Google mantiene la rama Legacy 25.x compatible actualmente, con fecha de sunset publicada para el 30 de junio de 2028. Se debe planificar la migración posterior, pero no cambiar el SDK ahora sin una compilación y pruebas específicas.

## Catálogo y medios

Los controles del workflow verifican que la candidata empaquete:
- 38 mascotas Premium.
- 8 escenarios Premium.
- 16 accesorios Premium.
- Los dos videos incluidos gratuitamente.
- Catálogo JSON y archivo de fuentes/licencias.

Los dos videos incluidos siguen siendo gratuitos. El derecho Premium de video corresponde al uso/importación de videos personales. No borrar los archivos auxiliares históricos que se documentaron como necesarios para las opciones de video gratuito.

## Política vigente revisada para el lanzamiento — 11/12/2026

- Google exige target API 36 o superior para nuevas aplicaciones y actualizaciones enviadas desde el 31/08/2026. La candidata apunta a API 36 y satisface este mínimo.
- `USE_EXACT_ALARM` es un permiso restringido. Google lo acepta cuando la función principal visible para el usuario es una alarma o temporizador, como DREAM CLOCK; Play Console exige declarar y revisar ese uso.
- `USE_FULL_SCREEN_INTENT` en Android 14+ se concede automáticamente solo a aplicaciones cuya función principal es configurar alarmas o gestionar llamadas; la elegibilidad final requiere declaración y aprobación de Google.
- Para target API 34+ se debe declarar cada tipo FGS usado. Google pide descripción de funcionalidad, impacto de aplazamiento/interrupción, caso de uso y un video demostrativo real de cómo se activa la función. Para `mediaPlayback`, el video debe mostrar al usuario iniciando la reproducción de audio/video. La grabación enviada hasta ahora en la conversación no muestra ese flujo de la app y no puede utilizarse como evidencia.
- Si la audiencia objetivo incluye menores, se aplican las políticas Families. La lista oficial actual de SDK autocertificados indica Google AdMob `play-services-ads` 19.0.0 o posterior y remite al SDK Index para confirmar la condición exacta de cada versión. DREAM CLOCK 25.5.0 es posterior a ese umbral; además, no solicita anuncios a menores de 18 años ni a usuarios de edad desconocida/no indicada. Debe confirmarse el estado de 25.5.0 en el SDK Index antes de enviar la versión comercial.

## Permisos de Android y comprobaciones Play

El manifiesto de la candidata declara:
- USE_EXACT_ALARM y SCHEDULE_EXACT_ALARM con límite de SDK para las versiones anteriores.
- USE_FULL_SCREEN_INTENT.
- POST_NOTIFICATIONS.
- FOREGROUND_SERVICE y FOREGROUND_SERVICE_MEDIA_PLAYBACK.

La función principal de la app sí es establecer alarmas y temporizadores. USE_EXACT_ALARM y USE_FULL_SCREEN_INTENT son permisos restringidos y Play Console decide la elegibilidad después de revisar las declaraciones. El servicio mediaPlayback requiere su declaración y un video real de demostración del flujo de alarma.

**Borrador de Seguridad de los datos:** `DATA-SAFETY-DRAFT-CODE29.md` fue creado para esta candidata. Identifica GMA 25.5.0, el historial de compras enviado al Worker y la cuestión pendiente de Auto Backup. Es una guía, no una declaración completada; el titular debe contrastarla con el tráfico real y las opciones del formulario.

## Pendientes que requieren acceso del titular

1. Confirmar/cargar los tres secretos de GitHub Actions: CLOUDFLARE_API_TOKEN, CLOUDFLARE_ACCOUNT_ID y GOOGLE_SERVICE_ACCOUNT_JSON. Nunca copiarlos al chat ni al repositorio.
2. Confirmar permisos mínimos de la cuenta de servicio para la app en Play Console y Google Play Developer API.
3. Ejecutar el workflow manual Cloudflare solo después de revisar secretos y configuración. Mantener Workers Free y D1 Free; detenerse si aparece un plan pago o solicitud de facturación.
4. Comprobar /ready y /play-product-check en el Worker desplegado y completar compra con License Tester.
5. Configurar y publicar los mensajes de privacidad/consentimiento UMP en AdMob para las regiones aplicables.
6. Completar en Play Console: público objetivo, declaración de anuncios, Seguridad de los datos, IARC, acceso a la app, alarmas exactas, pantalla completa y servicios en primer plano.
7. Adjuntar un video real de demostración para mediaPlayback.
8. Verificar en Play Console los testers Android y la duración de la prueba cerrada que corresponde a esta cuenta.
9. Después de que las comprobaciones pasen, producir y revisar el AAB final, solicitar acceso a producción si corresponde y esperar la revisión de Google.

## Estado de compilación y validación automática — evidencia del 11/12/2026

**Android build #582 — última candidata**, SUCCESS, run ID `48835217133`. Pasaron las 37 etapas del workflow tras eliminar el proveedor de inicio automático de AdMob. Se volvieron a generar:
- `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, artifact ID `16552027523` (AAB con paquete oficial para canal cerrado; aún no subido).
- `DREAM-CLOCK-ANDROID-REBUILD`, artifact ID `16551311974` (APK preview; no es actualización de la app oficial).
- `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`, artifact ID `16551047840` (no subir a Play).
- `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`, artifact ID `16551021933` (APK firmado de producción).

Los artefactos del run #582 se conservan hasta **25/12/2026 UTC**.

**Verificación adicional del AAB #582 realizada fuera de CI:**
- El manifiesto binario contiene el paquete `com.cesarclaudioq.dreamclock`.
- Conserva `USE_EXACT_ALARM`, `SCHEDULE_EXACT_ALARM`, `USE_FULL_SCREEN_INTENT`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, el App ID de AdMob y `AD_ID` / `ACCESS_ADSERVICES_AD_ID`.
- El proveedor `com.google.android.gms.ads.MobileAdsInitProvider` **no aparece** en el manifiesto final. La app conserva la inicialización manual de `MobileAds` después de la selección adulta y UMP.
- El certificado de firma del AAB tiene SHA-256 `20:DD:44:CA:52:16:DE:48:65:4A:11:CA:C1:A9:65:5A:79:08:3C:90:B7:F1:23:64:53:BB:0A:85:26:5C:96:06` y SHA-1 `DC:EF:94:4E:AB:78:2A:D1:31:F8:05:38:65:89:38:3C:FF:0F:1F:69`. El titular debe comparar esa huella con **Upload key certificate** en Play Console antes de subirlo; la validez de firma no demuestra por sí sola que la clave coincida con la registrada por Google.
- `jarsigner` reportó `jar verified`; su salida también advierte que el certificado es autofirmado y que hay metadatos específicos de AAB que no son visibles por streaming `JarInputStream`. La comprobación de firma propia del workflow para APKs fue exitosa.

**Android build #580**, SUCCESS, run ID `48833048867`, fue la build anterior a la protección del proveedor automático. No usar su AAB en lugar del #582.

## Última compilación con compras bloqueadas — 11/12/2026

**Android build #590:** SUCCESS, run ID `48839723206`, 39/39 pasos. El workflow se ejecutó con `DREAM_CLOCK_PURCHASES_ENABLED=false`; el paso de consulta del Worker quedó SKIPPED, como corresponde para una compilación que no habilita compras. Anuncios: unidad de prueba de Google.

Artefactos (retención hasta **25/12/2026 UTC**):
- AAB para canal cerrado: artifact ID `16553263157`, nombre `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`.
- APK Preview: artifact ID `16553353017`.
- APK producción: artifact ID `16553113185`.
- AAB Preview: artifact ID `16552683561`.

El AAB de canal cerrado se descargó y verificó directamente:
- ZIP interno válido.
- Paquete visible en manifiesto fusionado: `com.cesarclaudioq.dreamclock`.
- Permisos de alarma exacta, pantalla completa y servicio `mediaPlayback` presentes.
- App ID de AdMob y permisos de identificadores publicitarios presentes para la experiencia elegible de adultos.
- `com.google.android.gms.ads.MobileAdsInitProvider` ausente del manifiesto fusionado, por lo que GMA no se inicia automáticamente antes del control de edad.
- Firma de AAB: SHA-256 `20:DD:44:CA:52:16:DE:48:65:4A:11:CA:C1:A9:65:5A:79:08:3C:90:B7:F1:23:64:53:BB:0A:85:26:5C:96:06`; SHA-1 `DC:EF:94:4E:AB:78:2A:D1:31:F8:05:38:65:89:38:3C:FF:0F:1F:69`. Confirmar la coincidencia con **Upload key certificate** en Play Console antes de subir.

**Android build #591:** SUCCESS, run ID `48840673446`, 40/40 pasos. Incluye el control adicional de producción que abre el `BuildConfig.java` generado y verifica los tres flags:
- `DREAM_CLOCK_PURCHASES_ENABLED=false`.
- `DREAM_CLOCK_ADS_ENABLED=true`.
- `DREAM_CLOCK_ADS_TEST_MODE=true`.

Artefactos del build #591 (retención hasta **25/12/2026 UTC**):
- AAB para canal cerrado: artifact ID `16553324380`, `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`.
- APK Preview: artifact ID `16552804696`, `DREAM-CLOCK-ANDROID-REBUILD`.
- AAB Preview: artifact ID `16554351432`, `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`.
- APK producción: artifact ID `16554356369`, `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`.

El AAB del build #591 se descargó e inspeccionó directamente. Es un ZIP válido, el manifiesto fusionado contiene el paquete público, conserva los permisos exact alarm/full-screen/mediaPlayback, mantiene App ID/AD_ID para el flujo de anuncios adultos, no contiene `MobileAdsInitProvider`, y el certificado coincide con las huellas registradas arriba. SHA-256 del archivo AAB: `d2e60a69cd73760c4d0660f25a942a2f3c0a7579198e1443d346133cf97bf77c`.

La comprobación extra de BuildConfig demuestra que las compras están bloqueadas en el AAB normal de esta ejecución; el precio puede consultarse, pero no se inicia una compra. Para probar compra, primero hay que desplegar y validar Cloudflare; luego ejecutar manualmente el workflow con `ENABLE_FOR_LICENSE_TEST_AFTER_WORKER_DEPLOYED` y usar Play License Tester.

El AAB del build #591 no se subió a Google Play. La verificación externa de `/ready` y `/play-product-check` del Worker no pudo hacerse desde esta sesión; ambos endpoints siguen siendo una puerta obligatoria antes de activar compras.

El AAB #590 no se subió a Google Play. Las pruebas automáticas no reemplazan una compra con License Tester, la prueba física final ni la revisión de Google.

## Protección de producción

- No modificar `dream-clock-5.2.14-alpha-monetization-source` (versión de testers 5.2.14 / versionCode 27) ni su pista Alpha.
- La rama `dream-clock-5.2.14-release-readiness` genera candidatas 5.2.14 / versionCode 29; no confundirla con la build 27 que usan los testers.
- No cambiar el canal Alpha ni subir un nuevo AAB sin instrucción expresa.
- No seleccionar el modo LIVE de AdMob antes de publicar y probar los mensajes UMP.
- No declarar como exitosa una compra, un despliegue o una aprobación que no haya sido comprobada.

## Protección adicional contra cobros prematuros — 11/12/2026

El workflow Android ahora bloquea las compras por defecto en cada push. Una compilación con compras habilitadas solo puede generarse mediante dispatch manual y después de que el Worker activo supere /ready y /play-product-check (producto de compra única activo y precio disponible para AR). Este control evita que un AAB nuevo permita iniciar una compra mientras la implementación Cloudflare candidata no esté desplegada y verificada. La prueba de extremo a extremo con Play License Tester sigue siendo obligatoria antes de habilitar ventas reales.

## Registro de acciones del titular — 11/12/2026

El titular confirma en la conversación que las tres GitHub Actions secrets `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON` ya fueron creadas/configuradas. **No volver a solicitar que las cree ni que repita esa comprobación.** Continuar desde la etapa siguiente: validar el Worker activo y ejecutar las comprobaciones protegidas. No se guardan ni se reproducen valores secretos en este documento.

## Auditoría de ingeniería y bloqueos reales — 11/12/2026, revisión posterior a build #591

### Verificaciones de código realizadas en esta revisión

- La candidata Android usa la carpeta correcta de recursos WebView: `android/app/src/main/assets/index.html`; no confundirla con el `index.html` raíz del sitio GitHub Pages.
- El permiso de alarmas exactas **sí está contemplado**: `AlarmScheduler.scheduleNext()` comprueba `canScheduleExactAlarms()` en Android 12+ y MainActivity guía al usuario a los ajustes cuando hace falta. No hay que agregar ese permiso otra vez.
- Los dos videos gratuitos existen dentro de `android/app/src/main/assets/dream-gallery/`. `MainActivity.copyBundledGalleryImages()` los copia al almacenamiento privado y `resolveGalleryVideoPathForAlarm()` convierte los alias `asset:dreamclock-free-1.mp4` y `asset:dreamclock-free-2.mp4` en rutas de archivo válidas al guardar/editar alarmas. La galería WebView ya crea botones con manejadores de selección y vuelve a renderizar al seleccionar. **No se encontró una conversión de ruta faltante en esta revisión**; sí falta la prueba manual de tocar ambos videos y verificar reproducción en la candidata instalada en Android. No modificar esta ruta sin un fallo reproducible.
- El motor nativo de alarmas está protegido por el workflow contra cambios accidentales respecto de la base estable. Mantener esa protección.
- El build Android #591 valida compilación, manifiesto, modo de compras/publicidad, selector de audio, galería, medios, alarmas y catálogo mediante controles estáticos/compilación. No es una prueba de ejecución física ni de compra real.

### Backend: resultado real de los workflows

- Cloudflare workflow #82, run ID `48836144016`: unit tests, sintaxis y Wrangler dry-run finalizaron correctamente. El job `deploy-premium-worker` quedó `skipped`, no falló por claves ausentes.
- Motivo del bloqueo: `.github/workflows/premium-cloudflare.yml` solo despliega tras una ejecución manual (`workflow_dispatch`) desde la rama de preparación y el valor explícito `DEPLOY_DREAM_CLOCK_PREMIUM`. El flujo comprueba secretos sin imprimirlos, valida la D1 existente, aplica migraciones pendientes, despliega el Worker, carga el secreto de Google y comprueba `/ready` y `/play-product-check`.
- Las tres GitHub Actions secrets están confirmadas por el titular en esta conversación. No volver a pedir su creación o verificación. Esta revisión no dispone de una acción GitHub para enviar `workflow_dispatch` ni de acceso de red al endpoint del Worker; por eso no debe afirmarse que el Worker fue actualizado o probado en vivo.

### Siguiente secuencia, sin reiniciar configuraciones

1. Ejecutar una sola vez el workflow manual de Cloudflare desde la rama `dream-clock-5.2.14-release-readiness`, con `DEPLOY_DREAM_CLOCK_PREMIUM`. No recrear Worker ni D1 y no aceptar Workers Paid.
2. Exigir que los pasos `/ready` y `/play-product-check` terminen correctamente, incluido producto activo y precio AR.
3. Después compilar explícitamente Android para License Tester, habilitando compras solo con la opción protegida del workflow; probar compra, restauración y revocación con el tester de licencia, sin cobrar una compra comercial.
4. Mantener anuncios en TEST hasta publicar y probar UMP en AdMob; completar las declaraciones de Play y el video demostrativo de mediaPlayback antes de solicitar producción.

**Corrección de diagnóstico:** una nota anterior de esta conversación sugirió que faltaba convertir el alias `asset:` de los videos gratuitos a una ruta de archivo. La inspección directa de `MainActivity.java` confirma que `resolveGalleryVideoPathForAlarm()` ya realiza esa conversión. No tratarlo como una falla confirmada.

### Verificación de continuidad de firma entre Alpha y candidata — 11/12/2026

Se descargó y examinó el AAB de referencia `DREAM_CLOCK_5.2.14-preview_ALPHA_v27.aab` (biblioteca del titular) y el AAB candidato `app-production.aab` correspondiente a build #591. `keytool -printcert -jarfile` confirmó el mismo certificado en ambos:
- SHA-1: `DC:EF:94:4E:AB:78:2A:D1:31:F8:05:38:65:89:38:3C:FF:0F:1F:69`.
- SHA-256: `20:DD:44:CA:52:16:DE:48:65:4A:11:CA:C1:A9:65:5A:79:08:3C:90:B7:F1:23:64:53:BB:0A:85:26:5C:96:06`.
- SHA-256 del AAB candidato: `d2e60a69cd73760c4d0660f25a942a2f3c0a7579198e1443d346133cf97bf77c`.

Esto demuestra continuidad de firma entre los dos archivos examinados; no sustituye la comprobación de la huella Upload key certificate en Play Console si Google llegara a rechazar la carga.
