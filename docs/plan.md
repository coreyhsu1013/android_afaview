# AFAView DVR App — Claude Code 實作計畫

> **用途：** 餵給 Claude Code 執行的完整開發計畫  
> **專案：** AFAView Next（Android，Java 8）  
> **模組：** `:app` / `:dvr` / `:timelineview`  
> **規格書：** `spec.md`（844 行 PRD，九大模組）  
> **參考文件：** `architecture.md`, `sdk-reference.md`, `apis.md`, `project-overview.md`, `customer-requirements-analysis.md`

---

## 執行原則

1. **每個 Task 獨立可交付** — 完成後可編譯、可測試
2. **先讀再改** — 每個 Task 開頭先 `cat` / `grep` 相關檔案確認現有結構
3. **不動 JNI** — `libpeersdk-jni.so`、`libIOTCAPIs.so`、`libMedia` 等 native library 不改，只改 Java 層
4. **不動 Flavor 結構** — 維持 `afa` / `badvr` 雙 flavor，新功能寫在 `main` 共用
5. **向下相容** — `DVRProvider` schema 變更需 migration，不可 drop table
6. **strings.xml 國際化** — 所有新 UI 文字走 `strings.xml`，中文放 `values-zh-rTW/`

---

## Phase 1 — 快速見效（8 Tasks）

> 目標：1～2 週內完成，全部改動量「小」，無外部依賴

---

### Task 1.1 — LIVE 直接進入

**目標：** 開 App 直接看到 LIVE 畫面，不經過中間頁

**涉及檔案：**
- `app/src/main/java/.../Activities/FakeRootActivity.java`
- `app/src/main/java/.../Activities/MainActivity.java`
- `AndroidManifest.xml`

**步驟：**
1. 讀取 `FakeRootActivity.java`，理解目前啟動流程
2. 修改 `FakeRootActivity.onCreate()`：
   - 如果已有已儲存的設備（查 `DVRProvider`），直接 `startActivity(MainActivity)` 並帶 `EXTRA_MODE=LIVE`
   - 如果沒有設備，導向 `AddDvrActivity`
3. 修改 `MainActivity.onCreate()`：
   - 檢查 `EXTRA_MODE`，若為 `LIVE` 則跳過任何選單/歡迎頁，直接進入 LIVE 串流
   - 自動連線上次使用的設備（從 `SharedPreferences` 讀取 `last_dvr_id`）
4. 新增 `SharedPreferences` key：`PREF_LAST_DVR_ID`，在每次成功連線時寫入
5. 在 `strings.xml` 加入相關提示文字（如「正在連線...」）

**驗證：**
- 冷啟動 App → 直接看到 LIVE 畫面（已有設備的情況）
- 無設備時 → 導向新增設備頁

---

### Task 1.2 — 橫放自動全螢幕

