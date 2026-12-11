# DREAM CLOCK — Configuración de cuentas para el cierre de 5.2.14

**Referencia de estado vigente:** RELEASE-STATUS-2026-12-11.md  
**Candidata:** 5.2.14 / versionCode 29 / targetSdk 36  
**Rama:** dream-clock-5.2.14-release-readiness

Esta guía separa lo que ya está configurado en el código de lo que todavía necesita una acción del titular en Play Console, AdMob, GitHub o Cloudflare. No requiere compartir contraseñas, claves privadas, tokens de compra ni JSON de service account por chat.

## 1. AdMob y consentimiento

### Lo que ya está en el código
- Google Mobile Ads SDK 25.5.0 (rama Legacy).
- Google UMP 4.0.0.
- App ID y banner ID del titular.
- Un banner adaptable separado de la pantalla de alarma.
- La configuración normal de GitHub Actions usa el ID de prueba de Google.
- Solo el grupo de edad adulto (18+) puede pasar a UMP y solicitar anuncios cuando UMP indica que puede hacerlo.
- Menores de 18, edad no indicada o no seleccionada: sin solicitudes publicitarias.
- No se incluyen anuncios en AlarmActivity.

### Acciones del titular
1. Entrar a https://admob.google.com/ con la cuenta propietaria.
2. Confirmar que DREAM CLOCK y la unidad de banner están aprobadas y corresponden al paquete com.cesarclaudioq.dreamclock.
3. En Privacy & messaging, configurar, publicar y probar los mensajes de consentimiento de Europa y demás regiones aplicables.
4. Revisar identidad, perfil de pagos y estado de la app en AdMob.
5. Mantener los IDs de prueba hasta confirmar la experiencia UMP y las declaraciones de Play Console.

No seleccionar LIVE_AFTER_ADMOB_CONSENT_CONFIRMED en GitHub Actions hasta terminar esos pasos. Las ejecuciones normales siguen en modo de prueba; los anuncios de prueba no generan ingresos.

Google publicó el SDK Mobile Ads Next-Gen como opción preferida en 2026. La rama 25.x Legacy sigue dentro de su ciclo de soporte publicado actualmente; no migrar en el cierre de esta versión sin una compilación y pruebas específicas. Planificar esa migración después del lanzamiento.

## 2. Producto Premium de Google Play

Producto de compra única:
- ID: pack_premium_dream_clock.
- Nombre: Pack Premium DREAM CLOCK.
- Precio configurado por el titular para Argentina: $5.000 ARS, con precios localizados en los países seleccionados.
- Es una compra única no consumible, no una suscripción.

Las compras quedan bloqueadas por defecto en los builds de push. El producto y su precio siguen consultándose, pero el botón de compra no inicia Billing hasta que el titular ejecute manualmente GitHub Actions con `purchases_mode = ENABLE_FOR_LICENSE_TEST_AFTER_WORKER_DEPLOYED`. Antes de compilar con compras activas, el workflow exige que el Worker HTTPS responda `/ready` y que `/play-product-check` confirme que `pack_premium_dream_clock` tiene una opción de compra única activa y precio para Argentina. La variante de preview conserva un identificador de paquete distinto y Billing bloquea las compras en esa variante. Después de esa compilación, la primera compra debe realizarse con una cuenta incluida en License Testing, no con una compra comercial real.

Antes de habilitar ventas públicas, completar una compra con License Tester desde Google Play y verificar:
- Google Play devuelve una compra PURCHASED.
- El Worker responde verified=true y el productId esperado.
- Se desbloquean los derechos Premium.
- Restaurar compras conserva el acceso.
- Una compra pendiente o cancelada no desbloquea.
- Una compra anulada/reembolsada termina retirando los derechos.

Para la primera prueba no hace falta pagar dinero real: configurar la cuenta como License Tester y usar el método de prueba de Google Play Billing. No enviar una compra comercial antes de completar las pruebas.

## 3. Backend Premium — Cloudflare Workers + D1

Arquitectura elegida para 5.2.14:
- Worker: dream-clock-premium.
- Base D1 existente: dream-clock-premium.
- Binding: DB.
- Producto: pack_premium_dream_clock.
- URL configurada en la candidata: https://dream-clock-premium.cesar-claudio-q.workers.dev.

No continuar el camino histórico de Cloud Run/Firestore. No crear otra base ni reemplazar D1.

### Secretos que debe comprobar el titular en GitHub
Repositorio cesarclaudioq-cell/dream-clock → Settings → Secrets and variables → Actions:

1. CLOUDFLARE_API_TOKEN.
2. CLOUDFLARE_ACCOUNT_ID.
3. GOOGLE_SERVICE_ACCOUNT_JSON.

El JSON debe corresponder a la cuenta de servicio dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com. Nunca pegar secretos en el chat, repositorio, Issues, comentarios o logs.

### Despliegue protegido
El workflow premium-cloudflare.yml:
- Ejecuta las pruebas unitarias, chequeo de sintaxis y Wrangler dry-run.
- Tiene un despliegue manual cuyo valor por defecto es DO_NOT_DEPLOY.
- Solo ejecuta el despliegue si el titular selecciona DEPLOY_DREAM_CLOCK_PREMIUM.
- Usa la configuración de D1 existente; no crea ni reemplaza bases.
- Después comprueba /ready y /play-product-check, incluido el producto de compra única activo y el precio para Argentina.

