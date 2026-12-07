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
En Play Console, dentro de Monetizar > Productos > Productos integrados en la aplicación, crear productos de compra única con estos IDs exactos:
- dreamclock_pets_pack
- dreamclock_themes_pack
- dreamclock_accessories_pack
- dreamclock_alarm_video

Para cada uno: nombre visible en español, descripción precisa del contenido, precio base y países/territorios, estado activo.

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

## 4. Público mixto y anuncios
La app se describió como destinada a niños, adolescentes y adultos. La rama de preparación configura de forma conservadora las futuras solicitudes publicitarias como child-directed y clasificación G. El SDK AdMob 25.5.0 está dentro del rango publicado por Google Play Families Self-Certified Ads SDK (AdMob 19.0.0 o posterior, según la página consultada el 7/12/2026). Revisar el estado exacto antes de cada publicación. El tratamiento infantil para todos puede reducir el inventario y los ingresos, pero evita segmentación personalizada a menores. Confirmar grupos de edad y declaraciones reales en Play Console.

## 5. Orden de activación
1. El titular entrega los dos IDs públicos de AdMob.
2. Se reemplazan los IDs demo y se activa la publicidad solo después de validar políticas y privacidad.
3. Se crean y activan los cuatro productos de compra única en Play Console.
4. Se configura y despliega el backend de verificación.
5. Se conecta el cliente al backend, se ejecutan compras de prueba y restauraciones.
6. Se actualizan política de privacidad y formularios de Play Console a partir del comportamiento real.
7. Se compila y prueba el binario final en Android real.
8. Recién después: revisión de tráfico de red en dispositivo y envío a producción.

## Protección de producción
- Rama estable 5.2.13 y testers no se modifican.
- No publicar ni habilitar cobros sin autorización expresa.
- No solicitar al titular que comparta contraseñas, service-account JSON, claves privadas o tokens de compra.