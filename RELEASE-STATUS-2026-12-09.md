# DREAM CLOCK — Estado técnico de cierre al 9 de diciembre de 2026

## Resumen ejecutivo

La versión 5.2.14 es la candidata para público. La 5.2.13 estable y su canal de testers deben permanecer intactos. El catálogo Premium ya está incorporado en la candidata; el backend elegido es Cloudflare Workers + D1. Las compras y los anuncios continúan deliberadamente desactivados.

Este documento es el estado más reciente y prevalece sobre documentos anteriores que describen Cloud Run/Firestore como arquitectura elegida.

## Ramas y protección

- Estable de testers: `dream-clock-5.2.13-final-icon` — no tocar.
- Rama base de preparación: `dream-clock-release-prep-no-ads`.
- Rama técnica `dream-clock-5.2.14-cloudflare-integration`: su PR #3 se integró el 9/12/2026 en `dream-clock-release-prep-no-ads` (merge commit `5d460f8b55a035812f79b308c427489a4b851e1c`). La candidata oficial ahora contiene el backend Cloudflare.
- `main`: solo se actualizó el workflow de despliegue Cloudflare para exigir una confirmación manual explícita; no se cambió la aplicación web ni el contenido servido por Pages.

## Trabajo confirmado en el repositorio

### Aplicación y catálogo

- Candidata Android: 5.2.14 / versionCode 20 / targetSdk 36.
- Catálogo incorporado: 16 mascotas, 8 escenarios y 8 accesorios.
- Catálogo JSON y documentación de fuentes/licencias incluidos.
- Los dos videos incluidos siguen gratuitos.
- Se agregaron comprobaciones para verificar que el APK y el AAB contienen todos los recursos Premium y los dos videos gratuitos.
- Se conserva el selector nativo de música, imágenes y videos, las alarmas, el formato 24 horas, el temporizador, cronómetro y posponer.

### Backend Premium

- Integrado el código Cloudflare Workers + D1 en `backend/premium-cloudflare/`.
- Worker: `dream-clock-premium`.
- Base D1 existente configurada en `wrangler.toml`; el workflow no crea ni reemplaza bases.
- Verificación contra Google Play Developer API.
- El token de compra se almacena como hash SHA-256, no en claro.
- Reconciliación diaria de compras anuladas. No es instantánea y puede tardar aproximadamente 24 horas.
- Pruebas unitarias, sintaxis y Wrangler dry-run aprobados en [GitHub Actions run 48386618467](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48386618467) y nuevamente en la rama candidata integrada, [run 48388119533](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48388119533) — run #50, SUCCESS.
- El job de despliegue se omitió intencionalmente: requiere secretos del titular y selección manual de `DEPLOY_DREAM_CLOCK_PREMIUM`.

### Protecciones de despliegue

- El workflow de la rama candidata solo valida automáticamente; no despliega por push.
- El workflow de entrada en `main` solo se ejecuta por `workflow_dispatch` y ahora hace checkout de `dream-clock-release-prep-no-ads`, la candidata ya integrada.
- Su opción predeterminada es `DO_NOT_DEPLOY`.
- El despliegue requiere la confirmación manual `DEPLOY_DREAM_CLOCK_PREMIUM`.
- Se verifica que la configuración apunte al Worker y la D1 existentes; no se crea una base nueva.
- La app Android mantiene las compras desactivadas y la URL del backend vacía hasta superar las pruebas reales.

## Compilación Android de la candidata

La compilación Android de la rama técnica terminó con éxito en [GitHub Actions run 48386687936](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48386687936), build #475, sobre el commit `4db0bce558d064d82d8875040e5949fb8baa37f0`. Pasaron firma, identidad de paquete, API objetivo, Billing, AdMob/UMP, audio, galerías, videos, alarmas, snooze y empaquetado de recursos Premium.

Artefactos disponibles hasta el 23/12/2026 en el run #475:
- `DREAM-CLOCK-ANDROID-REBUILD` (APK preview): artifact ID `16326754269`.
- `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`: artifact ID `16326734426`.
- `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA` (AAB producción): artifact ID `16325739385`.
- `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`: artifact ID `16325679528`.

El workflow comprobó que las 16 mascotas, 8 escenarios, 8 accesorios y los dos videos gratuitos están dentro del APK y del AAB de producción. Ningún AAB se subió a Play Console.

## Bloqueos que requieren al titular

1. Cargar en GitHub Actions los secretos `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON`. Nunca pegarlos en el chat ni guardarlos en archivos del repositorio.
2. Confirmar que la cuenta de servicio tiene permisos mínimos para consultar compras de DREAM CLOCK en Play Console.
3. Revisar los secretos y ejecutar el workflow manual de Cloudflare. Mantener Workers Free y D1 Free; detenerse si Cloudflare pide aceptar un plan pago o agregar un método de pago.
4. Confirmar `/health` y `/ready` y realizar una compra de licencia real. `/ready` no valida por sí solo los permisos de compra de Play Console.
5. Ejecutar las pruebas de compra aprobada, cancelación, pendiente, restauración y reembolso/anulación.
6. Publicar los mensajes europeos/UMP en AdMob y revisar la audiencia mixta, Families y las declaraciones requeridas.
7. Completar Seguridad de los datos, público objetivo, anuncios, IARC y permisos especiales en Play Console.
8. Confirmar en Play Console los testers Android y el período de prueba de 14 días, si aplica a la cuenta.
9. Verificar el perfil de pagos/comerciante cuando Google termine su revisión.

## Controles que no deben abrirse todavía

- `PURCHASES_ENABLED=false`.
- `PREMIUM_BACKEND_URL=""`.
- `ADS_ENABLED_BY_OWNER=false`.
- No subir el AAB a Play Console.
- No actualizar la 5.2.13 ni los testers.
- No publicar sin aprobación de Google y autorización expresa del titular.

## Conclusión

El trabajo que puede hacerse solo con el repositorio quedó avanzado: catálogo integrado, backend candidato incorporado, workflows protegidos y verificaciones reforzadas. La activación real de cobros y anuncios no se puede completar sin los secretos, permisos y pruebas dentro de las cuentas del titular. No se debe simular esa parte ni habilitarla antes de verificarla.
