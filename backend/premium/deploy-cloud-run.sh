#!/usr/bin/env bash
set -Eeuo pipefail

# Provisions the DREAM CLOCK Premium verifier in the already-created project.
# No service-account JSON keys are generated or stored. Cloud Run uses ADC.
# This script creates billable Google Cloud resources: it requires two explicit confirmations.

SERVICE_NAME="dream-clock-premium-verifier"
TOPIC_NAME="dream-clock-rtdn"
SUBSCRIPTION_NAME="dream-clock-rtdn-push"
SCHEDULER_JOB="dream-clock-reconcile-voided"
REGION="${DREAM_CLOCK_REGION:-southamerica-east1}"
EXPECTED_PROJECT_NAME="DREAM-CLOCK-PREMIUM"
PROJECT_ID="${1:-$(gcloud config get-value project 2>/dev/null || true)}"

fail() { echo "ERROR: $*" >&2; exit 1; }
need_cmd() { command -v "$1" >/dev/null 2>&1 || fail "No se encontró $1. Instalá Google Cloud CLI y volvé a ejecutar."; }

need_cmd gcloud
need_cmd curl
[[ -n "$PROJECT_ID" && "$PROJECT_ID" != "(unset)" ]] || fail "No hay proyecto seleccionado. Usá: ./deploy-cloud-run.sh ID_REAL_DEL_PROYECTO"

ACTIVE_ACCOUNT="$(gcloud config get-value account 2>/dev/null || true)"
[[ -n "$ACTIVE_ACCOUNT" && "$ACTIVE_ACCOUNT" != "(unset)" ]] || fail "Primero iniciá sesión con gcloud auth login."

PROJECT_NAME="$(gcloud projects describe "$PROJECT_ID" --format='value(name)' 2>/dev/null || true)"
[[ "$PROJECT_NAME" == "$EXPECTED_PROJECT_NAME" ]] || fail "El ID indicado no corresponde al proyecto cuyo nombre es $EXPECTED_PROJECT_NAME. No se hizo ningún cambio."

BILLING_ENABLED="$(gcloud billing projects describe "$PROJECT_ID" --format='value(billingEnabled)' 2>/dev/null || true)"
[[ "$BILLING_ENABLED" == "True" || "$BILLING_ENABLED" == "true" ]] || fail "La facturación del proyecto no figura habilitada. Este script no activa facturación; detenemos aquí para evitar cargos o cambios sin autorización."

PROJECT_NUMBER="$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')"
RUNTIME_SA="dream-clock-premium-runtime@${PROJECT_ID}.iam.gserviceaccount.com"
RTDN_SA="dream-clock-rtdn-push@${PROJECT_ID}.iam.gserviceaccount.com"
SCHEDULER_SA="dream-clock-premium-scheduler@${PROJECT_ID}.iam.gserviceaccount.com"
PUBSUB_AGENT="service-${PROJECT_NUMBER}@gcp-sa-pubsub.iam.gserviceaccount.com"
PLAY_PUBLISHER="google-play-developer-notifications@system.gserviceaccount.com"

cat <<EOF
Proyecto verificado: $PROJECT_NAME ($PROJECT_ID)
Cuenta activa: $ACTIVE_ACCOUNT
Región: $REGION
Recursos que se crearán/configurarán:
- Cloud Run: $SERVICE_NAME (acceso público solo para que la app pueda solicitar la validación; el servidor consulta Google Play)
- Firestore (base predeterminada, región $REGION)
- 3 cuentas de servicio sin claves descargables
- Pub/Sub RTDN con push OIDC autenticado
- Cloud Scheduler diario con OIDC autenticado
- APIs de Google Cloud necesarias
Estos recursos pueden generar cargos de Google Cloud. No se tocará Play Console ni se publicará una versión de la app.
EOF
read -r -p "Para continuar, escribí exactamente $EXPECTED_PROJECT_NAME: " CONFIRM_PROJECT
[[ "$CONFIRM_PROJECT" == "$EXPECTED_PROJECT_NAME" ]] || fail "Confirmación incorrecta; no se hicieron cambios."
read -r -p "¿Autorizás crear estos recursos y posibles cargos en este proyecto? Escribí SI AUTORIZO: " CONFIRM_COST
[[ "$CONFIRM_COST" == "SI AUTORIZO" ]] || fail "No se autorizó la creación de recursos; no se hicieron cambios."

