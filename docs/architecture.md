# 程式架構

## 整體分層

```
┌─────────────────────────────────────────────────┐
│              APP MODULE (:app)                   │
│  Activities / Adapters / Handlers / ViewModels   │
├─────────────────────────────────────────────────┤
│              DVR MODULE (:dvr)                   │
│  Core DVR: 串流 / P2P / 推播 / 遙控 / JNI      │
├─────────────────────────────────────────────────┤
│           NATIVE LAYER (JNI)                     │
│  PeerSDK(TUTK) / FFmpeg / OpenGL / Audio         │
└─────────────────────────────────────────────────┘
```

## App Module 架構

### 設計模式
- **MVVM** — ViewModels + LiveData (用於 Billing/Subscription)
- **Repository Pattern** — DataRepository 抽象 Local/Remote/Billing 資料源
- **Handler Pattern** — 複雜 UI 互動抽離到 Handler 類別
- **Template Method** — BaseDialog 定義 Dialog 生命週期
- **Singleton** — AppDatabase, DataRepository, DBHandler

### 套件結構

| Package | Files | 用途 |
|---------|-------|------|
| Activities/ | 16 | UI 畫面 (Live/Playback/管理/設定) |
| Adapters/ | 21 | RecyclerView adapters, BaseCursorAdapter 基底 |
| Handlers/ | 7 | 播放控制/PTZ/事件播放的 UI 邏輯 |
| Services/ | ~8 | BaseService, RunTimeService, FCM, Data layer |
| Services/Data/ | ~10 | Repository, DataSource, BillingClient, Room DB |
| ViewModels/ | 3 | BillingViewModel, FirebaseUserVM, SubscriptionStatusVM |
| Dialogs/ | 6 | BaseDialog 及子類 (Prompt, Settings, ChosenOption) |
| SQLite/ | 4 | Legacy SQLite (DBHelper/DBAdapter/DBHandler) |
| Receivers/ | 1 | GlobalReceiver (BOOT_COMPLETED, 跨 app 通訊) |
| Apis/ | 2 | ApiHandler (OkHttp), ApiMeta (常數) |
| Beans/ | 2 | CustomAd, BackupFile 資料模型 |
| widget/ | 4 | PowerfulImageView, TimelineRecyclerView 等 |

### 雙資料庫系統
- **Legacy SQLite** — DBHelper/DBAdapter/DBHandler, cursor-based, ReentrantLock 保護
- **Room DB** — AppDatabase → SubscriptionStatusDao → SubscriptionStatus entity + LiveData

### 資料流

```
Subscription/Billing:
  BillingClientLifecycle → DataRepository (MediatorLiveData)
    → BillingViewModel → MainActivity (observe)

廣告:
  ApiHandler.getAds() (OkHttp) → CustomAd (Gson)
    → RunTimeService (排程) → MainActivity (Glide 顯示)

DVR 串流:
  DVR Device → Peer.connect → PeerStream.start
    → MediaDispatcher (FFmpeg decode)
    → GLPanel (OpenGL) + AudioRender (AudioTrack)
```

### 執行緒管理
- **Main Thread** — UI
- **diskIO Executor** — 單執行緒 DB 操作
- **networkIO Executor** — 3 執行緒網路請求
- **WorkerHandler** — RunTimeService 背景任務
- **ReentrantLock** — Legacy SQLite 線程安全

---

## DVR Module 架構

### 套件結構

| Package | 用途 |
|---------|------|
| `Native/PeerSDK/` | JNI wrapper — Peer, PeerStream, PeerChannel 等 |
| `Native/PeerSDK/Peer/Channel/` | 視訊/音訊頻道管理 |
| `Native/PeerSDK/Peer/IO/` | PTZ, Relay, Sensor I/O 控制 |
| `Native/PeerSDK/Peer/Stream/` | 即時/錄影串流 |
| `Native/PeerSDK/Peer/RecordList/` | 錄影片段列表 |
| `Native/PeerSDK/Peer/HDDList/` | 硬碟資訊 |
| `Native/PeerSDK/Peer/LogList/` | 系統日誌 |
| `Native/PeerSDK/Peer/Scheduler/` | 錄影排程 |
| `Native/PeerSDK/Peer/Event/` | 事件回調系統 |
| `Native/LibMedia/` | FFmpeg 影片解碼, Audio 解碼 |
| `dvr/` | DVRProvider, DVRApplication, RemoteDVRActivity |
| `p2p/` | P2PRobot, TutkP2PApi, O2mP2PApi |
| `push/` | PushRobot, PushControl (Retrofit), FCMPush |
| `remote/` | RemoteIR, RemoteMouse, RemoteControlService |
| `Notification/` | NotifyProvider, NotifDatabaseHelper |