**目標：** 手機橫放時自動進入全螢幕（隱藏 StatusBar + NavigationBar），直立恢復

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`

**步驟：**
1. 讀取 `MainActivity.java`，找到現有方向偵測邏輯（`onConfigurationChanged` 或 `OrientationEventListener`）
2. 新增 / 修改方向偵測：
   ```java
   // 在 onCreate 中註冊
   OrientationEventListener orientationListener = new OrientationEventListener(this) {
       @Override
       public void onOrientationChanged(int orientation) {
           if (isLiveMode()) {
               if (orientation >= 60 && orientation <= 120 || orientation >= 240 && orientation <= 300) {
                   enterFullscreen();
               } else if (orientation <= 30 || orientation >= 330) {
                   exitFullscreen();
               }
           }
       }
   };
   orientationListener.enable();
   ```
3. 實作 `enterFullscreen()` / `exitFullscreen()`：
   ```java
   private void enterFullscreen() {
       getWindow().getDecorView().setSystemUiVisibility(
           View.SYSTEM_UI_FLAG_FULLSCREEN |
           View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
           View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
       );
       // 隱藏 App 自己的控制列（如果有）
   }
   ```
4. 確保 `AndroidManifest.xml` 中 `MainActivity` 有 `android:configChanges="orientation|screenSize"`

**驗證：**
- LIVE 模式下橫放手機 → StatusBar + NavBar 消失，畫面佔滿
- 直立 → 恢復標準佈局

---

### Task 1.3 — 倍速播放 UI

**目標：** 回放模式加入 1x/2x/4x/8x 倍速切換按鈕

**涉及檔案：**
- `app/src/main/java/.../Handlers/PlaybackControlHandler.java`（或類似名稱）
- `app/src/main/res/layout/` 相關回放佈局 XML
- `app/src/main/res/values/strings.xml`

**步驟：**
1. 找到回放控制 UI 佈局檔案（`grep -r "playback" app/src/main/res/layout/`）
2. 在控制列加入 `Button` 或 `TextView`：`id="@+id/btn_speed"`，預設文字 `1x`
3. 在對應 Handler / Activity 中：
   ```java
   private double[] SPEED_OPTIONS = {1.0, 2.0, 4.0, 8.0};
   private int currentSpeedIndex = 0;
   
   btnSpeed.setOnClickListener(v -> {
       currentSpeedIndex = (currentSpeedIndex + 1) % SPEED_OPTIONS.length;
       double speed = SPEED_OPTIONS[currentSpeedIndex];
       peerStream.setSpeed(speed);
       btnSpeed.setText(String.format("%.0fx", speed));
   });
   ```
4. 回放結束或切回 LIVE 時重置為 1x

**驗證：**
- 進入回放模式 → 看到「1x」按鈕
- 點擊循環 → 1x → 2x → 4x → 8x → 1x
- 畫面播放速度對應改變

---

### Task 1.4 — 設備狀態指示燈 🟢🟡🔴

**目標：** 在設備列表和 LIVE 畫面顯示設備連線狀態

**涉及檔案：**
- `app/src/main/java/.../Activities/ManageDvrActivity.java`
- `app/src/main/java/.../Activities/MainActivity.java`
- `app/src/main/java/.../Adapters/` 設備列表 Adapter
- `app/src/main/res/drawable/` （新增狀態圓點 drawable）

**步驟：**
1. 新增 `DeviceStatus` enum：
   ```java
   public enum DeviceStatus {
       ONLINE,    // 🟢 P2P 連線成功且串流正常
       UNSTABLE,  // 🟡 連線中但丟幀或延遲 > 2s
       OFFLINE    // 🔴 無法建立連線
   }
   ```
2. 新增三個圓點 drawable：`status_online.xml`（綠）、`status_unstable.xml`（黃）、`status_offline.xml`（紅）：
   ```xml
   <!-- res/drawable/status_online.xml -->
   <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
       <solid android:color="#4CAF50"/>
       <size android:width="12dp" android:height="12dp"/>
   </shape>
   ```
3. 在設備列表 Adapter 的 item layout 中加入 `ImageView id="@+id/iv_status"`
4. 在 `ManageDvrActivity` 中，根據 `TunnelStateChangeCallback` 狀態更新圓點
5. 在 `MainActivity` LIVE 畫面左上角加入小圓點

**驗證：**
- 設備列表每台設備旁顯示狀態圓點
- LIVE 畫面左上角有狀態圓點
- 斷網 → 變紅；恢復 → 變綠

---

### Task 1.5 — 快速回放（LIVE → 回看 10 分鐘）

**目標：** LIVE 畫面加入 ⏪ 按鈕，一鍵跳到 10 分鐘前的回放

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`
- LIVE 佈局 XML
- `app/src/main/res/values/strings.xml`

**步驟：**
1. 在 LIVE 控制列佈局中加入 `ImageButton id="@+id/btn_quick_replay"`，圖示用 `ic_replay_10`（系統內建或自繪 vector）
2. 點擊邏輯：
   ```java
   btnQuickReplay.setOnClickListener(v -> {
       // 計算 10 分鐘前的時間
       Calendar cal = Calendar.getInstance();
       cal.add(Calendar.MINUTE, -10);
       DateTime startTime = new DateTime(
           cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
           cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.HOUR_OF_DAY),
           cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND)
       );
       
       // 停止 LIVE 串流
       if (currentStream != null) currentStream.pause();
       
       // 建立回放串流
       PeerStream recordedStream = peer.createRecordedStream(startTime);
       recordedStream.setChannelMask(currentChannelMask);
       recordedStream.setActive(currentQuality);
       recordedStream.start();
       recordedStream.play();
       
       // 切換 UI 為回放模式
       switchToPlaybackMode();
   });
   ```
3. 回放模式加入「回到 LIVE」按鈕
4. `switchToPlaybackMode()` — 顯示時間軸、倍速按鈕；隱藏 LIVE 專屬控制

**驗證：**
- LIVE 畫面 → 點擊 ⏪ → ≤ 2 秒內開始播放 10 分鐘前的錄影
- 回放畫面有「回到 LIVE」按鈕 → 點擊回到 LIVE

---

### Task 1.6 — 快速下載 ±30 秒

**目標：** 回放模式加入 ⬇️ 按鈕，一鍵下載當前時間 ±30 秒片段

**涉及檔案：**
- 回放佈局 XML
- `app/src/main/java/.../Handlers/PlaybackControlHandler.java`（或對應 Activity）
- `app/src/main/res/values/strings.xml`

**步驟：**
1. 在回放控制列加入 `ImageButton id="@+id/btn_quick_download"`
2. 點擊邏輯：
   ```java
   btnQuickDownload.setOnClickListener(v -> {
       DateTime currentTime = getCurrentPlaybackTime(); // 從 PeerStream 取得
       DateTime startTime = subtractSeconds(currentTime, 30);
       DateTime endTime = addSeconds(currentTime, 30);
       
       // 執行備份
       peerStream.doBackup(); // 需設定 start/end 參數（查閱 PeerStream API）
       
       Toast.makeText(this, R.string.download_started, Toast.LENGTH_SHORT).show();
   });
   ```
3. 監聽 `BackupProgressChangedListener`：
   - 進度更新 → 顯示底部進度條
   - 完成 → Toast「已儲存到手機」
   - 失敗 → Snackbar「下載失敗，點擊重試」
