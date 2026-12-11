# DREAM CLOCK 5.2.14 — guía de declaraciones para Google Play Console

**Candidata que coincide con el video:** 5.2.14, `versionCode 29`, `targetSdk 36`.  
**Paquete:** `com.cesarclaudioq.dreamclock`.  
**Rama:** `dream-clock-5.2.14-release-readiness`.

Este documento deja preparadas las respuestas y evidencias. No significa que Play Console ya haya recibido o aprobado ninguna declaración.

## 1. Alarmas exactas — `USE_EXACT_ALARM`

En el manifiesto de esta candidata están declarados:

- Android 13 y posteriores: `USE_EXACT_ALARM`.
- Android 12 y anteriores: `SCHEDULE_EXACT_ALARM` con `android:maxSdkVersion="32"`.

El permiso restringido `USE_EXACT_ALARM` solo es admisible cuando la función principal, visible para el usuario, realmente es una alarma o temporizador. DREAM CLOCK permite programar alarmas a una hora y días concretos, así que la declaración debe describir esa función central y no usos secundarios.

**Caso de uso para Play Console:** aplicación de alarma o temporizador.

**Justificación propuesta:**

> DREAM CLOCK es una aplicación de reloj despertador y temporizador. El usuario configura una hora exacta y, cuando corresponde, los días de repetición. La aplicación utiliza alarmas exactas exclusivamente para activar esa alarma o temporizador en el momento elegido, incluso si la aplicación no está abierta o el teléfono está bloqueado. Si el sistema aplaza la alarma, el usuario puede no despertarse a la hora programada y la función principal de la aplicación no se cumpliría. El permiso no se utiliza para publicidad, analítica ni tareas ocultas.

Google considera `USE_EXACT_ALARM` un permiso restringido y revisa la declaración. La ficha de Play debe presentar DREAM CLOCK claramente como una app de alarmas/temporizador; no se debe justificar con funcionalidades que no sean la finalidad principal.

## 2. Pantalla completa — `USE_FULL_SCREEN_INTENT`

El manifiesto declara `USE_FULL_SCREEN_INTENT`. La aplicación lo utiliza para mostrar `AlarmActivity` al activarse una alarma o terminar un temporizador, incluso sobre la pantalla bloqueada.

**Caso de uso:** establecer una alarma.

**Justificación propuesta:**

> Cuando llega la hora de una alarma o finaliza un temporizador configurado por el usuario, DREAM CLOCK muestra la pantalla de alarma con la hora, el personaje o video elegido y las acciones para apagar o posponer. Es una alerta urgente, iniciada por el usuario al programar la alarma. La pantalla completa no se usa para anuncios, promociones ni mensajes no urgentes.

Android 14+ y Google Play restringen este permiso a apps cuya función principal sea establecer alarmas o gestionar llamadas. Play Console puede revisar la elegibilidad; no basta con que el permiso aparezca en el manifiesto.

## 3. Servicio en primer plano — `mediaPlayback`

El manifiesto declara `AlarmSoundService` con `android:foregroundServiceType="mediaPlayback"`, junto con `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_MEDIA_PLAYBACK`. El servicio reproduce el sonido de una alarma/temporizador en segundo plano y muestra una notificación persistente con botones para apagar o posponer.

**Tipo que corresponde declarar:** `mediaPlayback`.  
**Caso de uso:** reproducción de audio en segundo plano.

**Descripción propuesta:**

> DREAM CLOCK reproduce el sonido seleccionado por el usuario cuando se activa una alarma o finaliza un temporizador. El servicio en primer plano mantiene el audio audible aunque la actividad principal esté cerrada o el teléfono bloqueado. La notificación persistente permite identificar la alarma y detenerla o posponerla.

**Impacto si el sistema aplaza el inicio:**

> La alarma puede comenzar tarde o no sonar al horario seleccionado, y el usuario puede no despertarse a la hora prevista.

**Impacto si el sistema interrumpe la reproducción:**

> La alerta audible se detiene y el usuario puede no percibir que la alarma está activa. La aplicación ofrece controles visibles para apagar o posponer.

**Video obligatorio:** Play pide un enlace a una demostración real que muestre los pasos del usuario para activar esta función. El video debe mostrar en un Android: abrir DREAM CLOCK, programar una alarma, dejar la app en segundo plano o bloquear el teléfono, observar el inicio del sonido/aviso y apagar o posponer. El video de la conversación que revisamos no muestra ese flujo de la aplicación y no debe usarse como evidencia. El titular debe grabar el flujo real con la app candidata y pegar el enlace en el formulario; no se debe inventar un enlace.

## 4. Nivel de API y compatibilidad

