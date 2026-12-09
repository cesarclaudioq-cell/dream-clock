# DREAM CLOCK — Acciones de cuenta necesarias para activar ingresos

Esta lista separa el trabajo técnico ya preparado de las acciones que solo puede realizar el titular desde sus cuentas. No compartir contraseñas, claves privadas, tokens de compra ni JSON de service account por chat.

## 1. AdMob

La integración Android ya contiene:
- Google Mobile Ads SDK 25.5.0.
- Google UMP 4.0.0.
- App ID y Banner Ad Unit ID registrados en la candidata.
- Lógica de grupo de edad y opciones de privacidad.

Los anuncios permanecen bloqueados por `ADS_ENABLED_BY_OWNER=false`. El titular todavía debe:
1. Entrar a https://admob.google.com/ con la cuenta propietaria.
2. Revisar que la app y la unidad de banner estén aprobadas y correspondan al paquete `com.cesarclaudioq.dreamclock`.
3. Configurar y publicar los mensajes de privacidad/consentimiento en Privacy & messaging, incluidos los mensajes europeos cuando correspondan.
4. Revisar pagos, identidad y perfil de pagos.
5. Completar la validación de edad, consentimiento y privacidad en Android real.

No activar anuncios hasta completar las políticas de audiencia mixta/Families, las declaraciones de Play Console y las pruebas de UMP. No colocar anuncios en la pantalla de alarma ni interrumpir el sonido.

## 2. Productos de Google Play

La documentación del proyecto registra un producto de compra única:
- ID: `pack_premium_dream_clock`.
- Nombre: “Pack Premium DREAM CLOCK”.
- Precio base documentado para Argentina: $5.000 ARS; precios localizados para los países seleccionados.

Antes de hacer pruebas, confirmar que permanece activo y disponible para las cuentas de licencia. No crear suscripciones ni duplicar el producto.

## 3. Backend de verificación — Cloudflare Workers + D1

La arquitectura elegida para 5.2.14 es Cloudflare Workers + D1. **No continuar el camino anterior de Cloud Run/Firestore ni crear un segundo servidor.**

El repositorio ya incluye Worker, pruebas y configuración de la base D1 existente. El titular debe cargar estos tres secretos en GitHub:
1. `CLOUDFLARE_API_TOKEN`: token con permisos mínimos para el Worker `dream-clock-premium` y D1.
2. `CLOUDFLARE_ACCOUNT_ID`: ID de cuenta Cloudflare (no es el UUID de D1).
3. `GOOGLE_SERVICE_ACCOUNT_JSON`: JSON de la cuenta `dream-clock-play-api@dream-clock-premium.iam.gserviceaccount.com`.

Ubicación: GitHub → repositorio `cesarclaudioq-cell/dream-clock` → Settings → Secrets and variables → Actions.

No subir el JSON al repositorio, APK, Issues, comentarios o chat. No imprimir secretos en Actions logs. El workflow comprueba la configuración de D1 y no crea ni reemplaza una base. El despliegue está detrás de un paso manual cuyo valor predeterminado es `DO_NOT_DEPLOY`; solo el titular debe seleccionar `DEPLOY_DREAM_CLOCK_PREMIUM` después de revisar los secretos.

Mantener Workers Free y D1 Free. No cambiar a Workers Paid ni agregar un método de pago. Si Cloudflare muestra un aviso para actualizar el plan o agregar facturación, detenerse y no aceptarlo.

La cuenta de servicio necesita permisos mínimos para consultar compras de la aplicación en Play Console. Después del despliegue hay que confirmar `/health`, `/ready` y completar una compra de licencia real. `/ready` comprueba la base y que la cuenta pueda obtener un token OAuth; por sí solo no demuestra que Google Play haya concedido permisos para consultar compras.

## 4. Público mixto, edad y anuncios

Decisión de producto: la app se prepara para niños, adolescentes y adultos. La selección local de edad no verifica identidad ni reemplaza las declaraciones de audiencia en Play Console.

Código preparado:
- Menor de 13: sin solicitudes de anuncios.
- 13 a 17: tratamiento TEEN.
- 18 o más: tratamiento adulto, sujeto a UMP/consentimiento.
- Edad desconocida/no seleccionada: sin anuncios.

Para usuarios menores o de edad desconocida, revisar los requisitos de Families, SDK publicitario autocertificado y tratamiento de anuncios CHILD/G antes de cualquier activación. La pantalla neutral de edad no autoriza por sí sola publicidad a menores.

## 5. Orden de activación

1. Completar mensajes de consentimiento y revisiones en AdMob.
2. Cargar los tres secretos de GitHub Actions.
3. Confirmar permisos mínimos de la cuenta de servicio en Play Console.
4. Ejecutar el workflow manual de Cloudflare solamente después de revisar configuración y secretos.
5. Comprobar Worker, D1, OAuth y una compra de licencia.
6. Conectar la URL HTTPS del Worker en una compilación candidata nueva.
7. Probar compra, cancelación, pendiente, restauración y reembolso/anulación.
8. Completar privacidad, Seguridad de los datos y declaraciones de audiencia/anuncios en Play Console.
9. Habilitar cobros o anuncios solo cuando todas las pruebas y revisiones estén terminadas y el titular lo autorice.

## Protección de producción

- La 5.2.13 estable y el canal de testers no se modifican.
- La 5.2.14 es la candidata para el público.
- No habilitar ventas, anuncios ni publicación sin autorización expresa.
- Nunca solicitar contraseñas, claves privadas, JSON de service account o tokens de compra por chat.