4. 檔案存入 `Environment.getExternalStoragePublicDirectory(DIRECTORY_DCIM)/AFAView/`
5. 用 `MediaScannerConnection.scanFile()` 讓相簿可見

**驗證：**
- 回放中點擊 ⬇️ → Toast「下載中」→ 完成 Toast「已儲存」
- 手機相簿可看到下載的影片

---

### Task 1.7 — 一鍵靜音 + 異常 UX 文字優化

**目標：** 
- (A) 通知靜音開關
- (B) 隱藏技術錯誤碼，改為友善文字

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`（靜音按鈕）
- `app/src/main/java/.../Services/BaseFCMService.java`（靜音判斷）
- 所有顯示錯誤訊息的地方
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-zh-rTW/strings.xml`

**步驟 (A) 靜音：**
1. 新增 `SharedPreferences` key：`PREF_MUTE_NOTIFICATIONS`（boolean）
2. 在 `MainActivity` 右上角加入 🔔/🔕 `ImageButton`：
   ```java
   btnMute.setOnClickListener(v -> {
       boolean muted = !prefs.getBoolean(PREF_MUTE_NOTIFICATIONS, false);
       prefs.edit().putBoolean(PREF_MUTE_NOTIFICATIONS, muted).apply();
       btnMute.setImageResource(muted ? R.drawable.ic_notifications_off : R.drawable.ic_notifications);
   });
   ```
3. 在 `BaseFCMService.onMessageReceived()` 開頭加：
   ```java
   if (prefs.getBoolean(PREF_MUTE_NOTIFICATIONS, false)) return;
   ```

**步驟 (B) 錯誤文字：**
1. `grep -rn "IOTC_ER_\|error\|Error\|錯誤" app/src/main/java/` 找到所有錯誤碼顯示
2. 建立錯誤碼 → 友善文字映射：
   ```java
   public static String getUserFriendlyError(int errorCode) {
       switch (errorCode) {
           case -90: return context.getString(R.string.error_device_offline);
           case -43: return context.getString(R.string.error_connection_timeout);
           case -42: return context.getString(R.string.error_disconnected);
           default: return context.getString(R.string.error_connection_issue);
       }
   }
   ```
3. `strings.xml` 加入：
   ```xml
   <string name="error_device_offline">設備離線，請檢查設備電源與網路</string>
   <string name="error_connection_timeout">連線逾時，正在重試...</string>
   <string name="error_disconnected">連線已中斷，正在重新連線...</string>
   <string name="error_connection_issue">連線異常，請稍後再試</string>
   <string name="error_contact_support">聯繫客服</string>
   ```
4. 在離線畫面加入「聯繫客服」按鈕（開啟撥號器或 LINE）

**驗證：**
- 🔔 按鈕可切換，靜音後不收到推播
- 斷網後畫面顯示友善文字，不顯示 `-90` 等錯誤碼
- 有「聯繫客服」按鈕

---

### Task 1.8 — LIVE 模式清理

**目標：** LIVE 模式下隱藏時間軸、下載按鈕、歷史搜尋入口

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`
- LIVE / 回放共用佈局 XML

**步驟：**
1. 讀取 `MainActivity.java`，找到 LIVE 模式和回放模式的狀態管理
2. 新增模式 enum 或 boolean：`isLiveMode`
3. 根據模式控制元素可見性：
   ```java
   private void updateUIForMode(boolean isLive) {
       timelineView.setVisibility(isLive ? View.GONE : View.VISIBLE);
       btnDownload.setVisibility(isLive ? View.GONE : View.VISIBLE);
       btnTimeSearch.setVisibility(isLive ? View.GONE : View.VISIBLE);
       btnSpeed.setVisibility(isLive ? View.GONE : View.VISIBLE);
       btnQuickReplay.setVisibility(isLive ? View.VISIBLE : View.GONE);
       btnBackToLive.setVisibility(isLive ? View.GONE : View.VISIBLE);
   }
   ```
4. 在 LIVE → 回放、回放 → LIVE 切換時呼叫 `updateUIForMode()`

**驗證：**
- LIVE 模式：無時間軸、無下載、無歷史搜尋
- 切到回放：時間軸出現、下載按鈕出現
- 回到 LIVE：又隱藏

---

## Phase 2 — 核心體驗（8 Tasks）

> 目標：4～6 週，改動量「中～大」

---

### Task 2.1 — 時間軸重構（三層縮放 + 拖即播）

**目標：** 重構 `:timelineview` 為三層 pinch-to-zoom 時間軸，拖動即播放

**涉及檔案：**
- `timelineview/` 模組全部（`TimelineAdapter.java`、`Timeline2Adapter.java`、佈局 XML）
- `app/src/main/java/.../Activities/MyTimeSearchActivity.java`

**步驟：**

#### 2.1.1 — 新建 `MultiLevelTimelineView` 自訂 View
1. 在 `:timelineview` 模組中新建 `MultiLevelTimelineView extends View`
2. 核心資料結構：
   ```java
   public class MultiLevelTimelineView extends View {
       // 層級定義
       enum ZoomLevel { DAY, HOUR, MINUTE }
       private ZoomLevel currentLevel = ZoomLevel.DAY;
       
       // 時間範圍
       private long visibleStartMs;  // 可見區間起始（epoch ms）
       private long visibleEndMs;    // 可見區間結束
       private long cursorMs;        // 當前指標位置
       
       // 錄影片段資料（從 PeerRecordList 取得）
       private List<RecordSegment> segments; // start, end, eventType
       
       // 縮放參數
       private static final long[] ZOOM_RANGES = {
           86400000L,  // L1: 24 小時
           14400000L,  // L2: 4 小時（過渡）
           1800000L    // L3: 30 分鐘
       };
   }
   ```

#### 2.1.2 — 手勢處理
```java
// Pinch-to-zoom
private ScaleGestureDetector scaleDetector;
private GestureDetector panDetector;

