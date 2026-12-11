# DREAM CLOCK 5.2.14 — Borrador de Seguridad de los datos (AAB code 29)

**Estado: borrador técnico; NO enviar todavía en Play Console.**  
Fecha de revisión: 11 de diciembre de 2026.  
Candidata revisada: 5.2.14 / versionCode 29 / targetSdk 36 / package `com.cesarclaudioq.dreamclock`.  
Rama: `dream-clock-5.2.14-release-readiness`.  
AAB de referencia: GitHub Actions Android build #582, artifact `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, ID `16552027523`.

Este documento deriva del código de la candidata y de las declaraciones oficiales de los SDK. No sustituye la comprobación de tráfico real del AAB ni las respuestas finales del titular. Google Play exige incluir datos transmitidos fuera del dispositivo por la aplicación o por SDKs, aunque se envíen directamente a un tercero; los datos gestionados exclusivamente en el dispositivo no se consideran recopilados por la app bajo esa definición. El desarrollador es responsable de verificar toda la cadena de SDKs y servicios.

**Nota de compilación:** el AAB #582 citado arriba precede al último bloqueo seguro de compras. En la fuente actual, los builds automáticos dejan la compra deshabilitada; la compilación con Billing habilitado requiere un dispatch manual y pasa primero las comprobaciones del Worker. Este borrador describe el conjunto de datos del producto comercial previsto (AdMob para adultos y verificación Premium), no una afirmación de que el AAB #582 ya esté listo para venta pública.

## 1. Resumen ejecutivo

La candidata utiliza tres flujos distintos:

1. **AdMob / Google Mobile Ads SDK Legacy 25.5.0 y UMP 4.0.0.** El código de la versión 29 solo permite inicializar y solicitar anuncios después de que el usuario indique tener 18 años o más y UMP permita solicitar anuncios. No hay solicitudes publicitarias para menores de 18, edad desconocida o no indicada. El AAB #582 fue inspeccionado: el proveedor automático `MobileAdsInitProvider` está ausente del manifiesto fusionado; la inicialización queda en una llamada manual posterior al filtro de edad y UMP. El AAB de prueba utiliza la unidad de anuncios de prueba de Google, pero la futura versión comercial utilizará la unidad del titular. Además, UMP ahora se instancia de forma diferida: `UserMessagingPlatform.getConsentInformation()` solo se invoca después de que `ageAllowsAds()` identifica el grupo adulto; la pantalla/estado de menores, desconocidos y edad no indicada no instancia UMP ni GMA.
2. **Google Play Billing 9.1.0 y Cloudflare Workers + D1.** Cuando el usuario compra o restaura Premium, la aplicación transmite por HTTPS al Worker el token de compra, package name e ID de producto. El Worker consulta Google Play Developer API y conserva en D1 el hash SHA-256 del token, el producto, paquete, estado, ID de pedido cuando Google lo proporciona y marcas de tiempo.
3. **Datos locales y contenido del usuario.** Horarios de alarma, preferencias, grupo de edad derivado y copias privadas de música, imágenes y videos elegidos se almacenan localmente. El código de la app no transmite esos archivos al Worker Premium. Sin embargo, el manifiesto conserva `android:allowBackup="true"` y no incluye reglas XML de exclusión; Android Auto Backup puede incluir archivos de `getFilesDir()` y SharedPreferences si la función de copia de seguridad del sistema está habilitada. Esta conducta debe estar representada en la política y revisarse antes de afirmar que todos los medios permanecen únicamente en el dispositivo.

## 2. Tipos de datos que probablemente deben declararse

| Categoría de Play Console | Tipo de dato | ¿La app/SDK lo transmite fuera del dispositivo? | Origen y uso | Compartición |
|---|---|---|---|---|
| Location | Approximate location | Sí, mediante GMA cuando se inicializa y solicita anuncios | GMA 25.5.0 recoge IP, que Google puede usar para estimar ubicación general | Google Mobile Ads comparte automáticamente con Google para anuncios, analítica y prevención de fraude |
| App activity | App interactions | Sí, mediante GMA cuando se solicitan anuncios | Aperturas de la app, toques y vistas/interacciones de producto según la divulgación de GMA | Google Mobile Ads comparte automáticamente con Google para anuncios, analítica y prevención de fraude |
| App info and performance | Diagnostics (y crash logs cuando correspondan) | Sí, mediante GMA | Rendimiento de la app/SDK, como tiempo de inicio, bloqueos, fallos y consumo de energía | Google Mobile Ads comparte automáticamente con Google para anuncios, analítica y prevención de fraude |
| Device or other IDs | Device or other IDs | Sí, mediante GMA; la recopilación del Advertising ID es opcional según Google | Android Advertising ID, App Set ID y otros identificadores relacionados con cuentas del dispositivo, según disponibilidad | Google Mobile Ads comparte automáticamente con Google para anuncios, analítica y prevención de fraude |
| Financial info | Purchase history | Sí, en el flujo de compra/restauración Premium | La app envía token de compra, ID de producto y package name a Cloudflare para que el servidor verifique la transacción con Google Play. D1 guarda hash del token, producto, paquete, estado, order ID cuando existe y fechas técnicas | Cloudflare procesa esos datos como proveedor del servicio de verificación de DREAM CLOCK. Revisar la excepción de proveedor de servicios de Play; no marcarlo como compartición con fines propios de Cloudflare si solo actúa por cuenta del desarrollador |

