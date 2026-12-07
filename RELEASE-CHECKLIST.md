# DREAM CLOCK — Lista de cierre para Google Play

## Videos gratuitos y Premium
- [x] Decisión de producto confirmada por el titular: incluir dos videos MP4 seleccionables sin costo en la aplicación.
- [x] Video gratuito 1 recibido: 720×1600, H.264, 7,6 s. Optimizado para empaquetado móvil en una copia derivada; conservar el original recibido fuera del repo.
- [x] Video gratuito 2 recibido: 192×144, H.264, 4,6 s. Resolución original baja; no estirar ni presentar como video HD. Mantener proporción y mostrar con ajuste `contain`/marco apropiado.
- [ ] Incorporar los dos MP4 como recursos locales de Android y añadir selector visible en Fondos y videos.
- [ ] Guardar y restaurar el video gratuito seleccionado sin alterar la selección de alarmas, imágenes ni fondos.
- [ ] Premium: importar videos personales desde la galería, con validación de formato/tamaño, copia privada, eliminación y selección persistente.
- [ ] Definir claramente que la compra desbloquea la función de videos personales; no cobrar por los dos videos incluidos.
- [ ] Verificar permisos, reproducción, escala y consumo de batería en Android real.

Actualizada: 7 de diciembre de 2026

## Protección y referencia
- Versión estable probada: DREAM CLOCK 5.2.13 / versionCode 19.
- Rama estable protegida: `dream-clock-5.2.13-final-icon`, commit `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Rama de preparación independiente: `dream-clock-release-prep-no-ads`.
- No fusionar, no modificar estable, no enviar a testers ni publicar sin autorización expresa.
- Los testers informaron que las funciones principales estaban funcionando; el único cambio funcional solicitado fue “Ningún tema”.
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
- Última compilación completamente confirmada: #366, ID `47853373237`, SUCCESS; version 5.2.14 / code 20 / target API 36.
- Artefactos generados: APK rebuild ID `16075507065`; AAB de prueba cerrada ID `16076080766`; AAB preview ID `16075038538`. Expiran 21/12/2026.
- Ningún AAB se ha enviado a Play Console.
- Las compilaciones #348–#366 corresponden a cambios posteriores; comprobar la última ejecución antes de entregar otro APK.
- CI comprueba identidad de paquete, firma, Billing, bloqueo de anuncios, assets de audio, galerías, video, selector 24 h, alarmas múltiples, countdown, snooze, edad/TFAT y UMP.
- CI no demuestra pruebas reales de dispositivo, consentimiento geográfico, compras, anuncios o comportamiento tras reinicio.

## Monetización — bloqueada hasta completar configuración externa
### Publicidad
- [x] SDK AdMob 25.5.0.
- [x] SDK UMP 4.0.0 y flujo de consentimiento preparado.
- [x] TFAT TEEN disponible desde GMA SDK 25.3.0; proyecto usa 25.5.0.
- [ ] Crear app y banner en AdMob; entregar solo App ID y Ad Unit ID públicos.
- [ ] Configurar y publicar mensajes UMP de privacidad/consentimiento en AdMob, incluidos mensajes europeos cuando correspondan.
- [ ] Verificar que la versión exacta del SDK siga autocertificada para Families antes de mostrar anuncios a usuarios sujetos a esas reglas.
- [ ] Probar edad menor de 13, 13–17, 18+, no indicado, consentimiento aceptado/rechazado y opciones de privacidad en Android real.
- [ ] Reemplazar IDs demo y habilitar anuncios solo después de revisar Data safety, políticas y consentimiento.
- [ ] No usar anuncios intersticiales, no mostrar anuncios al sonar la alarma y no hacer clic en anuncios propios.

### Compras Premium
- [x] Billing Library 9.1.0 y catálogo de cuatro productos integrados en el cliente.
- [ ] Crear/activar en Play Console: `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack`, `dreamclock_alarm_video`.
- [ ] Confirmar precios, países y descripciones localizadas.
- [x] El contenido previsto en UI es: seis mascotas Premium (zorro, panda, búho, oso, unicornio y dragón); cuatro escenarios Premium (montañas, espacio, aurora boreal y mundo submarino); cuatro accesorios Premium (corona, anteojos, brillo mágico y alas); y el pack de videos personalizados de alarma.
- [ ] Auditar que cada producto desbloquee únicamente su contenido, y que el pack de videos no desbloquee galerías ajenas.
- [ ] Desplegar backend seguro con Google Play Developer API para verificar `purchaseToken`, package, productId y estado PURCHASED.
- [ ] Persistir los tokens de forma segura, evitar duplicados/reutilización y procesar RTDN, reembolsos y revocaciones.
- [ ] Cambiar el cliente para otorgar entitlements solo después de respuesta verificada del backend.
- [ ] Probar compra aprobada, cancelada, pendiente, restauración, cambio de dispositivo/cuenta, reembolso y revocación con license testers.
- [ ] Mantener `PURCHASES_ENABLED=false` hasta completar backend y pruebas.

## Privacidad, seguridad y formularios
- [x] Política de privacidad actualizada con edad, almacenamiento local, Billing, AdMob y UMP.
- [ ] Verificar que `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html` sea públicamente accesible y que el contenido coincida con el binario final.
- [ ] Completar Data safety a partir de los SDK y tráfico reales; debe coincidir con la política.
- [ ] Completar Target audience and content declarando honestamente todos los grupos etarios reales.
- [ ] Completar Ads declaration, IARC Content Rating, App access y demás declaraciones.
- [ ] Revisar obligaciones legales de publicidad a adolescentes y edades de consentimiento por país; el selector no verifica edad ni sustituye asesoramiento legal.
- [ ] Revisar `allowBackup=true` y las reglas de backup/extracción de Android.
- [ ] Confirmar datos del responsable, correo de soporte y perfil de pagos/comerciante.
- [ ] Ejecutar PCAPdroid al final, limitado a DREAM CLOCK, sin descifrado TLS ni captura de otras apps.

## Firma, pruebas y publicación
- [x] versionCode candidato incrementado a 20 y versionName 5.2.14.
- [ ] Confirmar clave de subida contra Play App Signing y generar AAB final de producción con la firma correcta.
- [ ] Probar en Android real alarmas bloqueadas/cerradas, música, galería, video, edad, UMP, anuncios y compras.
- [ ] Verificar en Play Console los testers Android inscritos durante el período requerido (si aplica a la cuenta); usuarios iPhone no cuentan como testers Android.
- [ ] Completar ficha de tienda: icono, capturas, gráfico promocional, descripción, traducciones, correo y política.
- [ ] Confirmar países/precios y revisión de Play Console.
- [ ] Solo con autorización expresa, subir el nuevo build al canal cerrado; luego solicitar producción cuando Play Console lo permita.
- [ ] Publicar solo tras aprobación de Google y autorización expresa del titular.

## Estado
La rama contiene una candidata avanzada, no una publicación lista. Los IDs de AdMob, productos/precios, backend seguro de compras, configuración UMP en la cuenta, formularios de Play Console, pruebas reales y revisión final siguen siendo bloqueos externos. No habilitar monetización ni publicar hasta resolverlos.
