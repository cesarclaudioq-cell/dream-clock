# DREAM CLOCK — Lista de cierre para Google Play
Actualizada: 7 de diciembre de 2026

## Protegido
- Referencia estable: `dream-clock-5.2.13-final-icon`, versión 5.2.13 / versionCode 19, commit `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Rama de preparación: `dream-clock-release-prep-no-ads`; 33 commits adelante y 0 atrás de estable después del cambio “Ningún tema”.
- No fusionar, no modificar la estable, no enviar a testers ni publicar sin autorización expresa.
- El usuario instaló el artefacto de prueba de la compilación #340 y confirmó que quedó bien.

## Última compilación verificada
- GitHub Actions #340, ID `47842997817`, commit `4e4c72e1fe8228582c6f040bd49fc6bf786f2807`: SUCCESS.
- Generó APK debug, APK release firmado, AAB preview y AAB producción.
- Verificaciones automáticas: firma/identidad, Billing, gate de AdMob, audio y siete MP3, galería de imágenes/videos, video de alarma, reloj 24 h, alarmas múltiples, countdown, snooze y menú.
- La opción “Ningún tema” se agregó a la galería y al selector de escenarios.
- CI no demuestra que anuncios, pagos, reinicio o red estén probados en dispositivo.

## Monetización: no activar todavía
- AdMob SDK 25.5.0 y banner adaptable integrados, pero solo con IDs de prueba y `ADS_ENABLED_BY_OWNER=false`; no se envían solicitudes publicitarias.
- Falta pantalla neutral de edad para público mixto, decisión final sobre a quién se mostrarán anuncios, IDs reales, configuración de AdMob, consentimiento aplicable, revisión de privacidad y prueba física. Mantener apagado.
- Billing 9.1.0 y cuatro IDs de compra única preparados: `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack`, `dreamclock_alarm_video`.
- `PURCHASES_ENABLED=false`; productos/precios no confirmados en Play Console.
- No existe backend de verificación/revocación. No activar cobros ni dar por segura la concesión local de derechos.

## Pendientes técnicos y de cuenta
- [x] Definir política de edad: sin anuncios menores de 13/edad desconocida; TFAT TEEN 13–17; anuncios adultos 18+.\n- [x] Implementar pantalla neutral de edad y puente nativo; falta prueba física y configuración UMP en AdMob.
- [ ] Crear aplicación DREAM CLOCK y banner en AdMob; entregar al desarrollador solo App ID y Ad Unit ID públicos.
- [ ] Crear y activar los cuatro productos únicos en Play Console, con nombres, descripciones, precios y países.
- [ ] Definir qué elementos exactos desbloquea cada producto.
- [ ] Crear/desplegar backend seguro para verificar tokens de compra con Google Play Developer API, impedir reutilización y procesar RTDN/reembolsos/revocaciones.
- [ ] Probar compras exitosas, canceladas, pendientes, restauración, cambio de cuenta y revocaciones con cuentas de licencia.
- [ ] Publicar política de privacidad final en URL pública.
- [ ] Completar Data safety, Target audience and content, Ads declaration, IARC Content Rating, App access, países/precios y datos de contacto.
- [ ] Confirmar identidad, dispositivo y perfil de pagos/comerciante requeridos por Play Console.
- [ ] Revisar `allowBackup=true` y describir con precisión copias de seguridad/almacenamiento local.
- [ ] Verificar en Play Console que al menos 12 testers Android hayan aceptado el test cerrado durante 14 días continuos, si la cuenta personal está sujeta a ese requisito. Usuarios iPhone no cuentan para el test Android.
- [ ] Revisar icono, capturas, gráfico 1024x500, descripción, traducciones y soporte.
- [ ] Confirmar clave de subida contra Play App Signing.
- [ ] Aumentar `versionCode` por encima de 19 antes de cualquier actualización a Play; el AAB actual de producción no debe subirse como actualización de la versión 19.
- [ ] Ejecutar pruebas finales de anuncios/compras en dispositivo real.
- [ ] Último paso: auditoría de red con PCAPdroid, limitada a DREAM CLOCK, sin descifrado TLS ni captura de otras apps.

## Orden de liberación
1. Resolver edad/ads y configuración AdMob.
2. Resolver productos y backend seguro de Billing.
3. Cerrar privacidad y formularios de Play Console con datos reales.
4. Confirmar firma, versionCode y pruebas de dispositivo.
5. Hacer auditoría de tráfico con PCAPdroid al final.
6. Solo con autorización del titular, actualizar prueba cerrada; solicitar acceso a producción cuando Play Console lo permita; publicar tras aprobación de Google.

## Regla
La compilación #340 está aprobada por CI, no significa que la monetización esté activa ni que el producto esté listo para producción. No habilitar anuncios/compras, no fusionar y no publicar sin completar los puntos anteriores y recibir autorización expresa.
