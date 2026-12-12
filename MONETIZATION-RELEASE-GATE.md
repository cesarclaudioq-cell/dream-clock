# DREAM CLOCK 5.2.15 — puerta de cierre para publicación

Última actualización: 12 de diciembre de 2026 (Argentina).

## Base y protección

- Candidata aislada: `dream-clock-5.2.15-stable-premium-candidate`.
- Base de interfaz: `dream-clock-5.2.14-working-app-monetization`, la línea Preview2 identificada como mejor conservada.
- Paquete de Preview: `com.cesarclaudioq.dreamclock.preview2`.
- Paquete oficial Play: `com.cesarclaudioq.dreamclock`.
- Versión candidata: 5.2.15 / versionCode 30 / targetSdk 36.
- No se modifica `main`, Alpha ni el canal cerrado de testers.
- Los archivos nativos del motor de alarmas, sonido, receptor, almacenamiento, snooze y pantalla de alarma no se editaron.

## Catálogo Premium incorporado

- 38 mascotas ilustradas, con selector y archivos de imagen verificados por CI.
- 8 escenarios.
- 16 accesorios.
- 2 videos incluidos gratuitos.

Los recursos están incluidos en `android/app/src/main/assets/premium/` y documentados en el catálogo. Los videos gratuitos siguen disponibles sin compra; Premium habilita contenido adicional y videos personales guardados en el dispositivo.

## Compras Premium — estado real

- Producto único no consumible: `pack_premium_dream_clock`.
- GitHub Actions run #78 (ID `48800478472`) desplegó/reutilizó el Worker existente, aplicó/verificó la D1 existente y cargó el secreto de la cuenta de servicio.
- En ese run, `/health` respondió OK; `/ready` confirmó D1 y OAuth; `/play-product-check` confirmó producto existente, una opción activa compatible y región AR entre las regiones con precio.
- El product-check no devuelve el importe mostrado a cada usuario. El precio localizado se debe verificar desde Google Play Billing en el dispositivo.
- El Worker actualmente desplegado conserva un contrato de respuesta anterior (`premium_*`). El cliente Android espera `dreamclock_*`.
- La fuente y las pruebas del Worker de esta candidata ya están alineadas con el cliente Android. El workflow de Worker de la candidata pasó 15/15 pruebas unitarias, sintaxis y Wrangler dry-run en run #86; no desplegó por diseño.

**Pendiente imprescindible:** ejecutar desde la rama candidata el workflow `DREAM CLOCK Premium Cloudflare Candidate Checks` y elegir `DEPLOY_DREAM_CLOCK_PREMIUM`. Este redepliegue corrige la respuesta de derechos y reutiliza la D1 actual. Después, compilar un AAB License Tester con compras habilitadas, subirlo a Alpha y completar la prueba de compra/restauración/reembolso antes de ventas.

Las compilaciones automáticas dejan compras desactivadas. La versión Preview2 mantiene su paquete separado y no puede comprar mediante Play.

## Anuncios y privacidad — estado del código

- Google Mobile Ads y UMP integrados.
- Solo quienes declaran tener 18+ son elegibles para UMP y banners; menores de 18, edad desconocida y no indicada no generan solicitudes.
- Se elimina la inicialización automática `MobileAdsInitProvider` antes de la pantalla neutral de edad.
- No hay anuncios en la pantalla de alarma.
- La candidata usa ID de anuncios de prueba en compilaciones automáticas.
- El titular aún debe publicar y probar los mensajes UMP de privacidad/consentimiento en AdMob. Solo un dispatch manual después de esa prueba puede utilizar el ID comercial.
- La categoría de edad se autodeclara; no es verificación de identidad o fecha de nacimiento.

## Copias de seguridad — decisión pendiente

El manifiesto conserva `android:allowBackup="true"` y no define exclusiones para los directorios privados de medios. Android podría incluir datos de la app en sus copias/transferencias según ajustes del dispositivo. La política candidata informa esta posibilidad. Antes de Data safety, el titular debe decidir si mantener backup o excluir medios privados y probar restauración.

## Pruebas de cierre

1. Redeplegar el Worker de la candidata y confirmar `/ready` + `/play-product-check`.
2. Ejecutar build License Tester con compras habilitadas tras esas comprobaciones.
3. Subir el AAB al canal Alpha/cerrado; instalar desde Google Play con la misma cuenta agregada a License testing.
4. Comprobar precio localizado, compra aprobada, `verified=true`, cuatro derechos Premium y restauración.
5. Confirmar que cancelada/pendiente no desbloquea; probar reembolso/anulación.
6. Probar UMP, banner de prueba, edad y opciones de privacidad con dispositivo real.
7. Probar alarma bloqueada, permisos de notificación/exact alarm/full-screen, audio, dos videos gratuitos y controles Stop/Snooze.
8. Grabar la demostración real de la alerta para Play Console.
9. Completar declaraciones de Data safety, target audience/Families, anuncios, IARC, política de privacidad y ficha de tienda.

CI confirma estructura, empaquetado y pruebas del Worker. No sustituye pruebas físicas, compra real de licencia ni aprobación de Google Play.

## Regla de publicación

No declarar la app lista para el público hasta superar las pruebas de compra, restauración, UMP, anuncios, permisos y alarmas en dispositivo. Mantener Workers Free y D1 Free; no contratar Cloud Run, no crear otra base y no compartir secretos en chat.