echo "Habilitando APIs necesarias..."
gcloud services enable \
  run.googleapis.com \
  cloudbuild.googleapis.com \
  artifactregistry.googleapis.com \
  firestore.googleapis.com \
  pubsub.googleapis.com \
  cloudscheduler.googleapis.com \
  androidpublisher.googleapis.com \
  iam.googleapis.com \
  iamcredentials.googleapis.com \
  --project="$PROJECT_ID"

ensure_service_account() {
  local account_id="$1" display_name="$2"
  if ! gcloud iam service-accounts describe "$account_id@$PROJECT_ID.iam.gserviceaccount.com" --project="$PROJECT_ID" >/dev/null 2>&1; then
    gcloud iam service-accounts create "$account_id" --display-name="$display_name" --project="$PROJECT_ID"
  fi
}
ensure_service_account "dream-clock-premium-runtime" "DREAM CLOCK Premium runtime"
ensure_service_account "dream-clock-rtdn-push" "DREAM CLOCK Play RTDN push"
ensure_service_account "dream-clock-premium-scheduler" "DREAM CLOCK Premium reconciliation scheduler"

if [[ "$ACTIVE_ACCOUNT" == *.gserviceaccount.com ]]; then
  DEPLOYER_MEMBER="serviceAccount:$ACTIVE_ACCOUNT"
else
  DEPLOYER_MEMBER="user:$ACTIVE_ACCOUNT"
fi
for SERVICE_ACCOUNT in "$RUNTIME_SA" "$RTDN_SA" "$SCHEDULER_SA"; do
  gcloud iam service-accounts add-iam-policy-binding "$SERVICE_ACCOUNT" \
    --member="$DEPLOYER_MEMBER" --role="roles/iam.serviceAccountUser" \
    --project="$PROJECT_ID" --quiet
done

echo "Asignando permisos mínimos de Google Cloud..."
gcloud projects add-iam-policy-binding "$PROJECT_ID" \
  --member="serviceAccount:$RUNTIME_SA" --role="roles/datastore.user" --quiet

gcloud beta services identity create --service=pubsub.googleapis.com --project="$PROJECT_ID" >/dev/null
gcloud iam service-accounts add-iam-policy-binding "$RTDN_SA" \
  --member="serviceAccount:$PUBSUB_AGENT" --role="roles/iam.serviceAccountTokenCreator" \
  --project="$PROJECT_ID" --quiet

echo "Creando Firestore si todavía no existe..."
if gcloud firestore databases describe --database="(default)" --project="$PROJECT_ID" >/dev/null 2>&1; then
  DATABASE_LOCATION="$(gcloud firestore databases describe --database="(default)" --project="$PROJECT_ID" --format='value(locationId)')"
  [[ "$DATABASE_LOCATION" == "$REGION" ]] || fail "Firestore ya existe en $DATABASE_LOCATION. Elegí esa misma región con DREAM_CLOCK_REGION=$DATABASE_LOCATION y ejecutá nuevamente."
else
  gcloud firestore databases create --database="(default)" --location="$REGION" \
    --type=firestore-native --project="$PROJECT_ID"
fi

echo "Creando el tópico RTDN y dando permiso de publicación a Google Play..."
if ! gcloud pubsub topics describe "$TOPIC_NAME" --project="$PROJECT_ID" >/dev/null 2>&1; then
  gcloud pubsub topics create "$TOPIC_NAME" --project="$PROJECT_ID"
fi
gcloud pubsub topics add-iam-policy-binding "$TOPIC_NAME" \
  --member="serviceAccount:$PLAY_PUBLISHER" --role="roles/pubsub.publisher" \
  --project="$PROJECT_ID" --quiet

echo "Desplegando servidor Premium en Cloud Run..."
(
  SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
  cd "$SCRIPT_DIR"
  gcloud run deploy "$SERVICE_NAME" \
    --source . --project="$PROJECT_ID" --region="$REGION" \
    --service-account="$RUNTIME_SA" \
    --allow-unauthenticated \
    --min 0 --max 3 --concurrency 40 --timeout 30s \
    --set-env-vars="GOOGLE_CLOUD_PROJECT=$PROJECT_ID,RTDN_SERVICE_ACCOUNT_EMAIL=$RTDN_SA,RECONCILE_SERVICE_ACCOUNT_EMAIL=$SCHEDULER_SA" \
    --quiet
)

