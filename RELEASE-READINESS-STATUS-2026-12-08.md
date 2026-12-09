# DREAM CLOCK — Estado único de cierre previo al lanzamiento

> **Documento histórico del 8 de diciembre de 2026.** Su arquitectura Cloud Run/Firestore quedó sustituida el 9 de diciembre por el estado vigente en [RELEASE-STATUS-2026-12-09.md](RELEASE-STATUS-2026-12-09.md). Para el cierre actual usar la arquitectura Cloudflare Workers + D1. No ejecutar los antiguos pasos de Cloud Run ni crear infraestructura duplicada.

Última conciliación: 8 de diciembre de 2026  
Rama de preparación: `dream-clock-release-prep-no-ads`  
Versión candidata registrada: 5.2.14 / versionCode 20  
Versión estable protegida: 5.2.13 / versionCode 19

Este archivo prevalece sobre instrucciones antiguas contradictorias en documentos históricos. Es una fotografía de preparación, no una autorización para subir, activar monetización ni publicar.

## Protección obligatoria
- No modificar ni fusionar `dream-clock-5.2.13-final-icon`.
- No reemplazar la versión del canal cerrado ni alterar a sus testers.
- Todo cambio técnico se hace en `dream-clock-release-prep-no-ads`.
- No subir AAB, enviar cambios de ficha, activar anuncios/compras ni publicar sin autorización expresa del titular.

## Confirmado como realizado — no repetir
- [x] Política de privacidad publicada en GitHub Pages. El titular confirmó desde Android que abre y muestra la fecha de actualización 7/12/2026: https://cesarclaudioq-cell.github.io/dream-clock/privacy.html
- [x] App AdMob creada y unidad banner creada.
- [x] IDs reales de AdMob integrados en la rama de preparación:
  - App ID: `ca-app-pub-6618967415887389~3975660489`
  - Banner: `ca-app-pub-6618967415887389/3299718110`
- [x] SDK Mobile Ads 25.5.0 y UMP 4.0.0 integrados.
- [x] La publicidad permanece deliberadamente bloqueada por `ADS_ENABLED_BY_OWNER=false`; no se envían solicitudes de anuncios mientras esa compuerta siga cerrada.
- [x] Pantalla neutral de grupo etario y persistencia local implementadas. El titular comprobó que la selección 18+ persiste al reabrir.
- [x] Banner diseñado fuera de la pantalla de alarma.
- [x] Los dos videos incluidos son gratuitos; los cuatro archivos auxiliares que mantienen los botones operativos deben conservarse.
- [x] Funciones principales probadas y confirmadas por el titular/testers. No repetir pruebas generales de alarma, sonido, música o galerías sin un fallo nuevo.
- [x] Ficha de Play Store, icono, gráfico y ocho capturas cargados; cambios de ficha enviados a revisión según el historial del titular. No volver a cargar ni reenviar salvo observación concreta de Google.
- [x] Rama estable 5.2.13 protegida.
- [x] Candidata 5.2.14 / versionCode 20 compilada correctamente en GitHub Actions #400 (ID 48099955563). El AAB de producción es un artefacto de Actions, no una carga a Play Console.

