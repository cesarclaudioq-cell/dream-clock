# DREAM CLOCK — Estado técnico actualizado al 11 de diciembre de 2026

## Identidad de la candidata

- Versión candidata: **5.2.14**.
- versionCode: **29**.
- targetSdk: **36**.
- Paquete público: com.cesarclaudioq.dreamclock.
- Rama aislada de preparación: dream-clock-5.2.14-release-readiness.
- La rama estable 5.2.13 y la pista de testers no se modifican.
- No subir AAB, no modificar Alpha y no publicar automáticamente.

Este documento sustituye como referencia operativa a descripciones anteriores de la 5.2.14 que indicaban versionCode 20/25, compras desactivadas o anuncios completamente apagados. Esos datos pertenecían a candidatas previas o a builds locales con valores por defecto.

## Configuración real de compilación

android/app/build.gradle define valores seguros por defecto:
- Compras desactivadas si no se inyecta DREAM_CLOCK_PURCHASES_ENABLED.
- Anuncios desactivados si no se inyecta DREAM_CLOCK_ADS_ENABLED.
- Modo de anuncios de prueba activado por defecto.

El workflow .github/workflows/android-rebuild.yml de esta rama inyecta:
- PREMIUM_BACKEND_URL=https://dream-clock-premium.cesar-claudio-q.workers.dev.
- DREAM_CLOCK_PURCHASES_ENABLED=true para compilar la variante pública.
- DREAM_CLOCK_ADS_ENABLED=true.
- DREAM_CLOCK_ADS_TEST_MODE=true en pushes y ejecuciones normales. Solo una ejecución manual con la opción explícita LIVE cambia a los IDs reales de anuncios.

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

La política de privacidad del repositorio describe el uso local de la fecha de nacimiento, Billing, Cloudflare, AdMob y UMP. Todavía hay que confirmar que GitHub Pages esté sirviendo exactamente el archivo actualizado y que las declaraciones de Seguridad de los datos reflejen el AAB y el tráfico real.

La migración a GMA Next-Gen no se considera un bloqueo de esta versión: Google mantiene la rama Legacy 25.x compatible actualmente, con fecha de sunset publicada para el 30 de junio de 2028. Se debe planificar la migración posterior, pero no cambiar el SDK ahora sin una compilación y pruebas específicas.

## Catálogo y medios

Los controles del workflow verifican que la candidata empaquete:
- 38 mascotas Premium.
- 8 escenarios Premium.
- 16 accesorios Premium.
- Los dos videos incluidos gratuitamente.
- Catálogo JSON y archivo de fuentes/licencias.

Los dos videos incluidos siguen siendo gratuitos. El derecho Premium de video corresponde al uso/importación de videos personales. No borrar los archivos auxiliares históricos que se documentaron como necesarios para las opciones de video gratuito.

## Permisos de Android y comprobaciones Play

El manifiesto de la candidata declara:
- USE_EXACT_ALARM y SCHEDULE_EXACT_ALARM con límite de SDK para las versiones anteriores.
- USE_FULL_SCREEN_INTENT.
- POST_NOTIFICATIONS.
- FOREGROUND_SERVICE y FOREGROUND_SERVICE_MEDIA_PLAYBACK.

La función principal de la app sí es establecer alarmas y temporizadores. USE_EXACT_ALARM y USE_FULL_SCREEN_INTENT son permisos restringidos y Play Console decide la elegibilidad después de revisar las declaraciones. El servicio mediaPlayback requiere su declaración y un video real de demostración del flujo de alarma.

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

**Android build #580:** SUCCESS, GitHub Actions run ID `48833048867`. La compilación se ejecutó después de la corrección de Billing y de las nuevas aserciones CI. Pasaron todos los pasos del workflow:
- Firma de APK preview y validación de paquete preview.
- AAB preview y verificación.
- APK y AAB de producción generados y verificados con paquete `com.cesarclaudioq.dreamclock`, versionCode 29 y versionName 5.2.14.
- Verificaciones Billing, AdMob/UMP, política y opciones de privacidad.
- Selector nativo de audio, siete MP3, galería de imágenes, videos gratuitos/propios, reproducción en alarma bloqueada.
- Selector 24 horas, alarmas múltiples, menú compacto, countdown, snooze.
- Catálogo incluido: 38 mascotas, 8 escenarios, 16 accesorios y los dos MP4 gratuitos.
- Protección CI del motor nativo de alarmas completada.

Artefactos del run #580 (retención hasta **25/12/2026 UTC**):
- `DREAM-CLOCK-ANDROID-REBUILD`, artifact ID `16550446234` (APK de paquete preview; no es actualización de la app oficial).
- `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`, artifact ID `16547597944` (no subir a Play).
- `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, artifact ID `16548772524` (AAB de paquete público para el canal cerrado; no ha sido subido).
- `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`, artifact ID `16549222137` (APK firmado de producción; no instalar como actualización sin comprobar firma e identidad).

**Cloudflare Worker validation #81:** SUCCESS, run ID `48834423592`. Pasaron:
- pruebas unitarias del Worker;
- `node --check` de sintaxis;
- validación de bundle mediante Wrangler `--dry-run).

El job `deploy-premium-worker` quedó **SKIPPED** intencionalmente. Por tanto, esta ejecución no desplegó código, no migró D1, no verificó credenciales reales, no comprobó permisos efectivos de Google Play y no hizo una compra.

El certificado de firma del AAB de producción del run #580 se extrajo y verificó localmente:
- SHA-256: `20:DD:44:CA:52:16:DE:48:65:4A:11:CA:C1:A9:65:5A:79:08:3C:90:B7:F1:23:64:53:BB:0A:85:26:5C:96:06`.
- SHA-1: `DC:EF:94:4E:AB:78:2A:D1:31:F8:05:38:65:89:38:3C:FF:0F:1F:69`.
- Emisor/titular del certificado: DREAM CLOCK, Buenos Aires, AR.
- El AAB está firmado con RSA 3072 / SHA384withRSA y `jarsigner` confirmó su integridad.

**Control del titular antes de subir:** comparar esta huella con el apartado **Upload key certificate** de Play Console (no con App signing key certificate). La firma criptográfica válida no demuestra por sí sola que la clave coincida con la registrada en la cuenta. Si no coincide, detener la carga y resolver primero la clave de subida.

Los builds son compilaciones y verificaciones automatizadas; no sustituyen una prueba real en dispositivo, consentimiento UMP por región, compra con License Tester ni revisión de Google Play. Ningún AAB se ha subido a Play Console.

## Protección de producción

- No modificar dream-clock-5.2.13-final-icon ni la versión de los testers.
- No cambiar el canal Alpha ni subir un nuevo AAB sin instrucción expresa.
- No seleccionar el modo LIVE de AdMob antes de publicar y probar los mensajes UMP.
- No declarar como exitosa una compra, un despliegue o una aprobación que no haya sido comprobada.
