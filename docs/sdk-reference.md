# SDK 參考文件

## 使用的 SDK 一覽

| SDK | 用途 | 來源 |
|-----|------|------|
| TUTK IOTC SDK | P2P 雲端連線、設備發現 | com.tutk.IOTC (JNI) |
| PeerSDK | DVR 控制、串流、錄影管理 | remotedvr.swiftconnection.Native (JNI) |
| FFmpeg | 影片解碼 (H.264/H.265/MJPEG) | LibMedia (JNI) |
| Firebase SDK | Auth, FCM, Functions, RTDB, Config | Google Maven |
| Google Play Billing | 訂閱 / 內購 | com.android.billingclient:8.0.0 |
| Google AdMob | 廣告 | play-services-ads:22.6.0 |
| Google Drive API | 雲端備份 | google-api-services-drive:v3 |
| OkHttp3 | HTTP 客戶端 | 4.9.2 |
| Retrofit2 | REST API 呼叫 | 2.9.0 |
| RxJava2 | 響應式程式 | 2.2.21 |
| Glide | 圖片載入 | 5.0.0-rc01 |
| ZBar | QR Code 掃描 | com.yanzhenjie.zbar:camera:1.0.0 |

---

## 1. TUTK IOTC SDK

**Native Libraries:**
- `libIOTCAPIs.so` — IOTC 協議核心
- `libP2PTunnelAPIs.so` — P2P Tunnel
- `libAVAPIs.so` — 音視訊 API
- `libRDTAPIs.so` — 遠端桌面/資料傳輸

**Java Wrapper:** `dvr/src/main/java/com/tutk/IOTC/`

### IOTCAPIs.java — 核心 API

**初始化:**
```java
IOTC_Initialize2(port)        // 初始化 IOTC (指定 port)
IOTC_DeInitialize()           // 反初始化
IOTC_Get_Version()            // 取得版本
```

**設備搜尋:**
```java
IOTC_Lan_Search(searchInfos, maxCount, timeout)  // LAN 搜尋
IOTC_Lan_Search2(searchInfos, maxCount, timeout)  // LAN 搜尋 v2
IOTC_Search_Device_Result(searchInfos, maxCount, timeout, ...)  // 搜尋結果
```

**連線管理:**
```java
IOTC_Connect_ByUID_Parallel(uid, sessionId)  // 透過 UID P2P 連線
IOTC_Connect_ByUID2(uid, sessionId, authKey)  // 帶認證的連線
IOTC_Session_Close(sid)                       // 關閉 session
IOTC_Session_Check(sid, info)                 // 檢查 session 狀態
IOTC_Session_Get_Free_Channel(sid)            // 取得空閒 channel
```

**P2P Tunnel:**
```java
P2PTunnelAPIs:
  P2PTunnelServerInitialize(maxClients)       // Server 端初始化
  P2PTunnelAgentInitialize(maxConnections)     // Agent 端初始化
  P2PTunnelAgentConnect(uid, authData)         // 建立 tunnel
  P2PTunnelAgent_PortMapping(port)             // 本地 port mapping
  P2PTunnelAgentDisconnect(id)                 // 斷開 tunnel
  P2PTunnelAgent_GetSessionInfo(info)          // 取得 session 資訊
```

### 錯誤碼

| Code | 常數 | 說明 |
|------|------|------|
| 0 | CYCLEIOTC_ER_NoERROR | 成功 |
| -1 | CYCLEIOTC_ER_SERVER_NOT_RESPONSE | 伺服器無回應 |
| -2 | CYCLEIOTC_ER_FAIL_RESOLVE_HOSTNAME | DNS 解析失敗 |
| -3 | CYCLEIOTC_ER_ALREADY_INITIALIZED | 重複初始化 |
| -10 | IOTC_ER_NOT_INITIALIZED | 尚未初始化 |
| -12 | IOTC_ER_FAIL_CREATE_THREAD | 建立執行緒失敗 |
| -13 | IOTC_ER_FAIL_CREATE_SOCKET | 建立 socket 失敗 |
| -14 | IOTC_ER_FAIL_SOCKET_OPT | socket option 失敗 |
| -15 | IOTC_ER_FAIL_SOCKET_BIND | socket bind 失敗 |
| -19 | IOTC_ER_UNLICENSE | 未授權 |
| -20 | IOTC_ER_LOGIN_ALREADY_CALLED | 重複登入 |
| -22 | IOTC_ER_EXCEED_MAX_SESSION | 超過最大 session 數 |
| -40 | IOTC_ER_DEVICE_NOT_LISTENING | 設備未監聽 |
| -41 | IOTC_ER_CONNECT_IS_CALLING | 連線中 |
| -42 | IOTC_ER_SESSION_CLOSE_BY_REMOTE | 遠端關閉 session |
| -43 | IOTC_ER_REMOTE_TIMEOUT_DISCONNECT | 遠端超時 |
| -44 | IOTC_ER_DEVICE_NOT_SECURE_MODE | 設備非安全模式 |
| -46 | IOTC_ER_DEVICE_MULTI_LOGIN | 設備多重登入 |
| -47 | IOTC_ER_INVALID_SID | 無效 session ID |
| -90 | IOTC_ER_DEVICE_OFFLINE | 設備離線 |

