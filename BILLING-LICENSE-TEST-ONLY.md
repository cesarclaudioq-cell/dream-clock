# DREAM CLOCK 5.2.14 — Billing License Test Only

**Esta rama NO es para producción.** Se mantiene separada de `dream-clock-release-prep-no-ads` y de la rama estable `dream-clock-5.2.13-final-icon`.

## Propósito

Generar un APK firmado, con package ID oficial y versionCode 21, para realizar una prueba de compra de Google Play mediante una cuenta que haya sido agregada como **License Tester**. El APK usa el Worker ya desplegado:

`https://dream-clock-premium.cesar-claudio-q.workers.dev`

La única diferencia funcional intencional frente a la candidata 5.2.14 es:

- `PURCHASES_ENABLED=true` solo en esta rama de prueba.
- `ADS_ENABLED_BY_OWNER=false` continúa apagado.
- No existe desbloqueo de prueba local; los derechos Premium requieren que el Worker confirme una compra real de Google Play.
- La compilación conserva la verificación de compra del servidor, la confirmación de producto y los controles de compras pendientes/anuladas.

## Cómo se compila

El workflow `.github/workflows/android-billing-test-only.yml` compila solo el APK de producción con el application ID oficial `com.cesarclaudioq.dreamclock`, versión `5.2.14-billing-test`, versionCode 21 y firma ya configurada en GitHub Actions. Publica un artefacto de Actions llamado:

`DREAM-CLOCK-5.2.14-BILLING-LICENSE-TEST-ONLY-APK`

El workflow **no** carga APK/AAB en Play Console ni crea releases. El artefacto expira a los 14 días.

## Pasos necesarios antes de instalar

1. En Play Console, añadir la cuenta Google que usará la compra a **License Testing** (no hace falta hacer administrador de la cuenta).
2. Confirmar que esa cuenta inició sesión en Play Store en el dispositivo y que el producto `pack_premium_dream_clock` está disponible en la región elegida. Se puede usar Play Billing Lab para probar una región elegible, si hace falta.
3. Instalar el APK de esta rama solo en un dispositivo de prueba. Usa el package ID definitivo; al instalarlo sobre la app 5.2.13 de ese mismo teléfono, actualizará esa instalación local a versionCode 21. No lo instales en el dispositivo que quieras conservar para revisar la 5.2.13.
4. En la compra, comprobar que Google Play muestra el aviso de compra de prueba y un método de pago de prueba. No seguir adelante con un método de pago real.
5. Probar compra aprobada, cancelada y pendiente; cerrar y reabrir la app para restaurar; probar reembolso/anulación si Play Console/Play Billing Lab lo permite.
6. Revisar que el servidor devuelva `verified=true` solo para la compra completada y que la app desbloquee los cuatro paquetes Premium.
7. Cuando termine la prueba, no publicar este APK. La rama normal 5.2.14 mantiene `PURCHASES_ENABLED=false` hasta que se valide el flujo completo y se prepare un nuevo artefacto de publicación.

## Reglas de seguridad

- Nunca subir este APK a producción ni compartirlo públicamente.
- Nunca usar una cuenta que no sea License Tester: Google Play puede cobrar compras reales a usuarios normales.
- No cambiar anuncios: permanecen apagados en esta rama.
- No modificar ni actualizar la rama/test track 5.2.13.
- Este APK de prueba no reemplaza el AAB de publicación.
