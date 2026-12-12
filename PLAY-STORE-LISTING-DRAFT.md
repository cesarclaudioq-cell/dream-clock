# DREAM CLOCK 5.2.15 — ficha de Google Play (borrador de preparación)

Estado: borrador para la candidata aislada 5.2.15 / versionCode 30. No publicar ni enviar a producción sin autorización expresa del titular.

## Datos de la ficha

**Nombre de la aplicación**  
DREAM CLOCK

**Descripción breve**  
Alarmas personalizables, música propia y un reloj con tu estilo.

**Descripción completa**  
DREAM CLOCK es un reloj despertador personalizable para organizar tus horarios y elegir cómo querés despertarte.

**Alarmas para tu rutina**
- Configurá varias alarmas.
- Elegí los días en que querés que se repitan.
- Usá el formato de 24 horas.
- Elegí sonidos incluidos o música seleccionada desde tu teléfono.
- Ajustá el volumen y probá el sonido antes de guardar.
- Usá la opción de posponer cuando esté disponible en tu configuración.

**Personalizá tu reloj**
- Elegí mascotas, paisajes, accesorios y estilos visuales.
- Seleccioná imágenes de tu galería para personalizar los fondos.
- Conservá tus preferencias en el dispositivo.

**Herramientas adicionales**
- Temporizador.
- Cronómetro.
- Reloj mundial.

DREAM CLOCK reúne funciones de reloj y alarma con opciones visuales para adaptar la experiencia a tus gustos. El comportamiento de las alarmas puede depender del modelo del teléfono, los permisos de Android y la configuración de batería del dispositivo.

## Material gráfico necesario para Google Play

Preparar los siguientes recursos usando capturas reales de la versión candidata y sin simular funciones que todavía no estén disponibles:

1. **Icono de tienda:** PNG de 512 × 512 px, 32 bits, con transparencia permitida; máximo 1 MB.
2. **Gráfico promocional:** JPG o PNG de 24 bits, 1024 × 500 px, sin transparencia.
3. **Capturas de teléfono:** mínimo 2; se recomienda preparar entre 4 y 8 capturas reales en PNG/JPG. Mostrar:
   - Pantalla principal del reloj/alarma.
   - Configuración de una alarma y repetición de días.
   - Selección de sonido o música del teléfono.
   - Personalización de mascota, paisaje o fondo.
   - Herramientas adicionales, si la pantalla se ve clara.
4. Mantener los textos de las capturas breves, legibles y en español. No mostrar información personal, direcciones de correo, notificaciones ni datos de testers.

## Funciones que no se anuncian todavía

- No anunciar los paquetes Premium ni sus precios hasta que los productos estén creados y las compras se hayan probado de punta a punta.
- No anunciar importación Premium de videos personales ni afirmar que el flujo quedó validado hasta completar la prueba en un dispositivo con el AAB candidato. La candidata resuelve las rutas de los dos videos gratuitos al guardar la alarma, pero no se deben borrar archivos auxiliares hasta confirmar en teléfono que ambos videos se seleccionan y reproducen correctamente.
- No afirmar que las alarmas funcionan en todos los teléfonos o bajo cualquier modo de ahorro de batería.
- No anunciar publicidad como activa: en la candidata está bloqueada hasta terminar la configuración de AdMob/UMP y las revisiones aplicables.

## Requisitos pendientes antes de completar la ficha en Play Console

- Confirmar que el icono y las capturas correspondan exactamente a la versión que se enviará.
- Confirmar derechos de uso comercial de los siete MP3, imágenes, videos y demás recursos audiovisuales.
- Verificar públicamente la política de privacidad: https://cesarclaudioq-cell.github.io/dream-clock/privacy.html
- Completar Seguridad de los datos, público objetivo, anuncios, clasificación de contenido y demás declaraciones según el binario final y el comportamiento real de los SDK.
- Confirmar correo de soporte y datos del desarrollador.
- Revisar traducciones y países de distribución.

## Referencias oficiales de Google Play

- Ficha y límites de texto: https://support.google.com/googleplay/android-developer/answer/9859152
- Requisitos de icono, capturas y gráfico promocional: https://support.google.com/googleplay/android-developer/answer/9866151
- Buenas prácticas y políticas de recursos gráficos: https://support.google.com/googleplay/android-developer/answer/13393723

## Protección del proyecto

- La rama estable y la versión usada por los testers no se modifican.
- Este documento pertenece únicamente a la rama de preparación `dream-clock-5.2.15-stable-premium-candidate`.
- No subir el AAB a Play Console, no distribuir una nueva versión a testers y no publicar sin autorización expresa.
