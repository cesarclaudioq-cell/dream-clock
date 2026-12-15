# DREAM CLOCK 5.2.31 — estado real de cierre público

**Revisado:** 14 de diciembre de 2026 (Argentina)  
**Rama candidata:** `dream-clock-5.2.31-live-ads-banner-safe-v56`  
**Paquete Play:** `com.cesarclaudioq.dreamclock`  
**VersionName:** `5.2.31`  
**versionCode:** `56`  
**targetSdk:** 36 · **minSdk:** 24

## 1. Evidencia técnica confirmada

### Android — compilación #698
- Run: https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/49436055220
- Resultado: SUCCESS, 45/45 pasos completados.
- AAB de prueba Play: `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA` (artifact ID `16832110607`).
- BuildConfig de producción comprobado: `purchases=true`, `ads=true`, `adTestMode=false`.
- El AAB de producción usa el identificador de banner real del titular.
- Se verificó la identidad del paquete oficial, Billing, la preparación AdMob/UMP, el banner por encima de la navegación Android, el catálogo Premium y los dos videos gratuitos.
- El guard del motor de alarmas pasó. En la rama de ajuste del banner solo se cambió el inset inferior de la actividad principal, la metadata de versión y los workflows; no se modificaron los archivos nativos de reproducción/recepción/almacenamiento de alarmas.

### Cloudflare — despliegue y código del Worker
- Run #78, desplegado el 11/12/2026 desde `dream-clock-5.2.14-monetization-fix-28`: https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48800478472
- Resultado: ambos jobs SUCCESS; el job `deploy-premium-worker` desplegó el Worker existente `dream-clock-premium`, conservó la D1 existente y cargó el secreto de Google Play.
- Comparación exacta de la fuente desplegada con la candidata 5.2.31: `src/index.js`, `wrangler.toml`, migración D1, pruebas y `package.json` tienen los mismos SHA/blob en ambas ramas. El código del Worker que está desplegado ya coincide con el de la candidata.
- Run #89, validación de la rama 5.2.31: SUCCESS; 15/15 pruebas unitarias, sintaxis Node y Wrangler dry-run aprobados. Su job de despliegue quedó OMITIDO por diseño; no hace falta redeplegar porque el Worker ya coincide.
- `/ready` confirmó D1 y OAuth; `/play-product-check` confirmó el producto activo, una opción compatible y disponibilidad en AR. El titular además mostró un recibo de Google Play y confirmó el desbloqueo Premium en el teléfono.
- La D1 existente `dream-clock-premium` se conserva; no recrear ni reemplazar la base.

### AdMob y consentimiento
- App ID y unidad banner de AdMob del titular están configurados en el proyecto.
- La compilación #698 confirmó modo LIVE, no identificador de prueba, para la variante oficial.
- El banner queda debajo del contenido y por encima de la barra de navegación Android.
- El código mantiene solicitudes publicitarias condicionadas a elección local de grupo de edad adulto y al consentimiento UMP; no solicita anuncios para menores de 18 años, edad desconocida o no indicada.
- El titular confirmó que los secretos de GitHub y los mensajes/configuración europea de consentimiento ya fueron preparados. Esa parte de la cuenta AdMob no se puede inspeccionar desde el repositorio.
- Una creatividad publicitaria visible en el teléfono prueba que hubo una carga; no sustituye la revisión de impresiones e ingresos en AdMob.
- `app-ads.txt` es recomendado por Google, pero no es un requisito obligatorio para mostrar anuncios. Para verificarlo hacen falta un sitio web de desarrollador enlazado en la ficha de Play y un archivo en la raíz de ese dominio.

### Premium y compras
- Producto: `pack_premium_dream_clock`, compra única no consumible.
- La validación del Worker detectó el producto activo, una opción compatible de compra única y disponibilidad de precio en la región AR.
- El build #698 habilitó el cliente de compras en el paquete oficial y confirmó la URL del Worker.
- El titular mostró un recibo de Google Play fechado el 12/12/2026 y confirmó que, tras la compra, se desbloquearon mascotas, escenarios y accesorios.
- **Límite de evidencia:** el recibo compartido no identifica el versionCode instalado durante esa compra. Para certificar específicamente la build 56 falta asociar una prueba en la app instalada desde el canal correspondiente o confirmar que la compra reportada se hizo en esa versión.
- El chequeo `/ready` confirma D1 y OAuth; el chequeo `/play-product-check` confirma la consulta del producto. No debe describirse `/ready` como una prueba de token de compra.

### Privacidad
- La política `privacy.html` de `main` se corrigió para explicar que DREAM CLOCK ofrece una selección de grupo de edad y no solicita fecha de nacimiento.
- Los archivos `privacy.html` y `docs/privacy.html` están sincronizados. Última actualización del texto: 14/12/2026; commits `8e434e1593fe99aafec6ba92a12ccc3381c704af` y `506b37623f6fbc7682ab6aa9a194567cf1753a3c`.
- La política describe Billing, Worker, UMP/AdMob y Android Auto Backup.
- El contenido de GitHub Pages no pudo comprobarse externamente desde esta sesión; abrir la URL pública en un navegador antes de enviar la ficha de Play Console.

## 2. Pendientes que no se pueden completar desde el repositorio