@Override
public boolean onTouchEvent(MotionEvent event) {
    scaleDetector.onTouchEvent(event);
    panDetector.onTouchEvent(event);
    
    if (event.getAction() == MotionEvent.ACTION_UP) {
        // 放手 → 觸發播放
        if (onTimeSelectedListener != null) {
            onTimeSelectedListener.onTimeSelected(cursorMs);
        }
    }
    return true;
}
```

#### 2.1.3 — Canvas 繪製
```java
@Override
protected void onDraw(Canvas canvas) {
    drawBackground(canvas);
    drawRecordSegments(canvas);    // 藍/橘/紅色塊
    drawTimeLabels(canvas);        // 時間刻度標籤
    drawCursorLine(canvas);        // 紅色垂直指標線
}

private void drawRecordSegments(Canvas canvas) {
    for (RecordSegment seg : segments) {
        Paint paint = getEventPaint(seg.eventType); // 藍/橘/紅
        float left = timeToX(seg.startMs);
        float right = timeToX(seg.endMs);
        canvas.drawRect(left, segTop, right, segBottom, paint);
    }
}
```

#### 2.1.4 — 整合到回放頁面
1. 替換 `MyTimeSearchActivity` 中舊的 `TimelineRecyclerView` 為 `MultiLevelTimelineView`
2. 設定 `onTimeSelectedListener`：
   ```java
   timelineView.setOnTimeSelectedListener(timeMs -> {
       DateTime dt = epochToDateTime(timeMs);
       peerStream.seek(dt);
   });
   ```
3. 載入資料：
   ```java
   // 從 PeerRecordList 取得當天錄影片段
   List<RecordSegment> segments = loadRecordSegments(selectedDate);
   timelineView.setSegments(segments);
   ```

**驗證：**
- 雙指縮放 → 24H ↔ 秒級平滑過渡
- 單指拖動 → 紅色指標線跟隨
- 放手 → 播放對應時間的錄影
- 錄影區間有色塊，空白區間留白

---

### Task 2.2 — 左右滑切鏡頭

**目標：** LIVE 模式下單指左右滑動切換頻道

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`
- LIVE 佈局 XML

**步驟：**
1. 在 LIVE 畫面的 `GLPanel` 外層包一個 `GestureDetector`
2. 偵測左右 fling：
   ```java
   GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
       @Override
       public boolean onFling(MotionEvent e1, MotionEvent e2, float vX, float vY) {
           if (!isLiveMode) return false;
           float dx = e2.getX() - e1.getX();
           if (Math.abs(dx) > 100 && Math.abs(dx) > Math.abs(e2.getY() - e1.getY())) {
               if (dx > 0) switchToPreviousChannel();
               else switchToNextChannel();
               return true;
           }
           return false;
       }
   });
   ```
3. `switchToNextChannel()` / `switchToPreviousChannel()`：
   ```java
   private void switchToNextChannel() {
       PeerChannel[] channels = peer.getChannels();
       currentChannelIndex = (currentChannelIndex + 1) % channels.length;
       int newMask = 1 << currentChannelIndex;
       peerStream.setChannelMask(newMask);
       // 可選：加入滑入動畫
   }
   ```
4. 滑動動畫（可選）：對 `GLPanel` 做 `TranslateAnimation` 模擬左右滑入

**驗證：**
- LIVE 模式左滑 → 切到下一個鏡頭
- 右滑 → 切到上一個
- 畫面流暢，不中斷

---

### Task 2.3 — 事件顏色區分 + 跳轉

**目標：** 時間軸上用顏色區分事件類型，加上 ⏮/⏭ 跳轉按鈕

**涉及檔案：**
- `timelineview/.../MultiLevelTimelineView.java`（Task 2.1 新建）
- 回放佈局 XML
- `dvr/.../Native/PeerSDK/Peer/RecordList/`

**前置依賴：** Task 2.1（時間軸重構）

**步驟：**
1. 定義 `RecordSegment` 資料類：
   ```java
   public class RecordSegment {
       public long startMs;
       public long endMs;
       public int eventType; // 0=normal, 1=motion, 2=human
   }
   ```
