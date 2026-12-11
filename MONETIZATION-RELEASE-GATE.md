# DREAM CLOCK — Puerta de cierre para publicación

Última actualización: 10 de diciembre de 2026 (Argentina). Esta hoja reemplaza las instrucciones antiguas de anuncios para adolescentes y de backend Cloud Run/Firestore.

## Base única que se debe conservar

- Aplicación confirmada por el titular: DREAM CLOCK 5.2.14-preview.
- Commit de origen exacto: `5f7623813a3fabd634b4b850ab883ed49e1502ab`.
- Rama de trabajo: `dream-clock-5.2.14-working-app-monetization`.
- Identificador oficial de Google Play: `com.cesarclaudioq.dreamclock`.
- La variante `.preview2` sirve para conservar la instalación preview, pero las compras se bloquean expresamente en ese paquete distinto.
- No modificar el motor de alarmas, servicio de sonido, pantalla bloqueada, temporizador ni galería para resolver monetización.
- El workflow de Android compara los archivos centrales de alarma con el commit de origen y detiene la compilación si detecta cambios.

## Contenido Premium integrado

El catálogo está incluido dentro de `android/app/src/main/assets/premium/` y en `PREMIUM-CATALOG.json`:

- 38 mascotas ilustradas.
- 8 escenarios.
- 16 accesorios.
- 2 videos incluidos gratuitos.

Los recursos tienen documentación de origen y licencias. Las mascotas, escenarios y accesorios muestran vista previa y se desbloquean con la compra verificada. Los videos incluidos siguen siendo gratuitos; la compra permite importar videos personales que permanecen en el dispositivo.

## Compras Premium: estado comprobado

- Producto único no consumible: `pack_premium_dream_clock`.
- El servidor consultó Google Play Developer API y confirmó que el producto existe, tiene una opción de compra activa y Argentina figura entre las regiones con precio.
- Backend desplegado: Cloudflare Worker `dream-clock-premium`.
- Base existente: Cloudflare D1 `dream-clock-premium`, binding `DB`.
- Endpoint: `POST /v1/verify`.
- El Worker verifica el token contra Google Play, reconoce compras aprobadas, evita conceder compras pendientes o anuladas, guarda el hash SHA-256 del token y concilia anulaciones de forma diaria.
- Evidencia de despliegue y readiness: GitHub Actions run [48679614198](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198). `/ready` devolvió base y OAuth correctos; `/play-product-check` devolvió producto activo, una opción activa y Argentina en las regiones con precio.
- **Pendiente imprescindible:** una compra con cuenta de licencia en la instalación oficial de Google Play, confirmación `verified=true`, desbloqueo de todos los derechos y restauración. La consulta de producto por API no sustituye esta prueba real.

La variante oficial de producción se compila con `DREAM_CLOCK_PURCHASES_ENABLED=true` y URL del Worker. El paquete `.preview2` no habilita compras.

## Publicidad y privacidad: estado comprobado

- SDK integrado: Google Mobile Ads y UMP.
- App ID y banner ID comercial del titular están configurados; el banner de prueba de Google se usa en compilaciones de QA.
- Solo las personas que declaran tener 18 años o más son elegibles para anuncios. Menores de 18 años, edad desconocida y quienes no indican edad no generan solicitudes de anuncios.
- La pantalla de edad tiene cuatro opciones neutrales de igual estilo y no pide fecha de nacimiento completa.
- UMP actualiza el estado de consentimiento, muestra formularios configurados en AdMob y ahora la entrada de opciones de privacidad aparece solo cuando UMP la exige.
- El banner está en el contenedor inferior de MainActivity, se oculta al pausar y AlarmActivity no contiene anuncios.
- La compilación normal y los pushes usan el ID de anuncio de prueba. El workflow permite generar un AAB con el ID comercial solo mediante ejecución manual y selección explícita `LIVE_AFTER_ADMOB_CONSENT_CONFIRMED`, después de publicar y probar el mensaje UMP de AdMob.
- La política de privacidad `privacy.html` se alineó con el comportamiento real: anuncios solo a mayores de 18 años, procesamiento de compra mediante Cloudflare y datos de compra almacenados.

**Pendiente imprescindible del titular:** publicar y probar en AdMob el mensaje de consentimiento aplicable al EEE/Reino Unido, revisar opciones de privacidad y confirmar que la cuenta publicitaria está habilitada para servir anuncios. No generar un AAB comercial ni usar anuncios reales antes de esa confirmación.

## Pruebas de cierre necesarias

1. Agregar la cuenta del titular como tester de licencia de Google Play, además de estar en la lista del canal de prueba.
2. Subir el AAB oficial de esta rama al canal interno y aceptar la invitación en el teléfono con la misma cuenta.
3. Confirmar que Billing devuelve el precio localizado del producto.
4. Completar compra con instrumento de prueba de licencia, verificarla en el Worker y comprobar desbloqueo de mascotas, escenarios, accesorios y videos personales.
5. Probar restauración después de cerrar/reabrir la app y, si es posible, reinstalar.
6. Probar cancelación y compra pendiente sin conceder el contenido.
7. Probar UMP, opciones de privacidad y banner de prueba con un usuario adulto; confirmar cero solicitudes para menores/edad desconocida.
8. Comprobar en dispositivo la alarma con pantalla bloqueada, sonido, música, los dos videos gratuitos y la galería. CI no puede sustituir esta prueba física.

## Acciones de Play Console que requieren al titular

- Confirmar el público objetivo real (niños, adolescentes y adultos, si así se distribuye), anuncios, IARC y Seguridad de los datos con base en el AAB final y los SDK incluidos.
- Revisar las declaraciones de alarmas exactas y USE_FULL_SCREEN_INTENT que Google presente.
- Confirmar el acceso a producción y los requisitos de prueba cerrada que muestre esa cuenta.
- Subir el AAB y enviar la versión a revisión. La aprobación pública depende de Google y no puede garantizarse desde el repositorio.

## Regla de publicación

No declarar la app lista para público hasta superar las pruebas de compra, restauración, UMP, anuncios, permisos y alarmas en dispositivo. Mantener el plan Cloudflare Workers Free y D1 Free; no contratar Cloud Run, no crear otra base y no compartir secretos en el chat.
