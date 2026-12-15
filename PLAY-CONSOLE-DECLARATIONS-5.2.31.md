# Guía de declaraciones Play Console — DREAM CLOCK 5.2.31 / code 56

**AAB candidato:** 5.2.31 · versionCode 56 · targetSdk 36  
**Paquete:** `com.cesarclaudioq.dreamclock`  
**Rama:** `dream-clock-5.2.31-live-ads-banner-safe-v56`  
**Estado:** guía de preparación. No implica que las respuestas estén guardadas o aprobadas en Play Console.

## 1. Aplicación y uso principal

DREAM CLOCK es un despertador y temporizador para Android. El usuario configura la hora, repetición, sonido y apariencia; la aplicación debe activar la alarma en el momento elegido y permitir apagarla o posponerla.

## 2. Permisos sensibles/especiales

### USE_EXACT_ALARM
**Uso a declarar:** la app es un reloj despertador/temporizador y necesita ejecutar alarmas puntuales a la hora elegida, incluso si la interfaz está cerrada o el dispositivo está bloqueado. La precisión de tiempo es esencial para la función principal.
**No declarar:** uso para marketing, anuncios, analítica ni sincronización no esencial.

Google limita este permiso a aplicaciones cuya función principal es alarma/temporizador o calendario con notificaciones. Requiere completar la declaración de Play Console y revisión de elegibilidad.

### USE_FULL_SCREEN_INTENT
**Uso a declarar:** cuando suena una alarma configurada por el usuario, la notificación de alta prioridad puede abrir la pantalla de alarma para mostrar la hora, la mascota/imagen/video elegidos y los botones de apagar/posponer. No se usa para anuncios ni promociones.
**No declarar:** apertura automática de pantallas comerciales, anuncios o avisos no urgentes.

La función principal de DREAM CLOCK es establecer alarmas, una categoría contemplada por la política de pantalla completa. Play Console debe recibir la declaración y aprobar la elegibilidad.

### FGS — mediaPlayback
**Servicio:** `AlarmSoundService`  
**Tipo:** `mediaPlayback`.

**Descripción para Play Console:**
> DREAM CLOCK inicia un servicio de reproducción en primer plano cuando se activa una alarma o finaliza un temporizador programado por el usuario. El servicio reproduce el sonido seleccionado y mantiene el audio aunque la pantalla principal esté cerrada o el teléfono bloqueado. La notificación persistente identifica la alarma y ofrece acciones para posponerla o apagarla. El servicio se detiene cuando el usuario apaga la alarma o termina la reproducción.

**Impacto si se demora o interrumpe:**
> Si Android demora o detiene el servicio, la alarma puede no sonar a la hora elegida o puede interrumpirse mientras el usuario duerme. Esto perjudica la función principal de despertador y puede hacer que el usuario no se despierte a tiempo.

**Video requerido:** debe ser un video real que muestre los pasos del usuario para configurar la alarma, bloquear/salir de la app, la activación de la alarma y el uso de Apagar/Aplazar. Subir el video a un enlace público y pegarlo en la declaración FGS de Play Console.

## 3. Anuncios

- **Contiene anuncios:** Sí.
- Banner AdMob en la parte inferior de la interfaz principal.
- No hay anuncios en la pantalla que muestra la alarma sonando.
- La compilación oficial versionCode 56 tiene `DREAM_CLOCK_ADS_ENABLED=true` y `DREAM_CLOCK_ADS_TEST_MODE=false`.
- El usuario debe completar el flujo UMP donde corresponda. El titular informó que el consentimiento europeo y secretos ya están configurados.
- El código solo permite solicitar banners para el grupo declarado adulto y si UMP autoriza solicitudes; para menores, edad desconocida o no indicada no inicia solicitudes publicitarias.

La ficha debe marcar que la app contiene anuncios incluso si algunas categorías de edad no reciben publicidad.

## 4. Público objetivo y Families

El diseño actual ofrece opciones neutrales: menor de 13 años, 13–17 años, 18 años o más y prefiero no indicarlo. La categoría es una declaración del usuario, no una verificación de identidad o fecha de nacimiento.

En Target audience and content, elegir los grupos que realmente corresponden al diseño, contenido, promoción y público previsto. Si se incluyen niños, aplicar la política Families a toda la app y verificar las reglas de SDK/monetización para esos grupos. La ausencia de anuncios para menores debe describirse con exactitud, pero no justifica marcar solo adultos si la app también está diseñada para niños.

