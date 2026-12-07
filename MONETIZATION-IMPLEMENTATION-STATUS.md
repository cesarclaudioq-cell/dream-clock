# DREAM CLOCK — Auditoría y plan de monetización
Fecha de revisión: 7 de diciembre de 2026

## Alcance y protección
- Esta auditoría corresponde únicamente a la rama `dream-clock-release-prep-no-ads`.
- La versión estable `5.2.13` (`4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`) y la rama usada por los testers no se modifican.
- No publicar ni fusionar esta rama hasta completar las verificaciones indicadas.

## Estado comprobado en el código
### Compras dentro de la aplicación
- Está incorporada Google Play Billing Library `9.1.0`.
- El catálogo de esta rama consulta cuatro productos de compra única:
  - `dreamclock_pets_pack` — paquete de mascotas.
  - `dreamclock_themes_pack` — paquete de escenarios/temas.
  - `dreamclock_accessories_pack` — paquete de accesorios.
  - `dreamclock_alarm_video` — videos personalizados de alarma.
- El código prepara la consulta de productos, el lanzamiento del flujo de compra, el token de oferta devuelto por Google Play, el tratamiento de compras pendientes, el acknowledgement y la restauración de compras.
- **Las compras siguen desactivadas deliberadamente** mediante `PURCHASES_ENABLED = false`. No se puede cobrar desde esta compilación.
- Se quitó `dreamclock_remove_ads` del catálogo porque la app no tiene integración real de anuncios y no corresponde vender una opción para quitarlos.
- No se comprobó que los cuatro productos estén creados, activos ni tengan precios en Play Console. Eso requiere acceso del titular a Play Console.
- La implementación concede permisos guardados en SharedPreferences del dispositivo después de recibir una compra confirmada/acknowledged por Google Play. No tiene validación del token en un servidor propio ni procesamiento de reembolsos/revocaciones. **No habilitar cobros comerciales con esta arquitectura local solamente.**

### Videos premium
- Se eliminó el interruptor de desbloqueo de prueba `DREAM_VIDEO_TEST_UNLOCK`.
- La selección de videos personalizados depende ahora del permiso `dreamclock_alarm_video`.
- Como las compras están apagadas y el producto aún no se ha configurado/probado en Play Console, el contenido premium de video permanece bloqueado en esta rama de preparación. La rama estable no cambia.

### Publicidad
- No se encontró integración real de Google Mobile Ads / AdMob ni IDs de aplicación/unidades publicitarias.
- Se retiró de esta rama el espacio ficticio “ESPACIO PUBLICITARIO”.
- No agregar anuncios hasta completar la revisión de privacidad, consentimiento y políticas aplicables a una audiencia que incluye niños y adolescentes.

## Cambios aplicados en esta rama
- Se preparó el flujo nativo de Billing con el interruptor global de compras apagado.
- Se limita el catálogo a los cuatro paquetes de contenido y se retira el producto ficticio de quitar anuncios.
- Se incluye el token de oferta en los parámetros de compra de productos únicos.
- La restauración reconcilia permisos locales con las compras activas devueltas por Google Play.
- Se eliminó el desbloqueo de prueba de videos.
- Se añadieron verificaciones de CI para el interruptor de seguridad, el token de oferta y la ausencia del bypass.
- **La compilación y las pruebas en dispositivo de esta revisión todavía no están confirmadas.** El workflow de GitHub Actions está ejecutándose; revisar su resultado antes de distribuir un APK/AAB.

## Trabajo pendiente antes de activar ventas
1. En Play Console, crear y activar los cuatro productos que realmente se venderán como compras únicas, con nombre, descripción, precio y países definidos.
2. Definir exactamente qué contenido desbloquea cada paquete y verificar que cada permiso se aplique en toda la app.
3. Implementar validación segura de tokens de compra y sincronización de permisos en un backend confiable, incluyendo reembolsos y revocaciones. No guardar la única prueba de propiedad en preferencias locales.
4. Configurar cuentas de licencia y probar compra exitosa, cancelación, pago pendiente, restauración, cambio de cuenta, reembolso y revocación.
5. Mantener AdMob separado hasta resolver audiencia, consentimiento, privacidad y requisitos de Google Play Families.
6. Completar compilación CI, pruebas reales en Android y revisión de Seguridad de datos / política de privacidad.

## Criterio de salida
- Compras solo se habilitan cuando los productos existen y tienen precios válidos en Play Console.
- El backend verifica tokens y sincroniza permisos.
- Los cuatro paquetes desbloquean contenido real y coherente.
- No quedan bypasses de prueba en el artefacto comercial.
- La compilación pasa CI y se prueba en un dispositivo.
- La rama estable y el test cerrado permanecen intactos hasta autorización expresa.
