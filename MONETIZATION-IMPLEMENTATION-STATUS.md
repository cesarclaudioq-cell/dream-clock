> **AVISO — documento histórico:** varias secciones reflejan una candidata anterior (7–9/12, Cloud Run/Firestore, versionCode 20 y compras/anuncios desactivados). No usar esas secciones como estado operativo de la candidata actual. Para 5.2.14 versionCode 29, configuraciones de producción, backend Cloudflare y pendientes reales, consultar [RELEASE-STATUS-2026-12-11.md](RELEASE-STATUS-2026-12-11.md) y [MONETIZATION-OWNER-SETUP.md](MONETIZATION-OWNER-SETUP.md).

# DREAM CLOCK — Estado real de cierre y monetización

> Documento histórico actualizado de forma parcial. El estado vigente del 9/12/2026 está en [RELEASE-STATUS-2026-12-09.md](RELEASE-STATUS-2026-12-09.md). La arquitectura Cloud Run/Firestore mencionada en secciones anteriores fue sustituida por Cloudflare Workers + D1; no seguir las instrucciones antiguas de Cloud Run.

## Decisión funcional confirmada: videos incluidos y videos personales
- El titular entregó dos MP4 para incluir en DREAM CLOCK como contenido gratuito seleccionable.
- Video gratuito 1: 720×1600, H.264, 7,625 s. Es el video vertical del pescador dormido con la ovejita en el globo de sueño.
- Video gratuito 2: 192×144, H.264, 4,6 s. Animación breve de una oveja saltando; conservar su relación de aspecto y no ampliarlo con recorte ni deformación.
- Los dos videos incluidos serán gratuitos y no dependerán de Billing.
- El paquete `dreamclock_alarm_video` debe desbloquear exclusivamente la importación/uso de videos propios desde la galería. La experiencia debe explicar que el usuario puede elegir videos familiares, incluidos videos de sus hijos, sin subirlos a un servidor de DREAM CLOCK: se guardan localmente en el dispositivo.
- Esta decisión no autoriza publicidad, publicación ni activación de cobros. Mantener las compuertas de monetización cerradas hasta completar validación segura y configuración de Play Console.

Fecha de auditoría: 7 de diciembre de 2026

