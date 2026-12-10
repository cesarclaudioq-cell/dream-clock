# DREAM CLOCK — Estado técnico de cierre al 9 de diciembre de 2026

## Resumen

La versión 5.2.14 es la candidata para público. La rama estable 5.2.13 de testers permanece intacta. El catálogo Premium está integrado. El backend Cloudflare Workers + D1 se desplegó correctamente el 9/12/2026 (hora de Argentina). Las compras y los anuncios siguen deshabilitados mientras faltan las pruebas reales y las declaraciones finales de Play Console.

## Ramas y protección

- Estable de testers: `dream-clock-5.2.13-final-icon` — SHA verificado sin cambios: `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Candidata técnica: `dream-clock-release-prep-no-ads`.
- PR #3 integró el backend Cloudflare en la candidata 5.2.14.
- El Worker antiguo de prueba `withered-haze-a1ee` no se reemplazó ni eliminó.
- No se actualizaron testers ni se subió un AAB a Play Console.

## Trabajo terminado

### Aplicación y catálogo

- Versión candidata: 5.2.14, versionCode 20, targetSdk 36.
- 16 mascotas, 8 escenarios y 8 accesorios Premium presentes en el repositorio.
- Los dos videos incluidos siguen siendo gratuitos.
- Los videos personales adicionales siguen bloqueados detrás de Premium.
- Se conservan alarmas, música, galería, video de alarma, formato 24 horas, temporizador, cronómetro y posponer.
- Se mantiene la publicidad apagada mediante `ADS_ENABLED_BY_OWNER=false`.

### Backend Cloudflare Premium

- Worker creado y desplegado: `dream-clock-premium`.
- URL: https://dream-clock-premium.cesar-claudio-q.workers.dev
- D1 existente `dream-clock-premium`, binding `DB`; migración aplicada correctamente.
- El secreto `GOOGLE_SERVICE_ACCOUNT_JSON` se instaló en el Worker desde GitHub Actions.
- Despliegue real: [GitHub Actions #53](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48442306627), resultado SUCCESS.
- `/health` y `/ready` originales respondieron correctamente: tabla D1 y OAuth de Google verificados.
- Se reforzó `/ready` para consultar en modo solo lectura el catálogo de One-Time Products de Google Play, identificar `pack_premium_dream_clock` y contar opciones de compra activas y disponibles. Esta comprobación ampliada está validada en CI, pero todavía requiere el siguiente despliegue manual para ejecutarse en Cloudflare.
- Las pruebas unitarias, sintaxis y Wrangler dry-run pasaron en [run #59](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48447497162), SUCCESS.

### Credenciales y permisos

- Los tres GitHub Actions Secrets están creados: `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON`. Sus valores no están en el repositorio ni en el chat.
- La cuenta `dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com` está activa.
- En Play Console se guardaron los permisos de DREAM CLOCK: ver información de la aplicación, ver datos financieros y gestionar pedidos/suscripciones; el permiso de administrador permanece desactivado.
- La consulta real a Google Play Developer API debe confirmarse con la nueva comprobación de `/ready`.

### Android 5.2.14

- `DreamClockBilling.java` apunta al Worker HTTPS anterior.
- `PURCHASES_ENABLED=false` permanece intacto: no se pueden iniciar compras nuevas.
- El cliente solo concede Premium tras recibir `verified=true` y el product ID esperado.
- Build #487 terminó SUCCESS en [GitHub Actions #487](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48447152612). Pasaron firma, identidad del paquete, targetSdk 36, Billing, AdMob/UMP bloqueado, audio, galerías, videos, alarmas, snooze, catálogo Premium y empaquetado de los dos videos gratuitos. Ningún AAB se subió a Play Console.
- Artefactos de GitHub Actions #487, disponibles hasta el 24/12/2026:
  - APK vista previa: `DREAM-CLOCK-ANDROID-REBUILD`, artifact ID `16354692418`.
  - AAB vista previa (no publicar): `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`, artifact ID `16353953459`.
  - AAB producción / Play: `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, artifact ID `16354267902`.
  - APK producción: `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`, artifact ID `16355750556`.
- No subir el AAB ni activar cobros hasta completar la prueba con una cuenta de licencia.

### Privacidad

- La política pública `privacy.html` de GitHub Pages se actualizó en `main` el 9/12/2026 para describir Google Play Billing, el backend Cloudflare, el hash del token de compra, el order ID y la compuerta actual de anuncios/compras.
- La misma actualización está en la rama candidata.
- La declaración de Seguridad de los datos de Play Console debe coincidir con la versión que finalmente se publique.

## Pendientes reales

1. Ejecutar una nueva vez el workflow manual **DREAM CLOCK Premium Cloudflare Safe Deploy**, rama `main`, opción `DEPLOY_DREAM_CLOCK_PREMIUM`, para desplegar la comprobación ampliada de `/ready`. El workflow sigue protegido y requiere confirmación expresa.
2. Revisar el resultado de `/ready`: permiso API, producto `pack_premium_dream_clock` encontrado y al menos una opción de compra activa/disponible.
3. Si el producto no aparece o no tiene opciones activas, revisar el producto de compra única, su opción de compra activa y disponibilidad regional en Play Console; no modificar precios sin autorización. Google define `ACTIVE` como disponible al usuario y `AVAILABLE` como disponible en la región. [Documentación oficial de One-Time Products](https://developers.google.com/android-publisher/api-ref/rest/v3/monetization.onetimeproducts).
4. Build #487 y verificación de los cuatro artefactos: completados. Descargar desde la ejecución #487 cuando el titular lo necesite; no subir el AAB todavía.
5. Realizar una compra de licencia real en una versión cargada en un canal de prueba y validar compra aprobada, cancelada, pendiente, restauración, reembolso/anulación.
6. Revisar UMP/consentimiento europeo en AdMob, Families y audiencia mixta antes de habilitar publicidad.
7. Completar Seguridad de los datos, público objetivo, IARC, permisos y demás declaraciones de Play Console.
8. Confirmar el estado de los 12 testers y los 14 días si ese requisito aplica a la cuenta.
9. Confirmar el perfil de pagos/comerciante cuando Google termine su revisión.

## Controles obligatorios

- Mantener `PURCHASES_ENABLED=false` hasta terminar la prueba de licencia.
- Mantener `ADS_ENABLED_BY_OWNER=false` hasta finalizar consentimiento y revisión de políticas.
- No modificar `dream-clock-5.2.13-final-icon` ni el canal de testers. La rama estable conserva el SHA `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- No subir el AAB ni publicar sin las pruebas, las declaraciones y autorización final del titular.
- Mantener Cloudflare Workers Free y D1 Free; no agregar una forma de pago ni aceptar upgrade pago.

## Conclusión

El catálogo y el backend base ya están preparados; los secretos y permisos están configurados y el Worker ya está desplegado. La etapa restante es desplegar la comprobación ampliada de Google Play, validar el catálogo/una opción activa, efectuar la compra de licencia de prueba y terminar las declaraciones externas. No simular esos resultados ni activar las compras antes de superarlos.