**Session 連線模式 (st_SInfo.mode):**
- 0 = P2P
- 1 = Relay
- 2 = LAN

**Session 資訊結構 (sP2PTunnelSessionInfo):**
```java
int SID           // Session ID
int Mode          // 連線模式 (P2P/Relay/LAN)
String RemoteIP   // 遠端 IP
int RemotePort    // 遠端 Port
String LocalIP    // 本地 IP
int LocalPort     // 本地 Port
int BufCount      // Buffer count
int Version       // 版本
```

---

## 2. PeerSDK (自定 JNI Wrapper)

**Native Library:** `libpeersdk-jni.so` (~64MB)
**Java Wrapper:** `dvr/.../Native/PeerSDK/`

### Peer — 主設備物件

```java
// 生命週期
startup()                    // 啟動 SDK
cleanup()                    // 清理資源
connectDVR(host, port, user, pwd)  // 連線
connectOnvif()               // ONVIF 連線
Reboot()                     // 重啟設備

// 串流建立
createLiveStream()           // 即時串流
createRecordedStream(start, [end])  // 錄影串流

// 裝置資訊
getChannels()                // 取得頻道列表 → PeerChannel[]
getRelays()                  // 取得繼電器列表 → PeerRelay[]
isRelaySupported()           // 是否支援繼電器
isSupportedPushNotification()  // 是否支援推播
isSupportedVirtualControl()    // 是否支援虛擬控制
```

### PeerStream — 串流控制

```java
// 播放控制
start()                      // 開始串流
play()                       // 播放
pause()                      // 暫停
seek(DateTime time)           // 跳轉到指定時間
setSpeed(double rate)         // 設定播放速度

// 品質與頻道
setActive(quality)            // 設定畫質 (LQ/HQ)
setChannelMask(mask)          // 選擇頻道
getAvailable()                // 可用串流數
getActive()                   // 目前啟用的串流
getCanSeek()                  // 是否可跳轉

// 下載備份
doBackup()                    // 執行備份
calculateRequiredSpace()      // 計算所需空間
setDownloadLimit(limit)       // 設定下載速限
getDownloadRate()             // 取得下載速率
```

### PeerChannel — 頻道管理

```java
PeerVideo getVideo()          // 取得視訊頻道
PeerAudio getAudio()          // 取得音訊頻道
Recording getRecording()      // 取得錄影狀態
```

### PeerPTZ — 雲台控制

```java
// 方向控制 (UP, DOWN, LEFT, RIGHT, etc.)
// Zoom, Focus, Iris 控制
```

### PeerRecordList — 錄影列表

```java
// 取得指定時間範圍內的錄影片段
// 每個片段包含 TimeSpan (start, end)
```

### PeerHDD — 硬碟資訊

```java
// 取得 HDD 狀態、容量、使用量
```

### PeerScheduler — 錄影排程

```java
// 設定/取得錄影排程 (按 DayOfWeek)
```

### 事件系統

```java
// 從 NativeBaseObject 繼承的事件介面
VideoArrivedEventListener     // 視訊幀到達
AudioArrivedEventListener     // 音訊幀到達
VideoLossChangedListener      // 視訊遺失
VideoMotionChangedListener    // 動態偵測
ErrorOccurredListener         // 錯誤發生
BackupProgressChangedListener // 備份進度
CompletedListener             // 完成
```

