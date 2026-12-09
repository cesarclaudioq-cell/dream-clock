# DREAM CLOCK Premium — Cloudflare Workers + D1

**Estado: candidato aislado; no desplegado en producción.** No modifica DREAM CLOCK 5.2.13 ni la rama de los testers.

## Arquitectura elegida para evitar facturación de Google Cloud

- Cloudflare Worker: endpoints HTTPS `GET /health` y `POST /v1/verify`.
- Cloudflare D1: almacena el hash SHA-256 del token de compra, el producto y el estado. Nunca guarda el token de compra en claro.
- Google Play Developer API: el Worker consulta `ProductPurchaseV2` directamente antes de conceder Premium y reconoce la compra después de confirmar `PURCHASED`.
- Cloudflare Cron Trigger: una vez al día consulta los últimos 29 días de compras anuladas en la API oficial de Google y revoca los tokens conocidos. También crea un registro terminal de anulación si la devolución llega antes de la primera verificación.

No se usa Cloud Run, Firestore, Cloud Scheduler ni Pub/Sub. Por eso este diseño no requiere habilitar la facturación de Google Cloud para alojar el backend. El proyecto de Google Cloud existente se utiliza solamente para habilitar Google Play Developer API y administrar una cuenta de servicio; no se despliegan recursos de cómputo o bases de datos de Google Cloud.

## Límites y efecto del plan gratuito

La configuración está pensada para el plan Workers Free:
- Workers: hasta 100.000 solicitudes por día; el límite gratuito incluye 10 ms de CPU por solicitud.
- D1 Free: hasta 5 millones de filas leídas por día, 100.000 filas escritas por día y 5 GB de almacenamiento total.
- Si se exceden los límites diarios gratuitos de D1, sus consultas fallan hasta el reinicio del límite; no se actualiza automáticamente a un plan pago.

No seleccionar Workers Paid, no agregar un método de pago y no habilitar pagos. Si el uso supera los límites, el servidor puede dejar de responder temporalmente hasta el reinicio diario, en lugar de generar un cargo automático.

## Alcance de las anulaciones

La conciliación automática es diaria, no instantánea: una devolución puede tardar hasta aproximadamente 24 horas en reflejarse en el servidor. Google limita la API de compras anuladas a los últimos 30 días; la tarea usa una ventana móvil de 29 días y recorre las páginas de resultados. Para el Pack Premium no consumible, esta comprobación periódica evita depender de Pub/Sub, pero no ofrece la inmediatez de las notificaciones en tiempo real.

## Preparación de Cloudflare

1. Entrar a la cuenta Cloudflare y permanecer en **Workers Free**. No elegir Workers Paid ni añadir una tarjeta.
2. Crear una base D1 llamada `dream-clock-premium` y copiar su UUID. Guardarlo como secreto de GitHub `CLOUDFLARE_D1_DATABASE_ID`; no se escribe en el archivo versionado.
3. Crear un API Token limitado a esta cuenta. Debe permitir editar/deployar Workers y editar D1. Guardar los valores en **GitHub → Settings → Secrets and variables → Actions → Secrets**:
   - `CLOUDFLARE_API_TOKEN`
   - `CLOUDFLARE_ACCOUNT_ID`
   - `CLOUDFLARE_D1_DATABASE_ID`
4. Generar la clave JSON de la cuenta de servicio de Google Play y guardarla como secreto `GOOGLE_SERVICE_ACCOUNT_JSON`. No subirla al repositorio ni compartirla por chat.
5. En GitHub Actions, elegir la rama `dream-clock-premium-cloudflare` y ejecutar manualmente el workflow `DREAM CLOCK Premium Cloudflare Candidate Checks`. El trabajo de despliegue solo corre en esa rama y en una ejecución manual.

El workflow crea un archivo Wrangler temporal con el UUID real, aplica la migración `migrations/0001_create_premium_purchases.sql`, despliega el Worker, carga el JSON de Google como secreto y verifica `/ready`. No hace falta modificar el `wrangler.toml` versionado ni ejecutar SQL manualmente.

## Vinculación con Google Play

La API oficial de Google Play requiere un proyecto de Google Cloud con Android Publisher API habilitada y una cuenta de servicio. La cuenta se agrega como usuario de la aplicación en Play Console y necesita:
- **Gestionar pedidos y suscripciones** para consultar y reconocer compras.
- **Ver datos financieros / informes financieros** para consultar compras anuladas.

El archivo JSON de la cuenta se genera y se carga directamente como secreto en Cloudflare; no debe compartirse con terceros. Google documenta este procedimiento en su guía oficial de acceso a Play Developer API.

## Puertas de salida antes de habilitar compras

- Pasar las pruebas automatizadas.
- Pasar el dry-run de Wrangler.
- Crear D1 y aplicar el esquema.
- Cargar el secreto de Google de forma segura.
- Desplegar y verificar `/health`.
- Hacer compras de licencia de prueba en Play, comprobar verificación, reconocimiento y restauración.
- Simular/confirmar una compra anulada y comprobar que se revoca en la conciliación diaria.
- Solo después configurar la URL HTTPS en una compilación candidata separada y habilitar las compras en esa candidata.

No se cambia el precio del producto de Play Console, no se modifica el APK estable y no se publica automáticamente ninguna versión.


## Despliegue manual aislado (GitHub Actions)

El workflow existente `.github/workflows/premium-cloudflare.yml` incluye un trabajo de despliegue manual. La acción solo acepta la rama `dream-clock-premium-cloudflare`; no se ejecuta al hacer push y requiere escribir `DEPLOY_DREAM_CLOCK_PREMIUM` como confirmación.

Antes de ejecutarlo, crear la base D1 `dream-clock-premium` en Cloudflare y guardar estos valores en **GitHub → Settings → Secrets and variables → Actions → Secrets**:

- `CLOUDFLARE_API_TOKEN`: token limitado a la cuenta del proyecto, con permisos de edición de Workers y D1.
- `CLOUDFLARE_ACCOUNT_ID`: identificador de la cuenta Cloudflare.
- `CLOUDFLARE_D1_DATABASE_ID`: UUID de la base D1 creada.
- `GOOGLE_SERVICE_ACCOUNT_JSON`: contenido íntegro del JSON de la cuenta de servicio de Google Play. Cargarlo como secreto; nunca guardarlo en el repositorio ni enviarlo por chat.

El workflow valida las credenciales sin imprimirlas, ejecuta pruebas, aplica la migración D1, despliega el Worker, carga el JSON de Google como secreto y consulta `/ready`. El `wrangler.deploy.toml` se genera temporalmente en el runner y no se confirma en Git.

`GET /ready` comprueba que existe la tabla D1 y que el JSON de la cuenta de servicio puede obtener un token OAuth. **No comprueba por sí solo los permisos de esa cuenta dentro de Play Console**: eso exige completar una compra de licencia de prueba y verificarla contra Google Play.
