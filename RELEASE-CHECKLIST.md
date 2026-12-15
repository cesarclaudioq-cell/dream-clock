> **AVISO DE VIGENCIA (14/12/2026):** este archivo conserva una lista histórica de ramas y compilaciones anteriores. No usar sus códigos 5.2.13, 5.2.14 o 5.2.15 para la publicación actual. La candidata vigente es **DREAM CLOCK 5.2.31 / versionCode 56**, rama `dream-clock-5.2.31-live-ads-banner-safe-v56`. Usar **[RELEASE-STATUS-5.2.31-CODE56.md](RELEASE-STATUS-5.2.31-CODE56.md)** como fuente de estado y **[PLAY-CONSOLE-DECLARATIONS-5.2.31.md](PLAY-CONSOLE-DECLARATIONS-5.2.31.md)** como guía de declaraciones. Los elementos marcados como pendientes en esa guía son únicamente los que siguen sin evidencia de consola/dispositivo.

---

# DREAM CLOCK — Lista de cierre para Google Play

## Videos gratuitos y Premium
- [x] Decisión de producto confirmada por el titular: incluir dos videos MP4 seleccionables sin costo en la aplicación.
- [x] Video gratuito 1 recibido: 720×1600, H.264, 7,6 s. Optimizado para empaquetado móvil en una copia derivada; conservar el original recibido fuera del repo.
- [x] Video gratuito 2 recibido: 192×144, H.264, 4,6 s. Resolución original baja; no estirar ni presentar como video HD. Mantener proporción y mostrar con ajuste `contain`/marco apropiado.
- [x] Los dos MP4 gratuitos están incluidos en los recursos locales de Android y aparecen como opciones seleccionables en la galería de videos.
- [x] El usuario confirmó que las cuatro entradas de video funcionan cuando se conservan los cuatro archivos auxiliares.
- [ ] No borrar todavía los dos archivos auxiliares inferiores: el usuario comprobó que, al eliminarlos, dejan de funcionar los botones de video gratuito. Esta dependencia sigue conocida y sin corregir.
- [ ] Terminar auditoría de importación premium de videos personales: validar formato/tamaño, copia privada, eliminación y selección persistente en dispositivo real.
- [x] Los dos videos incluidos siguen siendo gratuitos; el producto premium previsto es para videos personales, no para cobrar los videos incluidos.
- [x] El titular confirmó que la aplicación ya está probada y funciona en su Android; no repetir pruebas generales de alarma, sonido, música, galería y videos salvo que aparezca una falla nueva.

Actualizada: 9 de diciembre de 2026