2. 顏色映射（已在 Task 2.1 的 `getEventPaint()` 中）：
   ```java
   private Paint getEventPaint(int eventType) {
       switch (eventType) {
           case 2: return humanPaint;  // #F44336 紅
           case 1: return motionPaint; // #FF9800 橘
           default: return normalPaint; // #2196F3 藍
       }
   }
   ```
3. **⚠️ DVR 韌體依賴：** `PeerRecordList` 目前只回傳 `TimeSpan(start, end)`，沒有 `eventType`。
   - **如果韌體支援：** 從 `PeerRecordList` 解析 `eventType` 欄位
   - **如果韌體不支援（降級方案）：** 全部用藍色，事件跳轉功能暫時使用 `VideoMotionChangedListener` 的歷史記錄
4. 在回放控制列加入 ⏮/⏭ 按鈕：
   ```java
   btnPrevEvent.setOnClickListener(v -> {
       RecordSegment prev = findPreviousEvent(cursorMs, EventType.MOTION | EventType.HUMAN);
       if (prev != null) {
           peerStream.seek(epochToDateTime(prev.startMs));
           timelineView.setCursor(prev.startMs);
       }
   });
   ```
5. 事件篩選下拉選單（全部 / 移動 / 人形）

**驗證：**
- 時間軸上顯示藍/橘/紅色塊（依韌體支援程度）
- ⏮/⏭ 可跳到上一個/下一個事件

---

### Task 2.4 — 通知設定 UI

**目標：** 讓使用者設定通知時段、指定鏡頭

**涉及檔案：**
- 新建 `app/src/main/java/.../Activities/NotificationSettingsActivity.java`
- 新建 `app/src/main/res/layout/activity_notification_settings.xml`
- `dvr/.../push/PushControlService.java`
- `app/src/main/res/values/strings.xml`

**步驟：**
1. 新建 `NotificationSettingsActivity`
2. 佈局：
   - **通知總開關** — Switch
   - **通知時段** — 開始時間 / 結束時間（TimePicker）
   - **鏡頭選擇** — 每個鏡頭一個 CheckBox（從 `peer.getChannels()` 動態生成）
   - **事件類型** — 人形 ✅ / 移動 ✅ / 異常 ✅（三個 CheckBox）
3. 儲存設定：
   - 本地：`SharedPreferences`
   - 遠端：呼叫 `PushControlService.setPushScheduling(request)` 同步到 DVR
4. 在 `SettingsActivity` 加入入口
5. 在 `BaseFCMService.onMessageReceived()` 中：
   ```java
   // 檢查是否在通知時段
   if (!isWithinNotificationWindow()) return;
   // 檢查頻道是否被選中
   if (!isChannelEnabled(pushMessage.channel)) return;
   ```

**驗證：**
- 設定頁面可設定時段和鏡頭
- 設定後只在指定時段、指定鏡頭收到通知

---

### Task 2.5 — 剪輯下載（拖拉選取）

**目標：** 回放中可拖拉選取時間區間下載

**前置依賴：** Task 2.1（時間軸重構）

**涉及檔案：**
- `timelineview/.../MultiLevelTimelineView.java`
- 回放佈局 XML
- 回放 Activity

**步驟：**
1. 在 `MultiLevelTimelineView` 中新增「剪輯模式」：
   ```java
   private boolean isClipMode = false;
   private long clipStartMs;
   private long clipEndMs;
   
   public void enterClipMode(long centerMs) {
       isClipMode = true;
       clipStartMs = centerMs - 30000; // 預設 ±30 秒
       clipEndMs = centerMs + 30000;
       // 自動縮放到 L3（秒級）
       zoomToLevel(ZoomLevel.MINUTE);
       invalidate();
   }
   ```
2. 繪製剪輯手柄：
   ```java
   private void drawClipHandles(Canvas canvas) {
       if (!isClipMode) return;
       float leftX = timeToX(clipStartMs);
       float rightX = timeToX(clipEndMs);
       // 繪製半透明覆蓋（選取區間外）
       // 繪製左右拖拉手柄
       // 繪製時間標籤
   }
   ```
3. 手柄拖拉手勢處理
4. 回放控制列加入 ✂️ 按鈕 → 進入剪輯模式
5. 剪輯模式底部顯示「下載」按鈕 → `peerStream.doBackup(clipStart, clipEnd)`
6. 最大長度限制 30 分鐘

**驗證：**
- 點 ✂️ → 時間軸放大到秒級，出現左右拖拉手柄
- 拖拉調整區間 → 點下載 → 開始備份
- 超過 30 分鐘提示

---

### Task 2.6 — 鐵捲門控制頁面

**目標：** 新增鐵捲門控制 UI（大按鈕 + 狀態顯示）

**涉及檔案：**
- 新建 `app/src/main/java/.../Activities/GateControlActivity.java`
- 新建 `app/src/main/res/layout/activity_gate_control.xml`
- `dvr/.../Native/PeerSDK/Peer/IO/PeerRelay.java`
- `dvr/.../Native/PeerSDK/Peer/IO/PeerSensor.java`