### A. Backend Premium
<badge status>
**Cerrado para esta candidata.** No hace falta volver a desplegar el Worker:
- Run #78 desplegó el Worker existente desde `dream-clock-5.2.14-monetization-fix-28`.
- La fuente del Worker, `wrangler.toml`, migración D1, pruebas y `package.json` tienen el mismo SHA/blob que en la rama candidata 5.2.31.
- Run #89 ejecutó 15/15 pruebas del Worker, validación de sintaxis y Wrangler dry-run; el despliegue se omitió por diseño.
- No recrear ni reemplazar D1. Solo volver a desplegar si el código del Worker cambia en el futuro.

### B. Declaraciones en Play Console
El proyecto targetSdk 36 declara:
- `USE_EXACT_ALARM` y `SCHEDULE_EXACT_ALARM` (este último limitado a Android 12/API 32).
- `USE_FULL_SCREEN_INTENT`.
- `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, con el servicio `AlarmSoundService` de tipo `mediaPlayback`.

Play Console debe tener las declaraciones vigentes para:
- Uso de alarmas exactas (la función principal es despertador/temporizador).
- Elegibilidad de pantalla completa (la función principal es establecer alarmas).
- Servicio en primer plano `mediaPlayback`: descripción, impacto si se demora/interrumpe y enlace a video demostrativo del flujo real.
La presencia del permiso en el manifiesto no equivale a aprobación de Google.

### C. Declaraciones de contenido y privacidad
Verificar en Play Console, no en código:
- Contiene anuncios: **Sí**.
- Seguridad de los datos: actualizar para el AAB 5.2.31/versionCode 56 y los SDK reales.
- Público objetivo y contenido: reflejar con honestidad los grupos de edad a los que se dirige DREAM CLOCK. Si incluye niños, revisar los requisitos de Families. No seleccionar solo adultos para evitar requisitos.
- Clasificación de contenido/IARC: cuestionario final.
- Acceso a la aplicación: no se requiere una cuenta propia de DREAM CLOCK para las funciones principales.
- Política de privacidad pública y URL consistente.
El titular indicó que la configuración europea ya está hecha; no volver a crear los mensajes UMP. Solo comprobar que el formulario público de consentimiento configurado siga publicado y corresponda al ID de AdMob.

### D. Seguridad de los datos — base técnica para el formulario
GMA Legacy 25.5.0 documenta recopilación y compartición automáticas de IP/ubicación aproximada, interacciones con la app, diagnósticos e identificadores de dispositivo/cuenta; cifra esos datos en tránsito mediante TLS. La respuesta final del formulario es responsabilidad del titular y debe coincidir con la configuración real del SDK y el tráfico.
El cliente de compras transmite por HTTPS paquete, producto y token de compra al Worker; el Worker consulta Google Play y guarda en D1 el hash SHA-256 del token, producto, paquete, estado y datos de pedido/actualización. Google Play procesa el método de pago; DREAM CLOCK no recibe el número completo de tarjeta.
El manifiesto conserva `allowBackup=true` y no tiene exclusiones XML específicas para medios. La política informa la posibilidad de backup/transferencia Android. Mantenerlo así por ahora; no cambiarlo sin prueba de restauración de alarmas y medios.

### E. Materiales de ficha de tienda
En el repositorio no se encontraron archivos finales de ficha de Play (gráfico promocional/capturas de tienda). Pueden estar ya cargados en Play Console, por lo que no se asume que falten. Verificar:
- Icono de tienda 512 × 512.
- Gráfico promocional 1024 × 500.
- Al menos dos capturas reales de la versión candidata.
- Nombre, descripción breve y completa, email de soporte y sitio web del desarrollador.
- Países, precio y perfil de pagos.
No reutilizar capturas donde aparezcan datos personales o notificaciones privadas.

### F. Pruebas finales y acceso a Producción
- Instalar desde Google Play el AAB de la build 56 y hacer un recorrido breve: crear alarma, permitir notificaciones/alarma exacta/pantalla completa, bloquear el teléfono, detener/posponer, y confirmar el banner bajo el contenido.
- Confirmar que el tester usa Android y la pista correcta; iPhone no cuenta para prueba Android.
- Si la cuenta de desarrollador es personal y se creó después del 13/11/2023, verificar en Play Console al menos 12 testers inscritos continuamente durante 14 días y solicitar acceso a Producción. La prueba interna por sí sola no sustituye la prueba cerrada.
- No publicar automáticamente: primero debe aprobarse la solicitud de acceso a Producción y la revisión de la versión.

### G. Licencias de sonidos
Se documentaron los siete MP3 del proyecto en `SOUNDS-LICENSES.md`: cinco títulos únicos, con el audio de viento/campanillas incluido dos veces, bajo Pixabay Content License. Conservar las páginas de origen y copias/fechas de descarga. Verificar que los archivos no se ofrezcan como descargas independientes.

## 3. Regla de protección
No modificar el motor de alarmas, audio, mascotas, videos, pantallas Premium ni datos de testers para completar estas tareas de consola. La candidata 5.2.31/código 56 es la base de publicación; no volver a compilar otra versión salvo que una prueba o requisito de Play revele un defecto concreto.
