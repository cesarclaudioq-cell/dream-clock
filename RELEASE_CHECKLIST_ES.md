# DREAM CLOCK 5.2.14 — Preparación para publicación pública

Actualizado: 11 de diciembre de 2026. Documento de trabajo; no sustituye asesoramiento legal ni la revisión final de Google Play.

## Estado comprobado en la rama de preparación

- [x] Paquete de producción: `com.cesarclaudioq.dreamclock`.
- [x] `versionCode 28`; `targetSdk 36`; `compileSdk 36`; `minSdk 24`.
- [x] Permisos declarados: INTERNET, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, USE_FULL_SCREEN_INTENT, POST_NOTIFICATIONS, WAKE_LOCK, VIBRATE, FOREGROUND_SERVICE y FOREGROUND_SERVICE_MEDIA_PLAYBACK.
- [x] La app solicita notificaciones y guía al usuario a los ajustes de pantalla completa y alarmas exactas cuando son necesarios.
- [x] El selector nativo de Android permite elegir audio, imágenes y videos; no se declara acceso general al almacenamiento.
- [x] Google Play Billing integrado para una compra única y verificación mediante Cloudflare.
- [x] Google Mobile Ads SDK y UMP integrados. Las compilaciones ordinarias de CI siguen usando anuncios de prueba.
- [x] No se requiere crear una cuenta propia de DREAM CLOCK.
- [x] El motor nativo de alarmas, temporizador y receptores está protegido por una comprobación del workflow.
- [x] El texto del selector de edad se ajustó para no sugerir que una respuesta obtiene ventajas publicitarias.

## Declaraciones que requieren completar en Google Play Console

Ruta: **Política y programas > Contenido de la aplicación**.

### 1. Información de la aplicación

- [ ] **Política de privacidad:** URL https://cesarclaudioq-cell.github.io/dream-clock/privacy.html. La versión revisada de esta rama debe publicarse en GitHub Pages y verificarse públicamente antes de enviar a revisión.
- [ ] **Anuncios:** declarar que la aplicación contiene anuncios. La integración de AdMob existe; que los anuncios estén limitados a mayores de 18 años no significa que la app esté libre de anuncios.
- [ ] **Público objetivo:** el producto se diseñó para niños, adolescentes y adultos. Declarar los rangos que realmente se pretende admitir. Incluir niños activa los requisitos de Families.
- [ ] **Clasificación de contenido (IARC):** completar el cuestionario según las funciones y el contenido reales.
- [ ] **Acceso a la aplicación:** indicar que no hace falta iniciar sesión ni una cuenta para probar las funciones principales.
- [ ] **USE_FULL_SCREEN_INTENT:** declarar que la función principal es configurar y mostrar alarmas; justificar que la pantalla completa muestra la alarma y sus controles cuando suena.
- [ ] **Servicios en primer plano:** si Play Console muestra una declaración para `mediaPlayback`, explicar que reproduce el sonido de la alarma en segundo plano o con el dispositivo bloqueado.

### 2. Seguridad de los datos

- [ ] Completar el formulario según el AAB final y todos los SDK, no solo el código propio.
- [ ] La guía de Google Mobile Ads indica que el SDK puede recopilar dirección IP, interacciones con la app, diagnósticos e identificadores de dispositivo/cuenta (Advertising ID y App Set ID).
- [ ] Declarar finalidades reales: publicidad, medición/analítica, prevención de fraude, funcionamiento y verificación de compras, según corresponda.
- [ ] Revisar datos de compra enviados al backend: paquete, producto, token recibido para verificación, hash del token guardado, estado y referencia de pedido cuando Google la devuelve.
- [ ] Indicar correctamente el cifrado en tránsito (HTTPS/TLS).
- [ ] No declarar datos de tarjeta si la app nunca accede a ellos y Google Play procesa el pago.
- [ ] Indicar el mecanismo de solicitud de acceso/eliminación por correo si el formulario lo requiere. DREAM CLOCK no crea cuentas propias.

### 3. Permisos y alarmas

- [ ] Justificar USE_FULL_SCREEN_INTENT como permiso esencial para la función de alarma.
- [ ] Justificar SCHEDULE_EXACT_ALARM: las alarmas y temporizadores deben activarse a la hora elegida; Android solicita acceso especial cuando corresponde.
- [ ] Probar en Android 13 o posterior el permiso de notificaciones y el funcionamiento de la alarma cuando se concede.
- [ ] Probar en Android 14 o posterior el permiso de pantalla completa y alarmas exactas.
- [ ] Verificar sonido, pantalla de alarma y controles con el teléfono bloqueado.
- [ ] Verificar que nunca se muestre el banner en la pantalla de alarma.

### 4. AdMob y protección de menores

- [ ] Confirmar en AdMob que DREAM CLOCK está registrada con el App ID integrado.
- [ ] Crear/publicar los mensajes de privacidad y consentimiento UMP para las regiones aplicables, incluyendo EEE/Reino Unido/Suiza.
- [ ] Confirmar el punto de entrada de opciones de privacidad cuando UMP lo requiera.
- [ ] Mantener anuncios desactivados para menores y edades no declaradas, según la implementación actual.
- [ ] Si se incluyen niños en el público objetivo, revisar la política Families y la lista vigente de SDK de anuncios autocertificados. No activar anuncios comerciales hasta validar esta configuración.
- [ ] No cambiar a anuncios comerciales desde GitHub Actions hasta revisar mensajes UMP, público objetivo y declaraciones de Play Console.

### 5. Ficha de Play Store y publicación

- [ ] Revisar nombre, descripción breve y completa, categoría, icono, capturas y gráfico promocional.
- [ ] Confirmar correo de soporte y sitio web/contacto.
- [ ] Revisar países, precio de la app (gratuita) y producto Premium de compra única.
- [ ] Completar prueba cerrada y prueba de compra antes de producción.
- [ ] Subir el AAB de producción correcto, con paquete definitivo y firma de carga correcta.
- [ ] Resolver advertencias y errores de Play Console; enviar a revisión cuando no queden declaraciones obligatorias pendientes.

## Acciones que requieren al titular de la cuenta

1. Confirmar las declaraciones legales y de público en Play Console.
2. Publicar o confirmar mensajes de consentimiento en AdMob.
3. Confirmar datos de contacto, pagos, impuestos y países.
4. Autorizar el envío a revisión y la publicación pública.

## Fuentes oficiales

- API objetivo: https://support.google.com/googleplay/android-developer/answer/11926878
- Preparar app para revisión: https://support.google.com/googleplay/android-developer/answer/9859455
- Política de datos del usuario: https://support.google.com/googleplay/android-developer/answer/10144311
- Política Families: https://support.google.com/googleplay/android-developer/answer/9893335
- Alarmas exactas y pantalla completa: https://support.google.com/googleplay/android-developer/answer/16558241
- UMP: https://developers.google.com/admob/android/privacy
- Divulgación de datos de Google Mobile Ads: https://developers.google.com/admob/android/privacy/play-data-disclosure
