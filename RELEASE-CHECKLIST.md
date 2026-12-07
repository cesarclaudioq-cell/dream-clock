# DREAM CLOCK — Lista de cierre para Google Play

## Protegido
- Rama estable: `dream-clock-5.2.13-final-icon` (5.2.13, versionCode 19). No modificar ni sobrescribir.
- Rama de privacidad: `privacy-draft-5.2.13`. Borrador no publicado.
- Nueva rama de preparación: `dream-clock-release-prep-no-ads`, creada desde el commit estable. Cambios de interfaz aislados; no enviados a testers.
- El AAB 5.2.13 existente fue inspeccionado. La compilación nueva de esta rama todavía debe ejecutarse y validarse.

## Trabajo técnico completado
- Revisado el identificador de paquete, versión, permisos declarados, firma del AAB y recursos multimedia empaquetados.
- Revisada la integración de Google Play Billing.
- Confirmado en código que las compras nuevas están bloqueadas (`canPurchase=false` y `buy()` devuelve false).
- La interfaz de la rama de preparación ya no muestra un bloque de publicidad ficticio y el título HTML ya no anuncia una versión antigua.
- El flujo CI se actualizó en esa rama para verificar la interfaz sin anuncios. Falta confirmar una ejecución satisfactoria.
- Política preliminar actualizada para explicar que Android tiene `allowBackup=true`.

## Pendiente antes de lanzar
1. Ejecutar y aprobar CI de `dream-clock-release-prep-no-ads`; comprobar AAB, firma, package ID y versionCode.
2. Prueba final en Android real: alarmas múltiples, repetición, reinicio del teléfono, pantalla bloqueada, app cerrada, sonido, selección de música, galería de imágenes/videos, botones apagar y posponer, temporizador y restauración de preferencias.
3. Definir el contenido final de cada paquete premium y crear los productos de compra única en Play Console. No habilitar compras hasta verificar cada desbloqueo y restauración.
4. Revisar la ficha, capturas, icono, descripción y correo de soporte.
5. Completar en Play Console: política de privacidad pública, anuncios (según el binario final), público objetivo, política de Familias, clasificación de contenido, Seguridad de los datos, acceso a la app, precio y países.
6. Confirmar el estado de verificación de identidad, dispositivo y perfil de pagos/comerciante de la cuenta.
7. Confirmar los requisitos del canal cerrado. Para cuentas personales creadas después del 13/11/2023, Google exige al menos 12 testers inscritos continuamente durante 14 días antes de solicitar acceso a producción. Los testers de iPhone no pueden probar una app Android; verificar que los 12 requeridos sean usuarios Android que hayan aceptado participar.
8. Revisar la política de privacidad y la declaración de Seguridad de los datos con la evidencia técnica disponible.
9. **Último paso acordado:** captura de tráfico de red en un dispositivo Android para comprobar conexiones y destinos de Billing/dependencias. No instalar PCAPdroid ahora.

## Reglas de seguridad del proyecto
- No publicar a producción ni enviar una actualización al grupo de pruebas sin autorización expresa.
- No tocar el código nativo de alarmas de la rama estable durante esta preparación.
- No afirmar que se completó una prueba física si no se realizó.