## 5. Seguridad de los datos — hechos técnicos para completar la declaración

### Google Mobile Ads SDK Legacy 25.5.0
La documentación oficial de GMA Legacy 25.5.0 informa recopilación y compartición automática de:
- IP del dispositivo, que puede estimar ubicación general.
- Interacciones con el producto: inicio de app, toques y vistas.
- Diagnósticos: fallos, rendimiento, tiempo de inicio, bloqueos/consumo.
- Identificadores de dispositivo/cuenta: Advertising ID, App Set ID y, si aplica, otros identificadores.
Los datos se transmiten cifrados por TLS. El Advertising ID es opcional según las configuraciones de la app/SKD.

### Compras Google Play Billing + Cloudflare
La app consulta el producto y compras con Google Play Billing. Al verificar una compra transmite por HTTPS al Worker el nombre del paquete, ID de producto y token de compra. Cloudflare Worker consulta Google Play Developer API y D1 conserva el hash SHA-256 del token, producto, paquete, estado, referencia de pedido cuando existe y marcas de tiempo. El token original no se conserva en texto claro en D1. Google Play procesa el pago; la app no recibe el número completo de la tarjeta.

El Worker activo fue desplegado en el run #78 y los archivos de su fuente, configuración y pruebas coinciden exactamente con los de esta candidata. La compilación #698 comprobó compras habilitadas; el titular compartió un recibo de compra y confirmó que Premium se desbloqueó en su teléfono.

### Datos locales y Auto Backup
Horarios, preferencias, grupo de edad y archivos elegidos se guardan en almacenamiento privado. El manifiesto tiene `allowBackup=true` sin exclusiones específicas para medios. La política informa que Android puede incluir datos elegibles en copias/transferencias del sistema. No declarar que todos esos archivos son exclusivamente locales sin revisar cómo responde el sistema de backup.

**No enviar respuestas genéricas de “no recopila datos” ni “no comparte datos”.** El titular debe conciliar los SDK, los servicios backend y la configuración de backup antes de guardar el formulario.

## 6. App access, rating y política de privacidad

- **App access:** las funciones principales no requieren una cuenta propia de DREAM CLOCK. No hay credenciales de acceso para entregar a Google.
- **Content rating/IARC:** completar el cuestionario de nuevo con las funciones y contenido actuales.
- **Política de privacidad:** `https://cesarclaudioq-cell.github.io/dream-clock/privacy.html`. El archivo del repositorio se corrigió para no afirmar que solicita fecha de nacimiento. Confirmar que GitHub Pages sirva la última versión antes del envío.
- **Compras:** el producto es una compra única no consumible `pack_premium_dream_clock`. Premium debe permanecer bloqueado hasta que Google Play y el servidor confirmen la compra.

## 7. Evidencia comercial y materiales

- Producto Premium activo y región Argentina detectada por el chequeo automatizado.
- El titular mostró un recibo Google Play del 12/12/2026 y confirmó que la compra desbloqueó mascotas, escenarios y accesorios en su teléfono.
- La fuente del Worker que verifica las compras está desplegada en el servicio activo y coincide exactamente con la fuente/configuración de la candidata 5.2.31.
- El chequeo regional confirma disponibilidad en AR, pero no devuelve el importe localizado. Para registrar la evidencia del precio mostrado, conservar una captura de la pantalla de Google Play Billing del tester.
- Verificar icono 512×512, gráfico promocional 1024×500, mínimo dos capturas reales, descripción, correo de soporte y sitio web.

## 8. Referencias oficiales
- Permisos de alarmas exactas y pantalla completa: https://support.google.com/googleplay/android-developer/answer/16558241
- FGS y requisitos de declaración/video: https://support.google.com/googleplay/android-developer/answer/13392821
- Políticas de FGS: https://support.google.com/googleplay/android-developer/answer/16559646
- Data disclosure GMA Legacy 25.5.0: https://developers.google.com/admob/android/privacy/play-data-disclosure
- Público objetivo y Families: https://support.google.com/googleplay/android-developer/answer/9867159
- Prueba cerrada para cuentas personales nuevas: https://support.google.com/googleplay/android-developer/answer/14151465
- app-ads.txt (recomendado, no obligatorio): https://developers.google.com/admob/android/app-ads

---
**Importante:** esta guía prepara las declaraciones; solo Play Console puede confirmar que se guardaron, revisaron y aprobaron.