- `targetSdk 36`: Android 16 / API 36. Para nuevas apps y actualizaciones presentadas desde el 31 de agosto de 2026, Google Play exige API 36 o superior.
- `minSdk 24`: la app sigue siendo instalable desde Android 7.0.
- Versión visible: `5.2.14`; código de versión: `29`.

El target API 36 cumple el mínimo actual de envío, pero no significa que Google haya aprobado la publicación.

## 5. Público objetivo y contenido

La intención del producto es servir a niños, adolescentes y adultos. La pantalla de inicio de la candidata solicita la fecha de nacimiento para calcular el grupo de edad en el dispositivo; la fecha completa se procesa temporalmente y no se guarda ni se transmite a DREAM CLOCK. Solo se conserva la categoría derivada.

En **Target audience and content**, seleccioná solo los grupos de edad que realmente se pretende alcanzar según el diseño, las ilustraciones, el contenido y la promoción del producto. No marques 5 años o menos salvo que la app también esté diseñada y promocionada para ese grupo. Si se marca algún grupo infantil, revisá las declaraciones y requisitos de Families para todos los SDK, enlaces externos, compras y anuncios.

La pantalla de edad debe permanecer neutral y no presentar una opción como recomendada o más conveniente.

## 6. Anuncios

- **Contains ads / Contiene anuncios:** Sí. La app incluye integración de Google Mobile Ads y un banner.
- Los anuncios se solicitan solamente si la categoría de edad local calculada indica 18 años o más y UMP permite solicitarlos.
- No se solicitan anuncios a menores de 18, grupo desconocido o edad no indicada.
- En el código actual, tanto la creación de `ConsentInformation` de UMP como la inicialización manual de GMA ocurren solo después de que el filtro local de edad identifica a un usuario adulto. El manifiesto fusionado del AAB elimina `MobileAdsInitProvider` para impedir la inicialización automática antes del filtro.
- En el manifiesto fusionado del AAB anterior se detectó el proveedor de inicialización automática MobileAdsInitProvider. La candidata actual elimina ese proveedor mediante la regla de manifest merger para que el SDK no se inicialice antes de la selección neutral de edad y del flujo UMP. La inicialización manual de MobileAds permanece dentro de DreamClockAds y solo se ejecuta para el grupo adulto después de que UMP indique que pueden solicitarse anuncios.
- El permiso AD_ID sigue en el manifiesto fusionado porque es necesario para las sesiones publicitarias adultas. Debe comprobarse que no hay transmisión de Advertising ID desde menores o usuarios de edad desconocida; la pantalla neutral y la barrera de inicialización son parte de ese control.
- No hay anuncios en la pantalla de alarma.
- Los builds normales de prueba usan el identificador de banner de prueba de Google. La versión comercial debe construirse con el modo LIVE solo después de publicar y probar los mensajes de consentimiento de AdMob/UMP para las regiones aplicables.

La declaración «Contiene anuncios» sigue siendo **Sí**, aunque un build de prueba use el ID de prueba de Google. No marcar «sin anuncios».

**Audiencia mixta / Families:** la candidata usa GMA `play-services-ads:25.5.0`. La lista oficial de Google Play muestra Google AdMob `play-services-ads` desde la versión 19.0.0 como SDK de anuncios autocertificado para Families y enlaza al SDK Index para comprobar el estado de cada versión. La versión 25.5.0 es posterior a ese umbral, pero antes de publicar hay que confirmar que 25.5.0 aparece con estado compatible en el SDK Index vigente. De todos modos, la lógica de DREAM CLOCK no solicita anuncios a menores de 18 años ni a usuarios de edad desconocida/no indicada; no se solicita tratamiento publicitario ni se inicializa UMP/GMA para esos grupos. La audiencia objetivo en Play Console debe incluir todos los rangos que realmente promociona y para los que fue diseñada la app. Si se incluyen niños menores de 13 años, se aplican los requisitos de Families al conjunto de la app, no solo a los anuncios.

**Pendiente dentro de AdMob:** en Privacy & messaging, configurar, publicar y probar los mensajes de consentimiento requeridos para el EEE/Reino Unido y otras regiones aplicables. La integración UMP en el código no publica automáticamente esos mensajes en la cuenta.

## 7. Seguridad de los datos — base para completar el formulario

La declaración final debe describir el AAB que se envíe y el comportamiento real de sus SDK y servicios. La auditoría estática del código no sustituye la comprobación de tráfico real.

### Datos que DREAM CLOCK guarda o transmite

