# DREAM CLOCK — catálogo Premium incorporado a 5.2.14

Estado: contenido gráfico integrado en la candidata `dream-clock-release-prep-no-ads`; pendiente de compilación, prueba visual en Android y verificación de los desbloqueos contra Google Play. No habilitar ventas todavía.

## Pack Premium de compra única

Producto: `pack_premium_dream_clock`.

El cliente Android distribuye cuatro derechos de acceso:
- `dreamclock_pets_pack`: catálogo de mascotas ilustradas.
- `dreamclock_themes_pack`: escenarios ilustrados.
- `dreamclock_accessories_pack`: accesorios gráficos.
- `dreamclock_alarm_video`: importar y usar videos personales desde el teléfono.

La carpeta de recursos está en `android/app/src/main/assets/premium/`. Su manifiesto completo es `PREMIUM-CATALOG.json` y las licencias/fuentes están en `SOURCES-AND-LICENSES.md`.

## Contenido incluido

### Mascotas — 16 imágenes WebP

Jirafa, gorila, hiena, canguro, koala, leopardo, león, orca, panda, pingüino, oso polar, panda rojo, rinoceronte, tucán, lobo y cebra.

Fuente: [Animoon](https://github.com/smnandre/animoon), licencia CC0 1.0 Universal. La tortuga se conserva como opción gratuita ya existente y no se duplica en Premium.

### Escenarios — 8 fondos WebP

Naturaleza, galaxia y espacio, aventura del oeste, reino invernal, isla pirata, ruinas encantadas, ciudad nocturna y habitación soñada.

Fuente: [Kitbitz Assets](https://github.com/CaptExcellent/kits-library-assets), licencia CC0 1.0 Universal. Son ilustraciones de mundo completo seleccionadas de la biblioteca de escenarios; no son fotografías ni fondos animados.

### Accesorios — 8 SVG

Sombrero de aventura, lazo encantado, atrapasueños, farol luminoso y cuatro cristales/amuletos.

Fuente: [Kitbitz Assets](https://github.com/CaptExcellent/kits-library-assets), licencia CC0 1.0 Universal.

## Videos gratuitos y videos personales

Se conservan los dos videos incluidos por el titular:
1. `dream-gallery/dreamclock-free-1.mp4`: pescador y ovejitas.
2. `dream-gallery/dreamclock-free-2.mp4`: ovejitas saltando.

Estos dos videos son gratuitos y su selección no requiere Billing. La importación de videos propios desde la galería requiere `dreamclock_alarm_video`. Los videos propios permanecen en el dispositivo; no se suben al servidor de DREAM CLOCK.

## Comportamiento de las pantallas

- Los catálogos Premium muestran sus miniaturas y botones de desbloqueo.
- Sin entitlement confirmado, el recurso permanece bloqueado y el usuario puede abrir la Tienda.
- Con entitlement confirmado, el usuario puede seleccionar la mascota, escenario o accesorio.
- Las funciones esenciales de alarma, música, temporizador y reloj siguen gratuitas.
- Las compras y los anuncios permanecen desactivados hasta completar el servidor de verificación, consentimiento, declaraciones y pruebas externas.

## Licencias

Las colecciones incluidas declaran CC0 1.0 Universal para los recursos originales cubiertos por sus repositorios. Esto permite uso comercial, modificación y redistribución sin atribución obligatoria. CC0 no concede derechos de marca, patente, imagen ni privacidad sobre materiales de terceros no cubiertos por la licencia. No presentar estos recursos como obras exclusivas de DREAM CLOCK ni sugerir aval de sus autores.

Ver `android/app/src/main/assets/premium/SOURCES-AND-LICENSES.md` para el inventario exacto, y `PREMIUM-CATALOG.json` para las rutas dentro del APK.

## Puertas pendientes antes de publicación

1. Compilar la candidata y verificar que todos los binarios se empaqueten en el APK/AAB.
2. Revisar en un teléfono el recorte, la legibilidad y la calidad de cada escena/miniatura, incluida la vista de pantalla de alarma.
3. Confirmar que cada selección se mantiene al cerrar y volver a abrir la app.
4. Desplegar el backend seguro y verificar compras con licencia de prueba, restauración y reembolsos.
5. Mantener `PURCHASES_ENABLED=false` y anuncios apagados hasta superar esas pruebas.

La rama estable `dream-clock-5.2.13-final-icon` y sus testers no se modifican.
