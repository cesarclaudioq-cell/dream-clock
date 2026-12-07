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
- Para evitar inferencias de edad y simplificar el tratamiento del público mixto, las solicitudes futuras están configuradas de forma conservadora como dirigidas a niños (`TFCD=true`) y con clasificación máxima G para todos los usuarios. Esto puede reducir el inventario y los ingresos, pero evita enviar solicitudes personalizadas a niños.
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
6. El SDK está integrado solo con IDs de demostración y solicitudes bloqueadas. No habilitar solicitudes reales hasta cerrar la pantalla neutral de edad, el tratamiento para menores, la configuración de AdMob y la revisión de privacidad descritos abajo.

## Requisito crítico: público mixto
El producto se ha descrito como dirigido a niños, adolescentes y adultos. Para Play Console esto no puede tratarse como una declaración informal: el titular debe declarar honestamente los grupos de edad de destino. Si se incluyen niños y usuarios mayores, Google exige medidas neutrales de selección de edad y que los anuncios mostrados a niños o usuarios de edad desconocida procedan exclusivamente de versiones de SDK publicitario autocertificadas para Familias. Para solicitudes dirigidas a niños/edad desconocida, revisar el tratamiento CHILD y la clasificación máxima G y los requisitos de redes mediadas. No inferir la edad ni usar publicidad personalizada para niños.

Decisión pendiente del titular antes de integrar anuncios:
- Confirmar en Play Console los grupos de edad que realmente se seleccionarán.
- Diseñar una pantalla neutral de edad, sin inducir a elegir una edad mayor y sin recoger fecha de nacimiento completa si no es necesario.
- Confirmar que la versión exacta del SDK y cualquier red de mediación estén en la lista de autocertificados para Familias vigente al momento de publicar. La página oficial consultada incluye Google AdMob desde 19.0.0; el SDK integrado es 25.5.0. No se añadió mediación.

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
A. El titular confirma los grupos de edad reales y completa la configuración de AdMob.
B. Mantener el tratamiento infantil y clasificación G para todos los usuarios, o acordar con el titular una alternativa de edad neutral revisada legalmente.
C. Reemplazar los IDs de demostración por los IDs reales de AdMob solo después de las revisiones de políticas y privacidad.
D. Probar banner, ocultamiento en pausa y ausencia de anuncios en la pantalla de alarma.
E. Implementar verificación segura de compras y sincronización de permisos.
F. Actualizar privacidad y declaraciones basadas en los SDKs y comportamiento reales.
G. Compilar en esta rama, revisar CI y probar en dispositivo real, incluyendo alarma bloqueada, reproducción, compra, restauración y anuncios.
H. Solicitar acceso a producción cuando se cumpla el período de prueba cerrada; después enviar el AAB final a revisión.
I. Publicar solo después de aprobación y autorización explícita del titular.

## Fuentes oficiales consultadas
- Banner adaptable Android y uso obligatorio de anuncios de prueba durante desarrollo: https://developers.google.com/admob/android/banner
- Programa de SDKs de anuncios autocertificados para Familias: https://support.google.com/googleplay/android-developer/answer/9900633
- Política de Familias y requisitos de SDK, selección neutral de edad y anuncios: https://support.google.com/googleplay/android-developer/answer/9893335
- Orientación AdMob para apps para todos, incluidos niños y familias: https://support.google.com/admob/answer/6223431
- Declaración de público objetivo y contenido en Play Console: https://support.google.com/googleplay/android-developer/answer/9867159

## Protección
Este documento solo registra el plan en la rama de preparación. No cambia la versión estable 5.2.13, no activa compras, no añade anuncios, no sube un AAB a Play Console y no afecta a los testers.