- Alarmas, preferencias de reloj, grupo de edad derivado y archivos elegidos por el usuario: se guardan en el dispositivo.
- Fecha de nacimiento completa: se procesa temporalmente en el dispositivo; no se guarda ni se envía a los servidores de DREAM CLOCK.
- Videos, imágenes y audio elegidos: se copian al almacenamiento privado de la app; el código de verificación de compras no los envía al Worker.
- Para validar una compra, la app envía por HTTPS al Worker de Cloudflare el paquete, el producto y el token de compra. El Worker consulta Google Play. En D1 se guarda el hash SHA-256 del token, el paquete, producto, estado y el ID de pedido cuando Google lo proporciona; el token original no se guarda en claro. No se reciben datos completos de tarjetas.
- El manifiesto permite respaldo automático (`allowBackup=true`). Android puede administrar copia/restauración de datos de la app según la configuración del dispositivo y del usuario; el titular debe mantener esa conducta reflejada en la política final.

### Datos del SDK de Google Mobile Ads 25.5.0

La documentación de Google para la versión 25.5.0 indica recopilación/compartición automática de categorías como:

- dirección IP (puede utilizarse para estimar ubicación general);
- interacciones con la aplicación (aperturas, toques y vistas);
- información de diagnóstico y rendimiento;
- identificadores del dispositivo o cuenta, como Advertising ID y App Set ID.

Google declara cifrado TLS en tránsito. Para este SDK, revisá en el formulario las categorías de actividad de la app, diagnósticos, identificadores y ubicación aproximada cuando corresponda. Para el backend de compras revisá la categoría de historial de compras/ información financiera según los campos realmente conservados y propósitos. No declares «no se recopilan datos» ni «no se comparten datos» sin conciliar los SDK y servicios activos del AAB final.

## 8. Calificación de contenido, acceso y ficha

- Completar IARC respondiendo con honestidad al contenido y las funciones de la app.
- En App access, indicar que no se necesita cuenta propia de DREAM CLOCK para las funciones principales. Explicar acceso a las funciones Premium si el revisor necesita probarlas.
- Marcar que contiene anuncios.
- Confirmar que la política de privacidad está publicada en una URL pública y coincide con la versión distribuida.
- La app ofrece una compra única no consumible llamada `pack_premium_dream_clock`; el pago lo gestiona Google Play.

## 9. Compra Premium: última prueba necesaria

El Worker `dream-clock-premium` y la base D1 `dream-clock-premium` ya aparecen desplegados en GitHub Actions. El chequeo de producto informó una opción de compra regional activa en Argentina a $5.000 ARS. Eso confirma existencia y consulta de precio, no una compra de extremo a extremo.

**Prueba que falta:**

1. Añadir la cuenta Google del tester a License testing en Play Console, además de incluirla en el canal de prueba correspondiente.
2. Instalar la candidata desde Google Play (no por APK Preview ni sideload).
3. Usar el método de compra de prueba de License tester para no cobrar dinero real en la primera verificación.
4. Confirmar que el Worker devuelve `verified=true`, que la app desbloquea mascotas/escenarios/accesorios/videos personales Premium y que restaurar mantiene el acceso.
5. Probar compra pendiente/cancelada y confirmar que no desbloquea antes de la confirmación del servidor.

No hace falta que el tester pague $5.000 reales para probar el funcionamiento inicial de la integración.

## 10. Lo que todavía requiere al titular de Play Console / AdMob

1. Enviar las declaraciones de alarmas exactas, pantalla completa y servicio en primer plano.
2. Adjuntar el video real de demostración de `mediaPlayback`.
3. Completar Target audience and content, Families cuando corresponda, Contains ads, Data safety e IARC.
4. Publicar y probar UMP/Privacy & messaging en AdMob.
5. Completar la compra con License tester y las pruebas físicas de alarma con el AAB instalado desde Google Play.
6. Después de validar, enviar el AAB a revisión. La aprobación y disponibilidad pública dependen de Google.

## Referencias oficiales

- Política de permisos de alarmas exactas y pantalla completa: https://support.google.com/googleplay/android-developer/answer/16558241
- Guía Android de alarmas exactas: https://developer.android.com/develop/background-work/services/alarms
- Declaración de servicios en primer plano y pantalla completa: https://support.google.com/googleplay/android-developer/answer/13392821
- Tipos de servicios en primer plano Android 14+: https://developer.android.com/about/versions/14/changes/fgs-types-required
- Requisitos de target API: https://support.google.com/googleplay/android-developer/answer/11926878
- Divulgación Google Mobile Ads 25.5.0: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Pruebas de Google Play Billing: https://developer.android.com/google/play/billing/test

---
**Estado de este documento:** borrador preparado en la rama versionCode 29. No equivale a una declaración enviada o aprobada en Play Console.
