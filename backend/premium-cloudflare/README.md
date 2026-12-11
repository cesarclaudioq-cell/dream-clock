> **ESTADO ACTUALIZADO — 11/12/2026:** este README conserva notas operativas del 9/12 que describen un despliegue previo. El Worker y la D1 existentes se deben reutilizar, pero no se ha comprobado en esta sesión que el Worker activo tenga el código exacto de esta candidata. La rama dream-clock-5.2.14-release-readiness incluye un workflow validado que, después del despliegue manual protegido, comprueba /ready y /play-product-check (producto activo y precio AR). El run #81 completó unit tests, sintaxis y Wrangler dry-run con éxito; el job de despliegue quedó omitido porque exige los secretos y confirmación del titular. Usar [RELEASE-STATUS-2026-12-11.md](../../RELEASE-STATUS-2026-12-11.md) para el estado vigente. Mantener plan Workers Free/D1 Free; no aceptar facturación de pago.

# DREAM CLOCK Premium — Cloudflare Workers + D1

**Estado:** Worker `dream-clock-premium` y D1 existentes continúan desplegados. La versión Alpha 5.2.14-preview código 27 fue publicada. La rama de corrección código 28 agrega diagnóstico de productos no cargados de Play Billing y refresco de precio, más reintentos/logs del banner de prueba. El Worker en esta rama también alinea los nombres de derechos Premium con Android; ese cambio requiere el despliegue manual protegido para llegar al servicio activo. No recrear D1 ni modificar la app estable.

## Componentes existentes (no recrear)