**步驟：**
1. 在 `Peer.isRelaySupported()` 回傳 true 時，在主頁面加入「鐵捲門」入口按鈕
2. `activity_gate_control.xml` 佈局：
   - 上方：門口鏡頭 LIVE 畫面（小 `GLPanel`）
   - 中間：狀態文字（已開啟 / 已關閉 / 開啟中 / 關閉中）
   - 下方：兩個大圓形按鈕（⬆️ 開門 / ⬇️ 關門）
3. 按鈕邏輯 — 長按 1 秒觸發：
   ```java
   btnOpen.setOnLongClickListener(v -> {
       vibrator.vibrate(50);
       PeerRelay relay = peer.getRelays()[0]; // 取第一個繼電器
       relay.activate(); // 觸發開門
       updateGateStatus("開啟中...");
       return true;
   });
   ```
4. 狀態輪詢：每 2 秒讀取 `PeerSensor` 更新狀態
5. 按鈕加入環形進度條動畫（長按回饋）

**驗證：**
- 支援繼電器的設備 → 看到鐵捲門入口
- 長按開門按鈕 → 震動 + 環形進度 → 門開始動作
- 狀態文字即時更新

---

### Task 2.7 — 自動畫質調整

**目標：** 根據網速自動切換 HQ/LQ，不詢問使用者

**涉及檔案：**
- `app/src/main/java/.../Activities/MainActivity.java`
- `app/src/main/java/.../Activities/SettingsActivity.java`

**步驟：**
1. 新建 `AutoQualityManager`：
   ```java
   public class AutoQualityManager {
       private static final long CHECK_INTERVAL_MS = 5000;
       private static final double LQ_THRESHOLD_KBPS = 500;
       private static final double HQ_THRESHOLD_KBPS = 1500;
       private int lowCount = 0, highCount = 0;
       
       private Handler handler = new Handler(Looper.getMainLooper());
       private PeerStream stream;
       
       public void start(PeerStream stream) {
           this.stream = stream;
           handler.postDelayed(checkRunnable, CHECK_INTERVAL_MS);
       }
       
       private Runnable checkRunnable = new Runnable() {
           @Override
           public void run() {
               double rateKbps = stream.getDownloadRate() / 1024.0;
               if (rateKbps < LQ_THRESHOLD_KBPS) {
                   lowCount++; highCount = 0;
                   if (lowCount >= 3) { stream.setActive(LQ); lowCount = 0; }
               } else if (rateKbps > HQ_THRESHOLD_KBPS) {
                   highCount++; lowCount = 0;
                   if (highCount >= 5) { stream.setActive(HQ); highCount = 0; }
               } else {
                   lowCount = 0; highCount = 0;
               }
               handler.postDelayed(this, CHECK_INTERVAL_MS);
           }
       };
   }
   ```
2. 在 `MainActivity` 建立串流後啟動 `AutoQualityManager`
3. 在 `SettingsActivity` 加入「畫質模式」選項：
   - 自動（預設）
   - 永遠高畫質
   - 永遠省流量
4. 設定存入 `SharedPreferences`，`AutoQualityManager` 根據設定決定是否運作

**驗證：**
- 預設模式下網速變慢 → 自動降畫質（無提示）
- 網速恢復 → 自動升畫質
- 設定中可鎖定畫質

---

### Task 2.8 — 術語替換（strings.xml 全面審查）

**目標：** 消除所有工程術語，替換為使用者友善用語

