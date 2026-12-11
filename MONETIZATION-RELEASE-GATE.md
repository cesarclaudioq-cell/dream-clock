> **AVISO — plan histórico del 7/12:** la estrategia de anuncios descrita en este archivo (13–17 con TFAT TEEN y publicidad bloqueada por ADS_ENABLED_BY_OWNER=false) no coincide con la candidata code 29. El código actual permite solicitudes publicitarias solo para adultos 18+ después de UMP; los builds normales usan anuncios de prueba. Usar [RELEASE-STATUS-2026-12-11.md](RELEASE-STATUS-2026-12-11.md) como referencia vigente.

# DREAM CLOCK — Plan de cierre de monetización y publicación

Fecha: 7 de diciembre de 2026

## Objetivo comercial acordado
- Descarga gratuita.
- Funciones actuales de alarma y reloj disponibles gratis.
- Banner publicitario discreto en la parte inferior de las pantallas de uso normal.
- El banner nunca debe cubrir la hora, los controles, la navegación ni los controles de alarma.
- El banner debe ocultarse mientras suena la alarma y en toda pantalla crítica de alarma.
- Compras únicas, sin suscripción, para paquetes premium de mascotas, temas/escenarios, accesorios y videos.
- Mantener intacta la versión 5.2.13 usada por los testers hasta que el titular autorice un lanzamiento nuevo.

## Estado técnico comprobado en la rama dream-clock-release-prep-no-ads
- Se incorporó Google Mobile Ads SDK Android `play-services-ads:25.5.0` en la rama de preparación.
- Se añadió un contenedor inferior nativo en MainActivity y una clase `DreamClockAds` con banner adaptable de prueba.
- Se usan exclusivamente el App ID y el banner ID de demostración de Google. No se han agregado identificadores reales de AdMob del titular.
- La lista oficial de Google Play Families Self-Certified Ads SDK indica Google AdMob (`play-services-ads`) desde 19.0.0 o posterior; el proyecto usa 25.5.0, que también figura como versión más reciente en el índice de SDK de Google al 7/12/2026. Se debe volver a verificar el estado exacto antes de publicar.
- El banner está bloqueado por defecto mediante `ADS_ENABLED_BY_OWNER=false` y una preferencia desactivada. No se solicitan anuncios en esta compilación.
- El código actual no envía solicitudes a menores de 13 años ni a edades no indicadas/desconocidas. Para 13–17 usa `AgeRestrictedTreatment.TEEN`; para 18+ usa `UNSPECIFIED`, siempre condicionado a consentimiento UMP. La clasificación máxima de contenido está fijada en G. Esta lógica sigue sin activarse porque `ADS_ENABLED_BY_OWNER=false` y la preferencia local también está desactivada. Antes de activar publicidad hay que validar la política de público mixto/Families con la configuración real de Play Console y la certificación vigente del SDK.
- El banner se oculta al pausar MainActivity; AlarmActivity no incluye un contenedor de anuncios. La integración aún necesita pruebas físicas de visibilidad y ciclo de vida.
- Google Play Billing 9.1.0 y el catálogo de cuatro productos están preparados parcialmente.
- Las compras están desactivadas por PURCHASES_ENABLED=false.
- La implementación actual concede permisos en el dispositivo y no verifica los tokens en un backend propio ni sincroniza reembolsos/revocaciones. No activar cobros comerciales con esta implementación local.
- La rama de preparación es independiente de la versión estable; no fusionar ni publicar sin autorización.

## Diseño de anuncios acordado
1. Usar un banner adaptable anclado inferior de Google Mobile Ads, no anuncios intersticiales ni anuncios que interrumpan la alarma.
2. Reservar un contenedor inferior dentro del layout para que el banner no se superponga a botones ni al contenido desplazable.
3. Ocultar y pausar/retirar el banner en AlarmActivity, mientras suena una alarma, en pantallas de apagado/posponer y en cualquier pantalla de emergencia o permiso.
4. Usar exclusivamente IDs de anuncios de prueba durante desarrollo y pruebas. Nunca hacer clic en anuncios propios ni probar con anuncios reales.
5. Antes de publicar, reemplazar el ID de prueba por el ID real de AdMob del titular y verificar el anuncio real sin interactuar con él.
6. Decisión de ingeniería: anuncios para usuarios de 13 años en adelante, con tratamiento de edad TEEN para 13–17 y tratamiento aplicable a adultos desde 18. Menores de 13 y edad no indicada/desconocida usan la app sin anuncios. No se recoge fecha de nacimiento ni se bloquean funciones esenciales. Esta decisión es una política conservadora de producto; debe reflejarse fielmente en Play Console y revisarse con asesoramiento legal local antes de publicar.

## Requisito crítico: público mixto
El producto se ha descrito como dirigido a niños, adolescentes y adultos. Para Play Console esto no puede tratarse como una declaración informal: el titular debe declarar honestamente los grupos de edad de destino. Si se incluyen niños y usuarios mayores, Google exige medidas neutrales de selección de edad y que los anuncios mostrados a niños o usuarios de edad desconocida procedan exclusivamente de versiones de SDK publicitario autocertificadas para Familias. Para solicitudes dirigidas a niños o edad desconocida, no se deben emitir solicitudes en esta implementación. Si cambia esa decisión, revisar primero el tratamiento CHILD, la clasificación máxima G y los requisitos de SDK/redes autocertificados para Familias. No inferir la edad ni usar publicidad personalizada para niños.

