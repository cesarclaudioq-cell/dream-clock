# DREAM CLOCK — Auditoría y plan de monetización
Fecha de revisión: 7 de diciembre de 2026

## Alcance y protección
- Esta auditoría corresponde a la rama `dream-clock-release-prep-no-ads`.
- La versión estable `5.2.13` y la rama usada por los testers no se modifican.
- Este documento no activa compras, publicidad ni cambios en la alarma.
- No publicar ni fusionar esta rama hasta completar las verificaciones indicadas.

## Estado comprobado en el código
### Compras dentro de la aplicación
- Está incorporada la biblioteca Google Play Billing `9.1.0`.
- `DreamClockBilling.java` consulta productos de tipo `INAPP`, consulta compras existentes, procesa compras pendientes, reconoce compras y guarda permisos adquiridos localmente.
- Los identificadores definidos en el código son:
  - `dreamclock_pets_pack`
  - `dreamclock_themes_pack`
  - `dreamclock_accessories_pack`
  - `dreamclock_remove_ads`
  - `dreamclock_alarm_video`
- **Las compras nuevas siguen bloqueadas deliberadamente**: `productsJson()` informa `canPurchase=false` y `buy()` devuelve `false`.
- El código consultado no demuestra que esos productos estén creados, activos ni tengan precios en Play Console. Eso debe comprobarse allí antes de habilitar cobros.
- La interfaz muestra nombres para mascotas, escenarios, accesorios y quitar publicidad; el producto de videos no aparece con una etiqueta propia en ese listado.

### Publicidad
- No se encontró integración real de Google Mobile Ads / AdMob en el código revisado.
- No hay evidencia en esta rama de un ID de aplicación AdMob ni de unidades publicitarias reales.
- El espacio publicitario ficticio se retiró de esta rama para no mostrar un anuncio que no existe.
- No agregar anuncios hasta decidir el tratamiento para público infantil y adolescente, completar consentimiento/privacidad y revisar las políticas de Google Play Families que correspondan.

### Bloqueo de prueba que requiere atención
- En `android/app/src/main/assets/index.html` está definido `DREAM_VIDEO_TEST_UNLOCK = true`, que permite el acceso de prueba a videos sin una compra real.
- No cambiarlo a falso mientras las compras sigan deshabilitadas: eso podría quitar una función que hoy se ofrece sin que exista una compra funcional que la desbloquee.
- Antes de producción debe eliminarse el bypass de prueba **junto con** una decisión explícita sobre el acceso a videos: producto premium creado y probado, o función disponible gratuitamente. Nunca dejar el bypass activo en una compilación comercial.

## Cambios aplicados en la rama de preparación\n- Se agregó el lanzamiento nativo de Google Play Billing con `launchBillingFlow`, detrás del interruptor global apagado.\n- La tienda solo consulta los cuatro productos de contenido: mascotas, escenarios, accesorios y videos.\n- La restauración vuelve a reconciliar los permisos locales con las compras activas que devuelve Google Play.\n- Se quitó el desbloqueo de prueba de videos y ahora depende del permiso de compra correspondiente.\n- Se actualizaron las verificaciones de CI para exigir el interruptor apagado y comprobar que no quede el bypass de video.\n- Estas modificaciones todavía necesitan una compilación CI exitosa y pruebas de compra con licencia antes de considerarse terminadas.\n\n## Próximos pasos seguros
1. En Play Console, crear y activar solo los productos que realmente se van a vender como compras únicas, con descripción, precio y países definidos. No crear ni vender `dreamclock_remove_ads` mientras la app se mantenga declarada sin anuncios.
2. Definir qué contenido concreto incluye cada paquete y comprobar que cada desbloqueo se aplique en toda la app y sobreviva al reinicio/restauración.
3. Revisar el flujo de compras antes de habilitarlo: producto no disponible, cancelación, compra pendiente, compra confirmada, acknowledgement, restauración, reembolso/revocación y cambio de cuenta.
4. Revisar la persistencia de permisos adquiridos. La implementación actual guarda permisos en preferencias locales; no se verificó validación segura del token en servidor ni reconciliación de reembolsos. No tratar el flujo como listo para producción hasta resolver este punto.
5. Cuando los productos y contenidos estén listos, implementar la compra real de forma controlada y probar con licencias de prueba de Google Play.
6. Evaluar AdMob en una fase separada, con SDK certificado y configuración adecuada para público general, menores y consentimiento. Mantener anuncios desactivados hasta completar esa revisión.
7. Ejecutar compilación CI, pruebas en dispositivo y revisión final de privacidad / Seguridad de datos antes de proponer cualquier publicación.

## Criterio para considerar monetización lista
- Ningún cobro se activa por mostrar un botón o precio.
- Cada producto está activo en Play Console, con precio visible y contenido real asociado.
- Compra, restauración y estados de error se prueban con cuentas de licencia.
- No hay bypasses de prueba en el artefacto comercial.
- No se introducen anuncios engañosos ni incompatibles con la audiencia declarada.
- La rama pasa CI y revisión; la versión estable y la prueba cerrada permanecen intactas hasta autorización expresa.
