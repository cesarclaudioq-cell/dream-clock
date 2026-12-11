# DREAM CLOCK Premium — estado actual de Cloudflare Workers + D1

**Actualizado:** 11 de diciembre de 2026  
**Rama Android candidata:** `dream-clock-5.2.14-working-app-monetization`  
**Paquete de Play:** `com.cesarclaudioq.dreamclock`  
**Producto:** `pack_premium_dream_clock` (compra única no consumible).

> Este archivo reemplaza instrucciones históricas que indicaban que el Worker todavía no estaba desplegado y que las compras seguían desconectadas. La compra real de extremo a extremo aún debe probarse con una cuenta License tester.

## Estado verificado

- Worker existente `dream-clock-premium` desplegado.
- Base D1 existente `dream-clock-premium`, binding `DB`.
- Endpoint HTTPS configurado en la compilación oficial candidata: `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- La ejecución GitHub Actions [48679614198](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198), run #73, terminó SUCCESS. Los pasos confirmaron secretos, configuración D1 existente, historial de migraciones, despliegue del Worker, carga del secreto de cuenta de servicio y comprobación de `/ready` y `/play-product-check`.
- La fuente `backend/premium-cloudflare/src/index.js` de esta rama tiene el mismo SHA que la fuente de la rama desplegada `dream-clock-5.2.14-premium-expanded`: `71f039a24f966cc11b81ad95d68f5e6e3eb54486`.
- El endpoint `/play-product-check` devolvió el producto y la opción de compra regional activa durante la ejecución de despliegue. Google Play devolvió el precio configurado de Argentina ($5.000 ARS).
- El Worker comprueba tokens con Google Play Developer API; confirma solo compras `PURCHASED`, hace acknowledgement después de validar y guarda una huella SHA-256 en D1.
- Un cron diario concilia compras anuladas y revoca el derecho Premium asociado.

## Qué todavía NO se ha probado

No hay evidencia de una compra completada de extremo a extremo desde la candidata Android, con el servidor verificando el token y la app desbloqueando el catálogo. Por eso no se debe afirmar que los cobros ya estén probados.

Queda validar con una cuenta de **License tester**:
1. Instalación de la candidata desde Google Play (no desde el APK Preview ni por sideload).
2. La misma cuenta Google del dispositivo debe estar incluida en License testing, además de tener acceso al track de prueba.
3. Consultar el precio desde Billing, completar una compra de prueba aprobada y confirmar la respuesta `verified=true`.
4. Comprobar el desbloqueo de mascotas, escenarios, accesorios y videos personales Premium.
5. Cerrar y volver a abrir la app, restaurar la compra y comprobar que el contenido sigue desbloqueado.
6. Probar compra pendiente/no aprobada y confirmar que no desbloquea nada mientras el estado no sea `PURCHASED`.

**No hace falta que el tester pague $5.000 reales para la primera prueba técnica.** Google ofrece instrumentos de prueba para License testers que no cobran dinero real. Las compras de test usan el mismo flujo de compra; Google muestra una indicación de prueba en el diálogo. Para probar una compra real con método de pago, debe hacerse de forma deliberada, fuera de la prueba sin cargo. Referencia: https://developer.android.com/google/play/billing/test

## Integración Android

- `DreamClockBilling.java` usa Google Play Billing 9.1.0.
- El ID permitido es `pack_premium_dream_clock`.
- El backend devuelve `verified=true` y el ID del producto. Android solo concede los cuatro derechos internos después de recibir esa respuesta verificada.
- El workflow Android de esta rama pasa `PREMIUM_BACKEND_URL` y `DREAM_CLOCK_PURCHASES_ENABLED=true` a la variante oficial `production`. Las compilaciones locales/debug conservan valores seguros por defecto y las variantes Preview mantienen el bloqueo por su identificador de paquete distinto.
- Los pushes normales compilan anuncios con ID de prueba. La variante comercial de anuncios requiere el dispatch manual `LIVE_AFTER_ADMOB_CONSENT_CONFIRMED` después de publicar y comprobar mensajes UMP en AdMob.

## Datos guardados por la verificación

La tabla `premium_purchases` guarda:

- `token_hash`: hash SHA-256 del token, no el token original en claro.
- `product_id`, `package_name`, `purchase_state`, `active`.
- `order_id` cuando Google lo proporciona.
- Fechas de actualización y anulación.

El token original llega temporalmente al Worker para consultar Google Play. La base D1 no guarda el token original en claro. No se reciben ni almacenan números de tarjeta. Google Play administra el cobro y los datos del método de pago.

## Costos y seguridad

- Mantener Cloudflare Workers Free y D1 Free como se decidió.
- No crear otra base ni reemplazar la existente.
- No aceptar upgrade a Workers Paid ni agregar método de pago para esta integración.
- No guardar JSON de cuenta de servicio en el repositorio, APK, incidencias o chat. Los secretos permanecen en GitHub Actions/Worker Secrets.
- La conciliación de anulaciones corre una vez al día; una devolución puede tardar hasta aproximadamente 24 horas en reflejarse.

## Referencias de ejecución

- Despliegue y comprobaciones del Worker: https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198
- Rama Android candidata: https://github.com/cesarclaudioq-cell/dream-clock/tree/dream-clock-5.2.14-working-app-monetization
- Documentación oficial de pruebas de compras únicas: https://developer.android.com/google/play/billing/test/one-time

---
**Conclusión:** backend desplegado y producto localizado comprobado. Falta la compra de License tester de punta a punta, restauración y pruebas de estados de compra. No publicar como monetización validada hasta completar esas pruebas.