Decisión de ingeniería adoptada:
- Pantalla neutral de primera ejecución con cuatro opciones del mismo peso visual: “Menor de 13 años”, “13 a 17 años”, “18 años o más” y “Prefiero no indicarlo · Sin anuncios”. Sin edad preseleccionada, sin mensajes persuasivos, sin premio por elegir 18+, sin fecha de nacimiento completa ni perfilado.
- La opción 13–17 habilita únicamente solicitudes TFAT TEEN (sin personalización ni remarketing); 18+ usa tratamiento UNSPECIFIED sujeto a consentimiento y leyes locales. Menores de 13, “prefiero no indicarlo”, selección no completada o error: anuncios apagados. Las funciones esenciales no se bloquean por edad.
- La selección se guarda localmente y puede revisarse desde Ajustes. No se transmite la edad a un servidor de DREAM CLOCK.
- No mostrar anuncios en pantalla de alarma, durante el sonido, en ajustes de permisos, ni sobre botones o controles. Solo banner discreto en pantallas normales.
- Aunque esta política sirve como decisión de producto, no reemplaza la revisión legal ni las declaraciones exactas de Google Play. La app debe declarar honestamente todos los grupos etarios a los que realmente se dirige. El selector es una declaración voluntaria, no verificación de edad.
- Google Mobile Ads 25.5.0 admite setAgeRestrictedTreatment/TFAT; UMP 4.0.0 gestiona consentimiento. La pantalla y los puentes nativos ya están implementados en esta rama, pero requieren prueba real y configuración de mensajes de AdMob. Verificar también la versión exacta del SDK autocertificada para Families. El proyecto no debe usar mediación en la primera versión publicitaria.

## Compras únicas: tareas obligatorias
1. Crear y activar en Play Console los IDs: dreamclock_pets_pack, dreamclock_themes_pack, dreamclock_accessories_pack y dreamclock_alarm_video.
2. Definir el contenido exacto que desbloquea cada producto y mostrar precios localizados de Google Play.
3. Implementar un backend confiable para verificar tokens con Google Play Developer API, deduplicar tokens, conceder permisos solo tras verificación y reconciliar reembolsos/revocaciones.
4. Mantener PURCHASES_ENABLED=false hasta que backend, productos y pruebas estén listos.
5. Probar compra aprobada, cancelada, pendiente, restauración, cambio de cuenta, reembolso y revocación con cuentas/licencias de prueba.

## Privacidad y Play Console
- Actualizar la política de privacidad para describir con precisión SDK publicitario, compras, datos de diagnóstico, almacenamiento local, datos enviados a Google y cualquier backend.
- Completar Seguridad de los datos y declaración de anuncios según el binario final y SDKs incluidos.
- Completar Target audience and content, clasificación de contenido, acceso a la app y ficha de tienda.
- Revisar las políticas de Familias y las leyes aplicables a menores antes de habilitar anuncios.

## Secuencia de lanzamiento
A. Probar la pantalla neutral de edad de cuatro opciones; anuncios desde los 13 años: tratamiento TEEN no personalizado para 13–17 y tratamiento adulto para 18+; ninguno para menores de 13 o edad desconocida.
B. Verificar el API TFAT vigente y que la versión exacta de Google Mobile Ads esté autocertificada para Families antes de habilitar anuncios; menores de edad no deben recibir solicitudes publicitarias.
C. El titular confirma el estado de aprobación/servicio en AdMob y publica el mensaje europeo de Privacy & messaging. Los IDs ya están integrados.
D. Reemplazar IDs de demostración por los reales solo después de las revisiones de políticas y privacidad.
E. Probar banner con cuentas 13–17 usando TFAT TEEN y 18+; comprobar que menores de 13/edad desconocida no generan solicitudes, y comprobar ocultamiento en pausa y pantalla de alarma.
F. Implementar verificación segura de compras y sincronización de permisos.
G. Actualizar privacidad y declaraciones basadas en SDKs y comportamiento reales.
H. Compilar en esta rama, revisar CI y probar en dispositivo real, incluyendo alarma bloqueada, reproducción, compra, restauración y anuncios.
I. Solicitar acceso a producción cuando se cumpla el período de prueba cerrada; después enviar el AAB final a revisión.
J. Publicar solo después de aprobación y autorización explícita del titular.

## Fuentes oficiales consultadas
- Banner adaptable Android y uso obligatorio de anuncios de prueba durante desarrollo: https://developers.google.com/admob/android/banner
- Programa de SDKs de anuncios autocertificados para Familias: https://support.google.com/googleplay/android-developer/answer/9900633
- Política de Familias y requisitos de SDK, selección neutral de edad y anuncios: https://support.google.com/googleplay/android-developer/answer/9893335
- Orientación AdMob para apps para todos, incluidos niños y familias: https://support.google.com/admob/answer/6223431
- Tratamiento de edad TFAT y deprecación de TFCD/TFUA: https://support.google.com/admob/answer/6219315
- Guía Android de segmentación por edad: https://developers.google.com/admob/android/targeting
- Declaración de público objetivo y contenido en Play Console: https://support.google.com/googleplay/android-developer/answer/9867159

## Protección
Este documento solo registra el plan en la rama de preparación. No cambia la versión estable 5.2.13, no activa compras, no añade anuncios, no sube un AAB a Play Console y no afecta a los testers.