**涉及檔案：**
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-zh-rTW/strings.xml`
- 可能涉及 Java 檔中的硬編碼字串

**步驟：**
1. `grep -rn "Channel\|NVR\|DVR\|IP\|P2P\|Relay\|LAN\|HQ\|LQ\|Stream\|Backup\|UUID\|Session\|Codec\|Resolution" app/src/main/res/values/strings.xml` — 列出所有需替換項
2. `grep -rn "\".*Channel\|\".*NVR\|\".*DVR\|\".*IP " app/src/main/java/` — 找硬編碼字串
3. 按照替換對照表修改：
   - Channel / CH → 鏡頭
   - NVR / DVR → 主機
   - IP Address → 移除或隱藏
   - HQ / LQ → 高畫質 / 省流量
   - Backup → 下載
   - Stream → 畫面
4. 硬編碼字串抽到 `strings.xml`
5. 確保 `values-zh-rTW/strings.xml` 同步更新

**驗證：**
- 整個 App 中不出現 Channel、NVR、DVR、IP、P2P 等技術用語
- 所有 UI 文字來自 `strings.xml`

---

## Phase 3 — 大工程（4 Tasks）

> 目標：6～10 週，涉及架構改動

---

### Task 3.1 — 全面 UI 重設計（長輩友善）

**目標：** 大字體、高對比、大按鈕、圖示 + 文字

**涉及檔案：**
- `app/src/main/res/values/styles.xml` / `themes.xml`
- 所有佈局 XML
- 可能新增 `values/dimens.xml`

**步驟：**
1. 新增 `dimens.xml` 統一尺寸：
   ```xml
   <dimen name="text_body">16sp</dimen>
   <dimen name="text_subtitle">14sp</dimen>
   <dimen name="text_title">20sp</dimen>
   <dimen name="touch_target_min">48dp</dimen>
   <dimen name="icon_size">24dp</dimen>
   <dimen name="button_height">48dp</dimen>
   ```
2. 修改 `AppTheme`：
   ```xml
   <style name="AppTheme" parent="Theme.MaterialComponents.Light">
       <item name="android:textSize">@dimen/text_body</item>
       <item name="android:minHeight">@dimen/touch_target_min</item>
   </style>
   ```
3. 逐一檢查每個佈局 XML：
   - 所有 `Button` 高度 ≥ 48dp
   - 所有 `ImageButton` 加上 `contentDescription` 和 `android:text`（圖示 + 文字）
   - 文字對比度 ≥ 4.5:1（深色文字 on 淺色背景）
4. 圖示改用 Material Design Icons + 底下文字標籤
5. 底部導航列文字加大

**驗證：**
- 最小字體 ≥ 14sp
- 所有按鈕有圖示 + 文字
- 老花眼使用者可清楚辨識

---

### Task 3.2 — 多場域管理（資料模型重構）

**目標：** 支援「場域」概念，設備歸屬於場域

**涉及檔案：**
- `dvr/.../DVRProvider.java`（ContentProvider）
- `dvr/.../DVRApplication.java`
- `app/src/main/java/.../Activities/ManageDvrActivity.java`
- 新建 `SiteManager.java`
- `app/src/main/java/.../SQLite/DBHelper.java`

**步驟：**

#### 3.2.1 — Schema Migration
1. 在 `DBHelper.java` 中 `onUpgrade()`：
   ```java
   if (oldVersion < NEW_VERSION) {
       // 新建 Site 表
       db.execSQL("CREATE TABLE IF NOT EXISTS sites (" +
           "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
           "name TEXT NOT NULL," +
           "last_accessed INTEGER DEFAULT 0" +
       ")");
       
       // DVR 表加入 site_id 欄位
       db.execSQL("ALTER TABLE DVR ADD COLUMN site_id INTEGER DEFAULT NULL");
       
       // 建立預設場域，把所有現有設備放進去
       db.execSQL("INSERT INTO sites (name) VALUES ('預設場域')");
       db.execSQL("UPDATE DVR SET site_id = 1");
   }
   ```
2. `DVRProvider` 新增 URI patterns：
   ```
   content://<auth>/sites          (全部場域)
   content://<auth>/sites/#        (by ID)
   content://<auth>/sites/#/dvrs   (場域內的設備)
   ```

#### 3.2.2 — SiteManager
```java
public class SiteManager {
    public List<Site> getAllSites() { ... }
    public Site createSite(String name) { ... }
    public void renameSite(int siteId, String name) { ... }
    public void assignDvrToSite(int dvrId, int siteId) { ... }
    public void setLastAccessed(int siteId) { ... }
}
```

#### 3.2.3 — UI 改造
1. `ManageDvrActivity` 改為兩層：場域列表 → 設備列表
2. 場域卡片顯示：場域名 + 狀態指示燈 + 鏡頭數
3. 長按場域可重新命名
4. 新增「新建場域」按鈕
5. 啟動時自動進入上次瀏覽的場域（`last_accessed`）

**驗證：**
- 設備列表改為場域 → 設備兩層結構
- 可新建場域、重新命名
- 向下相容：升級後現有設備歸入「預設場域」

---

### Task 3.3 — LINE 推播串接

**目標：** 支援 LINE 作為推播通道

**涉及檔案：**
- 新建 `app/src/main/java/.../Services/LineNotifyService.java`
- `app/src/main/java/.../Activities/NotificationSettingsActivity.java`（Task 2.4）
- `app/src/main/java/.../Services/BaseFCMService.java`

**步驟：**
1. 新建 `LineNotifyService`：
   ```java
   public class LineNotifyService {
       private static final String LINE_NOTIFY_API = "https://notify-api.line.me/api/notify";
       
       public void sendNotification(String token, String message) {
           OkHttpClient client = new OkHttpClient();
           RequestBody body = new FormBody.Builder()
               .add("message", message)
               .build();
           Request request = new Request.Builder()
               .url(LINE_NOTIFY_API)
               .addHeader("Authorization", "Bearer " + token)
               .post(body)
               .build();
           client.newCall(request).enqueue(/* callback */);
       }
   }
   ```
2. 在通知設定頁加入「LINE 通知」開關 + Token 綁定欄位
3. 在 `BaseFCMService.onMessageReceived()` 收到推播時，若 LINE 已綁定，同時發 LINE 通知：
   ```java
   if (isLineEnabled && lineToken != null) {
       String message = formatLineMessage(pushMessage); // "[場域] [鏡頭] 偵測到人形 14:32"
       lineNotifyService.sendNotification(lineToken, message);
   }
   ```
4. LINE Token 存 `SharedPreferences`（加密）

**⚠️ 注意：** LINE Notify 可能已停止新申請，備案改用 LINE Messaging API（需 LINE Official Account）。

**驗證：**
- 綁定 LINE Token 後收到事件 → LINE 同時收到通知
- 未綁定 → 只有 App Push

---

### Task 3.4 — Scrub Preview（小螢幕預覽）

**目標：** 拖動時間軸時顯示該時間點的畫面縮圖

**前置依賴：** Task 2.1（時間軸）+ ⚠️ DVR thumbnail API

**涉及檔案：**
- `timelineview/.../MultiLevelTimelineView.java`
- 新建 `ThumbnailProvider.java`

**步驟：**
1. **確認 DVR 支援**：嘗試在 `PeerSDK` 中找到快速取幀 API
   - 方案 A：DVR 有 thumbnail API → 直接取
   - 方案 B：DVR 無 thumbnail → 用 `createRecordedStream()` + `FFMpegVideoDecoder` 解碼一幀 I-frame → 縮放為 160×90 縮圖
   - 方案 C（降級）：僅顯示時間標籤，不顯示縮圖
2. 新建 `ThumbnailProvider`：
   ```java
   public class ThumbnailProvider {
       public void requestThumbnail(long timeMs, Callback<Bitmap> callback) {
           // 方案 B 實作
           executor.submit(() -> {
               PeerStream tempStream = peer.createRecordedStream(epochToDateTime(timeMs));
               // 等待第一個 I-frame
               // FFMpegVideoDecoder.Decode()
               // 縮放為 160×90
               // callback.onResult(bitmap)
               tempStream.pause();
           });
       }
   }
   ```
3. 在 `MultiLevelTimelineView` 中：
   - 拖動時顯示浮動 `ImageView`（160×90dp）在時間軸上方
   - 節流：每 500ms 或每移動 2 秒時間跨度才請求一次
   - 僅在單鏡頭 + L3 縮放級別時啟用
4. 放手 → 預覽消失，開始正常播放

**驗證：**
- 單鏡頭 + 秒級縮放 → 拖動時出現小預覽視窗
- 多鏡頭或 24H 視圖 → 不出現
- 放手 → 消失，播放開始

---

## Phase 4 — 後期評估（3 Tasks）

> 目標：需全新架構或後端，視資源決定

---

### Task 4.1 — AI 語音搜尋

**步驟概要：**
1. 整合 Android `SpeechRecognizer` API
2. 語音轉文字 → 關鍵字提取（正則 + 簡單 NLP）
3. 關鍵字映射到事件搜尋（「有人」→ human event, 「幾點」→ seek time）
4. UI：回放頁面加入 🎤 按鈕
5. 語音指令表：有人進門 / 有動靜 / 今天下午三點 / 標記這段 / 下載這段

---

### Task 4.2 — 子帳號/權限系統

**步驟概要：**
1. Firebase Auth 擴充：主帳號 / 子帳號角色
2. Cloud Functions 後端：
   - `createSubAccount(email, permissions)`
   - `updatePermissions(subAccountId, siteIds, channelIds)`
   - `getPermissions(userId)`
3. App 端：
   - 設定頁 → 子帳號管理（邀請、權限設定）
   - 登入後根據角色過濾可見場域/鏡頭
4. Firestore 資料結構：
   ```
   users/{uid}/role: "owner" | "sub"
   users/{uid}/permissions: { siteIds: [...], channelIds: [...] }
   ```

---

### Task 4.3 — Email 推播

**步驟概要：**
1. Firebase Cloud Function：`sendEmailNotification(to, subject, body)`
2. 使用 SendGrid 或 Nodemailer
3. 通知設定頁加入 Email 欄位
4. `BaseFCMService` 收到事件時觸發 Cloud Function

---

## 執行順序總表

```
Phase 1 (Week 1-2):
  Task 1.1 → 1.2 → 1.3 → 1.4 → 1.5 → 1.6 → 1.7 → 1.8
  (可平行，無互相依賴)

