const APK_CHANNEL = "release";
/** Same-origin proxy when served by server.py / Cloud Run; falls back to direct gen-hub locally. */
const APK_LATEST_URL =
  location.protocol.startsWith("http") && !location.hostname.includes("localhost")
    ? `/api/apk/latest?channel=${APK_CHANNEL}`
    : `https://gen-hub-641208627683.asia-southeast1.run.app/api/v1/apk/latest?channel=${APK_CHANNEL}`;
const WEB_VERSION = { name: "0.1.0-web", code: 1 };

const EXERCISES = [
  { name: "卷腹", sets: "3 × 15" },
  { name: "俯卧撑", sets: "3 × 12" },
  { name: "深蹲", sets: "3 × 20" },
  { name: "平板支撑", sets: "3 × 45秒" },
];

const state = {
  tab: "train",
  running: false,
  elapsed: 0,
  workoutDone: false,
  timerId: null,
  cameraStream: null,
};

const els = {
  panelTrain: document.getElementById("panel-train"),
  panelDiet: document.getElementById("panel-diet"),
  panelProfile: document.getElementById("panel-profile"),
  screenHeader: document.getElementById("screen-header"),
  headerTitle: document.getElementById("header-title"),
  headerSubtitle: document.getElementById("header-subtitle"),
  btnBack: document.getElementById("btn-back"),
  timerDisplay: document.getElementById("timer-display"),
  timerStatus: document.getElementById("timer-status"),
  btnWorkout: document.getElementById("btn-workout"),
  exerciseList: document.getElementById("exercise-list"),
  tabDiet: document.getElementById("tab-diet"),
  tabProfile: document.getElementById("tab-profile"),
  tabDietLabel: document.getElementById("tab-diet-label"),
  tabProfileLabel: document.getElementById("tab-profile-label"),
  cameraVideo: document.getElementById("camera-video"),
  cameraPlaceholder: document.getElementById("camera-placeholder"),
  btnCameraPerm: document.getElementById("btn-camera-perm"),
  versionLocal: document.getElementById("version-local"),
  versionRemote: document.getElementById("version-remote"),
  versionHint: document.getElementById("version-hint"),
  versionError: document.getElementById("version-error"),
  downloadLink: document.getElementById("download-link"),
  btnCheckUpdate: document.getElementById("btn-check-update"),
};

function formatTime(totalSeconds) {
  const m = Math.floor(totalSeconds / 60);
  const s = totalSeconds % 60;
  return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
}

function renderExercises() {
  els.exerciseList.innerHTML = EXERCISES.map(
    (ex) => `<li><span>${ex.name}</span><span>${ex.sets}</span></li>`,
  ).join("");
}

function updateTimerUi() {
  els.timerDisplay.textContent = formatTime(state.elapsed);
  if (state.running) {
    els.timerStatus.textContent = "训练中";
  } else if (state.workoutDone) {
    els.timerStatus.textContent = "已完成";
  } else {
    els.timerStatus.textContent = "准备就绪";
  }

  const btnText = state.running ? "结束训练" : state.workoutDone ? "再来一组" : "开始训练";
  els.btnWorkout.textContent = btnText;
}

function setUnlocked(unlocked) {
  els.tabDiet.disabled = !unlocked;
  els.tabProfile.disabled = !unlocked;
  els.tabDietLabel.textContent = unlocked ? "饮食" : "练完解锁";
  els.tabProfileLabel.textContent = unlocked ? "我的" : "练完解锁";
}

function showPanel(tab) {
  state.tab = tab;
  const isTrain = tab === "train";

  els.panelTrain.classList.toggle("active", isTrain);
  els.panelDiet.classList.toggle("active", tab === "diet");
  els.panelProfile.classList.toggle("active", tab === "profile");
  els.screenHeader.hidden = isTrain;

  els.tabDiet.classList.toggle("active", tab === "diet");
  els.tabProfile.classList.toggle("active", tab === "profile");

  if (tab === "diet") {
    els.headerTitle.textContent = "饮食";
    els.headerSubtitle.textContent = "拍照记录（演示）";
  } else if (tab === "profile") {
    els.headerTitle.textContent = "我的";
    els.headerSubtitle.textContent = "账号与 App 设置";
    stopCamera();
  }

  if (tab !== "diet") {
    stopCamera();
  }
}

