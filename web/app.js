const APK_CHANNEL = "release";
const APK_LATEST_URL =
  location.protocol.startsWith("http") && !location.hostname.includes("localhost")
    ? `/api/apk/latest?channel=${APK_CHANNEL}`
    : `https://gen-hub-641208627683.asia-southeast1.run.app/api/v1/apk/latest?channel=${APK_CHANNEL}`;

const downloadLink = document.getElementById("download-apk");
const versionHint = document.getElementById("version-hint");

async function loadLatestApk() {
  try {
    const res = await fetch(APK_LATEST_URL);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    const url = data.download_url || data.url;
    const version = data.version_name || data.versionName || "latest";
    if (url) downloadLink.href = url;
    versionHint.textContent = `最新版本 ${version} · channel: ${APK_CHANNEL}`;
  } catch {
    versionHint.textContent = "无法获取远程版本，请从 GitHub Releases 下载";
    downloadLink.href = "https://github.com/fengjianliuli45/stopwatch";
  }
}

loadLatestApk();