### 串流管線

```
1. 建立連線
   Peer.connectDVR(host, port, user, pwd)

2. 建立串流
   Peer.createLiveStream() / createRecordedStream(startTime)

3. 串流控制 (PeerStream)
   setActive(quality) → setChannelMask(channels) → start()
   play() / pause() / seek(time) / setSpeed(rate)

4. 解碼 (MediaDispatcher)
   Video: FFMpegVideoDecoder (H.264/H.265/MJPEG)
   Audio: IMA_ADPCMAudioDecoder / LPCMAudioDecoder

5. 渲染
   Video → GLPanel (OpenGL SurfaceView)
   Audio → AudioRender (AudioTrack)

6. 下載備份
   PeerStream.doBackup() → calculateRequiredSpace() → setDownloadLimit()
```

### P2P 連線流程 (TUTK)

```
P2PRobot.tunnelInit()
  → IP2PApi.Initialize(maxConnections)
P2PRobot.tunnelConnect(uid)
  → 驗證 username/password
P2PRobot.tunnelPortMapping(remotePort)
  → 本地 127.0.0.1:localPort tunnel → DVR:remotePort
→ HTTP requests 經由 tunnel 送達設備
```

### 事件監聽介面

```java
// 串流事件
PeerStream.PeerStreamInterface
  ├─ beginFileMoving()
  ├─ finishFileMoving(success)
  └─ CompletedSavingBackupFileWithRecordDate(...)

// 影音到達
VideoArrivedEventListener.onVideoArrived()
AudioArrivedEventListener.onAudioArrived()

// 狀態變化
VideoLossChangedListener.onVideoLossChanged()
VideoMotionChangedListener.onVideoMotionChanged()
ErrorOccurredListener.onErrorOccurred()
BackupProgressChangedListener.onProgressChanged()
CompletedListener.onCompleted()

// P2P 連線
IP2PApi.TunnelStateChangeCallback
  ├─ onTunnelStatusChanged(errCode, sid)
  └─ onTunnelSessionInfoChanged(sessionInfo)
```

### Broadcast Actions (跨模組通訊)

| Action | 用途 |
|--------|------|
| CONNECTED_DVR_ACTION | DVR 連線成功 |
| DISCONNECTED_DVR_ACTION | DVR 斷線 |
| HANDLE_STREAM_QUALITY_CHANGED | 畫質切換 |
| START_PLAYBACK_STREAM | 開始播放 |
| HANDLE_STREAM_PLAY/PAUSE | 播放/暫停 |
| HANDLE_PTZ_ENABLED/DISABLED | PTZ 啟用/停用 |
| HANDLE_VIDEO_LOSS_CHANGED | 視訊遺失 |
| HANDLE_VIDEO_MOTION_CHANGED | 動態偵測 |
| HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED | 下載進度 |
| HANDLE_FINISH_DOING_BACKUP | 下載完成 |

### DVR ContentProvider (dvr.db)

```
Authority: remotedvr.swiftconnection.dvr.DVRProvider

Table: DVR
├─ _ID (PK), INSIDE_ID, NAME
├─ HOST, PORT, USER, PASSWORD
├─ TYPE, CHANNEL, VERSION, UUID

URI Patterns:
├─ content://<auth>/dvr         (全部)
├─ content://<auth>/dvr/#       (by ID)
├─ content://<auth>/dvr/uuid/*  (by UUID)
└─ content://<auth>/max_id      (最大 ID)
```
