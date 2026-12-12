# DREAM CLOCK 5.2.15 — guía de declaraciones para Google Play Console

**Candidata técnica:** 5.2.15, `versionCode 30`, `targetSdk 36`, `minSdk 24`.  
**Paquete oficial:** `com.cesarclaudioq.dreamclock`.  
**Paquete Preview paralelo:** `com.cesarclaudioq.dreamclock.preview2`.  
**Rama:** `dream-clock-5.2.15-stable-premium-candidate`.

Este es un borrador basado en el código inspeccionado. No significa que Play Console haya recibido o aprobado las declaraciones, ni que este AAB se haya subido.

## 1. Alarmas exactas — USE_EXACT_ALARM

El manifiesto declara `USE_EXACT_ALARM` para Android 13+ y `SCHEDULE_EXACT_ALARM` limitado a API 32 para Android 12 y anteriores.

**Caso de uso propuesto:** aplicación de alarma o temporizador.

**Justificación propuesta:**

> DREAM CLOCK es una aplicación de reloj despertador y temporizador. La persona usuaria configura una hora exacta y los días de repetición. La aplicación utiliza alarmas exactas para activar esa alarma o temporizador en el momento elegido, incluso cuando la aplicación principal no está abierta o el teléfono está bloqueado. Si Android aplaza la alarma, la persona puede no despertarse a la hora programada y la función principal de la aplicación no se cumpliría. El permiso no se utiliza para publicidad, analítica ni tareas ocultas.

La elegibilidad de `USE_EXACT_ALARM` está restringida y sujeta a revisión de Google. La ficha debe presentar claramente la función principal de alarma/temporizador.

## 2. Pantalla completa — USE_FULL_SCREEN_INTENT

El manifiesto declara `USE_FULL_SCREEN_INTENT` para mostrar `AlarmActivity` al activarse una alarma o finalizar un temporizador.

**Caso de uso:** establecer una alarma.

**Justificación propuesta:**

> Cuando llega la hora de una alarma o finaliza un temporizador configurado por la persona usuaria, DREAM CLOCK muestra una pantalla urgente con hora, personaje o video elegido y acciones para apagar o posponer. Se activa únicamente por una alerta programada por el usuario. No se utiliza para anuncios, promociones ni mensajes no urgentes.

La declaración debe revisarse en Android 14+ y en Play Console; la presencia del permiso en el manifiesto no garantiza su aprobación.

## 3. Servicio en primer plano — mediaPlayback

El manifiesto declara `AlarmSoundService` como `mediaPlayback`, con `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_MEDIA_PLAYBACK`.

**Descripción propuesta:**

> DREAM CLOCK reproduce el sonido elegido por el usuario cuando se activa una alarma o termina un temporizador. El servicio de reproducción en primer plano mantiene el audio aunque la actividad principal esté cerrada o el teléfono bloqueado. La notificación persistente permite identificar la alarma y detenerla o posponerla.

**Video requerido:** grabar el flujo real en un Android: abrir DREAM CLOCK, programar una alarma, dejar la app en segundo plano o bloquear el teléfono, mostrar el inicio del sonido/aviso y apagar o posponer. El video revisado anteriormente no mostraba ese flujo completo; no debe enviarse como evidencia para esta declaración.

## 4. Nivel de API

- `targetSdk 36` — API 36.
- `minSdk 24` — Android 7.0 o posterior.
- Nombre visible: `5.2.15`; código: `30`.

CI comprueba la identidad del paquete y la versión. Un build verde no equivale a aprobación o publicación de Google Play.

## 5. Público objetivo y edad

La intención de producto es servir a niños, adolescentes y adultos. La pantalla local ofrece cuatro opciones neutrales: menor de 13 años, 13 a 17 años, 18 años o más, y prefiero no indicarlo.