Mantener Workers Free y D1 Free. No pasar a un plan Paid ni agregar facturación. Si Cloudflare ofrece una actualización paga o pide método de pago, detenerse.

El endpoint /ready confirma la configuración y OAuth, pero no demuestra por sí solo que el permiso de Google Play Developer API sea suficiente para una compra real. El flujo de compra con License Tester sigue siendo obligatorio.

## 4. Público, edad y anuncios

La intención de producto confirmada es ofrecer DREAM CLOCK a niños, adolescentes y adultos. La pantalla de edad solicita la fecha de nacimiento libremente y calcula la categoría localmente; la fecha no se envía al servidor de DREAM CLOCK. Solo se conserva el grupo de edad.

La declaración de público objetivo de Play Console debe describir el público real según el diseño, recursos gráficos, ficha y experiencia. El control de edad local no sustituye la declaración de audiencia ni la revisión de Google.

El código comercial preparado bloquea todos los anuncios a menores de 18 años y usuarios con edad no indicada. La publicidad no debe activarse con cambios de código que amplíen esa elegibilidad sin una revisión de Families, consentimiento y normativa local.

## 5. Orden para cerrar las cuentas

**Estado confirmado por el titular:** los tres GitHub Actions secrets ya están creados. No volver a pedir que se creen ni pedir que se envíen sus valores.

1. Ejecutar el workflow manual de Cloudflare desde la rama `dream-clock-5.2.14-release-readiness` con `DEPLOY_DREAM_CLOCK_PREMIUM`. No crear ni reemplazar Worker/D1; mantener Workers Free y D1 Free.
2. Confirmar que la ejecución despliega el Worker y supera `/ready` y `/play-product-check`, con producto activo y precio AR.
3. Generar la candidata Android para License Tester mediante el dispatch protegido, solo después del punto 2.
4. Instalar esa candidata desde el canal de prueba de Google Play y validar compra, restauración y que una compra pendiente/anulada no otorgue derechos. La primera prueba no debe usar dinero real.
5. Configurar/publicar mensajes UMP en AdMob y mantener TEST hasta que estén probados.
6. Completar en Play Console: público objetivo, contiene anuncios, Seguridad de los datos, IARC, acceso a la app y declaraciones de permisos especiales.
7. Adjuntar el video real que muestra cómo se inicia la reproducción de audio/video para declarar `mediaPlayback`.
8. Confirmar en Play Console los requisitos del período de prueba cerrada de Android.
9. Revisar el AAB final, comparar su certificado de carga con Play Console y solicitar producción solo cuando estén completos los controles anteriores.

## Protección de producción

- No modificar `dream-clock-5.2.14-alpha-monetization-source` ni la versión de los testers 5.2.14 / versionCode 27.
- No subir un AAB a Play Console ni actualizar Alpha sin autorización expresa.
- No publicar anuncios comerciales antes de la prueba UMP y la revisión de política.
- No habilitar ventas públicas antes de la compra de licencia y la validación integral.
- No aceptar planes pagos de Cloudflare.
- Nunca declarar una compra, un despliegue o una aprobación como exitosa sin evidencia de la comprobación.

## 6. Compras para menores y controles familiares

DREAM CLOCK no implementa un PIN parental propio ni intenta reemplazar la autenticación de Google Play. Las compras se procesan exclusivamente mediante Google Play Billing. Para cuentas infantiles/supervisadas, el adulto responsable debe configurar la aprobación de compras en Family Link o los controles parentales de Google Play, por ejemplo la opción de exigir aprobación para compras dentro de aplicaciones. Google indica que estas aprobaciones se aplican a compras realizadas mediante el sistema de facturación de Google Play.

El texto de la tienda de DREAM CLOCK recuerda que los menores necesitan autorización y supervisión de un adulto. Esto no configura Family Link automáticamente: el titular debe mantener esa explicación en la app y los padres deben activar las aprobaciones en la cuenta/dispositivo correspondiente.

Guía oficial: https://support.google.com/googleplay/answer/7039872

## Registro de acciones del titular — 11/12/2026

El titular confirma en la conversación que las tres GitHub Actions secrets `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` y `GOOGLE_SERVICE_ACCOUNT_JSON` ya fueron creadas/configuradas. **No volver a solicitar que las cree ni que repita esa comprobación.** Continuar desde la etapa siguiente: validar el Worker activo y ejecutar las comprobaciones protegidas. No se guardan ni se reproducen valores secretos en este documento.


## Auditoría de continuidad — 11/12/2026

- Las tres GitHub Actions secrets ya están confirmadas por el titular. No volver a solicitar su creación.
- La ejecución Cloudflare #82 validó pruebas, sintaxis y dry-run, pero el deploy fue omitido porque requiere dispatch manual con `DEPLOY_DREAM_CLOCK_PREMIUM`. El bloqueo actual es ejecutar esa etapa, no configurar otra vez las claves.
- La candidata Android 5.2.14 / versionCode 29 compila; el build #591 tiene compras deshabilitadas y anuncios de prueba. No está subida a Play.
- La rama Alpha de testers sigue siendo 5.2.14 / versionCode 27 y debe permanecer intacta.