**No declarar User payment info (número de tarjeta) como dato recogido por DREAM CLOCK:** Google Play procesa el método de pago directamente y el código de DREAM CLOCK no recibe números completos de tarjeta. Google indica que no hace falta declarar la información financiera que el sistema de pagos recoge directamente cuando la app nunca accede a ella; aun así, el historial de compras que sí recibe/transmite la app debe analizarse.

### Propósitos sugeridos para el formulario

- GMA: Advertising or marketing; Analytics; Fraud prevention, security, and compliance.
- Purchase history: App functionality (validar, otorgar y restaurar Premium); Fraud prevention, security, and compliance (verificar tokens, impedir reutilización de compras anuladas y reconciliar reembolsos).
- No marcar Account management por defecto: DREAM CLOCK no tiene cuentas propias ni inicio de sesión.

Estos son los propósitos sugeridos por el funcionamiento del código y la declaración de Google para GMA. El titular debe revisar cada casilla exacta del formulario y no elegir propósitos que no correspondan a la versión distribuida.

## 3. Datos que el código mantiene localmente

Según el código revisado de la candidata:

- La fecha de nacimiento se procesa dentro de la interfaz local para calcular un grupo de edad. No se envía a Cloudflare ni al backend propio. Se guarda solo la categoría derivada: under13, teen, adult o unknown.
- Alarmas, horarios, repetición, volumen, tonos, recordatorios, preferencias visuales y selección de mascotas/escenarios se guardan en las preferencias/almacenamiento local de la app.
- Las canciones, imágenes y videos seleccionados mediante el selector de Android se copian a directorios privados de la app, incluidos `getFilesDir()/dream-gallery` y `getFilesDir()/alarm-audio`. No se encontró una ruta que suba esos archivos al Worker de compras.
- No se encontró en el manifiesto permiso amplio de lectura de fotos/videos ni ubicación precisa/aproximada. La galería usa el selector del sistema para los archivos que el usuario elige.

**No marcar automáticamente Photos, Videos, Audio files o Date of birth como datos recopilados por DREAM CLOCK** solo porque la app los lee o guarda localmente. Sin embargo, el permiso de backup del manifiesto requiere la revisión siguiente antes de cerrar la respuesta definitiva.

## 4. Auto Backup de Android — revisión pendiente importante

El manifiesto de la candidata declara `android:allowBackup="true"`. No se encontraron `res/xml/backup_rules.xml` ni `res/xml/data_extraction_rules.xml`.

La documentación Android indica que Auto Backup puede incluir por defecto SharedPreferences y archivos internos accesibles mediante `getFilesDir()`; los datos se pueden copiar al Google Drive privado del usuario y hay reglas para incluir/excluir carpetas. Esto puede afectar a preferencias y copias privadas de medios de DREAM CLOCK, dependiendo de la configuración de backup del dispositivo/usuario y de los límites del sistema.

**Decisión pendiente del titular antes de enviar Data safety:**
- Mantener el comportamiento actual y describir que Android puede respaldar ciertos datos de la app; o
- Aprobar un cambio técnico de reglas de backup para excluir directorios privados de medios y/o ajustar qué preferencias se restauran, después de probar que no se pierdan alarmas, audio o selección de videos.

No cambié esta configuración porque podría afectar la restauración de las alarmas y archivos personales. No afirmar que los medios nunca salen del dispositivo hasta resolver este punto y revisar las opciones de backup de Android.

## 5. Seguridad y transmisión

- El cliente Android transmite el token de compra al Worker mediante HTTPS.
- El Worker usa Google Play Developer API mediante OAuth para verificar la compra.
- El token original se procesa en el Worker, pero D1 conserva su hash SHA-256, no el token en texto claro.
- El Worker conserva los datos de la compra necesarios para validar el producto, evitar duplicados, restaurar Premium y reconocer anulaciones.
- Google indica que los datos recopilados por GMA Legacy 25.5.0 se cifran en tránsito mediante TLS.
- La clave privada de la cuenta de servicio de Google se configura como secreto del servidor; no está dentro del APK ni del repositorio público.
- El formulario pregunta por el conjunto de datos de toda la versión distribuida. Antes de marcar “encrypted in transit”, confirmar que todas las transmisiones de todos los SDK/servicios incluidos en el AAB real usan cifrado; para GMA y el endpoint HTTPS/Google Play hay documentación de TLS/HTTPS, pero no se hizo una captura dinámica de red integral en esta revisión.

## 6. Datos que no aparecen en la transmisión propia revisada

No se encontró que DREAM CLOCK envíe a su Worker:
- La fecha de nacimiento completa.
- Fotos, imágenes, videos o audios elegidos por el usuario.
- El nombre, correo electrónico, teléfono o dirección del usuario.
- Los horarios y contenidos personales de alarmas.