## Protección del proyecto
- Versión de referencia probada por el usuario y testers: DREAM CLOCK 5.2.13 / versionCode 19.
- Rama estable protegida: `dream-clock-5.2.13-final-icon`, commit `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Rama de trabajo: `dream-clock-release-prep-no-ads`.
- La rama de preparación sigue separada de la estable y no está fusionada ni enviada al canal cerrado. La diferencia exacta se verifica en GitHub antes de cada entrega.
- No tocar la rama estable, no modificar la alarma nativa estable, no enviar actualizaciones a testers ni publicar sin autorización expresa.
- PCAPdroid queda para la auditoría final de red; no se debe instalar ni ejecutar durante la preparación de código.

## Estado de la compilación más reciente
- GitHub Actions run #366, ID `47853373237`, commit `03249efa1d6207c3559e93f410cafcb541bcf237`: SUCCESS.
- Candidata compilada: versionName `5.2.14`, versionCode `20`, targetSdk 36.
- Artefactos: `DREAM-CLOCK-ANDROID-REBUILD` ID `16075507065`; `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA` ID `16076080766`; `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR` ID `16075038538`. Expiran el 21/12/2026.
- El artefacto llamado `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA` es solo un archivo de GitHub Actions; NO se subió a Play Console.
- CI pasó verificaciones automáticas de identidad, firma, Billing, bloqueo de anuncios, TFAT/UMP, pantalla de edad, audio, siete MP3, galerías, video de alarma, selector 24 h, alarmas múltiples, cuenta regresiva, posponer y menú.
- El usuario confirmó previamente que la compilación #340 tenía la opción “Ningún tema” correcta. La #366 contiene además la pantalla de edad y UMP.
- CI no sustituye pruebas físicas de edad, consentimiento geográfico, anuncios, compra, reinicio o tráfico de red.

## Funciones principales
- El usuario informó que los testers confirmaron que las funciones principales ya funcionan correctamente.
- El único cambio funcional reciente solicitado por testers fue añadir “Ningún tema” para que una imagen o video propio se muestre sin aplicar uno de los seis fondos. Ya está añadido en esta rama y compiló en run #340.
- No reabrir ni alterar el código de alarma, audio o video que los usuarios ya validaron salvo que aparezca un fallo reproducible y el usuario autorice el cambio.

## Publicidad — estado exacto
- Dependencia incluida: Google Mobile Ads SDK `play-services-ads:25.5.0`.
- Clase `DreamClockAds.java` con banner adaptable anclado inferior, contenedor separado del WebView y ocultamiento en pausa. Google UMP 4.0.0 está integrado para consentimiento y opciones de privacidad; la cuenta AdMob aún debe publicar los mensajes y falta la prueba real.
- IDs reales del titular integrados en la rama: App ID `ca-app-pub-6618967415887389~3975660489`; Banner ID `ca-app-pub-6618967415887389/3299718110`.
- `ADS_ENABLED_BY_OWNER=false`; además la preferencia `ads_enabled` debe estar activa. Por tanto, no se realizan solicitudes publicitarias en esta compilación.
- La pantalla neutral de cuatro opciones ya está implementada en la rama de preparación. La selección se guarda en preferencias nativas; menores de 13 y opción desconocida no pueden solicitar anuncios. 13–17 usa TFAT TEEN; 18+ usa UNSPECIFIED. Para un público mixto, Google exige neutral age screening si se muestran anuncios a niños/usuarios de edad desconocida, y que esos anuncios provengan de SDKs/versiones autocertificados para Familias.
- GMA 25.5.0 incorpora setAgeRestrictedTreatment() desde la API disponible en 25.3.0. Verificar la versión exacta en la lista Families antes de publicar; no se añadió mediación.
- Política de producto elegida por el titular: anuncios desde los 13 años, con tratamiento TEEN para 13–17; menores de 13 y no indicado sin anuncios. Aplicar UMP y revisar obligaciones locales antes de activar.
- App y banner reales ya creados e IDs integrados. Pendiente: publicar el mensaje europeo UMP en AdMob, confirmar aprobación/servicio, completar perfil de pagos/identidad si Google lo solicita y realizar pruebas reales. No usar anuncios reales durante desarrollo ni hacer clic en anuncios propios.

## Compras Premium — estado exacto
- Google Play Billing Library `9.1.0` incorporada.
- Producto de compra única creado y activado por el titular en Play Console: `pack_premium_dream_clock` (“Pack Premium DREAM CLOCK”).
- Precio configurado para Argentina: $5.000 ARS; precios localizados aplicados a los demás países seleccionados.
- Cliente Android y backend en esta rama actualizados para consultar ese ID único y conceder los cuatro derechos Premium solo después de verificación remota.
- La consulta de producto, flujo de compra, token de oferta, estado pendiente, acknowledgement y restauración están preparados en el cliente.
- `PURCHASES_ENABLED=false`: no se puede cobrar todavía en esta rama.
- Se agregó `backend/premium/` con verificación Google Play Developer API, Firestore, RTDN OIDC y pruebas unitarias; Android exige respuesta verificada del backend antes de conceder el entitlement. Endpoint aún vacío y `PURCHASES_ENABLED=false`; no se desplegó ni probó contra Play real. No habilitar ventas.
- Falta backend seguro (Cloud Run/Functions u otro), Google Play Developer API, service account con permisos mínimos, almacenamiento persistente, verificación del package/product/token/estado PURCHASED, protección contra reutilización, RTDN y reconciliación de compras anuladas/reembolsadas. No colocar secretos en GitHub, APK o chat.
- Falta definir y verificar exactamente qué contenido desbloquea cada pack en toda la aplicación.
- Probar compra aprobada, cancelada, pendiente, restauración, cambio de cuenta, reembolso y revocación con license testers.

## Política, privacidad y datos
- `privacy.html` es un borrador técnico, NO una política pública final. Debe publicarse en una URL pública y verificable.
- Completar Data safety según los SDKs y comportamiento real del binario final, incluidos Google Mobile Ads, Billing y cualquier backend. No declarar “no se recopilan datos” sin evidencia.
- Completar Target audience and content con grupos de edad verdaderos; la decisión del titular es público general que incluye niños, adolescentes y adultos. No declarar edades que no correspondan al diseño real.
- Completar IARC Content Rating Questionnaire, Ads declaration, App access, política de privacidad, Families declarations si corresponden, países/precios y datos de contacto/soporte en Play Console.
- Revisar las prácticas de datos de niños, identificador publicitario y SDKs de terceros. La auditoría final de tráfico de red con PCAPdroid queda al final, según lo acordado.
- El manifiesto tiene `allowBackup=true`; revisar si las copias de seguridad del sistema incluyen datos de preferencias/archivos y reflejarlo correctamente en la política o ajustar con cuidado.
- No hay verificación todavía del formulario Data safety contra el tráfico real.

## Firma, paquete y versión
- Package de producción: `com.cesarclaudioq.dreamclock`.
- `versionCode=20`, `versionName=5.2.14` en la rama candidata; la estable conserva versionCode 19 / 5.2.13. Antes de Play se debe confirmar la clave de subida.
- El APK de prueba paralelo usa sufijo de aplicación `.preview2` y sufijo de versión `-preview`, por lo que no es el paquete de producción.
- El AAB de producción usa el package ID definitivo, pero versionCode 19 coincide con la versión de referencia. Antes de enviar una actualización a Play Console debe aumentarse a un versionCode superior (por ejemplo 20) y comprobar que la firma/clave de subida coincide con la configuración de Play App Signing.
- No subir el AAB actual como actualización de la versión 19.

## Google Play: canal cerrado y publicación
- El usuario informó que creó un test cerrado con 12 testers; algunos usaban iPhone, que no cuenta como opt-in Android para una app Android.
- Para cuentas personales creadas después del 13/11/2023, Google exige al menos 12 testers inscritos continuamente durante 14 días antes de solicitar acceso a producción. Confirmar en Play Console la cuenta, cantidad de testers Android que aceptaron y fecha/continuidad exacta; no asumir que el requisito ya está cumplido.
- La ficha de tienda tiene un borrador con descripción, pero revisar icono, capturas, gráfico promocional, traducciones, correo y enlaces públicos.
- Verificar identidad, dispositivo y perfil de pagos/comerciante que solicite Play Console.
- Solicitar acceso a producción solo cuando Play Console habilite el requisito y la revisión legal/técnica esté cerrada.

## Próximos pasos en orden seguro
1. Mantener compras y anuncios desactivados mientras se completa configuración.
2. Cerrar el diseño y la implementación de pantalla neutral de edad / política de anuncios para público mixto.
3. Titular: crear app y banner en AdMob; compartir solo los dos IDs públicos, nunca credenciales.
4. Titular: crear los cuatro productos de compra única en Play Console con nombres, descripciones, precios y países.
5. Implementar y desplegar backend de verificación de compras con credenciales guardadas en el entorno seguro del proveedor.
6. Conectar cliente al backend y probar todos los estados de compra y revocación.
7. Publicar la política de privacidad y completar Data safety, público objetivo, anuncios, clasificación y demás declaraciones con datos reales.
8. Revisar firma de subida y aumentar versionCode antes del siguiente AAB de Play.
9. Pruebas finales en Android real para banner, ausencia de anuncios en alarma, edad/consentimiento, compra/restauración y funciones ya probadas.
10. Ejecutar auditoría de tráfico con PCAPdroid al final, con alcance limitado a DREAM CLOCK, sin descifrado TLS ni captura de otras apps, y sin borrar/actualizar/desinstalar la versión estable del usuario.
11. Solo con autorización expresa del titular, enviar nuevo build a prueba cerrada; después solicitar acceso a producción y publicar tras aprobación de Google.

## Referencias oficiales consultadas el 7/12/2026
- Google Play Families: https://support.google.com/googleplay/android-developer/answer/9893335
- Lista de SDKs de anuncios autocertificados: https://support.google.com/googleplay/android-developer/answer/12955712
- Requisitos de prueba cerrada: https://support.google.com/googleplay/android-developer/answer/14151465
- Integración y verificación de compras: https://developer.android.com/google/play/billing/integrate
- RTDN y compras anuladas: https://developer.android.com/google/play/billing/rtdn-reference

## Regla final
Compilar no equivale a publicar ni a probar anuncios/compras. No activar monetización, no fusionar, no actualizar testers y no publicar a producción hasta cumplir las dependencias externas, verificar el dispositivo y recibir autorización expresa del titular.


## Decisión de ingeniería sobre anuncios (7/12/2026)
- Política de producto elegida: anuncios desde los 13 años. La pantalla neutral separa “Menor de 13 años”, “13 a 17 años” y “18 años o más”.
- Opciones de igual jerarquía: “Menor de 13 años”, “13 a 17 años”, “18 años o más”. Sin edad preseleccionada, sin incentivos para elegir una edad mayor y sin recopilar fecha de nacimiento completa.
- Menores de 13, selección omitida, estado desconocido o error: anuncios apagados. Para 13–17, aplicar TFAT TEEN y desactivar personalización/remarketing. No bloquear alarmas ni funciones principales.
- La edad elegida se conserva localmente y puede revisarse en Ajustes; no se envía a un backend de DREAM CLOCK.
- Esto es una decisión técnica conservadora, no una certificación legal. Play Console debe declarar la audiencia real del producto y la política debe reflejar el comportamiento efectivo.
- La documentación actual de AdMob indica que TFCD/TFUA están obsoletos y deben migrarse a Tag for Age Treatment (TFAT). Antes de activar anuncios hay que comprobar el API exacto disponible en la versión de SDK y la lista vigente de Families Self-Certified SDKs.


## Corrección de decisión de audiencia (7/12/2026)
- El titular definió el umbral: sin anuncios para menores de 13; anuncios desde los 13 años.
- Pantalla neutral: “Menor de 13 años”, “13 a 17 años”, “18 años o más”. No preseleccionar ni incentivar una respuesta.
- 13–17: aplicar Google Mobile Ads TFAT TEEN; desactivar anuncios personalizados y remarketing; asegurar contenido y formatos apropiados para adolescentes y cumplir legislación local.
- 18+: tratamiento según edad adulta y consentimiento aplicable.
- Menor de 13, edad desconocida, pantalla omitida o error: no cargar anuncios.
- Si Play Console clasifica edades 13–15 o 16–17 como niños en determinados territorios, o si la app incluye menores en audiencia objetivo, mantener los requisitos Families correspondientes; el SDK debe estar en la lista vigente de autocertificados para las solicitudes a niños/edad desconocida. La selección de 13+ no elimina por sí sola las obligaciones de Families.
- No habilitar anuncios hasta implementar la pantalla, verificar la API TFAT del SDK actual y comprobar comportamiento en dispositivo.


## Avance técnico posterior a la auditoría inicial
- Pantalla de edad y opciones de privacidad añadidas a la UI; el grupo se guarda en preferencias nativas sin fecha de nacimiento.
- Native bridge expone getAgeGroup/setAgeGroup/showAdPrivacyOptions/openPrivacyPolicy.
- DreamClockAds usa AgeRestrictedTreatment.TEEN para 13–17 y UNSPECIFIED para adultos, y comprueba UMP canRequestAds antes de cargar un banner.
- Google UMP 4.0.0 añadido; las opciones de privacidad tienen un punto de entrada visible en el pie de la app.
- Se mantiene el bloqueo de anuncios: ADS_ENABLED_BY_OWNER=false y solo IDs demo. No se envían solicitudes publicitarias.
- Política de privacidad actualizada en privacy.html de la rama de preparación y copiada a main para GitHub Pages. La URL de Pages no pudo verificarse con el navegador de auditoría; confirmar manualmente antes de registrarla en Play Console.
- Candidata actual: versionName 5.2.14 / versionCode 20. La estable sigue 5.2.13 / 19.


## Corrección de estado — AdMob y compilación #376 (7/12/2026)
Esta actualización reemplaza las menciones anteriores de IDs de demostración o de que la app/unidad AdMob aún no fue creada:
- El titular registró DREAM CLOCK manualmente en AdMob como app Android aún no publicada y creó la unidad banner principal.
- App ID real integrado en esta rama: `ca-app-pub-6618967415887389~3975660489`.
- Banner Ad Unit ID real integrado: `ca-app-pub-6618967415887389/3299718110`.
- Los IDs reales están en AndroidManifest.xml y DreamClockAds.java; las validaciones CI también los comprueban.
- Los anuncios siguen desactivados deliberadamente: `ADS_ENABLED_BY_OWNER=false` y preferencia `ads_enabled=false`. No se envían solicitudes publicitarias.
- Falta revisar aprobación de app/unidad y configurar/publicar mensajes UMP en AdMob.
- Candidata más reciente: run #376, ID `47883525491`, commit `08687e678dda7aa5e276f4c2c31e9070faf6b6d7`, SUCCESS. APK rebuild ID `16088607033`; AAB cerrado ID `16087143820`; AAB preview ID `16087019028`.
- El usuario instaló el APK de prueba paralelo, confirmó que abre y entra al menú, y confirmó que las funciones de alarma probadas funcionan. No modificar el código de alarma.
- Pendiente: mensajes UMP, verificación de privacidad pública, productos de compra y backend seguro. No activar anuncios/compras ni enviar builds a testers.


## Estado consolidado vigente — 7 de diciembre de 2026, después de la compilación #377
Este apartado es la referencia vigente y prevalece sobre las secciones históricas anteriores cuando haya contradicciones.

### Aplicación y versiones
- El titular confirma que las funciones principales de DREAM CLOCK ya fueron terminadas y probadas; el único cambio reciente indicado por el titular fue agregar un botón de privacidad publicitaria.
- No reabrir ni volver a probar las funciones funcionales ya aceptadas, salvo que el titular reporte un fallo nuevo y reproducible.
- Rama estable protegida: `dream-clock-5.2.13-final-icon`, versión 5.2.13 / versionCode 19. No modificarla ni enviar actualizaciones a testers sin autorización expresa.
- Rama candidata: `dream-clock-release-prep-no-ads`, versión 5.2.14 / versionCode 20, package de producción `com.cesarclaudioq.dreamclock`; APK paralelo de vista previa usa `.preview2`.
- GitHub Actions run #377, ID `47894774934`, commit `03411134d19f506a6874bfb37989b290e7330570`: SUCCESS. Artefactos creados: APK de preview, AAB de preview y AAB de producción para futura carga a Play Console. Los artefactos de Actions no equivalen a publicación en Play.

### AdMob y consentimiento
- La app DREAM CLOCK y la unidad banner real ya fueron registradas por el titular en AdMob. IDs reales integrados: App ID `ca-app-pub-6618967415887389~3975660489`; banner `ca-app-pub-6618967415887389/3299718110`.
- SDK Mobile Ads 25.5.0 y UMP 4.0.0 están integrados; el botón de opciones de privacidad está en la app.
- Mensaje europeo UMP NO publicado: el titular mostró la pantalla inicial de “Reglamentos europeos”; la creación del mensaje aún no se completó. No marcarlo como creado ni publicado hasta ver el estado publicado en AdMob.
- Anuncios siguen deliberadamente apagados: `ADS_ENABLED_BY_OWNER=false` y preferencia local `ads_enabled=false`. No habilitar hasta terminar mensaje/consentimiento, confirmar política y declaraciones de audiencia/Families, y hacer prueba real.

### Compras
- Billing Library 9.1.0 y cuatro IDs de compra única están en el código: `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack`, `dreamclock_alarm_video`.
- Compras siguen apagadas: `PURCHASES_ENABLED=false`. No se confirmó que los cuatro productos estén creados y activos en Play Console.
- La implementación cliente actual NO tiene verificación de compra en servidor ni tratamiento robusto de revocaciones/reembolsos. No habilitar cobros comerciales hasta desplegar backend seguro, validar tokens contra Google Play Developer API y probar ciclo de vida de compra.

### Trabajo pendiente externo y no automatizable desde el repositorio
- AdMob: el titular debe completar/publicar el mensaje de consentimiento en la cuenta; la documentación oficial indica seleccionar app(s), pulsar Confirm, completar idioma/opciones/segmentación, añadir URL de política y pulsar Publish o Save draft. Fuente: https://support.google.com/admob/answer/10113207?hl=en
- Play Console: crear/configurar productos y precios; completar Data safety, audiencia objetivo, declaración de anuncios, IARC, ficha y acceso a producción según la elegibilidad real de la cuenta.
- Backend: falta elegir/proveer un proyecto de nube y credenciales seguras para desplegar verificación de compras; no se deben solicitar ni guardar secretos en el repositorio o chat.
- La política pública debe verificarse en navegador real antes de registrarla en AdMob/Play. La comprobación con navegador de auditoría no pudo abrir la URL de GitHub Pages; esto no prueba por sí solo que la URL esté caída.
- Las tareas que requieren acceso del titular a AdMob/Play Console o decisiones de cuenta se reservan para el final; no volver a pedir pruebas de funciones ya aceptadas.

### Regla de continuidad
Usar este estado consolidado como punto de reanudación. No reiniciar la auditoría funcional de la aplicación. Registrar cada cambio real con fecha, commit y evidencia. No declarar completada una tarea externa sin evidencia visible de la consola correspondiente.



## Avance técnico — consentimiento por edad y revisión de permisos (7 de diciembre de 2026)
- Commit `464a8db0dc3cdb68f00f03aeb23c35dbaada4a7d`: UMP puede iniciar su actualización aunque el titular mantenga apagadas las solicitudes de anuncios. Esto separa la gestión del consentimiento de la decisión de servir anuncios.
- Commit `138fc9d0209c6066bc566530ace11cdd20f9905a`: se evita iniciar el flujo UMP antes de que exista una selección de grupo de edad y para los grupos menor de 13 / edad desconocida. Los grupos 13–17 y 18+ pueden actualizar UMP, aun con anuncios desactivados.
- El bloqueo de anuncios sigue activo (`ADS_ENABLED_BY_OWNER=false`); no se carga banner ni se envían solicitudes publicitarias.
- Revisión estática de AndroidManifest.xml: permisos declarados para Internet, alarmas exactas, reinicio, pantalla completa, notificaciones, wake lock, vibración y servicio foreground de reproducción multimedia. MainActivity solicita notificaciones y acceso a pantalla completa cuando corresponde; antes de guardar una alarma vuelve a comprobar notificaciones, pantalla completa y alarmas exactas.
- Política privacy.html actualizada está presente en la rama `main` del repositorio. La URL pública de GitHub Pages no pudo abrirse desde el navegador de auditoría; no afirmar que está publicada/operativa hasta comprobarla desde navegador normal.
- Run #379 (ID `47939339059`) compilaba el commit `464a8db` al momento de la revisión. El commit posterior `138fc9d` requiere su propia compilación exitosa antes de considerar validado el cambio completo.
- No se modificó la rama estable, el código de alarmas, los productos, la configuración de producción ni se activaron anuncios o compras.
\n\n## Actualización técnica 8/12/2026\n- El código de backend está en `backend/premium/`; ver README para despliegue.\n- `DreamClockBilling.java` ahora falla cerrado si no hay endpoint HTTPS configurado y no concede compras desde callback local.\n- La app consulta compras al volver a primer plano y vuelve a verificar los tokens activos con el servidor una vez que el endpoint sea configurado.\n- Falta desplegar Cloud Run/Firestore/RTDN, ejecutar `npm test`, configurar endpoint HTTPS y realizar pruebas reales con license testers.\n- Los anuncios permanecen apagados; el mensaje europeo no está publicado por el código y requiere la cuenta AdMob.\n

## Actualización vigente — 9 de diciembre de 2026
- La candidata técnica se encuentra en `dream-clock-5.2.14-cloudflare-integration`; 5.2.13 y los testers no se modifican.
- El backend elegido es `backend/premium-cloudflare/` con Worker `dream-clock-premium` y D1 existente configurada en `wrangler.toml`. El Worker no está desplegado.
- CI del Worker y Wrangler dry-run pasaron en el run `48386618467`; el job de despliegue se omitió por requerir secretos y confirmación manual.
- La integración Android mantiene `PURCHASES_ENABLED=false` y `PREMIUM_BACKEND_URL` vacío. No habilitar compras hasta completar la prueba de licencia real.
- `ADS_ENABLED_BY_OWNER=false`: anuncios apagados hasta consentimiento, políticas y formularios.
- Para el estado actual y las tareas del titular, usar `RELEASE-STATUS-2026-12-09.md`.
