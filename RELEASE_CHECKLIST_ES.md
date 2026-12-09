# DREAM CLOCK — Lista de cierre para publicación (ES)

Actualizado: 9 de diciembre de 2026

## Protecciones del proyecto
- No modificar la rama estable `dream-clock-5.2.13-final-icon`.
- No actualizar la prueba cerrada ni publicar una versión sin autorización expresa del titular.
- La rama de trabajo es `dream-clock-release-prep-no-ads`.
- Cualquier APK de esta rama debe identificarse por su package name antes de instalarlo.
- No habilitar anuncios ni compras mientras falten los servicios y declaraciones externas.

## Estado comprobado en el código
- Variante de producción: package `com.cesarclaudioq.dreamclock`, versionCode 20, versionName 5.2.14.
- Variante paralela de prueba: package `com.cesarclaudioq.dreamclock.preview2`; no reemplaza la aplicación principal.
- Se compila APK de producción y AAB de producción; CI verifica package name, estructura y firma.
- Google Play Billing está integrado, pero `PURCHASES_ENABLED=false`.
- El producto único `pack_premium_dream_clock` está previsto como compra única no consumible.
- La verificación de compras requiere el backend; `PREMIUM_BACKEND_URL` está vacío.
- AdMob y UMP están integrados, pero `ADS_ENABLED_BY_OWNER=false`; por tanto no se solicitan anuncios.
- El backend Premium tiene pruebas automatizadas; aún no está desplegado.
- El flujo de selección de edad está implementado. La configuración de anuncios y la clasificación de contenido deben terminarse en AdMob y Play Console antes de activar anuncios.
- Los videos personales se guardan localmente en el dispositivo; no se suben al servidor DREAM CLOCK.

## Pasos que requieren acceso y decisiones del titular

### Google Cloud (compras Premium)
- [ ] Elegir/crear el proyecto Google Cloud del titular.
- [ ] Confirmar facturación y región de Firestore.
- [ ] Habilitar Cloud Run, Firestore, Pub/Sub, Cloud Scheduler y Android Publisher API.
- [ ] Crear identidades de servicio con permisos mínimos y vincular la identidad runtime a Play Console para consultar/confirmar compras.
- [ ] Desplegar `backend/premium` en Cloud Run y configurar las variables documentadas en `backend/premium/README.md`.
- [ ] Configurar Pub/Sub RTDN con autenticación OIDC y Cloud Scheduler para conciliación de anulaciones/reembolsos.
- [ ] Configurar `PREMIUM_BACKEND_URL` en el cliente y ejecutar pruebas reales de compra, restauración, reembolso y anulación con usuarios de licencia.
- [ ] Solo después de superar las pruebas, cambiar `PURCHASES_ENABLED` a true y volver a compilar.

### AdMob y consentimiento
- [ ] Confirmar que la cuenta AdMob y la app DREAM CLOCK son del titular y que los IDs integrados corresponden a esa app.
- [ ] Completar la información de la app, clasificación de contenido y configuración de anuncios en AdMob.
- [ ] Publicar los mensajes UMP/consentimiento requeridos para las regiones donde se distribuirá, incluyendo EEE/Reino Unido/Suiza cuando corresponda.
- [ ] Revisar el flujo de privacidad y la opción de cambiar las preferencias de consentimiento.
- [ ] Revisar política de familias/menores y tratamiento de edad. No habilitar anuncios para menores de 13 años ni para edad desconocida.
- [ ] Mantener `ADS_ENABLED_BY_OWNER=false` hasta completar todos los puntos y verificar en un dispositivo de prueba.
- [ ] Después de autorizarlo, activar el gate y validar que ningún anuncio interrumpa la alarma.

### Google Play Console
- [ ] Completar ficha de tienda: descripción, capturas, icono, categoría y datos de contacto.
- [ ] Revisar URL de política de privacidad: https://cesarclaudioq-cell.github.io/dream-clock/privacy.html
- [ ] Completar Seguridad de los datos según el comportamiento real de la versión final y los SDK activos.
- [ ] Completar público objetivo, contenido dirigido a niños/familias, clasificación IARC y declaraciones de anuncios.
- [ ] Verificar permisos declarados, acceso a fotos/videos/audio, notificaciones y alarmas exactas según la política vigente.
- [ ] Confirmar firma de Play App Signing y que la clave de carga de CI coincide con la registrada en Play Console.
- [ ] No subir ni lanzar versionCode 20 a la prueba cerrada hasta que el titular confirme que corresponde actualizar a los testers.
- [ ] Después de finalizar el período de prueba y verificar requisitos de acceso a producción, solicitar/realizar el lanzamiento solo con autorización expresa.

## Descargas y firma
- El APK `preview2` instala una segunda aplicación y no actualiza la instalada.
- El APK de producción tiene el package name correcto, pero una instalación manual sobre una app instalada desde Play puede fallar si la firma de CI no coincide con la clave de firma de Play App Signing. Comparar huellas de certificado antes de intentar actualizar por APK.
- El AAB de producción es el archivo para Play Console; no se instala directamente en Android.
- No compartir ni subir keystores, contraseñas, JSON de cuentas de servicio ni tokens.

## Criterio de cierre
DREAM CLOCK no debe considerarse lista para publicación pública hasta completar los pasos externos anteriores, probar compras y restauración reales, validar consentimiento/anuncios, revisar declaraciones de Play Console y probar la versión final en dispositivos reales. La compilación exitosa por sí sola no equivale a aprobación de publicación.
