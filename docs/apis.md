# API 端點清單

## 1. 廣告伺服器 (OkHttp)

**Server:** `http://13.67.105.74`
**Caller:** `app/.../Apis/ApiHandler.java`

| Method | Endpoint | 用途 | 參數 |
|--------|----------|------|------|
| GET | `/AD/GetLastImageDate.asp` | 取得最新廣告圖片時間 | - |
| GET | `/AD/GetAds.asp` | 取得廣告資料 | - |
| POST | `/AD/PutClickedCount.asp` | 回報廣告點擊 | `id` (FormBody) |

Timeout: connect 10s, write 10s, read 30s

---

## 2. Firebase Cloud Functions (Callable)

**Caller:** `app/.../Services/Data/network/firebase/ServerFunctionsImpl.java`

| Function Name | 用途 | 參數 | 回傳 |
|--------------|------|------|------|
| `content_basic` | 取得基本訂閱內容 URL | null | Map (content URL) |
| `content_premium` | 取得進階訂閱內容 URL | null | Map (content URL) |
| `subscription_status` | 查詢訂閱狀態 | null | List\<SubscriptionStatus\> |
| `subscription_register` | 註冊新訂閱 | {sku, token} | List\<SubscriptionStatus\> |
| `subscription_transfer` | 轉移訂閱 | {sku, token} | List\<SubscriptionStatus\> |
| `instanceId_register` | 註冊 FCM Instance ID | null | success/failure |
| `instanceId_unregister` | 取消註冊 FCM Instance ID | null | success/failure |

---

## 3. Google Play Billing

**Caller:** `app/.../Services/Data/billing/BillingClientLifecycle.java`
**SKUs:** `subscription`, `premium_subscription`

| API Method | 用途 |
|-----------|------|
| `queryProductDetails()` | 查詢產品資訊 |
| `queryPurchasesAsync(SUBS)` | 查詢現有購買 |
| `launchBillingFlow()` | 啟動購買流程 |
| `acknowledgePurchase()` | 確認購買完成 |

Play Store 連結: `https://play.google.com/store/account/subscriptions?sku=%s&package=%s`

---

## 4. Firebase Cloud Messaging (FCM)

**Caller:** `app/.../Services/BaseFCMService.java`

| Callback | 用途 | 動作 |
|----------|------|------|
| `onNewToken(token)` | Token 更新 | 存入 PushPreference, 廣播 GCM_REGISTER |
| `onMessageReceived(msg)` | 收到推播 | 解析 PushMessage → 顯示通知 + 存歷史 |

---

## 5. Google AdMob

**Caller:** `app/.../AdUtil.java`
**App ID:** `ca-app-pub-1501561622309528~1472372656`

| 類型 | Production ID | Test ID |
|------|-------------|---------|
| Banner | `ca-app-pub-1501561622309528/1280800962` | `ca-app-pub-3940256099942544/6300978111` |
| Interstitial | `ca-app-pub-1501561622309528/2402310948` | `ca-app-pub-3940256099942544/1033173712` |
| Rewarded | `ca-app-pub-1501561622309528/9067791644` | `ca-app-pub-3940256099942544/5224354917` |

---

## 6. DVR 設備通訊

### 6a. 遙控 API (Retrofit → DVR HTTP)

**Caller:** `dvr/.../remote/RemoteControlService.java`

| Method | URL Pattern | 用途 |
|--------|-------------|------|
| GET | `http://<host>:<port>/?f=cmd:<code>` | IR 遙控指令 |
| GET | `http://<host>:<port>/?f=mouse:<code>` | 滑鼠控制指令 |

**IR 指令 (IRCommand enum):**
- 數字: 0-9, 10+
- 控制: Record, Lock, Play, Pause, Stop
- 選單: Escape, MenuPause, Mode, OSD
- 方向: Up, Down, Left, Right, Enter
- PTZ: Zoom, Focus, Iris, PTZ, Tour
- 畫面: PIP, 2x2, 3x3, 4x4, 13-channel
- 音訊: Mute
- 預設: Preset

**滑鼠指令 (MouseCommand):**
- `moveDirectionStart/End(Direction)` — 開始/停止滑鼠移動
- `click(MouseClick)` — LEFT, RIGHT, DOUBLE

### 6b. 推播排程 API (Retrofit → DVR HTTP)

**Caller:** `dvr/.../push/PushControlService.java`

| Method | 用途 | Body |
|--------|------|------|
| POST | 設定推播排程 | XML (SetPushSchedulingRequest) |
| GET | 取得推播排程 | XML (GetPushSchedulingRequest) |

### 6c. Native SDK (JNI → PeerSDK)

**連線:**
- `Peer.connectDVR(host, port, user, pwd)` — 連線 DVR
- `Peer.connectOnvif()` — ONVIF 協議連線

**串流:**
- `Peer.createLiveStream()` / `createRecordedStream()` — 建立串流
- `PeerStream.start/play/pause/seek/setSpeed` — 播放控制
- `PeerStream.doBackup()` — 影片下載
- `PeerStream.calculateRequiredSpace()` — 計算所需空間
- `PeerStream.setDownloadLimit()` — 設定下載速限

**裝置控制:**
- `PeerPTZ` — 雲台控制
- `PeerRelay` — 繼電器控制
- `PeerSensor` — 感測器讀取
- `PeerRecorder` — 錄影狀態
- `PeerScheduler` — 錄影排程
- `PeerHDD` — 硬碟資訊
- `PeerLog` — 系統日誌
- `Peer.Reboot()` — 重啟設備

---

## 7. Firebase 專案設定

| | AFA | BADVR |
|---|---|---|
| Project ID | `afatec-36e26` | `afaview-android` |
| DB URL | `https://afatec-36e26.firebaseio.com` | `https://afaview-android.firebaseio.com` |
| Project Number | `450328337487` | `164129886772` |

---

## 8. 網路安全設定

`network_security_config.xml`: `cleartextTrafficPermitted="true"` (允許 HTTP 明文，DVR 設備需要)