function toggleWorkout() {
  if (state.running) {
    state.running = false;
    state.workoutDone = true;
    clearInterval(state.timerId);
    state.timerId = null;
    setUnlocked(true);
  } else {
    state.elapsed = 0;
    state.running = true;
    state.workoutDone = false;
    setUnlocked(false);
    showPanel("train");
    state.timerId = window.setInterval(() => {
      state.elapsed += 1;
      updateTimerUi();
    }, 1000);
  }
  updateTimerUi();
}

async function startCamera() {
  if (!navigator.mediaDevices?.getUserMedia) {
    els.versionError.hidden = false;
    els.versionError.textContent = "当前浏览器不支持相机 API";
    return;
  }

  try {
    stopCamera();
    const stream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: { ideal: "environment" } },
      audio: false,
    });
    state.cameraStream = stream;
    els.cameraVideo.srcObject = stream;
    els.cameraVideo.style.display = "block";
    els.cameraPlaceholder.style.display = "none";
    els.btnCameraPerm.textContent = "关闭相机";
  } catch (err) {
    els.cameraPlaceholder.style.display = "flex";
    els.cameraVideo.style.display = "none";
    alert(`无法打开相机：${err.message || err}`);
  }
}

function stopCamera() {
  if (state.cameraStream) {
    state.cameraStream.getTracks().forEach((t) => t.stop());
    state.cameraStream = null;
  }
  els.cameraVideo.srcObject = null;
  els.cameraVideo.style.display = "none";
  els.cameraPlaceholder.style.display = "flex";
  els.btnCameraPerm.textContent = "授予相机权限";
}

async function checkUpdate() {
  els.btnCheckUpdate.disabled = true;
  els.btnCheckUpdate.textContent = "检查中…";
  els.versionError.hidden = true;
  els.versionRemote.hidden = true;
  els.downloadLink.hidden = true;
  els.versionHint.textContent = "正在查询 gen-hub 云端版本…";

  try {
    const res = await fetch(APK_LATEST_URL);
    const body = await res.json();
    if (!res.ok) {
      throw new Error(body.detail || body.message || `HTTP ${res.status}`);
    }

    const remoteName = body.version_name;
    const remoteCode = body.version_code;
    const hasUpdate = remoteCode > WEB_VERSION.code;

    els.versionRemote.hidden = false;
    els.versionRemote.textContent = `Android 云端 v${remoteName} (${remoteCode})`;
    els.versionHint.textContent = hasUpdate
      ? "Android App 有更新；网页演示版请下载 APK 安装"
      : "云端与当前演示渠道一致（网页版仅作 UI 演示）";

    if (body.changelog) {
      els.versionHint.textContent += ` · ${body.changelog}`;
    }

    if (body.download_url) {
      els.downloadLink.hidden = false;
      els.downloadLink.href = body.download_url;
    }
  } catch (err) {
    els.versionError.hidden = false;
    els.versionError.textContent =
      err.message?.includes("Failed to fetch")
        ? "网络或 CORS 限制，无法直连 gen-hub（本地静态服务可正常展示 UI）"
        : err.message || "检查更新失败";
    els.versionHint.textContent = "可稍后在 Android App「我的」中检查更新";
  } finally {
    els.btnCheckUpdate.disabled = false;
    els.btnCheckUpdate.textContent = "检查更新";
  }
}

els.btnWorkout.addEventListener("click", toggleWorkout);

els.btnBack.addEventListener("click", () => showPanel("train"));

els.tabDiet.addEventListener("click", () => {
  if (!state.workoutDone) return;
  showPanel("diet");
});

els.tabProfile.addEventListener("click", () => {
  if (!state.workoutDone) return;
  showPanel("profile");
});

els.btnCameraPerm.addEventListener("click", () => {
  if (state.cameraStream) {
    stopCamera();
  } else {
    startCamera();
  }
});

els.btnCheckUpdate.addEventListener("click", checkUpdate);

window.addEventListener("beforeunload", stopCamera);

renderExercises();
updateTimerUi();
setUnlocked(false);
els.versionLocal.textContent = `网页演示 v${WEB_VERSION.name} (${WEB_VERSION.code})`;
showPanel("train");
