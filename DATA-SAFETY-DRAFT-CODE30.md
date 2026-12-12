# DREAM CLOCK 5.2.15 — borrador de Seguridad de los datos (versionCode 30)

**Estado: BORRADOR TÉCNICO — NO ENVIAR todavía en Play Console.**  
Fecha: 12 de diciembre de 2026.  
Paquete oficial: `com.cesarclaudioq.dreamclock`.  
Rama: `dream-clock-5.2.15-stable-premium-candidate`.  
Target SDK: 36.

Este documento resume lo que el código y las integraciones de la candidata indican. No sustituye una captura de tráfico real del AAB ni la revisión del titular. Antes de declarar datos recopilados o compartidos, hay que comprobar los SDK exactos, sus declaraciones oficiales y el binario que efectivamente se distribuya.

## 1. Flujos de datos observados

### Datos locales

La app guarda en Android horarios y días de alarma, tonos y volúmenes, recordatorios, mascotas, accesorios, escenarios y preferencias. Los archivos de audio, imagen y video elegidos por el usuario se copian a directorios privados de la app. En el código del backend Premium no se encontró una ruta que transmita esos archivos.

La pantalla local ofrece cuatro opciones de edad: menor de 13 años, de 13 a 17 años, 18 años o más, y prefiero no indicarlo. Es una autodeclaración, no una verificación de identidad. La app no solicita la fecha de nacimiento completa; guarda localmente la categoría elegida para aplicar el control de anuncios.

### Google Play Billing

El cliente usa Google Play Billing Library 9.1.0. Para comprar o restaurar, consulta los detalles del producto y puede transmitir al Worker, por HTTPS, el package name, el ID del producto y el token de compra. Google Play procesa los datos de pago; el código de DREAM CLOCK no recibe números completos de tarjeta.

### Cloudflare Workers y D1

El Worker comprueba el token mediante Google Play Developer API. La base D1 conserva el hash SHA-256 del token, el package name, product ID, estado de compra, order ID cuando Google lo proporciona y marcas temporales técnicas. No conserva el token original en texto claro. También existe conciliación periódica de compras anuladas.

El Worker y D1 ya existen y están desplegados. La candidata contiene la corrección de los nombres de los derechos Premium, pero el Worker activo todavía requiere redeploy manual protegido para alinear su contrato con el cliente Android.

### Google Mobile Ads y UMP

El proyecto integra Google Mobile Ads SDK 25.5.0 y Google User Messaging Platform 4.0.0. En esta candidata, solo la persona que declara tener 18 años o más puede iniciar UMP y ser elegible para solicitudes publicitarias. Menores de 18, edad no configurada y edad no indicada no deben generar solicitudes. No hay anuncios en la pantalla de alarma.

Para usuarios adultos, Google Mobile Ads puede procesar categorías de datos descritas en su divulgación del SDK, que pueden incluir IP/ubicación aproximada, interacciones de app, diagnósticos/rendimiento e identificadores de dispositivo. La declaración exacta debe cotejarse con la divulgación vigente para esa versión y la configuración real de AdMob/UMP.

## 2. Categorías que requieren evaluación en Data safety

| Categoría de Play Console | Posibles datos | Origen y finalidad | Validación pendiente |
|---|---|---|---|
| Ubicación | Ubicación aproximada derivada de IP | Google Mobile Ads, solo cuando se permiten solicitudes publicitarias | Confirmar declaración vigente del SDK GMA 25.5.0 |
| Actividad de la app | Interacciones con la app | GMA para entrega, medición y protección de anuncios | Confirmar datos exactos del SDK |
| Información y rendimiento de la app | Diagnósticos, fallos y rendimiento | GMA/servicios de Google cuando correspondan | Confirmar con SDK index y tráfico real |
| ID de dispositivo u otros IDs | Advertising ID, App Set ID u otros identificadores | GMA en sesiones elegibles | Verificar manifiesto fusionado y que menores/edad desconocida no inicialicen GMA |
| Información financiera | Historial de compras / estado de compra | Cliente Android y Worker para validar, otorgar y restaurar Premium | Describir token, producto, package y hash almacenado; no declarar número de tarjeta |
| Archivos y audio | Música, imágenes, videos elegidos | Selector del sistema y almacenamiento local privado | No declarar como enviados al servidor propio si el AAB no los transmite |

No declarar automáticamente archivos de audio, fotos o videos como «recopilados» solo porque la app los lee y los guarda localmente. Comprobar si Android Auto Backup puede incluirlos, punto descrito en la siguiente sección.

## 3. Auto Backup de Android — decisión importante

El manifiesto de la candidata mantiene `android:allowBackup="true"` y no se incorporaron reglas XML de exclusión específicas para los directorios privados de medios. Según la configuración del dispositivo y del usuario, Android puede incluir datos de la app en respaldos o transferencias del sistema.

La política de privacidad de la candidata ya informa esta posibilidad. El titular debe decidir antes de cerrar Data safety si mantiene Auto Backup o autoriza excluir los medios privados con reglas probadas. No cambiar este ajuste sin comprobar que se restauren correctamente las alarmas, el audio y la selección de videos.

## 4. Cifrado, eliminación y minimización

- El cliente transmite los datos de compra al Worker por HTTPS.
- El Worker consulta Google Play Developer API y conserva el hash SHA-256 del token, no el token en claro.
- Los medios elegidos por el usuario se almacenan en directorios privados Android; el código inspeccionado no los envía al Worker.
- Las preferencias y medios locales se eliminan al usar las funciones disponibles, borrar los datos o desinstalar, sujetos a los mecanismos de backup de Android.
- Los registros mínimos de compra pueden necesitar conservarse para restaurar derechos, evitar fraude y procesar anulaciones; la política explica esta finalidad.

## 5. Respuestas que no deben enviarse sin comprobación

No marcar «no se recopilan datos», «no se comparten datos» o «no se transfieren datos fuera del dispositivo» sin revisar GMA/UMP, Billing, Worker y backup. Tampoco afirmar que todos los medios permanecen exclusivamente en el teléfono mientras Auto Backup siga habilitado y sin reglas específicas.

No declarar datos de pago completos de tarjeta como recogidos por DREAM CLOCK: el flujo de pago se gestiona mediante Google Play y el cliente no recibe el número completo de tarjeta. Sí debe revisarse el historial de compra y los datos técnicos que la app sí transmite o almacena.

## 6. Comprobaciones pendientes antes del envío

1. Revisar la divulgación de Google Mobile Ads 25.5.0 y UMP 4.0.0 en la documentación y SDK Index vigentes.
2. Inspeccionar el manifiesto fusionado y el tráfico del AAB final, incluyendo sesiones sin edad, menores, adulto con UMP aceptado y consentimiento rechazado.
3. Verificar la transmisión de compra y los datos del Worker en una compra License Tester real.
4. Decidir Auto Backup y probar restauración antes de cualquier cambio.
5. Completar la declaración con el AAB de producción exacto; no reutilizar un borrador de versionCode 29 sin volver a contrastarlo.

## Fuentes técnicas del proyecto

- Política de privacidad de la candidata: `privacy.html`.
- Worker: `backend/premium-cloudflare/src/index.js`.
- Cliente Billing: `android/app/src/main/java/com/dreamclock/app/DreamClockBilling.java`.
- Cliente Ads/UMP: `android/app/src/main/java/com/dreamclock/app/DreamClockAds.java`.
- Manifiesto: `android/app/src/main/AndroidManifest.xml`.

**Estado final:** borrador para revisión. No se ha completado ni enviado la declaración de Seguridad de los datos en Play Console.