## Trabajo técnico que puedo preparar sin entrar a tus cuentas
- [x] Conciliar esta lista para que no se repitan tareas terminadas.
- [x] Dejar documentado el catálogo Premium, su contenido previsto y las condiciones de desbloqueo.
- [x] Dejar especificado el backend de verificación de compras, sus controles y pruebas obligatorias.
- [x] Implementado el esqueleto del backend de verificación en `backend/premium` (Cloud Run + Firestore + Android Publisher API + RTDN OIDC), con pruebas unitarias de catálogo/estados.
- [x] Cliente Android modificado para no conceder Premium desde el callback local: requiere respuesta `verified=true` del backend.
- [x] Cliente y backend alineados al producto único `pack_premium_dream_clock`, que concede las cuatro claves internas Premium.
- [x] `npm test` y comprobación de sintaxis pasan en GitHub Actions (run 48121566704, commit 7ff50ab). El build Android firmado y AAB de producción sigue en ejecución (run 48121566613); falta verificar sus resultados. El cliente mantiene endpoint vacío y `PURCHASES_ENABLED=false` hasta entonces.
- [x] Revisar y corregir discrepancias documentales detectadas entre auditoría de datos, README del backend y estado real de integración Billing.
- [x] Revisar estáticamente el límite de confianza WebView/puente nativo: el WebView carga la interfaz local empaquetada y deriva HTTP/HTTPS al navegador externo; se bloquean otros esquemas. No se encontró activada depuración remota en la revisión del manifiesto/código consultados.
- [ ] Definir y probar la política de backup de preferencias, alarmas y medios privados. No cambiar `allowBackup` sin decidir si el usuario debe poder restaurar esos datos.
- [ ] Revalidar el AAB final, su firma de subida y el versionCode inmediatamente antes de la carga.

## Bloqueos que requieren al titular o sus cuentas
1. **AdMob:** publicar el mensaje de regulaciones europeas en Privacy & messaging y confirmar el estado de aprobación/servicio de la app y unidad. La integración UMP del código no publica el mensaje en la cuenta.
2. **Google Play Console:** completar formularios reales de Seguridad de los datos, público objetivo, declaración de anuncios, clasificación IARC, acceso a la app y permisos especiales (pantalla completa y alarmas exactas) según lo que solicite la consola. La política de privacidad ya está publicada; no rehacerla.
3. **Productos Premium:** el titular creó y activó `pack_premium_dream_clock` como compra única en Play Console, con $5.000 ARS para Argentina y precios localizados en los países seleccionados. El cliente/backend de la rama de preparación ya se adaptaron a ese ID único; falta verificarlo con una compra de licencia después del despliegue del backend.
4. **Google Cloud:** elegir/autorizar un proyecto, habilitar Play Developer API, crear cuenta de servicio con permisos mínimos y configurar el backend. No compartir secretos en chat o GitHub.
5. **Pruebas comerciales:** habilitar testers/licencias y ejecutar pruebas reales de compra, cancelación, pendiente, restauración, reembolso y revocación después de tener backend.
6. **Prueba cerrada:** comprobar en Play Console que hay al menos 12 testers Android inscritos de forma continua durante 14 días, si ese requisito aplica a la cuenta. Los testers de iPhone no cuentan para una app Android. No inferir la fecha de inicio a partir de mensajes antiguos.
7. **Firma y carga:** confirmar la clave de subida/Play App Signing y cargar el AAB correcto solo cuando el titular lo autorice.
8. **Publicación:** solicitar acceso a producción cuando Play Console lo habilite; responder preguntas de producción con datos reales; esperar aprobación de Google y publicar con autorización expresa.

## Riesgos/bloqueos técnicos que impiden declarar listo para vender
- `PURCHASES_ENABLED=false`: las compras están apagadas.
- El cliente ya no concede derechos basándose solo en Billing: exige verificación remota. El endpoint aún no está configurado ni desplegado, por lo que las compras siguen apagadas.
- El backend atiende RTDN de productos únicos y anula derechos ante Voided Purchase; antes de ventas comerciales falta desplegar, probar notificaciones reales y completar una reconciliación periódica de compras anuladas.
- `ADS_ENABLED_BY_OWNER=false`: anuncios apagados hasta completar consentimiento, políticas y pruebas.
- El borrador de Seguridad de los datos es análisis estático, no declaración final. Google Mobile Ads 25.5.0 tiene divulgación específica del SDK; revisar también UMP y Billing y el tráfico real de la app antes de enviar.
- `android:allowBackup="true"`: decidir y probar qué datos locales y medios privados se respaldan antes de cerrar la declaración de datos.

