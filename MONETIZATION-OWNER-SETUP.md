# DREAM CLOCK — Datos de cuenta necesarios para activar ingresos

Esta lista separa lo que puede prepararse en el repositorio de lo que solo puede hacer el titular desde sus cuentas de Google. No subir contraseñas, claves privadas ni JSON de service account al repositorio ni al chat.

## 1. AdMob
El titular debe:
1. Entrar a https://admob.google.com/ con la cuenta propietaria.
2. Crear/añadir una app Android para DREAM CLOCK.
3. Confirmar el nombre del paquete exacto: com.cesarclaudioq.dreamclock.
4. Crear una unidad de anuncio de tipo banner.
5. Copiar el AdMob App ID (formato con tilde ~) y el Banner Ad Unit ID (formato con barra /).
6. Completar los datos de pagos, identidad y perfil de pagos que solicite Google.
7. Revisar el estado de aprobación de la app/unidad de anuncio en AdMob.

No enviar claves ni acceso de la cuenta. Los dos IDs públicos pueden compartirse para integrarlos en el código. El repositorio usa por ahora IDs de demostración y no realiza solicitudes reales.

## 2. Productos de Google Play
En Play Console se creó y activó un producto de compra única para el paquete completo:
- `pack_premium_dream_clock`

Nombre visible: “Pack Premium DREAM CLOCK”. Descripción: desbloquea animales, escenas, accesorios y videos exclusivos. Precio configurado para Argentina: $5.000 ARS; se aplicaron precios localizados a los países seleccionados. El código de la rama de preparación ahora consulta este único ID y, solo tras verificación del backend, concede los cuatro derechos Premium.

No crear suscripciones. No habilitar las compras en la app hasta que el backend de verificación esté desplegado y probado.

## 3. Backend de verificación de compras
Hace falta un proyecto de servidor (por ejemplo Google Cloud Run/Functions) y una base de datos persistente. El titular debe:
1. Crear/seleccionar el proyecto Google Cloud.
2. Habilitar Google Play Developer API.
3. Crear una cuenta de servicio para el backend.
4. Concederle los permisos mínimos necesarios y vincularla a Play Console.
5. Configurar secretos en el servicio de backend (nunca en GitHub ni en el APK).
6. Desplegar y probar el endpoint de verificación de tokens y el proceso de notificaciones/reembolsos.

El servidor debe verificar el token mediante purchases.productsv2.getproductpurchasev2, comprobar el package name, el estado PURCHASED y el productId esperado, evitar reutilizar un token para otra compra/cuenta y registrar el derecho concedido. También debe reconciliar compras anuladas/reembolsadas y notificaciones de Google Play. La app no debe conceder contenido premium solo porque el cliente diga que compró.

## 4. Público mixto, edad y anuncios
Decisión de producto: no mostrar anuncios a menores de 13 años ni a usuarios que prefieran no indicar su edad. Mostrar publicidad desde los 13 años con tratamiento apropiado:
- Menor de 13: sin solicitudes publicitarias.
- 13 a 17: usar Google Mobile Ads TFAT `TEEN`, sin personalización ni remarketing.
- 18 o más: tratamiento adulto `UNSPECIFIED`, sujeto a consentimiento y normativa aplicable.
- Edad desconocida, no seleccionada o error: sin anuncios.

La app ya incorpora una pantalla neutral con cuatro opciones, guarda solo el grupo elegido localmente y permite cambiarlo desde el pie de la aplicación. No recopila fecha de nacimiento. Las funciones esenciales no dependen de la edad.

SDKs integrados en la rama de preparación:
- Google Mobile Ads SDK 25.5.0. Google documenta que `setAgeRestrictedTreatment()` está disponible desde 25.3.0 y reemplaza los flags antiguos TFCD/TFUA.
- Google UMP SDK 4.0.0. El cliente solicita actualización de consentimiento en cada inicio, muestra los formularios configurados y ofrece una entrada visible a las opciones de privacidad.
- Los anuncios siguen bloqueados por `ADS_ENABLED_BY_OWNER=false`, solo hay IDs demo y no se realizan solicitudes reales.

El titular debe:
1. Crear/añadir la app Android en AdMob para el package `com.cesarclaudioq.dreamclock`.
2. Crear un banner adaptable y copiar el App ID y Ad Unit ID públicos.
3. Configurar y publicar mensajes de privacidad/consentimiento en AdMob (incluidos los mensajes de regulaciones europeas cuando correspondan).
4. Completar pagos, identidad y perfil de pagos de AdMob.
5. Confirmar que la versión exacta de SDK y cualquier red publicitaria usada siguen autocertificadas para Families cuando haya usuarios/segmentos sujetos a esas reglas.
6. Compartir únicamente los dos IDs públicos; nunca contraseñas ni credenciales.

La pantalla neutral de edad no reemplaza las declaraciones honestas de público objetivo en Play Console ni las obligaciones de Families. La clasificación de 13–17 como audiencia infantil puede variar por país y por los grupos etarios declarados. Mantener formato banner discreto, sin interstitials al inicio, sin anuncios en la alarma y sin anuncios que provoquen clics accidentales.

## 5. Orden de activación
1. El titular entrega los dos IDs públicos de AdMob.
2. Se reemplazan los IDs demo y se activa la publicidad solo después de validar políticas y privacidad.
3. El producto único `pack_premium_dream_clock` queda creado y activo en Play Console; confirmar su ficha y disponibilidad antes de pruebas comerciales.
4. Se configura y despliega el backend de verificación.
5. Se conecta el cliente al backend, se ejecutan compras de prueba y restauraciones.
6. Se actualizan política de privacidad y formularios de Play Console a partir del comportamiento real.
7. Se compila y prueba el binario final en Android real.
8. Recién después: revisión de tráfico de red en dispositivo y envío a producción.

## Protección de producción
- Rama estable 5.2.13 y testers no se modifican.
- No publicar ni habilitar cobros sin autorización expresa.
- No solicitar al titular que comparta contraseñas, service-account JSON, claves privadas o tokens de compra.