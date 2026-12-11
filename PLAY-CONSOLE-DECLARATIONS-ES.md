# DREAM CLOCK 5.2.14 — Borrador de declaraciones de Google Play

Fecha de preparación: 11 de diciembre de 2026  
Paquete: `com.cesarclaudioq.dreamclock`  
Versión candidata: `5.2.14` (`versionCode 23`)  
Rama: `dream-clock-5.2.14-working-app-monetization`

> Este documento prepara respuestas coherentes con el código inspeccionado. No significa que Google Play Console ya haya recibido o aprobado las declaraciones. La versión 5.2.13 usada por testers permanece en su rama estable y no debe actualizarse desde esta rama.

## 1. Permisos especiales de alarmas exactas

### Declaración técnica

El manifiesto de esta candidata usa:

- Android 12 y anteriores (API 32 o inferior): `SCHEDULE_EXACT_ALARM`, limitado con `android:maxSdkVersion="32"`. El usuario concede el acceso especial en «Alarmas y recordatorios».
- Android 13 y posteriores (API 33+): `USE_EXACT_ALARM`. Es la variante restringida para aplicaciones cuya función principal realmente es una alarma o temporizador.

El motor programa alarmas visibles para el usuario mediante `AlarmManager.setAlarmClock()`. La hora debe respetarse para despertar al usuario y disparar la pantalla de alarma aunque la aplicación no esté abierta. No se usa para publicidad, analítica ni tareas periódicas ocultas.

### Respuesta preparada para Play Console

- Funcionalidad: **aplicación de alarmas o temporizador**.
- Justificación: «DREAM CLOCK es una aplicación de reloj despertador y temporizador. El usuario configura una hora concreta y, opcionalmente, días de repetición. La aplicación debe ejecutar la alarma en ese momento preciso, incluso cuando está en segundo plano o el dispositivo está bloqueado. Si se retrasa, la función principal deja de cumplir su propósito. El permiso se utiliza exclusivamente para alarmas y temporizadores iniciados y configurados por el usuario».

`USE_EXACT_ALARM` es una autorización restringida y está sujeta a revisión. La justificación debe coincidir con la ficha de Play Store y con el uso real del producto. No se debe intentar presentar la app como una alarma si se cambia su función principal.

## 2. Permiso de pantalla completa

El manifiesto declara `USE_FULL_SCREEN_INTENT`. DREAM CLOCK lo usa exclusivamente para abrir `AlarmActivity` cuando se activa una alarma o termina el temporizador, con hora, personaje y controles para apagar o posponer.

### Respuesta preparada

- Funcionalidad: **establecer una alarma**.
- Justificación: «La pantalla completa se utiliza únicamente cuando se activa una alarma o termina un temporizador configurado por el usuario. Permite mostrar la hora, la animación seleccionada y los botones para apagar o posponer la alarma, incluso con el teléfono bloqueado. No se usa para anuncios, promociones ni mensajes no urgentes».

En Android 14 o posterior, si el acceso no está concedido, el código comprueba el estado y ofrece abrir la configuración de pantalla completa. Play Console debe revisar la declaración para conceder el acceso automáticamente cuando corresponda.

## 3. Servicio en primer plano: reproducción de audio

El servicio `AlarmSoundService` declara `android:foregroundServiceType="mediaPlayback"` y reproduce el sonido de alarma elegido por el usuario. También muestra una notificación persistente con acciones para posponer o apagar.

### Texto preparado para el formulario

- Tipo: **Media playback / reproducción de contenido multimedia**.
- Función: «Reproducir el sonido de una alarma o temporizador que el usuario programó».
- Por qué debe ejecutarse: «El audio debe continuar aunque la actividad principal no esté visible, para que el usuario oiga la alarma a la hora programada».
- Impacto si se demora: «La alarma puede sonar tarde y el usuario puede no despertarse a la hora elegida».
- Impacto si se interrumpe: «El usuario puede no escuchar la alarma. La notificación persistente permite apagarla o posponerla».

**Evidencia que debe adjuntar el titular:** una grabación real de DREAM CLOCK que muestre, dentro de la app, cómo se configura una alarma, cómo llega la hora, cómo empieza el audio y cómo se apaga o pospone desde la notificación/pantalla bloqueada. La grabación del chat no sustituye esa demostración.

## 4. Público objetivo y contenido

La intención del titular es publicar para niños, adolescentes y adultos. En Play Console deben elegirse únicamente los grupos de edad que realmente se pretende alcanzar según la ficha, los recursos gráficos y la experiencia de uso. No marcar el grupo de 5 años o menos salvo que el producto también esté diseñado y promocionado específicamente para esa edad.

Como se incluye público infantil, se deben revisar las reglas de Families para toda la experiencia: contenido, enlaces externos, compras, anuncios y SDK. La pantalla de edad actual presenta cuatro opciones neutrales: menor de 13, 13 a 17, 18 o más y prefiero no indicarlo.

## 5. Anuncios

