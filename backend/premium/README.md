# DREAM CLOCK Premium Verification API

Estado: código preparado, **sin desplegar**. El cliente Android ya contiene la llamada HTTPS a `/v1/verify`, pero `PREMIUM_BACKEND_URL` permanece vacío y `PURCHASES_ENABLED=false`; no habilitar ventas hasta desplegar/configurar el servicio y completar pruebas reales.

## Servicio
- Cloud Run, Node.js 22.
- Firestore collection `premiumPurchases`; el documento usa SHA-256 del purchase token, no guarda el token en claro.
- Google Play Developer API mediante Application Default Credentials y scope `androidpublisher`.
- `POST /v1/verify`: verifica paquete, producto permitido (`pack_premium_dream_clock`), token, estado PURCHASED y correspondencia exacta del producto con `purchases.productsv2.getproductpurchasev2`. El producto único concede los cuatro derechos Premium. Rechaza tokens ligados a otro producto. Confirma compras mediante el endpoint de acknowledgement compatible.
- `POST /v1/rtdn`: acepta push Pub/Sub con OIDC, comprueba la identidad del service account configurado y vuelve a consultar el estado actual en Google Play antes de actualizar el derecho.
- `POST /internal/reconcile-voided`: ruta privada para Cloud Scheduler con OIDC; consulta anulaciones/reembolsos de los últimos 29 días y desactiva derechos existentes. No expone tokens ni crea derechos.
- `GET /health`: health check.
- El servicio falla cerrado ante errores o estados pendientes. No otorga derechos si Google Play no confirma PURCHASED.

## Variables de entorno
- `GOOGLE_CLOUD_PROJECT`: proyecto del titular.
- `SERVICE_URL`: URL exacta del servicio Cloud Run, usada como audiencia OIDC.
- `RTDN_SERVICE_ACCOUNT_EMAIL`: email del service account que firma los push OIDC de Pub/Sub.
- `RECONCILE_SERVICE_ACCOUNT_EMAIL`: email del service account que firma la llamada OIDC de Cloud Scheduler para reconciliar reembolsos/anulaciones.
- ADC: service account runtime de Cloud Run con rol mínimo para Firestore y acceso Play Developer API.

## Configuración externa que debe hacer el titular
1. Seleccionar/autorizar proyecto y facturación en Google Cloud.
2. Habilitar Cloud Run, Firestore, Pub/Sub y Google Play Android Developer API.
3. Crear base Firestore en región elegida.
4. Crear service account runtime y vincularlo a Play Console con acceso mínimo para consultar y confirmar compras.
5. Desplegar Cloud Run. El endpoint verify requiere acceso público desde el cliente; aplicar rate limiting/Cloud Armor y monitoreo. No habilitar métodos administrativos públicos.
6. Crear service account para Pub/Sub push OIDC; concederle `roles/run.invoker` en Cloud Run. Configurar `SERVICE_URL` y `RTDN_SERVICE_ACCOUNT_EMAIL`.
7. Crear tópico/subscription RTDN para el paquete `com.cesarclaudioq.dreamclock`, habilitando notificaciones de productos únicos y Voided Purchases. Configurar push endpoint `/v1/rtdn` con OIDC y audiencia igual a `SERVICE_URL`.
8. Crear un service account exclusivo para Cloud Scheduler, concederle `roles/run.invoker` en Cloud Run y configurar `RECONCILE_SERVICE_ACCOUNT_EMAIL`.
9. Crear un job diario de Cloud Scheduler que haga POST OIDC a `/internal/reconcile-voided`, con audiencia `SERVICE_URL`. La ruta consulta la API oficial de Voided Purchases, recorre hasta 100 páginas por ejecución y revoca únicamente tokens ya registrados. Usa una ventana móvil de 29 días porque Google solo expone anulaciones recientes; RTDN sigue siendo el mecanismo inmediato y esta tarea es un respaldo.
10. Configurar alertas, retención y backups de Firestore. No guardar tokens completos en logs.

## Despliegue (después de autorización)
Desde `backend/premium`:
```sh
gcloud run deploy dream-clock-premium-verifier --source . --region REGION --allow-unauthenticated --set-env-vars GOOGLE_CLOUD_PROJECT=PROJECT_ID,SERVICE_URL=SERVICE_URL,RTDN_SERVICE_ACCOUNT_EMAIL=PUBSUB_PUSH_SA
```
La service identity de Cloud Run debe tener permisos mínimos para Firestore y Android Publisher API. No incrustar claves JSON.

## Pruebas
```sh
npm install
npm test
```
Los tests unitarios cubren allowlist, entitlements y rechazo de estados desconocidos. La integración real necesita compras de licencia de Play Console y credenciales Google.

## Importante
Este servicio no reemplaza la autenticación del usuario dentro de DREAM CLOCK; cada derecho queda ligado a la compra verificada y puede restaurarse cuando el cliente reenvía el purchase token que Google Play devuelve. Antes de usarlo en producción hay que diseñar y probar la restauración multi-dispositivo y el tratamiento de reembolsos/anulaciones en el cliente. No almacenar purchase tokens en SharedPreferences sin protección ni conceder derechos desde callbacks locales.


## Estado de integración Android (8/12/2026)
El cliente Android `DreamClockBilling.java` ya integra `PREMIUM_BACKEND_URL` y exige `verified=true` del servidor antes de conceder el contenido. El endpoint está vacío y `PURCHASES_ENABLED=false`. Después del despliegue, configurar la URL HTTPS, recompilar y pasar pruebas de licencia antes de habilitar compras. No editar la compuerta para producción hasta que el titular autorice y se complete la revisión de Play Console.

## Reconciliación de anulaciones
La API de Google Play solo permite consultar compras anuladas de los últimos 30 días. El job diario usa 29 días para dejar margen ante retrasos, procesa páginas y es un respaldo de RTDN, no un reemplazo. Para usarla, la service account de Cloud Run necesita permiso de informes financieros además del acceso Android Publisher requerido por las otras operaciones. El job no debe desplegarse hasta conceder esos permisos y probarlo con una compra de licencia reembolsada.


## Estado técnico reconciliado — 8 de diciembre de 2026

- La integración Android con el backend ya está escrita; el cliente consulta el producto único `pack_premium_dream_clock` y solo concede los cuatro derechos internos tras respuesta verificada. No queda pendiente volver a programar la llamada cliente-servidor.
- Sí quedan pendientes el despliegue real en el proyecto Cloud del titular, IAM/Play Developer API, Firestore, Pub/Sub RTDN, Cloud Scheduler, URL HTTPS, pruebas de integración con compras de licencia y una nueva compilación firmada con la URL configurada.
- Las compuertas de compras permanecen cerradas. No cambiar `PURCHASES_ENABLED=false` ni conceder derechos localmente para simular una compra.
- La guía de despliegue es un procedimiento para ejecutar con la cuenta del titular; no se ha creado infraestructura ni se ha incurrido en costos.
