# DREAM CLOCK 5.2.15 — acciones de cuenta que aún requieren al titular

Actualizado: 12 de diciembre de 2026.

La candidata técnica aislada es `dream-clock-5.2.15-stable-premium-candidate`, derivada de la Preview2 que se identificó como base estable. No modifica `main`, Alpha ni los archivos del motor nativo de alarmas. No seguir instrucciones antiguas que indiquen crear Cloud Run/Firestore o un segundo producto.

## 1. Google Play — probador de licencia

La lista de testers del canal Alpha/cerrado y la lista de License testing son configuraciones distintas.

1. En Play Console, abrir Configuración de la cuenta / Licencias de aplicaciones (License testing).
2. Agregar la cuenta Gmail que se usará para la prueba.
3. Confirmar que esa misma cuenta está inscrita en el canal de prueba correspondiente.
4. Instalar DREAM CLOCK desde el enlace de participación de Google Play, no desde un APK Preview ni por sideload.
5. Utilizar el método de pago de prueba de License Tester para la primera comprobación; así no se hace un cobro real.

No tocar la lista de 12 testers ni reemplazar su versión sin autorización. El AAB 5.2.15 code 30 es una candidata nueva, no se ha subido al canal.

## 2. Google Play — producto Premium

- Producto único no consumible: `pack_premium_dream_clock`.
- El Worker consultó Google Play el 11/12/2026 y confirmó que el producto existe, tiene una opción de compra única activa compatible y Argentina figura entre las regiones con precio/disponibilidad.
- Esa consulta no devuelve el importe localizado. El precio que ve cada tester debe confirmarse en Google Play Billing desde el dispositivo.

No crear otro producto ni cambiar el ID. Después de la prueba real:
- comprobar que Billing devuelve el precio localizado;
- verificar `verified=true` desde el servidor;
- confirmar que se desbloquean las 38 mascotas, 8 escenarios, 16 accesorios y los videos personales Premium;
- probar restauración, cancelación, estado pendiente, reembolso y anulación.

## 3. Cloudflare — reutilizar lo existente, actualizar el contrato

- Worker existente: `dream-clock-premium`.
- D1 existente: `dream-clock-premium`.
- URL: `https://dream-clock-premium.cesar-claudio-q.workers.dev`.
- Despliegue/readiness y producto verificados en GitHub Actions run #78, ID `48800478472`.
- Ese run confirmó D1, OAuth de la cuenta de servicio y producto activo con región AR.

**Corrección que falta desplegar:** el Worker activo todavía devuelve las claves antiguas `premium_pets`, `premium_themes`, `premium_accessories`, `custom_alarm_videos`; el cliente Android usa `dreamclock_pets_pack`, `dreamclock_themes_pack`, `dreamclock_accessories_pack`, `dreamclock_alarm_video`. El código y tests del Worker en la candidata ya están alineados. Hace falta ejecutar una vez el workflow `DREAM CLOCK Premium Cloudflare Candidate Checks` desde esta rama y elegir `DEPLOY_DREAM_CLOCK_PREMIUM`. La operación reutiliza el Worker y la D1 existentes, no los recrea.

Los secretos de Cloudflare y Google ya se usaron con éxito en el despliegue anterior mediante GitHub Actions. No compartir `CLOUDFLARE_API_TOKEN`, `GOOGLE_SERVICE_ACCOUNT_JSON` ni claves privadas por chat. Mantener Workers Free y D1 Free; no crear Cloud Run ni contratar otro plan.

## 4. AdMob — consentimiento y activación comercial

El código incluye App ID y banner ID del titular, Google Mobile Ads y UMP. Los anuncios solo son elegibles para quienes declaran tener 18 años o más y cuando UMP autoriza solicitudes. Menores, edad no configurada y «prefiero no indicarlo» no generan solicitudes. La pantalla de alarma no contiene anuncios.

En AdMob el titular debe:
1. Publicar los mensajes de privacidad/consentimiento requeridos, incluidos los de EEE/Reino Unido cuando correspondan.
2. Probar vista previa, consentimiento y opciones de privacidad.
3. Confirmar que la cuenta está habilitada para servir anuncios.

Los builds automáticos usan el ID de prueba de Google. El ID comercial solo se activa mediante dispatch manual después de la verificación del consentimiento y la política. No hacer clic en anuncios propios ni usar anuncios reales durante QA.

## 5. Play Console — declaraciones y evidencia

Antes de producción, revisar con el AAB final:
- público objetivo y contenido: declarar honestamente niños, adolescentes y adultos si todos son destinatarios reales;
- «Contiene anuncios»: Sí;
- Seguridad de los datos, incluyendo GMA/UMP, Billing y Cloudflare;
- clasificación IARC;
- política de privacidad pública y coincidente con el binario;
- declaraciones de alarmas exactas, pantalla completa y servicio en primer plano;
- acceso a producción y requisitos de prueba cerrada que muestre la cuenta.

Hace falta una grabación real del flujo de alarma para la declaración de servicio `mediaPlayback`. El video anterior revisado no mostraba ese flujo completo.

## 6. Privacidad — decisión de backup

El manifiesto mantiene `android:allowBackup="true"` y no incluye reglas que excluyan los directorios privados de música, imágenes y videos. Android puede incluir datos de la app en copias/transferencias del sistema según la configuración del dispositivo.

La política de privacidad de la candidata ya informa esta posibilidad. El titular debe decidir si mantiene Auto Backup o autoriza excluir medios privados mediante reglas probadas. No cambiarlo sin verificar que no se afecten la restauración de alarmas, audio o videos.

## 7. Protección del proyecto

No tocar la rama estable confirmada ni la prueba cerrada Alpha. No cambiar el motor nativo de alarmas, servicio de sonido, pantalla bloqueada, temporizador ni galería para resolver monetización. La candidata mantiene esos archivos sin modificaciones y CI los compara con la base de alarmas confirmada.
