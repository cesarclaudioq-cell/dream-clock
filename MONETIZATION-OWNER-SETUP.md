# DREAM CLOCK — Acciones de cuenta que aún requieren al titular

Actualizado: 10 de diciembre de 2026.

La rama actual parte de la 5.2.14-preview que el titular confirmó como funcional. El catálogo Premium está incluido y el backend Cloudflare ya está desplegado. No seguir instrucciones antiguas que indiquen crear Cloud Run/Firestore o un segundo producto.

## 1. Google Play — probador de licencia

La lista del canal de prueba interno y la lista de probadores de licencia son configuraciones distintas.

1. En Play Console, abrir Configuración de la cuenta / Licencias de aplicaciones (License testing).
2. Agregar la cuenta Gmail que está en la lista personal de testers internos.
3. Guardar y esperar propagación.
4. En el teléfono, usar la misma cuenta de Google Play.
5. Instalar DREAM CLOCK desde el enlace de participación del canal interno, no desde un APK Preview.

No tocar la prueba cerrada Alpha ni su lista de 12 testers.

La cuenta de licencia permite usar métodos de pago de prueba. No tocar «Comprar» con una cuenta que no sea tester de licencia: una compra normal puede cobrar dinero real.

## 2. Google Play — producto Premium

El producto único `pack_premium_dream_clock` ya fue consultado por el backend. Está activo, tiene una opción de compra activa y Argentina está incluida en las regiones con precio.

No crear otro producto ni cambiar el ID. Después de instalar la versión oficial desde Google Play:
- comprobar que Billing devuelve el precio localizado;
- usar una tarjeta de prueba de licencia;
- verificar que el servidor responde `verified=true`;
- comprobar que se desbloquean mascotas, escenarios, accesorios y videos personales;
- comprobar restauración, cancelación y compra pendiente.

## 3. Cloudflare — no recrear nada

- Worker ya desplegado: `dream-clock-premium`.
- D1 existente: `dream-clock-premium`.
- URL: `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- Readiness y consulta de producto aprobadas en GitHub Actions run [48679614198](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48679614198).

Mantener Workers Free y D1 Free. No activar Cloud Run, no crear otra base, no cambiar de plan y no agregar facturación. No compartir `CLOUDFLARE_API_TOKEN`, `GOOGLE_SERVICE_ACCOUNT_JSON` ni claves privadas por chat.

## 4. AdMob — consentimiento y activación comercial

Los identificadores de aplicación y banner del titular están en el código. El SDK UMP se encarga de solicitar el estado de consentimiento y mostrar formularios configurados en AdMob.

En AdMob, el titular todavía debe:
1. Publicar el mensaje de privacidad/consentimiento para las regiones que corresponda, incluido EEE/Reino Unido.
2. Comprobar la vista previa del mensaje y las opciones de privacidad.
3. Confirmar que la app aparece habilitada para servir anuncios.

La aplicación solicita anuncios solo si el usuario declara tener 18 años o más y UMP devuelve `canRequestAds=true`. No se solicitan anuncios a menores de 18, edad desconocida o edad no indicada.

Los builds automáticos usan el ID de prueba de Google. Solo una ejecución manual del workflow con `LIVE_AFTER_ADMOB_CONSENT_CONFIRMED` usa el ID comercial. Elegir LIVE únicamente después de publicar y probar el mensaje UMP. No hacer clic en anuncios propios ni usar anuncios reales durante QA.

## 5. Play Console — fichas y declaraciones

Antes de producción, revisar con el AAB final:
- público objetivo y contenido (declarar honestamente niños, adolescentes y adultos si todos son destinatarios reales);
- declaración «contiene anuncios»;
- Seguridad de los datos (incluir Google Play Billing, Google Mobile Ads/UMP y el servicio Cloudflare de verificación de compras);
- clasificación IARC;
- política de privacidad publicada en `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html`;
- declaraciones de alarmas exactas y pantalla completa, si Play Console las solicita;
- acceso a producción y requisitos de prueba cerrada que muestre esta cuenta.

No enviar respuestas de Seguridad de los datos basadas en suposiciones: contrastarlas con los SDK y la versión final.

## 6. Lo que no se debe modificar

No tocar la rama 5.2.13 estable ni el canal cerrado Alpha. No cambiar alarmas, sonido, pantalla bloqueada ni galería para habilitar monetización. La rama de trabajo incorpora una protección CI que verifica que los archivos principales del motor de alarmas sigan idénticos a la 5.2.14 confirmada.

