# DREAM CLOCK — Catálogo Premium y especificación de verificación

Rama: `dream-clock-release-prep-no-ads`  
Estado: especificación previa; no habilita cobros ni modifica el código de la versión estable.

## Reglas comerciales
- Descarga gratuita.
- Funciones esenciales de alarma/reloj y los dos videos incluidos siguen siendo gratuitos.
- Compras únicas (INAPP), sin suscripciones.
- No activar ventas hasta que Play Console tenga productos activos y el backend verifique las compras.
- `PURCHASES_ENABLED=false` debe permanecer así hasta completar backend y pruebas.

## Catálogo propuesto según el contenido ya documentado
| ID de producto | Nombre visible sugerido | Contenido que debe desbloquear |
|---|---|---|
| `dreamclock_pets_pack` | Pack de mascotas | Seis mascotas Premium: zorro, panda, búho, oso, unicornio y dragón |
| `dreamclock_themes_pack` | Pack de escenarios | Cuatro escenarios Premium: montañas, espacio, aurora boreal y mundo submarino |
| `dreamclock_accessories_pack` | Pack de accesorios | Cuatro accesorios Premium: corona, anteojos, brillo mágico y alas |
| `dreamclock_alarm_video` | Videos personalizados | Importar y usar videos propios desde la galería del dispositivo |

Los dos videos que vienen incluidos con DREAM CLOCK no se deben mover detrás de un pago. El producto de videos Premium desbloquea exclusivamente el uso de videos propios. Los archivos auxiliares de los videos gratuitos se conservan porque el titular comprobó que quitarlos rompe sus botones.

## Descripciones sugeridas para Play Console
- **Pack de mascotas:** “Desbloqueá seis mascotas adicionales para personalizar tu DREAM CLOCK: zorro, panda, búho, oso, unicornio y dragón.”
- **Pack de escenarios:** “Desbloqueá cuatro escenarios adicionales: montañas, espacio, aurora boreal y mundo submarino.”
- **Pack de accesorios:** “Desbloqueá cuatro accesorios adicionales para personalizar tu personaje: corona, anteojos, brillo mágico y alas.”
- **Videos personalizados:** “Desbloqueá la selección de videos propios desde la galería de tu dispositivo para personalizar la pantalla de alarma. Los videos elegidos se guardan localmente en el dispositivo.”

Precios, monedas, impuestos y disponibilidad por país deben fijarse en Play Console por el titular; no se inventan en este documento.

## Matriz de entitlement obligatoria
El cliente y el backend deben compartir exactamente estos derechos:
- `dreamclock_pets_pack` → `premium_pets`
- `dreamclock_themes_pack` → `premium_themes`
- `dreamclock_accessories_pack` → `premium_accessories`
- `dreamclock_alarm_video` → `custom_alarm_videos`

No conceder derechos cruzados. Cada producto debe habilitar solo su grupo correspondiente. Los dos videos gratuitos permanecen accesibles sin compra.

## Diseño mínimo del backend
### Endpoint de verificación
- Entrada autenticada: `packageName`, `productId`, `purchaseToken`; opcionalmente un identificador de cuenta opaco generado por la app, nunca correo ni datos sensibles.
- Lista permitida de package: `com.cesarclaudioq.dreamclock`.
- Lista permitida de productos: solo los cuatro IDs enumerados arriba.
- El servidor consulta Google Play Developer API `purchases.productsv2.getproductpurchasev2` usando credenciales de servicio guardadas en Secret Manager.
- Confirmar que el paquete y producto coinciden con la solicitud, el estado actual es `PURCHASED`, el token no fue asociado previamente a otro producto/cuenta y la compra no está anulada/reembolsada.
- Guardar token de forma protegida (cifrado/controles de acceso), producto, estado, timestamps y entitlement concedido; no registrar tokens completos en logs.
- Idempotencia: la misma notificación/solicitud no puede conceder el mismo derecho varias veces ni cambiar el producto asociado al token.
- Solo devolver derechos que el servidor haya verificado. El cliente nunca debe otorgar Premium basándose únicamente en un booleano local o en el callback de Billing.

### Notificaciones y reconciliación
- Configurar Pub/Sub y Real-time Developer Notifications (RTDN) para compras únicas.
- En cada notificación, volver a consultar el estado actual en Google Play; no confiar ciegamente en el cuerpo de la notificación.
- Procesar compras, cancelaciones, anulaciones y reembolsos; actualizar o retirar derechos cuando corresponda.
- Ejecutar reconciliación periódica con Voided Purchases API para detectar compras anuladas.
- Responder correctamente a notificaciones duplicadas y fuera de orden.

### Seguridad y operación
- No incluir claves privadas, JSON de service account, access tokens ni secretos en GitHub, APK, logs o chat.
- Autenticación y límites de tasa en el endpoint; validación estricta de entradas.
- Cuenta de servicio con permisos mínimos, vinculada correctamente a Play Console.
- Base de datos persistente con reglas de acceso mínimas y copias de seguridad.
- Métricas y logs sin datos sensibles; alertas para errores de API y eventos de compra inconsistentes.

## Pruebas obligatorias antes de activar
1. Compra completada: solo el producto correcto se habilita después de verificación del servidor.
2. Cancelación: no se habilita nada.
3. Compra pendiente: no se habilita hasta estado PURCHASED.
4. Restauración/reinstalación: recuperar derechos desde servidor/Google Play.
5. Reintento y notificación duplicada: idempotencia sin doble concesión.
6. Token inválido, paquete equivocado o producto no permitido: rechazo.
7. Reembolso/anulación: retirar el derecho correspondiente.
8. Cambio de cuenta/dispositivo: comportamiento consistente con el vínculo de compra de Google Play.
9. Caída temporal del backend: no conceder Premium offline por defecto; mostrar estado recuperable.
10. Acknowledgement dentro del plazo exigido por Google Play; si el backend se ocupa, coordinarlo para evitar reembolsos automáticos.

## Dependencias externas que no puedo completar sin autorización/cuenta
- Proyecto Google Cloud del titular y decisión de región/costos.
- Activar Google Play Developer API y vincular service account con permisos mínimos.
- Crear base de datos, Pub/Sub y desplegar el servicio.
- Crear productos y fijar precios/países en Play Console.
- Hacer compras reales de prueba con cuentas licenciadas.

## Referencia oficial
Google Play Billing — ciclo de vida de compras únicas: https://developer.android.com/google/play/billing/lifecycle/one-time?hl=es-419
