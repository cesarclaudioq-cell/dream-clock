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

## Addendum de avance — 11 de diciembre de 2026

### Permisos y compilación

- Se preparó la variante de permisos de alarma exacta en esta rama candidata, sin tocar `dream-clock-5.2.13-final-icon` ni actualizar a los testers:
  - `SCHEDULE_EXACT_ALARM` con `maxSdkVersion=32` para Android 12 y anteriores.
  - `USE_EXACT_ALARM` para Android 13 y posteriores, por ser DREAM CLOCK una app cuya función principal es alarma/temporizador. Es un permiso restringido y requiere declaración/revisión de Google Play.
- Se conservan `USE_FULL_SCREEN_INTENT`, `POST_NOTIFICATIONS` y el servicio de audio en primer plano `mediaPlayback`.
- Se añadió una verificación a CI de estos permisos y del tipo de servicio.
- GitHub Actions run [48822271129](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48822271129), run #576, finalizó **SUCCESS**. Pasaron las verificaciones del motor de alarma, permisos, paquete oficial, Billing, AdMob/UMP, audio, galería, video, catálogo Premium y AAB de producción.
- Artefacto AAB de Play de esta candidata: `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, artifact ID `16542332476`. APK Preview y AAB Preview son artefactos de prueba, no reemplazan el AAB oficial.
- La candidata sigue siendo versión 5.2.14 / versionCode 23 / target API 36. El AAB todavía no se subió ni se envió a revisión en Play Console.

### Backend y documentos

- Cloudflare Worker `dream-clock-premium` y D1 `dream-clock-premium` quedaron desplegados en la ejecución [48679614198](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198). El código del Worker de esta rama coincide por SHA con el código de la rama desde la que se desplegó.
- La consulta de producto confirmó `pack_premium_dream_clock` y la opción regional activa de Argentina ($5.000 ARS). Esto no demuestra que una compra real/de prueba haya completado la verificación.
- Se incorporó `PLAY-CONSOLE-DECLARATIONS-ES.md` con respuestas preparadas para alarmas exactas, pantalla completa, servicio mediaPlayback, público objetivo, anuncios y Seguridad de los datos.
- Se actualizó `privacy.html` en esta rama candidata para describir los permisos de alarma, el servicio de audio y el posible respaldo administrado por Android. La copia del archivo en esta rama todavía no publica por sí sola la política de GitHub Pages.
- Se actualizó `backend/premium-cloudflare/README.md` para reflejar el despliegue real y distinguirlo de la compra de licencia aún pendiente.

### Pendientes del titular antes de producción

1. En Play Console, enviar las declaraciones de `USE_EXACT_ALARM` (función alarm/timer), `USE_FULL_SCREEN_INTENT` (setting an alarm) y el servicio en primer plano `mediaPlayback`. Google puede pedir una grabación real de la app mostrando cómo el usuario programa, recibe y apaga una alarma.
2. Completar público objetivo/Families, «Contiene anuncios» (Sí), Seguridad de los datos e IARC para la versión comercial concreta.
3. Publicar y comprobar mensajes UMP/Privacy & messaging de AdMob para el EEE/Reino Unido y demás regiones aplicables. Los builds normales siguen usando el identificador de prueba; no publicar ese build como monetización comercial.
4. Instalar el AAB desde Google Play con una cuenta añadida como License tester y completar compra aprobada, respuesta del Worker, desbloqueo de los cuatro grupos Premium y restauración. Para la primera prueba, usar el instrumento de test de Google para que no se cobre dinero real.
5. Probar en un Android físico notificaciones, pantalla completa, alarma bloqueada/desbloqueada, audio, música, videos, galería, posponer y reinicio. CI no sustituye estas pruebas.
6. Publicar la política de privacidad candidata en la URL pública solo después de revisar su contenido y confirmar que coincide con el AAB que se enviará.

**Regla vigente:** la candidata está compilada y el backend está desplegado, pero DREAM CLOCK no está lista para publicación pública hasta completar las declaraciones de la cuenta, la prueba real de compra con License tester, UMP/AdMob y las pruebas físicas.
