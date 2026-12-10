# DREAM CLOCK — Estado técnico de cierre al 9 de diciembre de 2026

## Resumen

La versión 5.2.14 es la candidata para público. La rama estable 5.2.13 de testers permanece intacta. El catálogo Premium está integrado. El backend Cloudflare Workers + D1 se desplegó correctamente el 9/12/2026 (hora de Argentina). Las compras y los anuncios siguen deshabilitados mientras faltan las pruebas reales y las declaraciones finales de Play Console.

## Ramas y protección

- Estable de testers: `dream-clock-5.2.13-final-icon` — SHA verificado sin cambios: `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- Candidata técnica: `dream-clock-release-prep-no-ads`.
- PR #3 integró el backend Cloudflare en la candidata 5.2.14.
- El Worker antiguo de prueba `withered-haze-a1ee` no se reemplazó ni eliminó.
- No se actualizaron testers ni se subió un AAB a Play Console.

## Trabajo terminado

### Aplicación y catálogo

- Versión candidata: 5.2.14, versionCode 20, targetSdk 36.
- 16 mascotas, 8 escenarios y 8 accesorios Premium presentes en el repositorio.
- Los dos videos incluidos siguen siendo gratuitos.
- Los videos personales adicionales siguen bloqueados detrás de Premium.
- Se conservan alarmas, música, galería, video de alarma, formato 24 horas, temporizador, cronómetro y posponer.
- Los anuncios están preparados para mostrarse solo a adolescentes/adultos elegibles después de UMP y consentimiento; menores de 13 años y grupo desconocido no reciben solicitudes. La variante preview build #506 lleva esta compuerta habilitada de forma condicionada. La publicación de mensajes CMP y declaraciones de Play Console sigue siendo requisito externo.

### Backend Cloudflare Premium

- Worker creado y desplegado: `dream-clock-premium`.
- URL: https://dream-clock-premium.cesar-claudio-q.workers.dev
- D1 existente `dream-clock-premium`, binding `DB`; migración aplicada correctamente.
- El secreto `GOOGLE_SERVICE_ACCOUNT_JSON` se instaló en el Worker desde GitHub Actions.
- Primer despliegue real: [GitHub Actions #53](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48442306627), SUCCESS. Actualización posterior de `/ready`: [run #60](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48569591609), SUCCESS.
- `/health` y `/ready` originales respondieron correctamente: tabla D1 y OAuth de Google verificados.
- Se reforzó `/ready` para consultar en modo solo lectura el catálogo de One-Time Products de Google Play. Despliegue actualizado confirmado en [GitHub Actions #60](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48569591609), SUCCESS. La comprobación real devuelve `googlePlayDeveloperApiRead=ok`, producto `pack_premium_dream_clock` encontrado, 1 opción de compra y 1 opción activa/disponible.
- Las pruebas unitarias, sintaxis y Wrangler dry-run pasaron en [run #59](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48447497162), SUCCESS.

### Credenciales y permisos

- Los tres GitHub Actions Secrets están creados: `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON`. Sus valores no están en el repositorio ni en el chat.
- La cuenta `dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com` está activa.
- En Play Console se guardaron los permisos de DREAM CLOCK: ver información de la aplicación, ver datos financieros y gestionar pedidos/suscripciones; el permiso de administrador permanece desactivado.
- Consulta real de solo lectura a Google Play Developer API confirmada: `googlePlayDeveloperApiRead=ok`. El producto único existe y tiene una opción activa. La verificación de un token de compra real permanece pendiente.

### Android 5.2.14

- `DreamClockBilling.java` apunta al Worker HTTPS anterior.
- La variante preview2 mantiene `PURCHASES_ENABLED=false` porque no usa el identificador registrado en la ficha de Google Play; la variante `production` usa el package oficial y `PURCHASES_ENABLED=true` para el AAB de Play.
- El cliente solo concede Premium tras recibir `verified=true` y el product ID esperado.
- Build #487 fue la última base conocida que el titular probó en el teléfono.
- Build #506 terminó SUCCESS en [GitHub Actions #506](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48583810009). Generó la actualización firmada de vista previa `com.cesarclaudioq.dreamclock.preview2`, versión `5.2.14-preview`, versionCode 22, targetSdk 36. Se verificaron firma, identidad de paquete, Billing, AdMob/UMP con compuerta de edad y consentimiento, selector de audio, galería, video en pantalla bloqueada, alarmas múltiples, temporizador, snooze, catálogo Premium y los dos videos sin duplicados. El APK preview se generó como artefacto `DREAM-CLOCK-ANDROID-REBUILD`, ID `16423727872`, disponible hasta 24/12/2026.
- Las clases nativas `AlarmReceiver`, `AlarmScheduler`, `AlarmActivity`, `AlarmSoundService`, `AlarmStore`, `AlarmBootReceiver` y `AlarmSnoozeReceiver` son idénticas al baseline probado de build #487. La única lógica nativa añadida relacionada con video resuelve los dos MP4 incluidos y los excluye de la lista de videos personales, sin cambiar su reproducción por la alarma.
- Build #506 también generó el AAB oficial de Play (artefacto `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, ID `16423223132`) y el APK producción (ID `16423836526`). No se subió ningún AAB a Play Console ni se publicó una versión.
- Artefactos de GitHub Actions #487, disponibles hasta el 24/12/2026:
  - APK vista previa: `DREAM-CLOCK-ANDROID-REBUILD`, artifact ID `16354692418`.
  - AAB vista previa (no publicar): `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR`, artifact ID `16353953459`.
  - AAB producción / Play: `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA`, artifact ID `16354267902`.
  - APK producción: `DREAM-CLOCK-APK-PRODUCCION-NO-INSTALAR-SIN-COMPROBAR-FIRMA`, artifact ID `16355750556`.
