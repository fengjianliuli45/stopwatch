#!/usr/bin/env bash
# Build Stopwatch APK, upload to GCS, register via gen-hub /api/v1/apk/publish
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ANDROID="$ROOT/android"
GRADLE="$ANDROID/gradlew"

PROJECT="${GCP_PROJECT:-generations-44942}"
BUCKET="${GCS_BUCKET:-generations-44942-assets-asia-southeast1}"
GEN_HUB="${GEN_HUB_BASE_URL:-https://gen-hub-641208627683.asia-southeast1.run.app}"
CHANNEL="${APK_CHANNEL:-release}"
VARIANT="debug"
CHANGELOG=""
SKIP_BUILD=0
DRY_RUN=0

usage() {
  cat <<'EOF'
用法: publish-apk.sh [选项]

  --variant debug|release   构建变体（默认 debug；真机已装 debug 时 OTA 须同签名）
  --channel CHANNEL         gen-hub 渠道（默认 release）
  --changelog TEXT          更新说明
  --skip-build              跳过 gradle，用已有 APK 产物
  --dry-run                 只打印将执行的操作
  -h, --help

环境变量:
  ADMIN_API_KEY             必填；未设则从 ~/gen-hub/.env.local 读取
  STOPWATCH_KEYSTORE        release 签名：keystore 路径
  STOPWATCH_KEYSTORE_PASS   release 签名：store 密码
  STOPWATCH_KEY_ALIAS       release 签名：key alias（默认 stopwatch）
  STOPWATCH_KEY_PASS        release 签名：key 密码（默认同 store）
  ANDROID_HOME              可选；用于 apksigner

发布前请在 android/app/build.gradle.kts 递增 versionCode / versionName。
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --variant) VARIANT="$2"; shift 2 ;;
    --channel) CHANNEL="$2"; shift 2 ;;
    --changelog) CHANGELOG="$2"; shift 2 ;;
    --skip-build) SKIP_BUILD=1; shift ;;
    --dry-run) DRY_RUN=1; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "未知参数: $1" >&2; usage; exit 1 ;;
  esac
done

if [[ "$VARIANT" != "debug" && "$VARIANT" != "release" ]]; then
  echo "error: --variant 须为 debug 或 release" >&2
  exit 1
fi

load_admin_key() {
  if [[ -n "${ADMIN_API_KEY:-}" ]]; then
    return 0
  fi
  local env_file="$HOME/gen-hub/.env.local"
  if [[ -f "$env_file" ]]; then
    ADMIN_API_KEY="$(grep '^ADMIN_API_KEY=' "$env_file" | cut -d= -f2- || true)"
  fi
  if [[ -z "${ADMIN_API_KEY:-}" ]]; then
    echo "error: 设置 ADMIN_API_KEY 或配置 ~/gen-hub/.env.local" >&2
    exit 1
  fi
}

find_apksigner() {
  if [[ -n "${APKSIGNER:-}" && -x "$APKSIGNER" ]]; then
    echo "$APKSIGNER"
    return 0
  fi
  local sdk="${ANDROID_HOME:-$HOME/Android/Sdk}"
  local signer
  signer="$(ls -1 "$sdk/build-tools/"*/apksigner 2>/dev/null | sort -V | tail -1 || true)"
  if [[ -n "$signer" && -x "$signer" ]]; then
    echo "$signer"
    return 0
  fi
  return 1
}

sign_release_apk() {
  local unsigned="$1"
  local signed="$2"
  local ks="${STOPWATCH_KEYSTORE:-}"
  if [[ -z "$ks" || ! -f "$ks" ]]; then
    cat >&2 <<'EOF'
error: release 产物为 unsigned，无法用于 OTA。

可选：
  1) 真机当前为 debug 安装 → 使用: publish-apk.sh --variant debug
  2) 配置 release 签名后重试:
       export STOPWATCH_KEYSTORE=~/.config/stopwatch/release.keystore
       export STOPWATCH_KEYSTORE_PASS=...
       export STOPWATCH_KEY_ALIAS=stopwatch
EOF
    exit 1
  fi
  local alias="${STOPWATCH_KEY_ALIAS:-stopwatch}"
  local store_pass="${STOPWATCH_KEYSTORE_PASS:?STOPWATCH_KEYSTORE_PASS required}"
  local key_pass="${STOPWATCH_KEY_PASS:-$store_pass}"
  local apksigner
  apksigner="$(find_apksigner)" || { echo "error: 未找到 apksigner" >&2; exit 1; }
  cp "$unsigned" "$signed"
  "$apksigner" sign \
    --ks "$ks" \
    --ks-key-alias "$alias" \
    --ks-pass "pass:$store_pass" \
    --key-pass "pass:$key_pass" \
    --out "$signed" \
    "$unsigned"
}

read_metadata() {
  local meta="$1"
  if [[ ! -f "$meta" ]]; then
    echo "error: 缺少 $meta，请先构建" >&2
    exit 1
  fi
  VERSION_CODE="$(python3 - "$meta" <<'PY'
import json, sys
data = json.load(open(sys.argv[1], encoding="utf-8"))
el = data["elements"][0]
print(el["versionCode"])
PY
)"
  VERSION_NAME="$(python3 - "$meta" <<'PY'
