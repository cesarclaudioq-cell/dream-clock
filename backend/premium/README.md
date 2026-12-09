# DREAM CLOCK Premium Verification API

**Estado: código preparado y probado en CI; despliegue real pendiente.** El proyecto Google Cloud existente del titular se llama `DREAM-CLOCK-PREMIUM`. No crear otro proyecto ni activar una prueba gratuita.

## Componentes

- Cloud Run, Node.js 22.
- Firestore `premiumPurchases`; el identificador del documento es SHA-256 del purchase token, nunca el token en claro.
- Google Play Developer API con Application Default Credentials de la cuenta runtime.
- `POST /v1/verify`: comprueba paquete, SKU permitido, token y estado `PURCHASED` consultando `purchases.productsv2.getproductpurchasev2`. Solo el producto no consumible `pack_premium_dream_clock` habilita `premium_pets`, `premium_themes`, `premium_accessories` y `custom_alarm_videos`.
- `POST /v1/rtdn`: recibe Pub/Sub push autenticado con OIDC. Reconsulta Google Play antes de procesar compras; una notificación de compra anulada crea una revocación terminal.
- `POST /internal/reconcile-voided`: ruta privada OIDC para el job diario de Cloud Scheduler. Revisa los últimos 29 días de anulaciones y revoca tokens ya conocidos.
- `GET /health`: comprobación de disponibilidad.
- Las rutas internas requieren identidad OIDC verificada. El servicio falla cerrado ante errores, tokens inválidos y estados que no sean `PURCHASED`.

## Pruebas automatizadas

Desde este directorio:
```bash
npm install
npm test
node --check src/server.js
bash -n deploy-cloud-run.sh
docker build -t dream-clock-premium-verifier:local .
```

El workflow **DREAM CLOCK Premium Backend Checks** ejecuta pruebas, auditoría de dependencias de producción, validación de sintaxis y construcción Docker. El último workflow comprobado pasó. Las alertas moderadas de dependencias indirectas quedan registradas; no se forzó una actualización mayor incompatible.

## Despliegue en el proyecto que ya existe

El instalador `deploy-cloud-run.sh` está preparado para ejecutarse desde Cloud Shell. Comprueba que el nombre visible del proyecto seleccionado sea exactamente `DREAM-CLOCK-PREMIUM`, se detiene si la facturación no está habilitada y solicita dos confirmaciones antes de crear recursos que podrían generar cargos. Nunca activa facturación ni crea otro proyecto.

En Cloud Shell, con la cuenta propietaria:
```bash
git clone -b dream-clock-release-prep-no-ads https://github.com/cesarclaudioq-cell/dream-clock.git
cd dream-clock/backend/premium
chmod +x deploy-cloud-run.sh
./deploy-cloud-run.sh
```

El instalador prepara las APIs, Firestore, Cloud Run, tres cuentas de servicio sin claves JSON, Pub/Sub RTDN con OIDC y Cloud Scheduler con OIDC. La región predeterminada es `southamerica-east1`; si Firestore ya existe en otra región, el script se detiene y pide usar esa región, sin modificar ni migrar la base.

## Acciones del titular en Play Console después del despliegue

El instalador informa la dirección de Cloud Run, la cuenta runtime y el tópico Pub/Sub. Después hay que:

1. Invitar la cuenta runtime a la aplicación `com.cesarclaudioq.dreamclock` en Play Console.
2. Conceder los permisos de API necesarios para consultar y confirmar compras y consultar compras anuladas.
3. Configurar las notificaciones de productos únicos y compras anuladas para el tópico Pub/Sub informado.
4. Ejecutar compras de licencia de prueba y comprobar compra, restauración y revocación.

## Conexión Android — deliberadamente desactivada

En `DreamClockBilling.java`, `PREMIUM_BACKEND_URL` permanece vacío y `PURCHASES_ENABLED=false`. Después del despliegue y de las pruebas reales, se configura la URL HTTPS y se prepara una compilación candidata. No se cambia la versión estable 5.2.13 ni la versión de los testers.

No se almacenan claves JSON, contraseñas ni tokens de compra en logs. No se activa la venta real ni se publica ninguna versión desde este procedimiento.
