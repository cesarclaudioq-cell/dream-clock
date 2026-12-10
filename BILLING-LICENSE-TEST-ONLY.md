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

Compilación terminada: [GitHub Actions #1](https://github.com/cesarclaudioq-cell/dream-clock/actions/runs/48574607630), SUCCESS. Artefacto: `DREAM-CLOCK-5.2.14-BILLING-LICENSE-TEST-ONLY-APK`, ID `16419071728`, disponible hasta el 24/12/2026. El APK fue verificado con firma v2, paquete oficial, versionCode 21, versionName `5.2.14-billing-test`, targetSdk 36, catálogo Premium y los dos videos gratuitos.

## Pasos necesarios antes de instalar

1. La cuenta propietaria de Play Console se considera automáticamente **License Tester** según la ayuda oficial de Google; no hace falta crear otra cuenta ni activar permisos de administrador. Si se usa otra cuenta Google, agregarla en Play Console → Configuración de monetización → Pruebas de licencia.
2. En el teléfono, comprobar que Google Play Store usa la misma cuenta propietaria que inició sesión en Play Console. Si hay varias cuentas, Google puede usar la cuenta con la que se descargó la app; verificar la cuenta en el diálogo de compra.
3. Confirmar que el producto `pack_premium_dream_clock` está activo para la región de prueba. La verificación del Worker confirma una opción activa en al menos una región, no necesariamente Argentina. Play Billing Lab permite cambiar la región de prueba para una cuenta licenciada si hace falta.
4. Instalar el APK de esta rama solo en un dispositivo de prueba. Usa el package ID definitivo; al instalarlo sobre la app 5.2.13 de ese mismo teléfono, actualizará esa instalación local a versionCode 21. No lo instales en el dispositivo que quieras conservar para revisar la 5.2.13.
5. En el diálogo de compra, continuar solo si Google Play indica expresamente que es una **compra de prueba** y muestra un método de pago de prueba. Si aparece un método de pago real o un importe real, cancelar inmediatamente.
6. Probar compra aprobada, cancelada y pendiente; cerrar y reabrir la app para restaurar; probar reembolso/anulación si Play Console/Play Billing Lab lo permite.
7. Revisar que el servidor devuelva `verified=true` solo para la compra completada y que la app desbloquee los cuatro paquetes Premium.
8. Cuando termine la prueba, no publicar este APK. La rama normal 5.2.14 mantiene `PURCHASES_ENABLED=false` hasta que se valide el flujo completo y se prepare un nuevo artefacto de publicación.

## Reglas de seguridad

- Nunca subir este APK a producción ni compartirlo públicamente.
- Nunca usar una cuenta que no sea License Tester: Google Play puede cobrar compras reales a usuarios normales.
- No cambiar anuncios: permanecen apagados en esta rama.
- No modificar ni actualizar la rama/test track 5.2.13.
- Este APK de prueba no reemplaza el AAB de publicación.
