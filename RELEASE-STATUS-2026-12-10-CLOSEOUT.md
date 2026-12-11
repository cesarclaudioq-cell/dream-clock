# DREAM CLOCK — Estado consolidado de cierre

Última actualización: 10 de diciembre de 2026, Argentina.

## Fuente única de trabajo

- Aplicación base confirmada por el titular: DREAM CLOCK 5.2.14-preview.
- Commit base: `5f7623813a3fabd634b4b850ab883ed49e1502ab`.
- Rama de monetización: `dream-clock-5.2.14-working-app-monetization`.
- Versión de la próxima candidata: 5.2.14, versionCode 23.
- Paquete Play oficial: `com.cesarclaudioq.dreamclock`.
- Paquete Preview paralelo: `com.cesarclaudioq.dreamclock.preview2`; Billing está bloqueado en este paquete para impedir ventas desde una instalación no distribuida por Play.

No reiniciar el proyecto ni reconstruir alarmas. El workflow CI verifica que los archivos nativos centrales del motor de alarma/temporizador sigan idénticos al commit de origen.

## Contenido Premium incluido

- 38 mascotas.
- 8 escenarios.
- 16 accesorios.
- 2 videos incluidos gratuitos.
- Los videos personales se guardan en el dispositivo; no se envían al servidor Premium.

Catálogo y licencias: `android/app/src/main/assets/premium/PREMIUM-CATALOG.json` y `SOURCES-AND-LICENSES.md`.

## Compras

- Producto: `pack_premium_dream_clock`, compra única no consumible.
- Estado en Play Console consultado por backend: producto existe, una opción de compra activa, región AR incluida en las regiones con precio.
- Billing integrado con Play Billing 9.1.0.
- La variante oficial se compila con compras habilitadas y endpoint HTTPS del Worker. La variante Preview2 tiene las compras bloqueadas por su applicationId distinto.
- El backend no concede contenido por un callback local: consulta el token con Google Play Developer API, espera PURCHASED, hace acknowledgement después de validar, registra hash SHA-256 y datos de transacción en D1, y rechaza compras pendientes o anuladas.
- Worker desplegado: `dream-clock-premium`.
- Base D1 existente: `dream-clock-premium`.
- Readiness, OAuth de cuenta de servicio y consulta del producto aprobados en GitHub Actions run [48679614198](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198).
- **Pendiente:** instalar desde el canal Google Play con cuenta añadida a License testing, consultar precio en Billing, realizar compra de prueba, confirmar respuesta `verified=true`, desbloqueo de los cuatro derechos y restauración.

No crear otro Worker, D1, producto o arquitectura. Mantener Cloudflare Workers Free y D1 Free.

## Anuncios y privacidad

- Google Mobile Ads SDK 25.5.0 y UMP 4.0.0 integrados.
- App ID y ad unit IDs del titular presentes; Google test banner ID separado.
- Solo un usuario que declara tener 18 años o más es elegible para anuncios. No se envían solicitudes para menores de 18, edad desconocida o no indicada.
- La pantalla de edad ahora ofrece cuatro opciones de igual tamaño y estilo; la opción «Prefiero no indicarlo» no se resalta ni ofrece un incentivo distinto.
- UMP actualiza consentimiento, muestra formularios configurados y el botón de opciones de privacidad solo aparece cuando UMP devuelve REQUIRED.
- El banner se coloca en el contenedor inferior de MainActivity; se oculta al pausar. AlarmActivity no contiene anuncios.
- Pushes y ejecución manual normal utilizan IDs de prueba. Solo el workflow dispatch con opción `LIVE_AFTER_ADMOB_CONSENT_CONFIRMED` compila con el ad unit comercial.
- La política `privacy.html` ahora describe anuncios solo a adultos, verificación de compras en Cloudflare y datos de transacción guardados como hash más metadatos.

**Pendiente del titular:** publicar y comprobar el mensaje de consentimiento/Privacy & messaging de AdMob para las regiones aplicables, incluido EEE/Reino Unido; verificar las opciones de privacidad en dispositivo; confirmar que la cuenta puede servir anuncios. No ejecutar modo LIVE antes de esta verificación.

## Compilación

- VersionCode 22 había superado CI en run [48693430315](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48693430315), incluidas firma, identidad del paquete oficial, Billing, AdMob, recursos Premium, audio, galería y videos.
- La candidata versionCode 23 incorpora diagnóstico de Billing para la variante Preview, UMP privacy-options condicional, política corregida, edad neutral y guard de alarmas.
- Run versionCode 23: consultar GitHub Actions en [esta rama](https://github.com/cesarclaudioq-cell/dream-clock/tree/dream-clock-5.2.14-working-app-monetization). No considerar listo hasta que el run más reciente quede SUCCESS y genere el AAB `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`.

## Bloqueos externos antes de producción

1. Publicar e instalar versionCode 23 desde Google Play internal testing. No instalar el APK Preview para pruebas Billing.
2. Añadir la misma cuenta Google como License tester (distinto de la lista de testers del canal).
3. Completar prueba de precio, compra con método de prueba, validación de backend, desbloqueo y restauración.
4. Publicar y probar mensajes UMP en AdMob; luego construir modo LIVE con el workflow manual.
5. Probar en dispositivo: alarma con pantalla bloqueada, sonidos, música del teléfono, video gratuito, galería, anuncios solo adulto y ninguna solicitud para menores/edad desconocida.
6. Completar Play Console: Target audience and content, Contains ads, Data safety, IARC, política de privacidad, permisos de alarmas exactas y pantalla completa si aparecen, acceso a producción y cualquier prueba cerrada requerida por la cuenta.
7. Subir el AAB final y enviar a revisión. La disponibilidad pública final depende de la revisión de Google.

## Regla

No declarar DREAM CLOCK lista para público hasta que la compra de licencia, UMP/AdMob y las pruebas físicas de alarma se hayan completado. No modificar el motor de alarmas para resolver monetización.
