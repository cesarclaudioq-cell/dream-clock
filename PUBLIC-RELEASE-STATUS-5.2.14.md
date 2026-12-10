# DREAM CLOCK 5.2.14 — estado final de preparación pública

Fecha de revisión: 10 de diciembre de 2026.

## Decisión de base

La única base de producto para el lanzamiento público es la aplicación que el titular confirmó funcionando: DREAM CLOCK 5.2.14-preview.

- Commit de base: `51eaad8973fac67d6bb9e83494aa8f67c93789ab`.
- Rama de origen de la versión instalada: `dream-clock-restore-known-good-5.2.14`.
- GitHub Actions: compilación #513, run ID `48600747886`, resultado SUCCESS.
- APK preview instalado: versionName `5.2.14-preview`, versionCode `25`, package preview con sufijo `.preview2`.
- La rama protegida `dream-clock-5.2.13-final-icon` y la versión 5.2.13 de los testers no se modificaron.

La rama `dream-clock-public-release-prep-5.2.14` se creó directamente desde el commit de la versión que funciona. Los cambios añadidos en esta rama se limitan al diagnóstico de readiness del backend Premium, sus pruebas y documentación. No se cambió el código Android de la aplicación instalada.

## Artefacto de producción ya generado

La compilación #513 también generó el AAB de producción a partir del mismo código Android:

- Artefacto: `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`.
- Artifact ID: `16432576052`.
- Archivo interno: `app-production.aab`.
- Package name: `com.cesarclaudioq.dreamclock`.
- versionName: `5.2.14`.
- versionCode: `25`.
- El build verificó la firma, la identidad de paquete y la integridad ZIP del AAB.
- El build verificó la presencia de 16 mascotas, 8 escenarios, 8 accesorios y los dos videos gratuitos en el AAB.
- El AAB no se ha subido a Play Console ni se ha publicado.

La compilación también generó un APK de producción. No instalarlo manualmente sobre la aplicación descargada desde Play hasta comprobar la clave de carga: para Google Play, el AAB es el artefacto que corresponde subir.

### Huella de la firma de carga del AAB

Extraída del certificado incluido en el AAB #513:

`SHA-256: 20:DD:44:CA:52:16:DE:48:65:4A:11:CA:C1:A9:65:5A:79:08:3C:90:B7:F1:23:64:53:BB:0A:85:26:5C:96:06`

Pendiente: comparar esta huella con la sección **Play Console → Configuración → Integridad de la aplicación → Firma de aplicaciones de Play → Certificado de clave de subida**. No compararla con el certificado de clave de firma de la aplicación, que es otra clave.

## Funciones incluidas

La base mantiene las funciones que el titular confirmó en Android: alarmas, sonido con pantalla bloqueada, música local, galería, dos videos gratuitos seleccionables, alarmas múltiples, repetición, temporizador, cronómetro, posponer, personalización y catálogo Premium incorporado.

No repetir pruebas generales de funciones ya confirmadas, salvo que aparezca una regresión. La variante de producción todavía deberá pasar una comprobación de instalación desde un canal de Play antes del lanzamiento público.

## Monetización: estado exacto

### Compras Premium

- Google Play Billing Library 9.1.0 está integrada.
- El cliente usa el producto único no consumible `pack_premium_dream_clock`.
- El código asocia el producto con las cuatro áreas Premium: mascotas, escenarios, accesorios y videos personalizados.
- La URL HTTPS del Worker está configurada en la candidata Android.
- `PURCHASES_ENABLED=false`: no se inician compras ni se cobran ventas.
- El Worker `dream-clock-premium` y la base D1 ya existentes se desplegaron en Actions #53, run ID `48442306627`.
- En el resultado de ese despliegue, `/health` respondió correctamente y `/ready` confirmó D1 y OAuth, pero informó `playDeveloperApiPermissions: "not_yet_tested"`. No existe aún confirmación registrada de una compra de licencia real.

En esta rama se incorporó una mejora de diagnóstico que consulta el catálogo de Google Play de solo lectura e informa si el producto existe y cuántas opciones de compra están activas. La validación automática incluye tests para permisos correctos, producto ausente, producto en borrador, oferta activa y denegación de permisos. El cambio no modifica la ruta de verificación de compras ni el cliente Android. La nueva versión del Worker todavía requiere despliegue manual.

### Publicidad

- Google Mobile Ads SDK 25.5.0 y UMP 4.0.0 están integrados.
- Los identificadores reales de AdMob están en el código.
- La pantalla de selección neutral de edad está implementada.
- La versión actual mantiene `ADS_ENABLED_BY_OWNER=false`; no solicita anuncios.
- La publicación de mensajes de consentimiento en AdMob y las comprobaciones de audiencia mixta/Families siguen pendientes.
- La página oficial de Families incluye Google AdMob `play-services-ads` desde la versión 19.0.0 o posterior; el proyecto usa 25.5.0. Esto no sustituye la revisión de creatividades, el consentimiento, la audiencia ni las declaraciones de Play Console.

