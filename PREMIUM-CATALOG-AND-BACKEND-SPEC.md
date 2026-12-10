# DREAM CLOCK — Catálogo Premium y verificación de compras

Rama técnica: `dream-clock-5.2.14-cloudflare-integration`  
Candidata de producto: DREAM CLOCK 5.2.14 / versionCode 20.  
Versión estable protegida: 5.2.13 / versionCode 19.

Este documento reemplaza la arquitectura anterior basada en Cloud Run/Firestore. La alternativa seleccionada para la candidata es **Cloudflare Workers + D1**. No desplegar dos backends ni crear otra base de datos.

## Reglas comerciales

- Descarga gratuita.
- Alarmas, reloj, música y los dos videos incluidos siguen siendo gratuitos.
- Compra única no consumible: `pack_premium_dream_clock`; no suscripción.
- Mascotas, escenarios, accesorios y videos personales se desbloquean solo después de verificar una compra con Google Play.
- No habilitar ventas mientras `PURCHASES_ENABLED=false` o `PREMIUM_BACKEND_URL` esté vacío.
- No activar anuncios ni modificar la versión de testers como parte de esta integración.

## Producto de Google Play registrado en el proyecto

| ID | Nombre | Derechos previstos |
|---|---|---|
| `pack_premium_dream_clock` | Pack Premium DREAM CLOCK | Mascotas, escenarios, accesorios y videos personales |

La documentación anterior registra que el titular creó y activó el producto como compra única, con precio base de Argentina $5.000 ARS y precios localizados en los países seleccionados. Antes de una prueba real se debe confirmar en Play Console que el producto continúa activo y disponible para las cuentas de licencia.

Los dos videos incluidos no se mueven detrás de un pago. Los archivos auxiliares que mantienen sus botones operativos se conservan.

## Catálogo incorporado en 5.2.14

- 38 mascotas.
- 8 escenarios.
- 8 accesorios.
- 2 videos incluidos gratuitos.

Los recursos se encuentran en `android/app/src/main/assets/premium/`, con catálogo JSON y documentación de origen/licencias. La CI ahora comprueba que los archivos visuales y los dos videos gratuitos estén empaquetados dentro del APK de prueba y del AAB de producción.

## Arquitectura seleccionada

### Cloudflare Workers + D1

- Worker: `dream-clock-premium`.
- Base D1 configurada: `dream-clock-premium`.
- Binding: `DB`.
- ID de D1 existente registrado en `backend/premium-cloudflare/wrangler.toml`.
- Producto permitido: únicamente `pack_premium_dream_clock`.
- Paquete permitido: `com.cesarclaudioq.dreamclock`.
- Endpoint de compra: `POST /v1/verify`.
- Diagnóstico: `GET /health` y `GET /ready`.
- Verificación oficial: Google Play Developer API `purchases.productsv2.getproductpurchasev2`.
- Persistencia: SHA-256 del token de compra en D1; el token en claro no se guarda en la base ni en logs.
- Reembolsos/anulaciones: reconciliación diaria con Voided Purchases API. No es instantánea; la actualización puede tardar aproximadamente 24 horas.

El Worker no usa Cloud Run, Firestore, Cloud Scheduler ni Pub/Sub. No crear bases nuevas. El workflow consulta el historial de migraciones de D1 y aplica únicamente las pendientes; nunca crea ni reemplaza la base. Mantener Cloudflare Workers Free y D1 Free; no aceptar una actualización paga ni agregar un método de pago como parte de esta tarea.

### Despliegue

El workflow `.github/workflows/premium-cloudflare.yml` de la rama `main` funciona como entrada manual segura. Primero valida el Worker de la rama candidata. El trabajo de despliegue solo corre si se selecciona explícitamente `DEPLOY_DREAM_CLOCK_PREMIUM`; el valor predeterminado es `DO_NOT_DEPLOY`.

Se requieren tres secretos de repositorio, que el titular debe cargar desde GitHub Settings → Secrets and variables → Actions:

1. `CLOUDFLARE_API_TOKEN`: token limitado a los permisos necesarios de Workers y D1.
2. `CLOUDFLARE_ACCOUNT_ID`: identificador de la cuenta Cloudflare.
3. `GOOGLE_SERVICE_ACCOUNT_JSON`: JSON de la cuenta `dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com`.

No compartir esos valores por chat, no guardarlos en el repositorio ni incluirlos en el APK. La cuenta de servicio debe tener permisos mínimos para consultar compras de DREAM CLOCK en Play Console.

**Estado comprobado el 9/12/2026:** las pruebas del Worker y el dry-run de Wrangler pasaron en GitHub Actions run `48386618467`. El job de despliegue se omitió porque requiere secretos y confirmación del titular. La existencia y permisos remotos de D1/Google Play todavía no están comprobados desde este entorno.

## Integración Android

`DreamClockBilling.java` mantiene:

- `PURCHASES_ENABLED=false`.
- `PREMIUM_BACKEND_URL=""`.

El cliente comprueba que el servidor responda `verified=true` y el ID de producto esperado antes de conceder los derechos locales. El Worker devuelve el ID de producto y la confirmación. Los identificadores internos locales del cliente son `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack` y `dreamclock_alarm_video`.

No activar la compra ni conectar el endpoint hasta:
1. Desplegar el Worker y comprobar `/health` y `/ready`.
2. Verificar los permisos de Google Play Developer API mediante una compra de licencia.
3. Probar compra aprobada, cancelada, pendiente, restauración, reintentos y anulación/reembolso.
4. Configurar la URL HTTPS en una compilación candidata separada.
5. Confirmar que el contenido premium solo se habilita con respuesta remota válida.

## Seguridad y pruebas pendientes

- Mantener secretos fuera de Git, APK, logs y chat.
- Comprobar tokens vacíos, inválidos, producto equivocado y package equivocado.
- No otorgar derechos para compras pendientes ni tokens anulados.
- Confirmar idempotencia frente a reintentos.
- Confirmar restauración tras reinstalación y cambio de dispositivo.
- Verificar el comportamiento cuando Worker, D1 o Google Play API no responden: fallar cerrado y no habilitar Premium offline.
- Revisar límites/rate controls del endpoint antes de ampliar distribución.
- Informar claramente que la reconciliación de anulaciones se ejecuta diariamente.

## Dependencias que requieren al titular

- Cargar los tres secretos de Actions sin compartirlos en chat.
- Confirmar permisos de la cuenta de servicio en Play Console.
- Ejecutar el workflow de despliegue manual tras revisar los secretos.
- Habilitar testers de licencia y ejecutar compras de prueba.
- Autorizar cualquier activación comercial posterior.

## Protección de producción

No modificar `dream-clock-5.2.13-final-icon`, no actualizar los testers, no activar anuncios, no cambiar `PURCHASES_ENABLED`, no publicar ni subir el AAB sin autorización expresa del titular.


## Ampliación del catálogo — 10 de diciembre de 2026

La rama `dream-clock-5.2.14-premium-expanded` agrega 22 imágenes de mascotas Kenney CC0, amplía el catálogo a 38 mascotas y actualiza el selector y las verificaciones de empaquetado. No se modifican el flujo nativo de alarma, la rama 5.2.13, los permisos de compra ni el estado de anuncios.
