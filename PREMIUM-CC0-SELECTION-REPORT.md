# DREAM CLOCK — Selección de contenidos Premium CC0

Fecha de revisión: 10 de diciembre de 2026.

## Criterio de selección

Se priorizaron colecciones 2D útiles para personalizar el reloj: mascotas ilustradas, fondos completos y accesorios que puedan superponerse a la mascota. Se revisaron las páginas originales, autoría, licencia declarada, descargas, favoritos y tipo de archivos. Los recuentos son cifras observadas al momento de la revisión; no son un ranking absoluto de todo Internet.

## Colecciones seleccionadas

| Colección | Autor | Licencia | Descargas mostradas | Favoritos | Selección DREAM CLOCK |
|---|---|---|---:|---:|---|
| [Animal Pack Redux](https://opengameart.org/content/animal-pack-redux) | Kenney | CC0 | 3.677 | 47 | 22 mascotas adicionales; se excluyeron especies ya gratis o presentes |
| [Background Elements](https://opengameart.org/content/background-elements) | Kenney | CC0 | 11.408 | 115 | 4 muestras coloridas de 1024×1024 |
| [Background Elements Remastered](https://kenney.nl/assets/background-elements-remastered) | Kenney | CC0 | — | — | 7 fondos completos listos para usar |
| [Gems & Jewels](https://opengameart.org/content/gems-jewels) | Cethiel | CC0 | 1.354 (ZIP sin fondo) | 25 | 100 gemas transparentes de 128×128 |

**Motivo de la selección:** el paquete de fondos es el más descargado de estas colecciones; el paquete de animales amplía mucho las mascotas; el paquete de gemas aporta una biblioteca de accesorios extensa.

## Contenido resultante

- 38 mascotas (16 recursos existentes + 22 nuevos).
- 19 escenarios/fondos (8 existentes + 11 nuevos).
- 108 accesorios (8 existentes + 100 gemas nuevas).
- 2 videos gratuitos que permanecen gratuitos.
- Total: 165 recursos/opciones visuales Premium, además de los dos videos gratuitos.

## Licencias

Las páginas de las cuatro colecciones seleccionadas indican CC0. CC0 permite uso comercial, copia, modificación y redistribución del material cubierto. Los enlaces y autores quedan documentados; no se anuncia el material como exclusivo de DREAM CLOCK.

## Importación técnica

El workflow aislado de Android descarga los archivos CC0 desde OpenGameArt y Kenney/Tiddybub, extrae únicamente las imágenes seleccionadas, comprueba sus cantidades y las incorpora a `android/app/src/main/assets/premium/`. Las imágenes se empaquetan dentro del APK/AAB; la aplicación no depende de descargar los gráficos desde un servidor al usarse.

**Restricciones mantenidas:** compras `PURCHASES_ENABLED=false`; anuncios `ADS_ENABLED_BY_OWNER=false`. La inclusión de recursos no concede derechos Premium. Antes de activar ventas se requiere inspección visual en Android y pruebas de compra, restauración y anulación.
