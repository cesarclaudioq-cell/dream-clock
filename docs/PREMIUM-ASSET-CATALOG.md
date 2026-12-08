# DREAM CLOCK — catálogo de recursos para paquetes Premium

Estado: selección de fuentes aprobadas; los binarios originales todavía deben descargarse y revisarse antes de integrarlos en la aplicación.

## Criterio de selección
- Solo recursos con licencia que permita uso comercial y redistribución dentro de una aplicación.
- Conservar junto a cada recurso su fuente y licencia.
- No presentar recursos de terceros como exclusivos ni como creación propia.
- No incluir marcas/logotipos ajenos.
- No habilitar compras hasta que los recursos estén incluidos, la interfaz los desbloquee correctamente y las compras se verifiquen en Google Play.

## Paquete de mascotas — `dreamclock_pets_pack`
Fuente prioritaria: [AssetPolish — Animal Pals](https://www.assetpolish.com/assets/colour-animals/)

- 93 ilustraciones originales de animales y mascotas.
- SVG y exportación PNG transparente.
- Licencia declarada: CC0 1.0 Universal; permite uso comercial, modificación y redistribución sin atribución obligatoria.
- Selección inicial sugerida para DREAM CLOCK: gato, cachorro, zorro, oso, conejo, tortuga, búho, panda, koala, capibara, pingüino y erizo.
- Integración prevista: miniaturas de galería, selector de mascota y vista previa de escena. Los recursos estáticos no deben etiquetarse como animaciones.

## Paquete de escenarios — `dreamclock_themes_pack`
Fuente complementaria: [AssetPolish — Happy Outdoors / matching sets](https://www.assetpolish.com/matching-sets/)

- Usar ilustraciones de naturaleza y exteriores que combinen visualmente.
- Crear escenas coherentes (bosque, lago, playa, montaña y espacio) sin mezclar estilos gráficos incompatibles.
- Verificar cada archivo individual antes de incluirlo.

## Paquete de accesorios — `dreamclock_accessories_pack`
Fuente prioritaria: [AssetPolish — catálogo CC0](https://www.assetpolish.com/assets/)

- Seleccionar elementos decorativos compatibles con las mascotas y escenarios: estrellas, coronas, gorros, lazos, corazones y efectos de sueño, siempre que el archivo y su licencia individual estén comprobados.
- No usar logos de marcas ni iconos que impliquen afiliación.

## Animaciones
Fuente a evaluar: [AssetPolish — Animated SVG](https://www.assetpolish.com/animated-icons/)

- La colección ofrece SVG animados con CSS y PNG estático; no equivale a GIF, vídeo o Lottie JSON.
- Probar cada SVG en el WebView Android y comprobar rendimiento, accesibilidad y alternativa de movimiento reducido.
- No usar recursos de marketplaces con cláusulas que prohíban redistribución o reventa dentro de un paquete descargable.
- No incorporar animaciones Premium de LottieFiles como contenido revendible; las condiciones de licencia pueden restringir redistribución, DRM o empaquetado.

## Licencias y comprobaciones
- [AssetPolish — licencia y fuentes](https://www.assetpolish.com/licenses/)
- [AssetPolish — guía de uso comercial](https://www.assetpolish.com/guides/free-vector-icons-commercial-use/)
- CC0 no concede derechos de marca ni garantiza exclusividad. Revisar procedencia, marcas visibles y contenido de cada recurso.
- Guardar el archivo de licencia y el manifiesto de fuentes junto a los binarios integrados.

## Estado de implementación
- Los cuatro identificadores de compra ya existen en la integración Android, pero el catálogo no está listo para venderse solo por existir esos identificadores.
- No se activan compras ni se concede acceso Premium localmente.
- Falta descargar los SVG/PNG seleccionados, comprobar los archivos, integrarlos en los recursos de la app, conectar cada elemento con su entitlement y probar compra/restauración/reembolso en una pista de prueba.
- La rama estable de testers `dream-clock-5.2.13-final-icon` no debe modificarse.
