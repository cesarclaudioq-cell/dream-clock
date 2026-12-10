# DREAM CLOCK Premium — Cloudflare Workers + D1

Estado técnico verificado: 10 de diciembre de 2026.

## Base vigente

- Aplicación base: DREAM CLOCK 5.2.14-preview, compilación Android #513, confirmada por el titular como la versión que funciona.
- Rama de preparación pública: `dream-clock-public-release-prep-5.2.14`, creada directamente desde el commit de la compilación #513.
- Esta rama conserva el código Android de #513. Los cambios de esta rama se limitan al diagnóstico de readiness del backend, sus pruebas y documentación; no modifica alarmas, audio, galería, videos ni la rama 5.2.13 de testers.
- Worker: `dream-clock-premium`.
- Base D1 existente: `dream-clock-premium`; binding `DB`.
- URL HTTPS: `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- Package permitido: `com.cesarclaudioq.dreamclock`.
- Producto único no consumible: `pack_premium_dream_clock`.
- La migración `0001_create_premium_purchases.sql` ya se aplicó en el despliegue #53. No crear otra base ni reemplazar la existente.

## Qué se desplegó y qué confirmó

GitHub Actions #53, run ID `48442306627`, completó con éxito la validación y el despliegue del Worker. El job confirmó que los secretos existentes estaban disponibles, que la configuración de Worker/D1 coincidía, aplicó la migración pendiente, desplegó el Worker, cargó el secreto de Google y obtuvo:

- `/health`: servicio activo.
- `/ready`: D1 y OAuth de la cuenta de servicio correctos.
- La respuesta de ese despliegue registró `playDeveloperApiPermissions: "not_yet_tested"`. Por lo tanto, el éxito de #53 no demuestra todavía que la cuenta pueda consultar el catálogo de productos de Google Play ni verificar una compra real.

## Mejora preparada en esta rama

El código actualizado de `src/index.js` extiende `/ready` con una consulta de solo lectura a Google Play Developer API. Informa:

- `googlePlayDeveloperApiRead`: si la cuenta de servicio puede leer el catálogo del paquete correcto.
- `premiumProduct.found`: si encuentra `pack_premium_dream_clock`.
- `premiumProduct.activeBuyOptions`: cantidad de opciones de compra activas y disponibles por región.
- `licensedPurchaseVerification`: permanece en `not_yet_tested` hasta hacer una compra de licencia real.

Las pruebas de `test/worker.test.js` cubren acceso correcto, producto ausente, producto en borrador, opciones activas y denegación de permisos. La validación automática ejecuta pruebas unitarias, comprobación de sintaxis y Wrangler dry-run. El job automático no despliega por push.

## Despliegue del diagnóstico actualizado

En GitHub Actions, usar el workflow **DREAM CLOCK Premium Cloudflare Candidate Checks** desde la rama `dream-clock-public-release-prep-5.2.14`.

- La opción predeterminada es `DO_NOT_DEPLOY`.
- Para actualizar el Worker existente, el job manual exige elegir `DEPLOY_DREAM_CLOCK_PREMIUM`.
- Reutiliza el Worker y la D1 ya existentes.
- No crea otra base y no altera el APK ni la versión de testers.

Los tres secretos ya se utilizaron correctamente en #53: `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON`. No hace falta recrearlos si siguen en GitHub Actions. No pegarlos en chat, no subirlos al repositorio y no imprimirlos en registros.

Mantener Cloudflare Workers Free y D1 Free. No aceptar upgrade a plan pago ni agregar facturación para este despliegue.

## Flujo de compra

El cliente Android envía por HTTPS el package, product ID y purchase token al endpoint `POST /v1/verify`. El Worker consulta Google Play Developer API y concede derechos solo si Google confirma `PURCHASED` y el producto coincide. El backend reconoce las compras anuladas como estado terminal, guarda SHA-256 del token (no el token en claro) y ejecuta conciliación diaria de anulaciones/reembolsos.

La D1 conserva el hash del token, product ID, package name, estado de compra, indicador de actividad, order ID y marcas de tiempo. La clave de la cuenta de servicio permanece como secreto del Worker y no se incluye en el APK.

## Estado de activación Android

En la base 5.2.14-preview:
- `PREMIUM_BACKEND_URL` está configurada con la URL HTTPS anterior.
- `PURCHASES_ENABLED=false`.
- El cliente no concede Premium sin respuesta `verified=true` y el product ID esperado.
- El producto único desbloquea las cuatro áreas Premium: mascotas, escenarios, accesorios y videos personalizados.

Las compras deben permanecer apagadas hasta que /ready confirme el acceso de Google Play, el producto esté activo, y una compra de licencia real haya sido verificada y restaurada correctamente.

## Pendiente para cerrar ventas

1. Actualizar el Worker mediante el job manual descrito arriba y revisar la respuesta completa de `/ready`.
2. Si la API responde 403, corregir los permisos de la cuenta de servicio en Play Console.
3. Si el producto aparece ausente o sin opciones activas, completar su configuración/publicación en Play Console.
4. Ejecutar una compra con una cuenta de licencia, comprobar restauración y probar compra pendiente, cancelación y devolución/anulación.
5. Solo después, preparar una nueva compilación candidata con `PURCHASES_ENABLED=true`. No cambiar esa compuerta en la versión que funciona antes de superar las pruebas.

No tocar la rama 5.2.13, no actualizar los testers, no activar ventas ni publicar sin completar los controles de Google Play.