import json, sys
data = json.load(open(sys.argv[1], encoding="utf-8"))
el = data["elements"][0]
print(el["versionName"])
PY
)"
  OUTPUT_FILE="$(python3 - "$meta" <<'PY'
import json, sys
data = json.load(open(sys.argv[1], encoding="utf-8"))
el = data["elements"][0]
print(el["outputFile"])
PY
)"
}

load_admin_key

if [[ "$SKIP_BUILD" -eq 0 ]]; then
  if [[ "$DRY_RUN" -eq 1 ]]; then
    echo "[dry-run] cd $ANDROID && $GRADLE assemble$(echo "$VARIANT" | awk '{print toupper(substr($0,1,1)) substr($0,2)}')"
  else
    echo "==> Gradle assemble${VARIANT}"
    (cd "$ANDROID" && "$GRADLE" "assemble$(echo "$VARIANT" | awk '{print toupper(substr($0,1,1)) substr($0,2)}')")
  fi
fi

APK_DIR="$ANDROID/app/build/outputs/apk/$VARIANT"
META="$APK_DIR/output-metadata.json"
read_metadata "$META"

SRC_APK="$APK_DIR/$OUTPUT_FILE"
STAGING="$ROOT/build/publish"
mkdir -p "$STAGING"

if [[ "$VARIANT" == "release" ]]; then
  FINAL_APK="$STAGING/stopwatch-${VERSION_NAME}-release.apk"
  if [[ "$OUTPUT_FILE" == *unsigned* ]]; then
    if [[ "$DRY_RUN" -eq 1 ]]; then
      echo "[dry-run] sign release APK (needs STOPWATCH_KEYSTORE)"
    else
      sign_release_apk "$SRC_APK" "$FINAL_APK"
    fi
  else
    FINAL_APK="$SRC_APK"
  fi
else
  FINAL_APK="$SRC_APK"
fi

if [[ "$DRY_RUN" -eq 0 && ! -f "$FINAL_APK" ]]; then
  echo "error: APK 不存在: $FINAL_APK" >&2
  exit 1
fi

GCS_PATH="apk/stopwatch-${VERSION_NAME}-${VERSION_CODE}.apk"
SHA256=""
SIZE_BYTES=0
if [[ "$DRY_RUN" -eq 0 ]]; then
  SHA256="$(sha256sum "$FINAL_APK" | awk '{print $1}')"
  SIZE_BYTES="$(stat -c%s "$FINAL_APK")"
fi

echo "==> 版本: $VERSION_NAME ($VERSION_CODE) · channel=$CHANNEL · variant=$VARIANT"
echo "    APK: $FINAL_APK"
echo "    GCS: gs://${BUCKET}/${GCS_PATH}"
if [[ -n "$SHA256" ]]; then
  echo "    sha256: $SHA256 · size: $SIZE_BYTES bytes"
fi

if [[ "$DRY_RUN" -eq 1 ]]; then
  echo "[dry-run] gcloud storage cp -> gs://${BUCKET}/${GCS_PATH}"
  echo "[dry-run] POST ${GEN_HUB}/api/v1/apk/publish"
  exit 0
fi

echo "==> Upload GCS"
CLOUDSDK_PYTHON="${CLOUDSDK_PYTHON:-/usr/bin/python3}" \
  /usr/bin/gcloud storage cp "$FINAL_APK" "gs://${BUCKET}/${GCS_PATH}" --project "$PROJECT"

PAYLOAD="$(python3 <<PY
import json
print(json.dumps({
    "channel": "$CHANNEL",
    "version_name": "$VERSION_NAME",
    "version_code": int("$VERSION_CODE"),
    "gcs_path": "$GCS_PATH",
    "sha256": "$SHA256",
    "size_bytes": int("$SIZE_BYTES"),
    "changelog": """${CHANGELOG}""".strip() or None,
    "active": True,
}, ensure_ascii=False))
PY
)"

echo "==> Register gen-hub"
HTTP_CODE="$(curl -sS -o /tmp/stopwatch-publish.json -w "%{http_code}" \
  -X POST "${GEN_HUB}/api/v1/apk/publish" \
  -H "Content-Type: application/json; charset=utf-8" \
  -H "X-Admin-Token: ${ADMIN_API_KEY}" \
  -d "$PAYLOAD")"

if [[ "$HTTP_CODE" != "200" ]]; then
  echo "error: publish HTTP $HTTP_CODE" >&2
  cat /tmp/stopwatch-publish.json >&2
  exit 1
fi

cat /tmp/stopwatch-publish.json
echo ""
echo "==> Verify latest"
curl -fsS "${GEN_HUB}/api/v1/apk/latest?channel=${CHANNEL}" | python3 -m json.tool
echo ""
echo "Done. 手机 App 内检查更新（version_code 须高于已安装版本）。"
