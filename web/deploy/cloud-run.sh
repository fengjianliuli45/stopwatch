#!/usr/bin/env bash
# Deploy Stopwatch web demo to Cloud Run (asia-southeast1)
set -euo pipefail

PROJECT="${GCP_PROJECT:-generations-44942}"
REGION="${GCP_REGION:-asia-southeast1}"
SERVICE="${SERVICE_NAME:-stopwatch-demo}"
IMAGE="${REGION}-docker.pkg.dev/${PROJECT}/cloud-run-source-deploy/${SERVICE}"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "==> Build & push ${IMAGE}"
/usr/bin/gcloud builds submit --project "$PROJECT" --tag "$IMAGE" .

echo "==> Deploy ${SERVICE} @ ${REGION}"
/usr/bin/gcloud run deploy "$SERVICE" \
  --project "$PROJECT" \
  --region "$REGION" \
  --image "$IMAGE" \
  --platform managed \
  --allow-unauthenticated \
  --port 8080 \
  --memory 256Mi \
  --cpu 1 \
  --min-instances 0 \
  --max-instances 3 \
  --set-env-vars "GEN_HUB_BASE_URL=https://gen-hub-641208627683.asia-southeast1.run.app" \
  --quiet

URL="$(/usr/bin/gcloud run services describe "$SERVICE" --project "$PROJECT" --region "$REGION" --format='value(status.url)')"
echo ""
echo "Deployed: ${URL}"