No se encontró inicio de sesión ni una cuenta propia de DREAM CLOCK. La app no solicita permisos de ubicación.

Estas observaciones se limitan a las rutas de código revisadas; no son una certificación de ausencia de tráfico de terceros. Los SDK incluidos pueden tener sus propias comunicaciones.

## 7. Solicitudes de eliminación y retención

- DREAM CLOCK no ofrece cuentas propias para eliminar.
- La política ofrece un contacto por correo para solicitudes de privacidad.
- Los archivos locales se pueden eliminar desde las funciones disponibles o borrando los datos/desinstalando la app.
- El Worker conserva hash del token de compra, producto, package, estado, order ID cuando existe y marcas de tiempo para restauración, prevención de fraude y tratamiento de compras anuladas.
- No hay un endpoint público de eliminación de registros de compra en el Worker actual. Si Play Console pregunta si los usuarios pueden solicitar eliminación de datos, el titular debe confirmar y operar el procedimiento por correo, teniendo en cuenta los registros mínimos antifraude que pueden necesitar retención. No afirmar que existe eliminación automática o autoservicio.

## 8. UMP y audiencia

- El grupo de edad se determina en una pantalla neutral de fecha de nacimiento local; la fecha completa no se almacena ni se transmite.
- Solo adultos (18+) pueden pasar al flujo de UMP y a la carga del banner.
- Menores de 18, usuarios que no indican la edad y estados no definidos no generan solicitudes de anuncios.
- El AAB #582 fue inspeccionado y el proveedor automático MobileAdsInitProvider no está en el manifiesto final. La inicialización de GMA queda detrás del filtro adulto y UMP.
- UMP requiere que el titular cree y publique los mensajes de privacidad aplicables en la cuenta AdMob. La integración del SDK no publica esos mensajes automáticamente.
- Si la audiencia de Play Console incluye niños, revisar en conjunto la política Families, la pantalla neutral de edad, las prácticas del SDK y las restricciones de identificadores.

## 9. Borrador práctico para completar en Play Console

Estas selecciones son una guía de trabajo, no una declaración certificada:

1. **¿La app recopila o comparte datos?** Sí.
2. **Ubicación aproximada:** Sí, por GMA (IP usada para estimar la ubicación general), en sesiones elegibles de anuncios adultos.
3. **Interacciones de la app:** Sí, por GMA.
4. **Diagnósticos / datos de rendimiento:** Sí, por GMA.
5. **Identificadores del dispositivo o de cuenta:** Sí, por GMA; el Advertising ID es opcional, el App Set ID y otros identificadores están descritos por Google.
6. **Historial de compras:** Sí, en el flujo Premium que envía el token a Cloudflare para verificación y conservación mínima.
7. **Información de pago (tarjeta):** No, la tarjeta la gestiona Google Play y DREAM CLOCK no recibe los datos completos.
8. **Fecha de nacimiento, fotos, videos, audio, alarmas:** no declarar como recogidos por el servidor propio a partir del código local; resolver la cuestión de Auto Backup antes de cerrar la respuesta definitiva.
9. **Cifrado en tránsito:** los flujos GMA/HTTPS/Google Play están documentados con TLS/HTTPS; comprobar el AAB final y la configuración completa de los SDK antes de marcar la casilla.
10. **Eliminación:** no hay cuenta propia; hay contacto para solicitudes, pero la eliminación de registros del Worker requiere un procedimiento manual y no hay endpoint autoservicio.

## 10. Acciones que todavía requieren revisión del titular

- Verificar el funcionamiento real de UMP en EEE/Reino Unido/Suiza y la publicación de mensajes en AdMob.
- Completar la auditoría de tráfico del AAB #582 y comprobar el comportamiento de GMA para adultos/no adultos y del SDK UMP.
- Decidir la política de Auto Backup y reflejarla en la política de privacidad.
- Confirmar la clasificación final de cada tipo de dato y propósito en el formulario exacto de Play Console, junto con la excepción para proveedores de servicios.
- Publicar las declaraciones solo cuando el formulario refleje el AAB que se va a enviar.

## 11. Fuentes oficiales

- Google Play Data safety: https://support.google.com/googleplay/android-developer/answer/10787469
- Política de datos de usuario de Google Play y excepciones/proveedores de servicios: https://support.google.com/googleplay/android-developer/answer/10144311
- Divulgación Google Mobile Ads SDK Legacy 25.5.0: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Google UMP Android: https://developers.google.com/admob/android/privacy
- Tipos de datos Android (incluye Purchase history y User payment info): https://developer.android.com/privacy-and-security/declare-data-use
- Android Auto Backup: https://developer.android.com/identity/data/autobackup

---

**Conclusión:** el borrador identifica los datos de GMA y del flujo Premium y separa lo que se procesa localmente. No debe copiarse como una respuesta final sin revisar Auto Backup, mensajes UMP y tráfico real. La responsabilidad de la declaración final y su envío en Play Console corresponde al titular.