La selección es una **declaración voluntaria de grupo de edad**, no una verificación de identidad. DREAM CLOCK no solicita ni procesa una fecha de nacimiento completa. Conserva localmente la categoría elegida. La pantalla no presenta una opción como recomendada.

En **Target audience and content**, declarar solo los grupos realmente alcanzados según diseño, contenido y promoción. Si se incluye cualquier grupo infantil, revisar los requisitos de Families para toda la app, sus SDK, enlaces externos, compras, anuncios y ficha de tienda.

## 6. Anuncios y consentimiento

- **Contains ads / Contiene anuncios:** Sí. El proyecto incluye Google Mobile Ads SDK y banner.
- Solo quien declara tener 18 años o más puede iniciar UMP y ser elegible para solicitudes de anuncios.
- Menores de 18, edad no configurada y quienes prefieren no indicarla no generan solicitudes publicitarias.
- El manifiesto elimina `MobileAdsInitProvider` para impedir la inicialización automática antes de la selección de edad.
- UMP debe permitir solicitudes antes de cargar un banner.
- No hay anuncios en la pantalla de alarma.
- Los builds automáticos utilizan el ID de banner de prueba de Google. El modo LIVE requiere elección manual después de revisar consentimiento y políticas.

La declaración «Contiene anuncios» sigue siendo **Sí**, incluso en una compilación que use IDs de prueba.

**Pendiente del titular en AdMob:** configurar, publicar y probar los mensajes UMP de consentimiento y privacidad para EEE/Reino Unido y otras regiones aplicables. El código UMP no publica automáticamente los mensajes en la cuenta de AdMob. Antes de activar anuncios, confirmar la versión exacta de GMA en el SDK Index vigente y los requisitos de Families para los públicos declarados.

## 7. Seguridad de los datos — base de revisión

La declaración definitiva debe describir el AAB que realmente se distribuya y el comportamiento de todos sus SDK. La inspección estática no sustituye una comprobación de tráfico real.

**Datos locales:**
- Alarmas, repetición, volumen, tonos, recordatorios, mascotas, accesorios, escenarios, preferencias y grupo de edad elegido se guardan en el dispositivo.
- Las imágenes, música y videos que el usuario elige se copian a directorios privados de la aplicación.
- El código de verificación Premium no sube esos archivos al Worker.
- No se necesita una cuenta propia de DREAM CLOCK para las funciones principales.

**Compras:**
- La aplicación transmite por HTTPS al Worker el paquete, producto y token de compra para consultar Google Play.
- El Worker verifica con Google Play Developer API.
- Cloudflare D1 conserva el hash SHA-256 del token, producto, paquete, estado y referencia de pedido cuando está disponible; no conserva el token original en claro.
- Google Play procesa el método de pago; DREAM CLOCK no recibe los datos completos de la tarjeta.

**Google Mobile Ads / UMP:**
- Cuando el usuario declara edad adulta y UMP permite anuncios, GMA puede procesar IP/ubicación aproximada, interacciones, diagnósticos/rendimiento e identificadores del dispositivo, según la divulgación de Google y el consentimiento.
- La ficha Data safety debe confirmar categorías, finalidades y compartición según los SDK y servicios realmente incluidos en el AAB.

**Auto Backup — decisión pendiente:**
- El manifiesto declara `android:allowBackup="true"`.
- No se agregaron exclusiones específicas para carpetas privadas de audio, imágenes y videos.
- Según los ajustes del dispositivo y del usuario, Android puede incluir datos de la app en copias de seguridad o transferencias del sistema.
- La política de privacidad de esta candidata ya informa esa posibilidad.
- Antes de cerrar Data safety, decidir si se conserva Auto Backup o si se excluyen medios privados mediante reglas XML probadas. No cambiar esto sin probar restauración de alarmas, audio y video.

No declarar «no se recopilan datos» o «no se comparten datos» sin conciliar GMA, Billing, Cloudflare y la configuración de backup del AAB final.