### 類型定義

```java
DateTime      // 年月日時分秒
TimeSpan      // 時間區間 (start, end)
TimeRange     // 時間範圍
VideoFormat   // NTSC, PAL, 720p, 1080i, 1080p (各種fps)
DayOfWeek     // 星期
```

---

## 3. Media 解碼層

**路徑:** `dvr/.../Native/LibMedia/`

### MediaDispatcher — 解碼協調器

```java
// 設定
setHQ(boolean)                // 切換高/低畫質
setUsingHardwareDecoding(boolean, int[] channels)  // 硬體加速
getUsingHardwareDecoding()    // 查詢硬體加速狀態

// 緩衝
mVideoBuffer[channels][3]     // Triple buffering (每頻道3幀)
mAudioBuffer                  // 8KB 音訊 buffer
getVideoTimeStamp(index)      // 取得影格時間戳

// 事件
VideoDecodeEventListener.onVideoDecode()
AudioDecodeEventListener.onAudioDecode()
```

### FFMpegVideoDecoder

```java
// 支援格式: H.264, H.265, MJPEG
Decode(byte[] input, int format, byte[] output, Size resolution, Rect cropped)
```

### Audio Decoders

```java
AudioDecoder (abstract)
├─ LPCMAudioDecoder          // Linear PCM (未壓縮)
└─ IMA_ADPCMAudioDecoder     // IMA-ADPCM 壓縮
// decode(in, out, channels, bitDepth, sampleRate): boolean
```

---

## 4. P2P 連線層

**路徑:** `dvr/.../p2p/`

### P2PRobot — 連線管理器

```java
tunnelInit()                  // 初始化 P2P stack
tunnelConnect(uid)            // 以 UID 連線設備
tunnelPortMapping(remotePort) // 建立本地 port mapping
tunnelDisconnect()            // 斷開
```

### 協議支援

```java
P2PApi enum:
  TUTK(0)    // TutkP2PApi — com.tutk.IOTC
  O2M(1)     // O2mP2PApi — com.p2p.pppp_api
  ALL(3)     // 兩者皆用
```

### IP2PApi 介面

```java
Initialize(maxConnections)
Connect(uid, authData)
PortMapping(port)
Disconnect(id)
GetSessionInfo(info)

// 回調
TunnelStateChangeCallback:
  onTunnelStatusChanged(errCode, sid)
  onTunnelSessionInfoChanged(sessionInfo)
```

---

## 5. 推播系統

**路徑:** `dvr/.../push/`

### PushRobot — 推播管理器

```java
initialize(PushType)          // PushType: GOOGLE(0), BAIDU(1)
register()                    // 註冊推播
unregister()                  // 取消註冊
getPushType()                 // 取得類型
```

### PushControl — 排程設定 (Retrofit)

```java
setPushScheduling(request)    // 設定哪些事件觸發推播
getPushScheduling(request)    // 取得目前推播設定
// XML 序列化 (Jackson XML)
```

### PushMessage — 推播訊息結構

```
uuid      // DVR 設備 UUID
channel   // 頻道號
timestamp // 時間
watchType // Live / Playback
alert     // 警報文字
host/port // 設備位址
```

---

## 6. 遙控系統

**路徑:** `dvr/.../remote/`

### RemoteIR — IR 遙控

```java
send(IRCommand)               // 發送 IR 指令
// 透過 HTTP: GET http://<host>:<port>/?f=cmd:<code>
```

### RemoteMouse — 滑鼠控制

```java
moveDirectionStart(Direction) // 開始移動
moveDirectionEnd(Direction)   // 停止移動
click(MouseClick)             // 點擊 (LEFT/RIGHT/DOUBLE)
// 透過 HTTP: GET http://<host>:<port>/?f=mouse:<code>
```

---

## 7. OpenGL 渲染

**路徑:** `dvr/.../`

```java
NativeGLRender    // Native OpenGL context
GLPanel           // GLSurfaceView wrapper
GLPanelRender     // Renderer 協調
GLHandle          // GL handle 管理
ZoomState         // 縮放/平移狀態
GLScaleGestureListener  // 手勢處理
```

要求: OpenGL ES 2.0+, 支援 ETC1/ATC/DXT1/PVRTC 材質壓縮
