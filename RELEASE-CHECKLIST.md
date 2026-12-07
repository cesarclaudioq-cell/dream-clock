# DREAM CLOCK — Lista de cierre para Google Play

## Protegido
- Rama estable: `dream-clock-5.2.13-final-icon` (5.2.13, versionCode 19). No modificar ni sobrescribir.
- Rama de privacidad: `privacy-draft-5.2.13`. Borrador no publicado.
- Rama de preparación: `dream-clock-release-prep-no-ads`, creada desde el commit estable. No enviada a testers ni fusionada.
- La comparación más reciente muestra esta rama 29 commits adelante y 0 atrás respecto de la estable. La rama estable permanece intacta. La rama estable permanece intacta.

## Verificación automática completada
- GitHub Actions, ejecución #333, commit `b3999b8ddf055c1e29371feda56016b50c47f82f`: **conclusión SUCCESS**. La política de privacidad y la documentación se ajustaron después; no se modificó código de la app tras ese build.
- Compiló APK debug, APK release firmado y AAB preview.
- Compiló APK y AAB de producción con el identificador definitivo `com.cesarclaudioq.dreamclock`.
- Pasaron las comprobaciones de firma, identidad de paquete y API objetivo.
- Pasaron las comprobaciones automáticas de Billing, selector nativo de audio, siete archivos MP3, galería de imágenes/videos, reproducción de video de alarma, reloj 24 h, alarmas múltiples, temporizador, cronómetro, cuenta regresiva y posponer.
- Artefactos generados:
  - `DREAM-CLOCK-ANDROID-REBUILD` — APK release de prueba.
  - `DREAM-CLOCK-AAB-PREVIEW-NO-PUBLICAR` — AAB preview.
  - `DREAM-CLOCK-AAB-PLAY-PRUEBA-CERRADA` — AAB con package ID definitivo.
- Los artefactos de la ejecución #333 tienen retención hasta el 21 de diciembre de 2026. No son prueba de funcionamiento en un teléfono real.

## Trabajo técnico completado
- Revisado el identificador de paquete, versión, permisos declarados, firma y recursos multimedia empaquetados.
- Revisado el manifiesto: permisos de alarmas exactas, reinicio, notificaciones, pantalla completa, audio y red; componentes internos de alarma no exportados.
- Actualizado el borrador de privacidad para declarar correctamente que Mobile Ads SDK está incluido pero bloqueado y que las solicitudes publicitarias usan tratamiento infantil/clasificación G si se habilitan.
- Revisada la integración de Google Play Billing 9.1.0.
- Las compras permanecen bloqueadas deliberadamente con `PURCHASES_ENABLED=false`.
- El flujo de compra incorpora el token de oferta de los productos de compra única.
- Se quitó el producto ficticio de quitar anuncios; no hay integración AdMob real.
- Se quitó el desbloqueo de prueba de videos; el permiso de videos depende del producto premium.
- El flujo CI verifica estas condiciones y pasó en la ejecución #319.

## Pendiente antes de lanzar
1. Prueba final en Android real: alarmas múltiples, repetición, reinicio del teléfono, pantalla bloqueada, app cerrada, sonido, selección de música, galería de imágenes/videos, botones apagar y posponer, temporizador y restauración de preferencias.
2. Definir el contenido final de cada paquete premium y crear los productos de compra única en Play Console. No habilitar compras hasta verificar cada desbloqueo y restauración.
3. Implementar un backend seguro que valide purchase tokens con Google Play Developer API, evite reutilización de tokens y sincronice permisos/reembolsos. No usar SharedPreferences como única autoridad de compra.
4. Probar compra, cancelación, pendiente, confirmación, restauración y reembolso con cuentas de licencia.
5. Revisar la ficha, capturas, icono, descripción y correo de soporte.
6. Confirmar los grupos de edad reales y la declaración de público objetivo en Play Console. La configuración conservadora actual etiqueta todas las futuras solicitudes como dirigidas a niños y limita el contenido a clasificación G; revisar la política Families y la autocertificación vigente del SDK antes de habilitar anuncios.
7. Crear la app y la unidad de banner reales en AdMob, reemplazar los IDs de demostración solo al cerrar políticas y privacidad, y probar que no haya anuncios en AlarmActivity ni mientras MainActivity está en pausa. Actualmente el banner sigue bloqueado por `ADS_ENABLED_BY_OWNER=false`.
8. Completar en Play Console: política de privacidad pública, anuncios (según el binario final), público objetivo, política de Familias, clasificación de contenido, Seguridad de los datos, acceso a la app, precio y países.
9. Confirmar el estado de verificación de identidad, dispositivo y perfil de pagos/comerciante de la cuenta.
10. Confirmar los requisitos del canal cerrado. Para cuentas personales creadas después del 13/11/2023, Google exige al menos 12 testers inscritos continuamente durante 14 días antes de solicitar acceso a producción. Los testers de iPhone no pueden probar una app Android; verificar que los 12 requeridos sean usuarios Android que hayan aceptado participar.
11. Revisar la política de privacidad y la declaración de Seguridad de los datos con la evidencia técnica disponible.
12. **Último paso acordado:** captura de tráfico de red en un dispositivo Android para comprobar conexiones y destinos de Billing/dependencias. No instalar PCAPdroid ahora.

## Reglas de seguridad del proyecto
- No publicar a producción ni enviar una actualización al grupo de pruebas sin autorización expresa.
- No tocar el código nativo de alarmas de la rama estable durante esta preparación.
- No afirmar que se completó una prueba física si no se realizó.