## 8. Estado actual de Cloudflare y Google Play Billing

GitHub Actions run #78 (11/12/2026, ID `48800478472`) confirmó el despliegue/reutilización del Worker `dream-clock-premium` y de la D1 existente. La ejecución comprobó:
- `/health`: servicio disponible.
- `/ready`: D1 y OAuth de la cuenta de servicio correctos.
- `/play-product-check`: `pack_premium_dream_clock` existe, tiene una opción de compra única activa compatible y `AR` figura en las regiones con precio/disponibilidad.

El chequeo no devuelve el importe localizado. El importe que verá cada tester debe comprobarse mediante Google Play Billing en un dispositivo instalado desde el canal de prueba.

**Corrección necesaria antes de habilitar ventas:** el Worker que está desplegado responde con claves antiguas (`premium_pets`, `premium_themes`, `premium_accessories`, `custom_alarm_videos`), mientras que el cliente Android usa `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack` y `dreamclock_alarm_video`. La fuente del Worker en esta candidata y sus pruebas unitarias ya están alineadas con Android. Falta el redepliegue manual protegido desde esta rama.

Las compilaciones automáticas mantienen las compras apagadas. Solo un dispatch explícito en modo License Tester puede habilitarlas, y primero verifica `/ready` y `/play-product-check`.

## 9. Prueba Premium pendiente

Después del redepliegue alineado:

1. Incluir la cuenta tester en License testing y en el canal de prueba correspondiente.
2. Subir el AAB candidato al canal Alpha/closed testing y distribuirlo por Google Play.
3. Instalar desde Google Play (no APK Preview ni sideload).
4. Confirmar que Google Play devuelve el precio localizado.
5. Completar una compra de prueba mediante License Tester.
6. Confirmar `verified=true`, los cuatro derechos Premium y restauración.
7. Confirmar que compras pendientes/canceladas no desbloquean y que reembolsos/anulaciones se procesan correctamente.

## 10. Ficha y otras declaraciones

- Completar IARC según contenido y funciones reales.
- En App access, indicar que no se necesita cuenta propia de DREAM CLOCK para las funciones principales.
- Marcar «Contiene anuncios».
- Completar Target audience and content y Families cuando corresponda.
- Publicar la política de privacidad en una URL pública que coincida con el binario final.
- Confirmar icono, capturas, descripción, email de soporte, países y perfil de pagos.

## 11. Acciones que requieren al titular

1. En GitHub Actions, ejecutar `DREAM CLOCK Premium Cloudflare Candidate Checks` en esta rama y elegir `DEPLOY_DREAM_CLOCK_PREMIUM`. Eso actualiza el Worker existente; no recrea la base D1.
2. Ejecutar el Android workflow en modo License Tester después de que el Worker pase las comprobaciones.
3. Subir el AAB al canal de prueba, instalar desde Google Play y probar compra, precio, derechos Premium y restauración.
4. Grabar el video real para la declaración de servicio en primer plano.
5. Resolver la decisión de Auto Backup, y enviar las declaraciones finales de Play Console.
6. Publicar los mensajes UMP de AdMob y activar IDs reales solo después de revisar consentimiento y políticas.

Los secretos ya se utilizan mediante GitHub Actions; no es necesario compartirlos por chat.

## Referencias oficiales

- Permisos de alarmas exactas y pantalla completa: https://support.google.com/googleplay/android-developer/answer/16558241
- Alarmas exactas en Android: https://developer.android.com/develop/background-work/services/alarms
- Servicios en primer plano: https://developer.android.com/about/versions/14/changes/fgs-types-required
- Target API: https://support.google.com/googleplay/android-developer/answer/11926878
- Google Mobile Ads Data disclosure: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Pruebas de Google Play Billing: https://developer.android.com/google/play/billing/test

---
**Estado:** borrador técnico de 5.2.15 / code 30. No enviado ni aprobado por Google Play.