SERVICE_URL="$(gcloud run services describe "$SERVICE_NAME" --project="$PROJECT_ID" --region="$REGION" --format='value(status.url)')"
[[ "$SERVICE_URL" == https://* ]] || fail "Cloud Run no devolvió una URL HTTPS válida."

gcloud run services update "$SERVICE_NAME" \
  --project="$PROJECT_ID" --region="$REGION" \
  --update-env-vars="SERVICE_URL=$SERVICE_URL" --quiet

echo "Configurando Pub/Sub con autenticación OIDC..."
if gcloud pubsub subscriptions describe "$SUBSCRIPTION_NAME" --project="$PROJECT_ID" >/dev/null 2>&1; then
  gcloud pubsub subscriptions update "$SUBSCRIPTION_NAME" \
    --project="$PROJECT_ID" \
    --push-endpoint="$SERVICE_URL/v1/rtdn" \
    --push-auth-service-account="$RTDN_SA" \
    --push-auth-token-audience="$SERVICE_URL"
else
  gcloud pubsub subscriptions create "$SUBSCRIPTION_NAME" \
    --project="$PROJECT_ID" --topic="$TOPIC_NAME" \
    --push-endpoint="$SERVICE_URL/v1/rtdn" \
    --push-auth-service-account="$RTDN_SA" \
    --push-auth-token-audience="$SERVICE_URL" \
    --ack-deadline=30
fi

echo "Concediendo invocación de Cloud Run a Pub/Sub y Cloud Scheduler..."
gcloud run services add-iam-policy-binding "$SERVICE_NAME" \
  --project="$PROJECT_ID" --region="$REGION" \
  --member="serviceAccount:$RTDN_SA" --role="roles/run.invoker" --quiet
gcloud run services add-iam-policy-binding "$SERVICE_NAME" \
  --project="$PROJECT_ID" --region="$REGION" \
  --member="serviceAccount:$SCHEDULER_SA" --role="roles/run.invoker" --quiet

echo "Creando o actualizando conciliación diaria..."
if gcloud scheduler jobs describe "$SCHEDULER_JOB" --project="$PROJECT_ID" --location="$REGION" >/dev/null 2>&1; then
  gcloud scheduler jobs update http "$SCHEDULER_JOB" \
    --project="$PROJECT_ID" --location="$REGION" \
    --schedule="17 3 * * *" --time-zone="Etc/UTC" \
    --uri="$SERVICE_URL/internal/reconcile-voided" --http-method=POST \
    --oidc-service-account-email="$SCHEDULER_SA" \
    --oidc-token-audience="$SERVICE_URL" --attempt-deadline=30s
else
  gcloud scheduler jobs create http "$SCHEDULER_JOB" \
    --project="$PROJECT_ID" --location="$REGION" \
    --schedule="17 3 * * *" --time-zone="Etc/UTC" \
    --uri="$SERVICE_URL/internal/reconcile-voided" --http-method=POST \
    --oidc-service-account-email="$SCHEDULER_SA" \
    --oidc-token-audience="$SERVICE_URL" --attempt-deadline=30s
fi

echo "Comprobando endpoint..."
curl --fail --silent --show-error "$SERVICE_URL/health"
echo
cat <<EOF

SERVIDOR DESPLEGADO.
URL: $SERVICE_URL
Tópico RTDN para configurar en Play Console:
projects/$PROJECT_ID/topics/$TOPIC_NAME

FALTA UNA AUTORIZACIÓN EN PLAY CONSOLE (no se puede completar desde Google Cloud):
1. Invitar a $RUNTIME_SA como usuario de la app DREAM CLOCK.
2. Dar únicamente los permisos "Ver datos financieros" y "Gestionar pedidos y suscripciones".
3. Configurar las notificaciones de productos únicos para el tópico indicado arriba.

Después habrá que insertar esta URL en PREMIUM_BACKEND_URL, habilitar la compuerta de compras y compilar la app. Este script NO hace esos cambios ni publica una versión.
No compartas claves JSON, tokens ni contraseñas: el servidor utiliza la identidad administrada de Cloud Run.
EOF