## Protección y referencia
- Versión estable probada: DREAM CLOCK 5.2.13 / versionCode 19.
- Rama estable protegida: `dream-clock-5.2.13-final-icon`, commit `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Rama base de preparación: `dream-clock-release-prep-no-ads`.
- Rama técnica actualizada: `dream-clock-5.2.14-cloudflare-integration` (integración Cloudflare, sin cambios en la estable).
- No fusionar, no modificar estable, no enviar a testers ni publicar sin autorización expresa.
- El titular confirmó el 8/12/2026 que la aplicación ya está probada y funciona. No volver a solicitar pruebas generales de las funciones que ya validó.
- El usuario instaló la compilación #340 y confirmó que la opción de tema quedó bien.
- Prueba manual 7/12/2026 en la candidata 5.2.14: el usuario seleccionó “18 años o más”, cerró y volvió a abrir la app; la pantalla de edad no volvió a aparecer. Persistencia de la elección confirmada por el usuario. No equivale a validar anuncios ni formularios UMP.

## Cambios preparados en esta rama
- [x] Añadida opción “Ningún tema” para fondos personales.
- [x] Pantalla neutral de edad: menor de 13, 13–17, 18+, prefiero no indicarlo.
- [x] Persistencia nativa del grupo de edad sin recopilar fecha de nacimiento.
- [x] Menores de 13, desconocido/no indicado: sin solicitudes de anuncios.
- [x] 13–17: Google Mobile Ads TFAT TEEN; sin personalización ni remarketing.
- [x] 18+: tratamiento UNSPECIFIED, sujeto a UMP/consentimiento.
- [x] Integración de Google UMP 4.0.0: actualización de consentimiento al habilitar publicidad, formularios requeridos y entrada a opciones de privacidad.
- [x] Banner reservado abajo, sin anuncios en AlarmActivity; la publicidad sigue desactivada por `ADS_ENABLED_BY_OWNER=false`.
- [x] Política de privacidad actualizada en el repositorio y copiada a la rama `main` para GitHub Pages. La URL debe verificarse desde navegador externo antes de introducirla en Play Console.
- [x] Versión candidata preparada como 5.2.14 / versionCode 20; la estable sigue en 5.2.13 / 19.

## Compilación
- Última compilación base confirmada: #474, run ID `48344903413`, SUCCESS; candidata 5.2.14 / versionCode 20 / target API 36. La compilación de la rama técnica con Cloudflare (run ID `48386687936`) se debe confirmar antes de integrar el trabajo; no se ha enviado ningún AAB a Play Console.
- Artefactos de la compilación #400: APK rebuild ID `16186496851`; AAB preview ID `16185851729`; AAB producción para prueba cerrada ID `16185309449`. El APK rebuild es de paquete preview y NO debe instalarse como actualización de la app de testers. El AAB de producción no se ha subido a Play Console.
- Ningún AAB se ha enviado a Play Console.
- Las compilaciones #348–#366 corresponden a cambios posteriores; comprobar la última ejecución antes de entregar otro APK.
- CI comprueba identidad de paquete, firma, Billing, bloqueo de anuncios, assets de audio, galerías, video, selector 24 h, alarmas múltiples, countdown, snooze, edad/TFAT y UMP. La nueva rama además verifica que el catálogo completo y ambos videos gratuitos queden empaquetados en APK y AAB.
- CI no demuestra pruebas reales de dispositivo, consentimiento geográfico, compras, anuncios o comportamiento tras reinicio.

## Monetización — bloqueada hasta completar configuración externa
### Publicidad
- [x] SDK AdMob 25.5.0.
- [x] SDK UMP 4.0.0 y flujo de consentimiento preparado.
- [x] TFAT TEEN disponible desde GMA SDK 25.3.0; proyecto usa 25.5.0.
- [x] App AdMob y unidad banner creadas; IDs reales integrados en la rama de preparación.
- [ ] Configurar y publicar mensajes UMP de privacidad/consentimiento en AdMob, incluidos mensajes europeos cuando correspondan.
- [x] Verificado en la lista oficial de Google Play: Google AdMob (`com.google.android.gms:play-services-ads`) figura autocertificado desde la versión 19.0.0; la candidata usa 25.5.0. Antes de activar anuncios, confirmar de nuevo la lista vigente y asegurar que los anuncios dirigidos a niños o usuarios de edad desconocida usen el tratamiento CHILD y clasificación G, o mantenerlos bloqueados.
- [ ] Probar edad menor de 13, 13–17, 18+, no indicado, consentimiento aceptado/rechazado y opciones de privacidad en Android real.
- [x] IDs reales de AdMob integrados.
- [ ] Publicar el mensaje europeo en AdMob, confirmar aprobación/servicio y habilitar anuncios únicamente después de revisar Data safety, políticas y consentimiento.
- [ ] No usar anuncios intersticiales, no mostrar anuncios al sonar la alarma y no hacer clic en anuncios propios.

### Compras Premium
- [x] Billing Library 9.1.0 integrada en el cliente.
- [x] Producto único `pack_premium_dream_clock` creado y activado por el titular en Play Console; precio Argentina $5.000 ARS y precios localizados para los países seleccionados.
- [x] Cliente y backend de esta rama adaptados para que ese producto conceda los cuatro derechos Premium solo después de verificación remota.
- [ ] Desplegar el backend, configurar su URL HTTPS y completar pruebas reales de compra/restauración/reembolso antes de habilitar ventas.
- [x] Catálogo incorporado en la candidata: 16 mascotas, 8 escenarios y 8 accesorios; incluye catálogo JSON y documentación de licencias.
- [ ] Auditar que cada producto desbloquee únicamente su contenido, y que el pack de videos no desbloquee galerías ajenas.
- [x] Integrado el Worker `backend/premium-cloudflare/` y cliente fail-closed que exige verificación remota.
- [ ] Cargar los tres secretos de Actions, desplegar manualmente el Worker existente y verificar compras con Google Play.
- [x] El Worker persiste SHA-256 del token y procesa anulaciones mediante conciliación diaria de Voided Purchases API.
- [ ] Probar reembolso/anulación real; la reconciliación no es instantánea y puede tardar aproximadamente 24 horas.
- [x] Cliente cambiado: solo concede entitlements tras respuesta verificada del backend. Endpoint sigue vacío; compras siguen apagadas.
- [ ] Probar compra aprobada, cancelada, pendiente, restauración, cambio de dispositivo/cuenta, reembolso y revocación con license testers.
- [ ] Mantener `PURCHASES_ENABLED=false` hasta completar backend y pruebas.

## Privacidad, seguridad y formularios
- [x] Política de privacidad actualizada con edad, almacenamiento local, Billing, AdMob y UMP.
- [ ] Verificar que `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html` sea públicamente accesible y que el contenido coincida con el binario final.
- [ ] Completar Data safety a partir de los SDK y tráfico reales; debe coincidir con la política.
- [x] Preparado `DATA-SAFETY-AUDIT-DRAFT.md` en esta rama con revisión estática de manifiesto y SDKs; sigue siendo borrador, no respuestas definitivas de Play Console.
- [ ] Completar Target audience and content declarando honestamente todos los grupos etarios reales.
- [ ] Completar Ads declaration, IARC Content Rating, App access y demás declaraciones.
- [ ] Revisar obligaciones legales de publicidad a adolescentes y edades de consentimiento por país; el selector no verifica edad ni sustituye asesoramiento legal.
- [ ] Revisar `allowBackup=true` y las reglas de backup/extracción de Android.
- [ ] Confirmar datos del responsable, correo de soporte y perfil de pagos/comerciante.
- [ ] Ejecutar PCAPdroid al final, limitado a DREAM CLOCK, sin descifrado TLS ni captura de otras apps.


### Permisos especiales de Android 13–16 / API objetivo 36
- [x] El manifiesto declara `SCHEDULE_EXACT_ALARM`, no `USE_EXACT_ALARM`; la función principal de DREAM CLOCK es alarma/reloj.
- [x] El código comprueba `canScheduleExactAlarms()` y ofrece abrir la pantalla de acceso especial cuando falta el permiso.
- [x] El código comprueba `NotificationManager.canUseFullScreenIntent()` en Android 14+ y ofrece al usuario abrir la configuración de pantalla completa.
- [ ] En Play Console, completar la declaración de permiso de pantalla completa (USE_FULL_SCREEN_INTENT) indicando que la función principal es establecer alarmas; solicitar revisión/aprobación para la concesión automática.
- [ ] En Play Console, completar la declaración de alarmas exactas si aparece para el permiso/target del paquete y justificar que es una app de alarma.
- [ ] Probar instalación limpia en Android 14+ con ambos accesos denegados y concedidos; verificar que la app informa claramente las limitaciones y no afirma que una alarma quedó correctamente configurada si falta el acceso.
- Referencias oficiales: https://support.google.com/googleplay/android-developer/answer/16558241 y https://developer.android.com/about/versions/14/changes/schedule-exact-alarms.

## Firma, pruebas y publicación
- [x] versionCode candidato incrementado a 20 y versionName 5.2.14.
- [ ] Confirmar clave de subida contra Play App Signing y generar AAB final de producción con la firma correcta.
- [x] Funciones principales de alarma, música, galería y video confirmadas por el titular en Android real. [ ] Pendiente: probar específicamente UMP por región/consentimiento, anuncios y compras; estas funciones siguen apagadas.
- [ ] Verificar en Play Console los testers Android inscritos durante el período requerido (si aplica a la cuenta); usuarios iPhone no cuentan como testers Android.
- [ ] Completar ficha de tienda: icono, capturas, gráfico promocional, descripción, traducciones, correo y política.
- [ ] Confirmar países/precios y revisión de Play Console.
- [ ] Solo con autorización expresa, subir el nuevo build al canal cerrado; luego solicitar producción cuando Play Console lo permita.
- [ ] Publicar solo tras aprobación de Google y autorización expresa del titular.



## Guía de declaraciones de Play Console — preparación (8/12/2026)

Esta guía prepara el trámite, no lo envía. Las respuestas finales se deben ajustar al AAB exacto que se suba y a la configuración efectiva de SDK/servidores.

### Política de privacidad
- [x] URL pública comprobada por el titular en Android: https://cesarclaudioq-cell.github.io/dream-clock/privacy.html
- [x] El titular confirmó que la página muestra “Última actualización: 7 de diciembre de 2026” y ya no muestra “Versión preliminar”.
- En Play Console se debe ingresar exactamente esa URL, sin credenciales ni acceso restringido.

### Público objetivo y contenido
- La intención declarada por el titular es público general: niños, adolescentes y adultos. No seleccionar “solo mayores de 18” para evitar políticas.
- En Target audience and content, seleccionar los rangos que realmente se pretende atender, incluidos los rangos infantiles si se mantiene la intención de que niños usen la app. Google puede evaluar diseño, imágenes, palabras y experiencia, no solo la selección del formulario.
- No declarar que la app está diseñada principalmente para niños si no es el caso; contestar las preguntas de diseño y contenido de forma honesta. Si se incluyen niños como audiencia, cumplir Families para las funciones aplicables.
- Si se muestran anuncios a niños o a usuarios de edad desconocida, usar SDKs autocertificados para Families y los tratamientos de solicitud/clasificación exigidos por Google. La compuerta actual bloquea anuncios a menores de 13 y edad no indicada/desconocida; no cambiarla sin revisión de producto y política.

### Declaración de anuncios
- La versión de preparación actual tiene `ADS_ENABLED_BY_OWNER=false`; no debe afirmarse que ya muestra banners si efectivamente no los muestra.
- Si la versión final que se suba habilita anuncios de AdMob, marcar “Sí, contiene anuncios”. Google incluye anuncios servidos por SDKs de terceros en esta declaración.
- Si se publica una versión sin anuncios efectivamente servidos, confirmar la respuesta según ese binario y actualizarla cuando se habilite la publicidad en una versión posterior.
- No activar anuncios hasta tener App ID/Ad Unit ID reales, UMP configurado y pruebas de consentimientos/edades.

### Seguridad de los datos
- No marcar aún respuestas definitivas de recopilación, compartición, cifrado o eliminación. Google define “recopilar” como transmitir datos fuera del dispositivo, incluso cuando la transmisión la realiza un SDK incluido; por eso la revisión estática del código no basta para certificar “no recopila”.
- El titular debe completar el formulario con base en el AAB final, fichas de divulgación de cada SDK y tráfico real de la app. Guardar borrador y revisar vista previa antes de enviar.
- No afirmar cifrado en tránsito, eliminación o ausencia de compartición sin evidencia del comportamiento real de todos los componentes.

### Acceso a la aplicación y permisos
- La app no requiere una cuenta propia para las funciones principales, según la política y revisión del proyecto. Si Play Console solicita instrucciones de acceso, indicar que no hay login/cuenta ni pasos especiales, salvo que la versión final incorpore contenido restringido.
- Para `USE_FULL_SCREEN_INTENT`: declarar que la función principal es establecer alarmas y solicitar el uso permitido para alarmas; la elegibilidad final la decide Google.
- Para alarmas exactas: el manifiesto usa `SCHEDULE_EXACT_ALARM`, no `USE_EXACT_ALARM`. Completar la declaración si Play Console la presenta para el paquete/target. No cambiar a `USE_EXACT_ALARM` sin revisión técnica y de política.
- Clasificación de contenido (IARC): contestar el cuestionario según el contenido real de la app, recursos visuales, audio, enlaces y funciones; no inferir una clasificación sin completar el cuestionario.

### Acciones que requieren al titular en Play Console
- Iniciar sesión y abrir DREAM CLOCK > Política y programas > Contenido de la aplicación.
- Revisar/guardar la URL de privacidad.
- Completar público objetivo, anuncios, clasificación de contenido, acceso a la app y declaraciones de permisos que aparezcan.
- No pulsar enviar/publicar hasta que el borrador de Seguridad de los datos se contraste con el AAB final.

Fuentes oficiales consultadas el 8/12/2026:
- Seguridad de los datos: https://support.google.com/googleplay/android-developer/answer/10787469?hl=es-419
- Público objetivo y contenido: https://support.google.com/googleplay/android-developer/answer/9867159
- Declaración de anuncios y ficha: https://support.google.com/googleplay/android-developer/answer/9859455
- Permisos de pantalla completa y alarmas exactas: https://support.google.com/googleplay/android-developer/answer/13392821 y https://support.google.com/googleplay/android-developer/answer/16558241

## Estado
La rama contiene una candidata avanzada, no una publicación lista. Los IDs de AdMob, productos/precios, backend seguro de compras, configuración UMP en la cuenta, formularios de Play Console, pruebas reales y revisión final siguen siendo bloqueos externos. No habilitar monetización ni publicar hasta resolverlos.