Phase 2 (Week 3-8):
  Task 2.1 (時間軸重構，最優先)
    → Task 2.3 (事件顏色，依賴 2.1)
    → Task 2.5 (剪輯下載，依賴 2.1)
  Task 2.2 (滑動切鏡頭，獨立)
  Task 2.4 (通知設定，獨立)
  Task 2.6 (鐵捲門，獨立)
  Task 2.7 (自動畫質，獨立)
  Task 2.8 (術語替換，獨立，可最後做)

Phase 3 (Week 9-16):
  Task 3.1 (UI 重設計)
  Task 3.2 (多場域管理)
  Task 3.3 (LINE 推播)
  Task 3.4 (Scrub Preview，依賴 DVR 支援)

Phase 4 (TBD):
  Task 4.1 (AI 語音)
  Task 4.2 (子帳號)
  Task 4.3 (Email 推播)
```

---

## Claude Code 使用指引

每個 Task 開始前，Claude Code 應：
1. `cat` 相關檔案確認現有結構
2. `grep` 找到修改點
3. 說明改動計畫
4. 執行修改
5. `./gradlew assembleAfa` 確認編譯通過
6. 列出測試清單

每個 Task 完成後：
- `git add -A && git commit -m "Task X.X — <描述>"`
- 在 commit message 中列出修改的檔案清單