## Privacidad y seguridad

La política pública se encuentra en:

`https://cesarclaudioq-cell.github.io/dream-clock/privacy.html`

La versión publicada consultada ya explica almacenamiento local, Billing, Cloudflare Workers/D1, hash del token de compra, Google Mobile Ads y UMP. Antes de publicar, confirmar que la política y el formulario Seguridad de los datos coincidan con el AAB exacto, con el estado real de anuncios y compras y con el tratamiento de cualquier dato de SDK.

El manifiesto usa `allowBackup=true`; mantener la declaración de copias de seguridad de la política y revisar si la configuración de backup/extracción es la deseada antes del cierre.

## Tareas que requieren acceso del titular

1. **Worker Premium:** cuando la validación automática de esta rama esté verde, ejecutar manualmente el workflow **DREAM CLOCK Premium Cloudflare Candidate Checks** en `dream-clock-public-release-prep-5.2.14`, seleccionando `DEPLOY_DREAM_CLOCK_PREMIUM`. El valor predeterminado es `DO_NOT_DEPLOY`. No crear otra D1 ni aceptar un plan pago. Los secretos ya se utilizaron correctamente en #53; no recrearlos salvo que falten.
2. **Permisos Google Play:** comprobar que la cuenta de servicio tenga los permisos necesarios para leer los productos y consultar compras. Revisar el resultado actualizado de `/ready`: debe indicar `googlePlayDeveloperApiRead: "ok"`, producto encontrado y al menos una opción de compra activa.
3. **Compra real de licencia:** probar compra aprobada, pendiente, cancelada, restauración, cambio de cuenta/dispositivo, devolución y anulación. Mantener `PURCHASES_ENABLED=false` hasta que todas las comprobaciones sean correctas.
4. **AdMob:** publicar el mensaje europeo en Privacy & messaging para EEE/Reino Unido/Suiza y revisar opciones de consentimiento, idiomas y URL de privacidad. Probar consentimiento y opciones de privacidad en un Android real.
5. **Play Console:** completar Público objetivo y contenido, Seguridad de los datos, declaración de anuncios, cuestionario IARC, acceso a la aplicación y declaraciones de permisos de alarmas exactas y pantalla completa.
6. **Audiencia infantil:** confirmar que las edades declaradas describan el producto real y revisar Families y las obligaciones locales antes de habilitar anuncios o compras para menores. La selección de edad de la app no verifica identidad.
7. **Test cerrado:** confirmar en Play Console si la cuenta requiere 12 testers Android inscritos continuamente durante 14 días y si el panel ya permite solicitar acceso a producción. Usuarios de iPhone no cuentan como testers Android.
8. **Pagos del desarrollador:** revisar que el perfil de pagos, identidad y CBU hayan quedado aprobados. El repositorio no puede leer el estado del perfil de pagos.
9. **Firma:** comparar la huella SHA-256 de arriba con la clave de subida registrada en Play Console. Corregir la configuración de firma antes de subir si no coincide.
10. **Dispositivo del titular:** en la configuración de Android para DREAM CLOCK, desactivar “Pausar actividad en la app si no se usa” para evitar que el sistema restablezca permisos o detenga notificaciones por falta de uso.

## Límites que no se deben cruzar

- No modificar ni actualizar la 5.2.13 de los testers sin autorización.
- No activar `PURCHASES_ENABLED` antes de compra real verificada.
- No activar `ADS_ENABLED_BY_OWNER` antes de UMP, audiencia/Families, privacidad y pruebas.
- No subir ni publicar el AAB hasta terminar las declaraciones y comprobar la firma.
- No aceptar planes pagos nuevos de Cloudflare.
- No crear otra base D1, otro Worker ni otra cuenta de servicio.
- No cambiar funciones de alarma que el titular ya confirmó como funcionando.

## Criterio de publicación

La 5.2.14 es la candidata pública basada en la versión que funciona. El AAB de producción ya se generó y pasó las comprobaciones automatizadas del build #513. DREAM CLOCK todavía no debe marcarse como lista para lanzamiento público: faltan validaciones externas de compras, consentimiento/anuncios, formularios de Play Console, elegibilidad del test cerrado y coincidencia de la clave de subida. La compilación exitosa por sí sola no es aprobación de Google Play ni una prueba real de compras.


### Backend candidate validation

GitHub Actions #64, run ID `48651686840`, on this release-preparation branch completed successfully. The Worker candidate passed 16/16 automated tests, JavaScript syntax validation and Wrangler dry-run. The deployment job was skipped intentionally because this run was triggered by a push; the live Worker remains on the previously deployed revision until its manual, explicitly gated deployment is run.