## Últimos cambios técnicos guardados en la rama de preparación
- Backend inicial: `backend/premium/` (API de verificación, Firestore, RTDN OIDC, allowlist de productos, hash SHA-256 del token, idempotencia básica, acknowledgement en servidor, pruebas unitarias).
- Android `DreamClockBilling.java`: dejó de conceder Premium localmente; la única ruta de concesión requiere verificación del backend. Endpoint vacío y compuerta de compra apagada hasta despliegue.
- No se ha desplegado Cloud Run, no se creó infraestructura ni se incurrió en costos.

## Orden de trabajo sin volver atrás
A. Terminar artefactos técnicos/documentación en la rama de preparación.  
B. Cuando el titular entre a AdMob, publicar el mensaje europeo y confirmar aprobación.  
C. Completar formularios de Play Console una sola vez, basados en el binario final y las declaraciones de SDK.  
D. Conectar el producto activo `pack_premium_dream_clock` al backend desplegado; mantener compras apagadas hasta verificar todo.  
E. Pruebas de anuncios/consentimiento y compras en cuentas de prueba.  
F. Auditoría final de datos/backup, firma, AAB y prueba cerrada.  
G. Solicitud de acceso a producción, revisión de Google y lanzamiento autorizado.

## Fuentes oficiales usadas para el diseño
- Google AdMob — mensajes de regulaciones europeas: https://support.google.com/admob/answer/10114014
- Google AdMob — solución de problemas de mensajes europeos/UMP: https://support.google.com/admob/answer/14661013
- Google Mobile Ads SDK 25.5.0 — divulgación de datos: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Google Play Billing — ciclo de vida de compras únicas y verificación backend: https://developer.android.com/google/play/billing/lifecycle/one-time?hl=es-419
- Google Play — Seguridad de los datos: https://support.google.com/googleplay/android-developer/answer/10787469?hl=es-419


## Conciliación adicional realizada el 8 de diciembre de 2026

- Se corrigió `DATA-SAFETY-AUDIT-DRAFT.md`: ahora refleja que la integración Android con el backend de compras ya existe, pero el endpoint sigue vacío y las compras desactivadas.
- Se corrigió `backend/premium/README.md` para distinguir integración cliente ya escrita de despliegue Cloud aún pendiente.
- Se completó la revisión estática del límite de navegación WebView/puente nativo. No se modificó código de alarma ni configuración de backup porque la decisión de restauración de medios/preferencias afecta la experiencia del usuario y debe probarse antes de cambiarla.
- No se tocó `dream-clock-5.2.13-final-icon`, no se subió AAB a Play Console y no se habilitaron anuncios ni compras.


## Permisos Android: verificación estática final (8 de diciembre de 2026)

- El manifiesto de la candidata declara `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `USE_FULL_SCREEN_INTENT`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `VIBRATE`, `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_MEDIA_PLAYBACK`.
- `MainActivity.requestAlarmPermissions()` solicita notificaciones en Android 13+ y ofrece abrir el ajuste especial de pantalla completa en Android 14+ cuando falta.
- `ensureMultiAlarmPermissions()` verifica notificaciones, pantalla completa y permiso de alarmas exactas antes de aceptar la programación; si falta un permiso, informa y deriva al ajuste correspondiente.
- Esto confirma la implementación en el binario/código, no que el usuario ya haya concedido los permisos en cada teléfono ni que Google Play haya aprobado las declaraciones especiales. El titular debe completar la declaración de `USE_FULL_SCREEN_INTENT` y la de alarmas exactas que muestre Play Console. Google restringe `USE_EXACT_ALARM`; la candidata usa `SCHEDULE_EXACT_ALARM`, que el usuario concede desde Android.
- Referencia oficial revisada: https://support.google.com/googleplay/android-developer/answer/16558241?hl=es-419

## Instrucción de congelamiento hasta el fin de la prueba cerrada

No generar nuevas versiones ni cambiar el AAB/canal de testers durante estos 11 días salvo que el titular informe un fallo crítico. Mantener apagados anuncios y compras en la candidata hasta completar configuración externa, consentimiento, declaraciones y pruebas de compra. La compilación de preparación ya existe; los pasos de cuenta no se pueden ejecutar con la conexión GitHub disponible y no se deben simular.
