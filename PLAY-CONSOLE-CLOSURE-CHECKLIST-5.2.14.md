# DREAM CLOCK 5.2.14 — Cierre de Play Console y publicación

Actualizado: 10 de diciembre de 2026.
Rama de referencia: `dream-clock-release-prep-no-ads`.
Esta lista no autoriza publicar ni cambiar la rama estable 5.2.13.

## Estado que ya está confirmado

- Worker Cloudflare `dream-clock-premium` desplegado; URL `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- GitHub Actions #60 terminó SUCCESS. Validó secretos, Worker, D1, migración, despliegue y health/readiness.
- Respuesta real de `/ready`: base D1 OK, OAuth de la cuenta de servicio OK, lectura Google Play Developer API OK, producto `pack_premium_dream_clock` encontrado, 1 opción de compra y 1 opción activa/disponible.
- La verificación de un token de compra real todavía no se ha probado.
- Cuenta de servicio activa y permisos de DREAM CLOCK guardados: ver información de aplicación, ver datos financieros y gestionar pedidos/suscripciones. Administrador desactivado.
- Android candidato 5.2.14, versionCode 20, targetSdk 36. Build #487 SUCCESS y cuatro artefactos generados.
- `PURCHASES_ENABLED=false` y `ADS_ENABLED_BY_OWNER=false` siguen activos. No se habilitan cobros ni anuncios hasta completar las pruebas.
- La rama `dream-clock-5.2.13-final-icon` sigue intacta. No actualizar sus testers.
- No se ha subido un AAB a Play Console.

## A. Prueba de facturación — bloquea la activación de compras

1. En Play Console, configurar al menos una cuenta en **License Testing**. Usar una cuenta de Google distinta de la cuenta titular si conviene; esa misma cuenta debe poder descargar la app del canal de prueba.
2. Confirmar que el país de la cuenta de prueba está disponible en la opción de compra de `pack_premium_dream_clock`. La comprobación `/ready` solo confirma que existe al menos una región disponible; no informa si Argentina está incluida. La configuración de producto en Play Console es la fuente para revisar regiones.
3. Crear una versión aislada de prueba de la 5.2.14 con la compuerta de compra habilitada solo para el test. No usar la build #487 de producción para intentar comprar: conserva `PURCHASES_ENABLED=false`.
4. Subir la build de prueba a un canal **interno** separado. No reemplazar ni actualizar el canal cerrado que usa 5.2.13. La carga del AAB requiere acción del titular en Play Console.
5. Probar los estados: compra aprobada, compra pendiente, cancelación, restauración después de reinstalar/iniciar sesión y anulación/reembolso. La respuesta del backend debe ser `verified=true` únicamente para compra completada y el product ID esperado.
6. Confirmar que el servidor reconoce la compra y que la app desbloquea mascotas, escenarios, accesorios y videos personales. Confirmar que un token inválido, producto distinto o compra pendiente no desbloquea Premium.
7. La reconciliación de anulaciones es diaria mediante Cron; no es instantánea. Después de una anulación, comprobar que el servidor termine revocando el derecho.

## B. Permisos Android y declaraciones de Play Console

El código declara y solicita en tiempo de ejecución:
- `POST_NOTIFICATIONS`: la app solicita permiso en Android 13+.
- `SCHEDULE_EXACT_ALARM`: la app dirige al usuario a la pantalla de acceso especial de alarmas exactas cuando falta autorización.
- `USE_FULL_SCREEN_INTENT`: la app lo usa para mostrar la pantalla de alarma sobre el bloqueo y verifica `canUseFullScreenIntent()`.

Pendiente del titular:
1. En Play Console, completar la declaración del permiso **Full-screen intent** (`USE_FULL_SCREEN_INTENT`). La función principal de DREAM CLOCK es establecer alarmas y la notificación está categorizada como alarma.
2. Revisar la explicación y el flujo de concesión de alarmas/notificaciones con un dispositivo Android 13+ y otro Android 14+ o posterior.
3. No agregar `USE_EXACT_ALARM`: el manifiesto usa `SCHEDULE_EXACT_ALARM`, que requiere autorización especial del usuario.

## C. Audiencia infantil/mixta, Families y publicidad

El código actual:
- Muestra una pantalla neutral de grupo de edad antes de continuar si no hay una opción guardada.
- Menores de 13 años y usuarios que no indican edad no generan solicitudes de anuncios.
- Adolescentes usan el tratamiento `AgeRestrictedTreatment.TEEN`; adultos, tratamiento adulto/no especificado.
- Solo hay una ubicación de banner en la app principal; la pantalla de alarma nativa no contiene anuncios.
- `ADS_ENABLED_BY_OWNER=false`: ninguna solicitud publicitaria debe salir en esta compilación.
- UMP y las opciones de privacidad están integrados; la configuración del mensaje europeo y los socios de anuncios se administra desde AdMob.

Pendiente del titular:
1. Declarar con precisión los grupos de edad de **Target audience and content**. Seleccionar grupos infantiles solo si la app está diseñada y es apropiada para esos grupos; la elección debe coincidir con el contenido y la ficha de Play.
2. Revisar **Families**. Si se muestran anuncios a niños o usuarios de edad desconocida, deben venir de versiones de SDK de anuncios auto-certificadas por Families, no pueden ser anuncios personalizados y deben cumplir formatos/contenidos aptos para niños. El código hoy bloquea esos anuncios por completo.
3. Crear/confirmar en AdMob el mensaje de consentimiento para EEE/Reino Unido/Suiza, publicar el mensaje y revisar que UMP lo muestre en una instalación de prueba de esas regiones.
4. Confirmar el enlace visible a opciones de privacidad y la revocación del consentimiento.
5. Mantener `ADS_ENABLED_BY_OWNER=false` hasta validar el mensaje, la edad, la ubicación del banner y la declaración de anuncios. No habilitar anuncios en la pantalla de alarma.

## D. Seguridad de los datos, IARC y ficha de Play

Antes de enviar la 5.2.14:
1. Completar **Data safety** con todos los SDK de la versión exacta que se envía. La política describe que preferencias y archivos de audio/imagen/video elegidos se guardan localmente; cuando se habiliten compras, el backend recibe temporalmente el token y guarda su hash SHA-256, product ID, package, estado, order ID cuando exista y fechas. No afirmar que el token de compra nunca sale del dispositivo: se envía por HTTPS para verificarlo.
2. Revisar la declaración de anuncios y las respuestas de SDK. En la build #487 las solicitudes publicitarias están bloqueadas, aunque el SDK GMA/UMP está incluido.
3. Completar el cuestionario IARC de clasificación de contenido. Las respuestas deben representar el contenido real de todas las escenas, mascotas, videos y funciones.
4. Confirmar que la URL pública de privacidad es accesible y coincide con el comportamiento real: https://cesarclaudioq-cell.github.io/dream-clock/privacy.html
5. Revisar la ficha de Play, icono, capturas, descripción y categoría. No describir compras como disponibles mientras `PURCHASES_ENABLED=false`.
6. Verificar el perfil de pagos/comerciante y las regiones/precios de compra única. No cambiar precios ni habilitar Argentina sin una decisión expresa del titular.

## E. Prueba cerrada y publicación

1. Comprobar en Play Console el requisito de testers y el plazo de 14 días que aplique a esta cuenta; no inferirlo por el número de testers mencionado en conversaciones.
2. Mantener 5.2.13 intacta hasta cerrar la auditoría del canal vigente.
3. La 5.2.14 solo puede ser la candidata de publicación después de: compra real/licencia probada, restauración y revocación probadas, permisos declarados, Data safety/IARC/Target Audience correctos y revisión de AdMob/Families.
4. No subir el AAB de producción ni seleccionar producción hasta que esas condiciones estén satisfechas.

## Referencias oficiales consultadas

- Google Play — Target audience and app content: https://support.google.com/googleplay/android-developer/answer/9867159
- Google Play — Families policy: https://support.google.com/googleplay/android-developer/answer/9893335
- Google Play — Permissions and APIs that access sensitive information: https://support.google.com/googleplay/android-developer/answer/16558241
- Google Play — Data safety: https://support.google.com/googleplay/android-developer/answer/10144311
- Android — Play Billing integration: https://developer.android.com/google/play/billing/integrate
- Android — One-time purchase lifecycle: https://developer.android.com/google/play/billing/lifecycle/one-time