- Se creó una rama separada de billing test durante la depuración; no usar su APK de package oficial para actualizar la app preview2. El APK de preview actualizable de la #506 es el que corresponde a la app instalada.
- APK de prueba firmado y verificado: [GitHub Actions #1 — Billing License Test Only](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48574607630). Artefacto `DREAM-CLOCK-5.2.14-BILLING-LICENSE-TEST-ONLY-APK`, ID `16419071728`, disponible hasta 24/12/2026. Package oficial `com.cesarclaudioq.dreamclock`, versionCode 21, versionName `5.2.14-billing-test`.
- Este APK no se publicó ni se subió a Play Console. No compartirlo ni usarlo fuera de License Testing.
- La cuenta propietaria de Play Console es automáticamente License Tester según Google; no hace falta crear otra cuenta. Para la prueba el teléfono debe usar esa misma cuenta en Play Store. La documentación oficial confirma que el propietario se considera tester licenciado y que las pruebas usan métodos de pago que no cobran al tester.

### Privacidad

- La política pública `privacy.html` de GitHub Pages se actualizó en `main` el 9/12/2026 para describir Google Play Billing, el backend Cloudflare, el hash del token de compra, el order ID y la compuerta actual de anuncios/compras.
- La misma actualización está en la rama candidata.
- La declaración de Seguridad de los datos de Play Console debe coincidir con la versión que finalmente se publique.

## Pendientes reales

1. La cuenta propietaria de Play Console es automáticamente License Tester según Google; iniciar sesión con esa misma cuenta en Play Store del dispositivo. No hace falta crear otro usuario ni dar permisos de administrador.
2. Descargar el APK de prueba desde [GitHub Actions #1](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48574607630), artefacto `DREAM-CLOCK-5.2.14-BILLING-LICENSE-TEST-ONLY-APK`. Instalarlo solo en un dispositivo de prueba. Comparte el package ID oficial y versionCode 21; al instalarlo en un teléfono que tenga 5.2.13, actualiza únicamente esa instalación local. Para preservar tu copia de 5.2.13, usá otro teléfono o no instales este APK en el dispositivo que necesitás conservar.
3. En el diálogo de compra, continuar solo si Google Play indica expresamente que es una compra de prueba y muestra un método de pago de prueba; si aparece método o cargo real, cancelar inmediatamente.
4. Probar compra aprobada, cancelada, pendiente y restauración. Confirmar que solo se concede Premium tras `verified=true` del backend. El reembolso/anulación se comprueba aparte; su conciliación es diaria.
5. Confirmar la disponibilidad regional del producto para la cuenta de prueba. `/ready` confirma 1 opción activa en al menos una región; no informa si Argentina está incluida. Play Billing Lab permite probar una región elegible con la cuenta licenciada.
5. Completar en Play Console la declaración de `USE_FULL_SCREEN_INTENT` (la app es de alarma) y revisar la autorización de alarmas exactas. El APK declara `SCHEDULE_EXACT_ALARM`, no `USE_EXACT_ALARM`.
6. Revisar UMP/consentimiento europeo en AdMob, política Families y audiencia mixta antes de habilitar publicidad.
7. Completar Seguridad de los datos, público objetivo, IARC, declaración de anuncios y demás declaraciones de Play Console con información consistente con los SDK y la versión enviada.
8. Confirmar el estado de los 12 testers y los 14 días, si ese requisito aplica a la cuenta.
9. Confirmar el perfil de pagos/comerciante cuando Google termine su revisión.

## Controles obligatorios

- Mantener `PURCHASES_ENABLED=false` hasta terminar la prueba de licencia.
- Mantener `ADS_ENABLED_BY_OWNER=false` hasta finalizar consentimiento y revisión de políticas.
- No modificar `dream-clock-5.2.13-final-icon` ni el canal de testers. La rama estable conserva el SHA `4bdd4cecc8a6fc72e5e590d4df81c1f925a12e14`.
- No subir el AAB ni publicar sin las pruebas, las declaraciones y autorización final del titular.
- Mantener Cloudflare Workers Free y D1 Free; no agregar una forma de pago ni aceptar upgrade pago.

## Conclusión

El catálogo y el backend base ya están preparados; los secretos y permisos están configurados y el Worker ya está desplegado. La etapa restante es instalar el APK aislado de License Testing y completar la primera compra de prueba, verificar restauración/anulación y finalizar las declaraciones externas de Play Console/AdMob. El backend y el producto ya fueron comprobados; la candidata normal y la 5.2.13 siguen con sus compuertas cerradas. No simular esos resultados ni activar las compras antes de superarlos.