- «La aplicación contiene anuncios»: **Sí**. El código contiene un banner de AdMob anclado en la parte inferior.
- Elegibilidad implementada: únicamente quien declara tener 18 años o más puede continuar al flujo UMP y, si el consentimiento lo permite, recibir solicitudes de anuncios.
- Menores de 18 años, edad no indicada o no configurada: no se inicializa el flujo de anuncios ni se solicita un anuncio.
- La pantalla de alarma no contiene anuncios.
- La configuración habitual de CI usa el identificador de prueba de Google. **No publicar el AAB de prueba como versión comercial.** El modo con el identificador comercial está detrás de una ejecución manual del workflow y solo debe utilizarse después de publicar y comprobar los mensajes UMP/Privacy & messaging aplicables en AdMob.

La declaración «Contiene anuncios» sigue siendo Sí aunque el AAB de prueba use un ID de prueba. No marcar que la app está libre de anuncios.

## 6. Seguridad de los datos — base para completar, no marcar a ciegas

### Datos propios de DREAM CLOCK

- No hay registro de cuenta de DREAM CLOCK.
- Horarios, alarmas, volumen, opciones visuales, selección de edad y archivos elegidos se guardan en el dispositivo.
- Los videos personales se copian al almacenamiento privado de la app; el código no los envía al Worker de compras.
- Para validar una compra, la app envía por HTTPS el paquete, el producto y el token de compra al Worker de Cloudflare. El Worker consulta Google Play; en D1 guarda el hash SHA-256 del token, producto, paquete, estado y referencia de pedido cuando Google la informa. No guarda el token original en claro ni datos de tarjeta.
- El backend se utiliza para verificar/ restaurar la compra y prevenir fraude. Cloudflare funciona como proveedor de infraestructura del servicio.

### Datos del SDK de Google Mobile Ads 25.5.0

La documentación oficial de la versión exacta del SDK enumera recopilación/compartición automática de:

- Dirección IP (puede estimar ubicación general).
- Interacciones con la app (apertura, toques y vistas de video).
- Diagnósticos (registros de fallos y datos de rendimiento).
- Identificadores de dispositivo/cuenta (Advertising ID, App Set ID y, cuando corresponda, otros identificadores).

Estos datos se usan para publicidad, analítica y prevención de fraude. La declaración definitiva debe corresponder al AAB que se publique y a la configuración real de UMP/AdMob.

### Categorías a revisar en el formulario

- Actividad de la aplicación: interacciones.
- Información y rendimiento de la aplicación: diagnósticos.
- Identificadores del dispositivo u otros IDs.
- Ubicación aproximada, si la clasificación del formulario recoge la IP usada para estimarla.
- Información financiera / historial de compras para los registros de compra que el servidor conserva.

La clasificación exacta de cada campo, sus propósitos, si se comparte con proveedores y si se procesa temporalmente debe verificarse contra el binario final, las prácticas actuales del SDK y la pantalla vigente de Play Console. No declarar «no se recopilan datos» ni «no se comparten datos» para una compilación que tenga AdMob o verificación remota de compras activos.

## 7. Política de privacidad y consentimiento

La política candidata está en `privacy.html`; la URL prevista es:

`https://cesarclaudioq-cell.github.io/dream-clock/privacy.html`

Antes de enviar a revisión, confirmar que esa URL pública muestra la última versión y que coincide con el AAB final. En AdMob, publicar y probar los mensajes UMP/Privacy & messaging para el EEE/Reino Unido y cualquier otra región aplicable. La integración UMP en el código no publica por sí sola los mensajes en la cuenta del titular.

## 8. Qué queda reservado al titular de la cuenta

1. Enviar las declaraciones de permisos especiales (alarmas exactas y pantalla completa) y responder a cualquier solicitud de evidencia de Google.
2. Completar Target audience and content, Families cuando corresponda, Contains ads, Data safety e IARC según el producto que se publicará.
3. Publicar y comprobar los mensajes de privacidad UMP de la cuenta AdMob y confirmar que los anuncios comerciales se sirven.
4. Proporcionar la grabación real de demostración del servicio de reproducción de alarma si Play Console la solicita.
5. Instalar la candidata desde Google Play con una cuenta añadida como License tester y completar la compra de prueba, verificación del Worker, desbloqueo y restauración. Para la primera prueba, usar el instrumento de prueba de Google Play: los License testers disponen de métodos de prueba que no cobran dinero real. No hace falta que el tester pague $5.000 reales para comprobar el flujo. El CI y la consulta del producto no sustituyen esa prueba física.

## Referencias oficiales

- Exact alarms y permisos Android: https://developer.android.com/develop/background-work/services/alarms
- Política de permisos restringidos y casos permitidos para `USE_EXACT_ALARM`: https://support.google.com/googleplay/android-developer/answer/16558241
- Pantalla completa y servicios en primer plano: https://support.google.com/googleplay/android-developer/answer/13392821
- Política Families: https://support.google.com/googleplay/android-developer/answer/9893335
- Declaración de datos de Google Mobile Ads 25.5.0: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Requisitos de nivel de API: https://support.google.com/googleplay/android-developer/answer/11926878

---
**Estado:** preparado en la rama de trabajo. Ninguna declaración se ha enviado ni se ha aprobado automáticamente por añadir permisos al manifiesto.