- Worker previsto: `dream-clock-premium`.
- D1 existente: `dream-clock-premium`.
- Binding D1 del Worker: `DB`.
- El UUID real de D1 ya está escrito en `wrangler.toml`.
- Migración existente: `migrations/0001_create_premium_purchases.sql`, que crea `premium_purchases` con `CREATE TABLE IF NOT EXISTS`.
- Código del Worker: `src/index.js`; endpoints `GET /health`, `GET /ready`, `POST /v1/verify`.
- URL desplegada: `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- Despliegue confirmado: GitHub Actions run #53 (`48442306627`), con ambos jobs en éxito.
- Producto permitido: `pack_premium_dream_clock`.
- Package permitido: `com.cesarclaudioq.dreamclock`.

No crear otra base ni otra tabla. El workflow primero consulta el historial remoto de migraciones y luego aplica las migraciones pendientes. La migración de la tabla es idempotente.

## Arquitectura y costo

- Cloudflare Worker consulta Google Play Developer API para verificar tokens de compra.
- Cloudflare D1 guarda el hash SHA-256 del token, el producto y el estado. El token no se guarda en claro.
- Un Cron Trigger diario concilia compras anuladas y retira derechos cuando detecta una anulación.
- No se usa Cloud Run, Firestore, Cloud Scheduler ni Pub/Sub.
- Mantener Workers Free y D1 Free. No pasar a Workers Paid ni agregar un método de pago. Los límites gratuitos pueden detener temporalmente operaciones al alcanzarse; no se debe configurar una actualización paga automática.

La conciliación de anulaciones es diaria, no instantánea; una devolución podría tardar hasta aproximadamente 24 horas en reflejarse. Mantener el plan Workers Free y D1 Free: no aceptar una actualización paga ni agregar un método de pago para este despliegue.

## Preparación manual de secretos (solo una vez)

En GitHub, abrir el repositorio `cesarclaudioq-cell/dream-clock` y entrar en **Settings → Secrets and variables → Actions → New repository secret**. Crear estos tres secretos:

1. `CLOUDFLARE_API_TOKEN`: token API de Cloudflare limitado a la cuenta del proyecto. El despliegue crea el Worker `dream-clock-premium` si todavía no existe, por lo que el token necesita **Workers product-level Admin** para la creación inicial. Para operar sobre el Worker después de creado, bastaría **Workers Editor**. También necesita **D1 → Edit** para consultar y aplicar la migración remota. No conceder permisos de cuenta global ni de otros productos. Alternativa de menor privilegio: crear primero el Worker desde Cloudflare y luego usar Workers Editor limitado a ese Worker, además de D1 → Edit.
2. `CLOUDFLARE_ACCOUNT_ID`: identificador de la cuenta Cloudflare (no es el UUID de D1).
3. `GOOGLE_SERVICE_ACCOUNT_JSON`: contenido completo del archivo JSON de la cuenta de servicio `dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com`.

No subir el JSON al repositorio, APK, issues, comentarios ni chat. No imprimirlo en logs. El secreto `GOOGLE_SERVICE_ACCOUNT_JSON` que se añadió manualmente al Worker de prueba `withered-haze-a1ee` no configura el Worker correcto; el workflow lo cargará en `dream-clock-premium` desde el secreto de GitHub Actions. Después de confirmar el despliegue correcto, borrar el secreto del Worker de prueba.

## Validación y despliegue manual

El workflow `.github/workflows/premium-cloudflare.yml` de esta rama ejecuta automáticamente la validación del Worker: instala Wrangler, ejecuta las pruebas unitarias, revisa la sintaxis y hace un dry-run. No despliega por push.

El despliegue manual se inicia desde **GitHub Actions → DREAM CLOCK Premium Cloudflare Safe Deploy**, disponible en la rama predeterminada `main`. Ese workflow siempre utiliza el código de `dream-clock-release-prep-no-ads`. Su opción predeterminada es `DO_NOT_DEPLOY`; solo se debe elegir `DEPLOY_DREAM_CLOCK_PREMIUM` después de cargar y revisar los tres secretos. El job de despliegue no se ejecuta con la opción predeterminada.

El despliegue reutiliza el UUID D1 existente de `wrangler.toml`. No crea ni reemplaza bases. Comprueba el historial remoto de migraciones, aplica las pendientes, despliega el Worker `dream-clock-premium`, carga el JSON como secreto y consulta `/ready`.

`/ready` confirma la tabla D1 y la autenticación de la cuenta de servicio. La siguiente versión de esta comprobación también hace una consulta de solo lectura a `monetization.onetimeproducts.list` para confirmar los permisos de lectura de Google Play y reportar si existe `pack_premium_dream_clock`. Esto no sustituye una compra de licencia real, que sigue siendo obligatoria antes de habilitar cobros.

No ejecutar el despliegue hasta que los tres secretos de GitHub Actions estén cargados y el workflow de validación esté verde.

## Permisos de Google Play

La cuenta de servicio debe tener, para DREAM CLOCK:

- Ver información de la aplicación.
- Ver datos financieros.
- Gestionar pedidos y suscripciones.

El permiso de gestión de pedidos y suscripciones es necesario para reconocer compras. El acceso de administrador no se debe conceder.

## Estado de la integración Android

En la rama candidata, `DreamClockBilling.java` mantiene `PURCHASES_ENABLED=false` y `PREMIUM_BACKEND_URL` vacío. El cliente valida la respuesta `verified=true` y el `productId` esperado antes de conceder los derechos internos. Aunque el Worker ya está desplegado, no se habilitan compras ni se conecta el cliente hasta completar la prueba de acceso a Google Play, configurar la URL HTTPS en la candidata y realizar una compra de licencia.

El Worker de esta rama devuelve `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack` y `dreamclock_alarm_video`, coincidiendo con Android. El Worker actualmente desplegado conserva el contrato anterior hasta que se ejecute el despliegue manual protegido. Android no concede Premium desde el cliente: solo después de respuesta remota `verified=true` y el productId correcto.

## Puertas obligatorias antes de habilitar compras

- Worker desplegado y D1 migrada (run #53); superar la comprobación ampliada de `/ready`.
- Confirmar que Android Publisher API está habilitada en el proyecto Google Cloud.
- Ejecutar una compra con una cuenta de licencia y confirmar la respuesta del Google Play Developer API.
- Probar compra aprobada, cancelada, pendiente, restauración, reintentos, token inválido, paquete/producto incorrecto y reembolso/anulación.
- Confirmar que se reconoce la compra después de validarla y que no se concede premium desde el cliente sin respuesta `verified=true`.
- Configurar la URL HTTPS del Worker en una compilación candidata separada.
- Mantener `PURCHASES_ENABLED=false` hasta completar las pruebas anteriores.

No modificar la rama estable, no actualizar testers, no activar `PURCHASES_ENABLED`, no activar anuncios y no publicar sin autorización expresa del titular.
