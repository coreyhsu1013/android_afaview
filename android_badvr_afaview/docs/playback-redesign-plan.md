# 回放畫面重新設計 — 設計文件

| 欄位 | 內容 |
|---|---|
| 建立日期 | 2026-04-07 |
| 狀態 | §1–§7 全部實作完成（2026-04-07），剩 Q8 + e2e device 驗證 |
| Flavor | 主要針對 `afa`，`badvr` 不變 |
| 影響檔案（預估） | `MainActivity.java`, `PlaybackControlHandler.java`, `view_playback.xml`, 新增 `CalendarOverlayView.java` + layout, 刪除 `view_playback_selector.xml` |

> 本文件是 **設計溝通底稿**，不是實作 spec。預期會多次迭代修訂。
> 每段都用「現況 / 問題 / 設計 / 待決」四段式描述，方便逐項討論。

---

## 0. 名詞 / 縮寫

| 詞 | 意義 |
|---|---|
| LIVE 模式 | 觀看即時串流 |
| 回放模式 | 觀看 DVR 上的歷史錄影 |
| Span / TimeSpan | DVR 回傳的「某段有錄影的時間區間」資料結構，存於 `mTimelineAdapter.mCurrentSpan[]` |
| Pointer | 時間軸上的紅色指標（`pointer2`），代表目前播放位置 |
| Zoom level | 時間軸縮放層級，目前 4 級 |
| Selector | AFA 目前點回放後跳出的中間頁 `view_playback_selector.xml` |
| Overlay | 浮在主畫面上的半透明蓋板（背景內容仍可見、繼續播放） |

---

## 1. 動機與問題

### 1.1 現況

點 LIVE 畫面下方功能格的「回放」(case 6) 後，依 flavor 不同：

- **afa**：呼叫 `MainActivity.showPlaybackSelector()`（line 2030），inflate
  `view_playback_selector` 蓋在主畫面上，使用者要先在這個 overlay 選日期才能
  進到真正的回放畫面。
- **badvr**：直接呼叫 `showPlaybackFunction(true, false)`（line 2051）進回放畫面。

進到回放畫面後本身已經有：
- 日期顯示 (`start_date_tv`)
- 24 小時時間軸 + 錄影段 grid（`timeline_rv` + `rebuildRecordingGrid`）
- 拖曳指標 `pointer2`
- ⏮ ⏭ 跳段按鈕

### 1.2 問題

1. AFA 多了一層 selector 中間頁，但它能做的事（選日期）回放畫面也能做，是
   「子集功能」，純粹增加點擊與認知負擔。
2. 回放畫面缺少：
   - 前一天 / 後一天快捷
   - 月曆式日期挑選器（目前要先去 selector 才有日曆）
   - 哪些日子有錄影的標示
3. 時間軸 zoom 只有 4 級（24/12/6/1H），缺少中間檔位（2H）和更精細的 0.5H
4. 進回放畫面時預設可能停在「今天當下時間」，但今天當下不一定有錄影，使用者
   一進去就看到空畫面。

### 1.3 來自使用者的核心訴求

> 「應該直接跳到回放畫面，然後下面直接選時間，不需要中間選時間哪個頁面」
>
> 「直接跳到最後一天」
>
> 「然後要有日曆選擇回放日期跟時間」
>
> 「然後要有能顯示資料的日期 / 下方還是當天的時間資料」
>
> 「不然使用者不知道哪天有資料」
>
> 「錄影日期要有標示」
>
> 「要有一個是換日期按鈕，前一天後一天」
>
> 「然後時間刻度24h/12h/6h/2h/1h/0.5h」

---

## 2. 目標頁面與流程

### 2.1 整體 navigation

```
LIVE 畫面
   │  點功能格「回放」(case 6)
   ▼
回放畫面（無中間頁）
   │
   ├─ 自動行為
   │   ├─ 找「最近一天有錄影」(預設往回試 N=7 天)
   │   ├─ goToTheDateForPlaying(該日)
   │   └─ seek 到 spans[last] 的開始時間
   │
   ├─ 使用者操作
   │   ├─ [◀] 按鈕  → 日期 -1 天 → 載 spans → seek 該日 spans[last]
   │   ├─ [▶] 按鈕  → 日期 +1 天 → 同上
   │   ├─ 點中間日期文字 → 開日曆 overlay
   │   ├─ 拖時間軸 pointer → seek
   │   ├─ ⏮ ⏭ → 上一段 / 下一段
   │   ├─ 速度 1x/2x/4x/8x
   │   ├─ zoom −/+  → 6 級切換
   │   ├─ 下載按一下 → ±30s 快速下載
   │   ├─ 下載長按   → 開剪輯下載 dialog
   │   └─ 結束       → 回 LIVE
   │
   └─ 日曆 overlay
       ├─ 蓋在影像區之上，下方時間軸不換
       ├─ 月份切換 [<] [>]
       ├─ 點有錄影日 → 確定 → 主畫面換成該日
       ├─ 點無錄影日 → toast「該日無錄影」, overlay 不關
       └─ 取消 → 關 overlay，主畫面不變
```

### 2.2 回放畫面 UI 草圖

```
┌────────────────────────────────────────────────┐
│  ┌──────────────────────────────────────────┐  │
│  │                                          │  │
│  │            GLPanel (回放影像)             │  │
│  │                                          │  │
│  └──────────────────────────────────────────┘  │
│                                                │
│   [◀]      2026/04/07      [▶]                 │   ← 新日期列
│              ▲                                  │
│              點此開日曆                          │
│                                                │
│  時間軸：                                       │
│  00──03──06──09──12──15──18──21──24            │
│  ░░░░██░░░░██████░░░░░░░██████░░░░░░░         │
│              ▼ pointer2                        │
│  09:30:00                                      │
│                                                │
│  [⏮][▶/⏸][1x|2x|4x|8x][⏭]                      │
│  [zoom-]  24H/12H/6H/2H/1H/30M  [zoom+]        │
│  [下載 ±30s] [長按=剪輯] [結束]                  │
└────────────────────────────────────────────────┘
```

### 2.3 日曆 overlay 草圖

```
┌────────────────────────────────────────────────┐
│  ┌──────────────────────────────────────────┐  │
│  │  ╔══════════════════════════════════╗   │  │
│  │  ║   2026 年 04 月    [<]      [>]   ║   │  │  ← 月份列
│  │  ╠══════════════════════════════════╣   │  │
│  │  ║   日   一   二   三   四   五   六  ║   │  │  ← 星期列
│  │  ╠══════════════════════════════════╣   │  │
│  │  ║              1    2    3    4    ║   │  │
│  │  ║   5    6    7●   8    9●  10   11 ║   │  │  ← ● = 有錄影
│  │  ║  12   13   14●  15●  16●  17   18 ║   │  │
│  │  ║  19   20   21   22   23   24   25 ║   │  │
│  │  ║  26   27   28   29   30           ║   │  │
│  │  ╠══════════════════════════════════╣   │  │
│  │  ║         [取消]      [確定]         ║   │  │
│  │  ╚══════════════════════════════════╝   │  │
│  └──────────────────────────────────────────┘  │
│                                                │
│  ── 下方時間軸保持不動，仍顯示原本播放的那一日 ──  │
│  時間軸：00──...──24                            │
└────────────────────────────────────────────────┘
```

---

## 3. 功能規格逐項

### 3.1 砍 Selector 中間頁

**現況**
- `MainActivity.java`
  - line 2030: AFA case 呼叫 `showPlaybackSelector()`
  - line 1582: `mPlaybackSelectorView.setVisibility(View.INVISIBLE)`
  - line 2386: `private View mPlaybackSelectorView;`
  - line 2388: `private void showPlaybackSelector()`
  - line 2397: inflate `view_playback_selector`
  - line 2401: 內含 `DayTimelineView` 子元件
- 檔案
  - `app/src/afa/res/layout/view_playback_selector.xml`
  - `app/src/main/java/com/icatchinc/dvr/widget/DayTimelineView.java`

**設計**
1. AFA case 改成跟 BADVR 一致：直接 `showPlaybackFunction(true, false)`
2. 移除以下：
   - `showPlaybackSelector()` 整個 method
   - `mPlaybackSelectorView` field
   - 所有 `mPlaybackSelectorView.setVisibility(...)` 殘留
   - `view_playback_selector.xml`
   - 相關 strings (`@string/sel_xxx`) 與 drawable（如有）
3. `DayTimelineView` 是否能刪：grep 確認除了 selector 之外無引用，再刪
4. 不影響 BADVR 路徑

**待決 / 待調查**
- (a) Selector 是否還有「非功能格按鈕」的進入點？例如：
  - 語音指令 PLAYBACK 是否會走 selector？目前看 `executeCommand` PLAYBACK case
    沒有，是直接 `setBottomType(BottomType_Playback)` + `PEER_PLAYING_INIT`，
    應該不受影響，但要再 grep 確認
  - 推播點開後的 deeplink
  - 從通知歷史頁進入

### 3.2 「直接進回放 + 自動 seek 最近錄影」

**現況**
- `showPlaybackFunction(true, false)` 之後，預設使用今天日期 + 當下時間
- 如果今天當下沒有錄影，pointer 落在空白區，使用者看到黑畫面

**設計**
1. 進入回放畫面後，不立刻信任「今天當下」
2. 從今天開始倒數試 N=7 天，第一個 spans 非空的日子作為預設日
3. 設 `mCurrentYear/Month/Day` 為該日
4. 呼叫 `goToTheDateForPlaying(cal)` 載入 spans
5. seek 到 `spans[spans.length - 1]` 的起始時間
6. 若 7 天內全空 → toast「最近無錄影」+ 預設停在今天

**已解決 / 待決**
- (c) 沒有「最近錄影日」API。但 §5 (e) 給了 `getRecordedDaysOfMonth`，所以 fallback
  改成：呼叫當月 → 取陣列最大值；空 → 上個月。最壞 12 次呼叫，但每次只 1 個 native call。
- N=7 改成 N=12（月）。
- 若使用者一進回放就要操作其他功能，自動 seek 是否會干擾？
  - 解法：自動 seek 用 `postDelayed(...)` 排到下一個 idle，且檢查使用者
    在這 200ms 內有沒有手動操作日期 / 拖 pointer。

### 3.3 日期列 `[◀] 日期 [▶]`

**現況**
- `view_playback.xml` 只有一個 `start_date_tv` TextView（line 84），純顯示

**設計**
1. 新 layout 結構：
   ```xml
   <LinearLayout horizontal>
     <ImageButton id=prev_day_ib  src=@drawable/ic_chevron_left />
     <TextView    id=date_label_tv clickable=true                />
     <ImageButton id=next_day_ib  src=@drawable/ic_chevron_right />
   </LinearLayout>
   ```
2. `[◀]` 點擊：
   - 日期 -1 天
   - `goToTheDateForPlaying(cal)`
   - 載入後 seek 到 `spans[last]`（與「進回放自動 seek」邏輯共用 helper）
3. `[▶]` 點擊：
   - 不可超過今天（今天 = 系統當下日期）；若已是今天則 disable / 灰掉
   - 否則 +1 天，邏輯同上
4. 中間 `date_label_tv` 點擊：開日曆 overlay
5. 字體大小要配合 senior mode（`BaseNotificationActivity.attachBaseContext()`
   的 1.3x fontScale 已自動處理）

**待決**
- 跨月、跨年是否要彈個 toast 提示？（例：4/1 按 ◀ → 3/31）
- ◀▶ 連按是否要做 throttle，避免狂刷請求？建議 200ms debounce。

### 3.4 日曆 Overlay

**設計概要**
- 自畫的 `CalendarOverlayView`（FrameLayout 子類），用 7 欄 GridLayout 構成
- 不做 ViewPager swipe 切月，只用 [<] [>] 按鈕，簡單可靠
- 蓋在影像區之上，**不蓋下方時間軸與控制列**

**View 結構**
```
CalendarOverlayView (FrameLayout, fullscreen overlay)
└── 中央卡片 (CardView)
    ├── 月份列 (LinearLayout horizontal)
    │   ├── prev_month_ib  ◀
    │   ├── month_label_tv  "2026 年 04 月"
    │   └── next_month_ib  ▶
    ├── 星期列 (LinearLayout, 日一二三四五六)
    ├── 日期 grid (GridLayout, 7 columns × 6 rows)
    │   └── 每格：FrameLayout
    │       ├── day_number_tv  "15"
    │       ├── recording_dot  ●  (visibility 隨資料變)
    │       └── loading_spinner  (查詢中顯示)
    └── 按鈕列
        ├── cancel_btn
        └── confirm_btn
```

**互動**
| 操作 | 行為 |
|---|---|
| 點月份 [<] | currentMonth -1，重繪 grid，查該月錄影分布 |
| 點月份 [>] | currentMonth +1，同上；不可超過本月 |
| 點某日（有錄影） | 選中態：高亮、●→實心；多選只能 1 天 |
| 點某日（無錄影） | toast「該日無錄影」，**不選中**，overlay 不關 |
| 點未來日期 | disable，不可點 |
| 點 [取消] | 關 overlay，回放畫面狀態完全不變 |
| 點 [確定]（已選日） | 關 overlay，主畫面 `goToTheDateForPlaying(選中日)` + seek 到該日 spans[last] |
| 點 [確定]（未選日） | 等同取消 |
| 開 overlay 時 | 預設定位到「目前播放日所在的月份」，並 highlight 該日 |
| 點 overlay 卡片外灰底 | 等同取消 |

**錄影日標記策略**

**好消息**（§5 (e) 調查確認）：SDK 已提供 `PeerRecordList.getRecordedDaysOfMonth(year, month)`，
1 個 native call 拿整月。原本「並發 30 個 query」的計畫整個簡化成單次呼叫。

1. 開 overlay / 切月時，背景 thread 呼叫 `getRecordedDaysOfMonth`
2. 整月載入期間：grid 顯示日期 + 中央 spinner
3. 回來後：陣列裡的日期 → 顯示 ●，其他日清掉 spinner 不顯示 ●
4. 結果寫入 cache：
   - SharedPrefs key：`recording_days_{dvrId}_{year}_{month}`
   - Value：bitmask 31 位（bit i = 該月第 (i+1) 日是否有錄影）
   - 加 timestamp `recording_days_{...}_ts` 紀錄查詢時間
5. Cache 有效性：
   - 同月再開 overlay → 直接讀 cache，瞬間顯示
   - 跨日（過了午夜）→ 視為過期，重查
   - 使用者下拉刷新（待決定要不要做）→ 強制重查
6. Cancel 機制：
   - 月份切換時，舊請求要 cancel（避免結果晚到污染新月份的 UI）
   - 用 `AtomicInteger requestGen`，每次切月 ++，回調時比對 gen 不一致就丟掉

**Cache schema 範例**
```
key: recording_days_12345_2026_04
val: 0b00000010101110001110000010101000  (bit0=4/1, bit30=4/31)
key: recording_days_12345_2026_04_ts
val: 1712534400000  (epoch ms)
```

**資料載入時序**
```
使用者開 overlay / 切月
   │
   ▼
讀 cache?
   ├─ 有且未過期 → 直接 paint dots
   └─ 無或過期
        ├─ paint 全部 spinner
        ├─ 排隊 30 個 query (並發 4)
        ├─ 結果陸續回來 → paint dot/clear
        └─ 全部完成 → 寫 cache
```

**已解決**：(e)(f) 都查到了，見 §5。整月載入是單一 native call，效能不是問題。
仍要保留 cache 因為呼叫 native 不是免費的，而且使用者來回切月會重複呼叫。

### 3.5 時間刻度 6 級

**現況**
- `PlaybackControlHandler.java:53`
  ```java
  public static final int[] ZOOM_HOURS = {24, 12, 6, 1};
  public int mZoomIndex = 0;
  ```
- `applyZoom()` 用 `ZOOM_HOURS[mZoomIndex]` 算 visibleHours
- `rebuildRecordingGrid(int visibleHours)` 以「每小時一個 row、每分鐘一個 cell」
  的固定結構建格

**設計**
1. 改成以分鐘為單位
   ```java
   public static final int[] ZOOM_MINUTES = {1440, 720, 360, 120, 60, 30};
   //                                         24H  12H  6H  2H  1H 30M
   ```
2. `applyZoom()`：
   ```java
   int visibleMinutes = ZOOM_MINUTES[mZoomIndex];
   float visibleHours = visibleMinutes / 60f;
   // px/sec 計算式不變
   ```
3. Label 顯示：
   ```java
   String label = visibleMinutes >= 60
       ? (visibleMinutes / 60) + "H"
       : visibleMinutes + "M";
   ```
4. `rebuildRecordingGrid` 重構：
   - 接收 `visibleMinutes`
   - 視覺層級：
     - `>= 60 min`：以「每小時一個 row、每分鐘一格」（與現況同）
     - `< 60 min`：以「每分鐘一個 row、每秒一格」或「以 5 秒為單位」
   - 30 分鐘可視範圍下，畫面寬度若 1080 px，每分鐘約 36 px，每秒 0.6 px
     → 秒級格子太細看不見，建議 30M 模式仍保持以分鐘為粒度，只是格子數變少
5. zoom_in 上限 = `ZOOM_MINUTES.length - 1`，zoom_out 下限 = 0，與現有邏輯一致

**待決 / 待調查**
- 30M 模式下 grid 粒度（每秒 vs 每分鐘）
- pointer 拖曳精度：1H 模式拖一個 px ≈ 幾秒？6 級下要驗證最精細模式可達到秒級
- 中心點固定策略：目前 `mZoomCenterHour = mActivity.mCurrentHour`，0.5H 模式下
  可能要改用 `mCurrentMinute` 一起算才不會跳掉

### 3.6 時間軸拖曳 (確認現況可用)

**現況**
- `pointer2.onTouch` ACTION_DOWN/MOVE/UP
- 拖移時即時更新 `mCurrentHour/Minute/Second` 與 `start_time_tv`
- 鬆手 debounce 後送 `PEERSTREAM_SEEK_PLAY`

**設計**
- 不改邏輯
- 6 級 zoom 上線後，在最精細模式（30M）下驗證精度
- 若 dx → seconds 的 conversion 受 zoom 影響，要確認 `mOneDistanceOfSecond`
  在 `applyZoom()` 中正確更新（目前看起來有）

**待決**
- 使用者前面提到「現在時間也有問題」，但細節未說明 → **待補**

---

## 4. 影響檔案清單

| 檔案 | 動作 | 說明 |
|---|---|---|
| `app/src/main/java/com/icatchinc/dvr/Activities/MainActivity.java` | 修改 | line 2030 改路徑、刪 selector method 與 field、加 helper「跳到最近錄影日」、日曆 overlay 接入 |
| `app/src/main/java/com/icatchinc/dvr/Handlers/PlaybackControlHandler.java` | 修改 | ZOOM_HOURS → ZOOM_MINUTES、`applyZoom()`、`rebuildRecordingGrid()` |
| `app/src/afa/res/layout/view_playback.xml` | 修改 | `start_date_tv` 改成 `[◀] date [▶]` LinearLayout |
| `app/src/afa/res/layout/view_playback_selector.xml` | 刪除 | |
| `app/src/main/java/com/icatchinc/dvr/widget/DayTimelineView.java` | 視情況刪除 | 確認無其他引用 |
| `app/src/main/java/com/icatchinc/dvr/widget/CalendarOverlayView.java` | **新增** | 自畫日曆 overlay |
| `app/src/main/res/layout/view_calendar_overlay.xml` | **新增** | overlay layout |
| `app/src/main/java/com/icatchinc/dvr/widget/RecordingDayCache.java` | **新增** | SharedPrefs cache helper |
| `app/src/afa/res/values/strings.xml` | 修改 | 加 `calendar_select_date`, `no_recording_on_day`, `no_recent_recording`, `playback_zoom_30m` 等 |
| `app/src/afa/res/drawable/ic_chevron_left.xml` | **新增** | |
| `app/src/afa/res/drawable/ic_chevron_right.xml` | **新增** | |

---

## 5. 調查結果（2026-04-07 完成）

| 編號 | 問題 | 結果 |
|---|---|---|
| (a) | Selector 是否還有別的進入點 | **無**。`showPlaybackSelector` 全 repo 只有 MainActivity:2030 一個呼叫點 + line 2388 定義。可放心刪。 |
| (c) | DVR SDK 是否有「最近錄影日」API | **無**。自己 fallback：用 `getRecordedDaysOfMonth` 抓當月，挑陣列最大值；空則往回查上個月。最壞 12 個月找一年無錄影。 |
| (e) | DVR SDK 是否有「整月錄影分布」batch API | **有！** `PeerRecordList.getRecordedDaysOfMonth(year, month)` (PeerRecordList.java:50)。一個 native call 拿整月有錄影的日期陣列。`BackupTimeCalendarActivity:250` 與 `TimeSearchActivity:133,492` 已在用。**§3.4 的並發 30 query 計畫整個用不到**，改成一個 request 即可。 |
| (f) | 「載 spans」是否能背景查不切串流 | **可以**。`PeerRecordList.getRecordedMinutesOfDay(year, month, day)` 是純查詢，不影響當前播放串流。`goToTheDateForPlaying` (RemoteDVRActivity:1087) 才會切串流（呼叫 `initializePlay`），背景查 spans 千萬不要用它。 |
| (g) | 時間刻度 30M 下的 grid 粒度 | **暫定每分鐘 1 格**（30 個格子）。1080 px 寬下每格 ~36 px，足以辨識；改秒級會 540 個格子太細。 |

---

## 6. 待決設計問題（討論後填）

| 編號 | 問題 | 暫定方案 |
|---|---|---|
| Q1 | 7 天找不到錄影時要怎麼處理 | toast「最近無錄影」+ 停在今天 |
| Q2 | 日曆切月時要不要 disable 未來月 | 是 |
| Q3 | 日曆是否做下拉刷新強制重查 cache | MVP 不做 |
| Q4 | 切月時舊請求 cancel 機制 | requestGen AtomicInteger |
| Q5 | 30M zoom 下 grid 是秒級還是分鐘級 | 暫定分鐘級 |
| Q6 | ◀▶ 按鈕 throttle | 200 ms debounce |
| Q7 | 跨月按 ◀▶ 是否要 toast | MVP 不做，靜默切 |
| Q8 | 「現在時間問題」具體是什麼 | **待使用者補述** |
| Q9 | senior mode 下日曆 cell 是否要更大 | 目前靠 fontScale 1.3x 應該可以 |
| Q10 | 點 overlay 灰底是否關閉 | 是（同取消） |

---

## 7. 實作順序（規劃中）

> 順序可能調整，每步可獨立 commit。

1. ✅ 跑完 §5 待調查清單
2. ✅ `MainActivity.autoSeekMostRecentRecording()` 倒回找 12 個月最近錄影
3. ✅ 直接呼叫 `goToTheDateForPlaying`（沒拆 helper，邏輯內聯在 auto-seek）
4. ✅ AFA case 改 `enterPlaybackAtMostRecent()` (Batch 1)
5. ✅ `view_playback.xml` 加 `day_nav_ll` (Batch 1)
6. ✅ `prev_day_ib` / `next_day_ib` → `PlaybackControlHandler.shiftDay()` (Batch 1)
7. ✅ `CalendarRecordingDayCache` extracted + 7 個 Robolectric 測試
8. ✅ `CalendarOverlayView` (Batch 2 / a589f1c)
9. ✅ cache + ProgressBar
10. ⚠️ 改成單一 `getRecordedDaysOfMonth` call（§5 (e) 發現的更好 API），不是 30 並發
11. ✅ `day_label_tv` click → `MainActivity.showCalendarOverlay()`
12. ✅ 確定按鈕 callback → `goToTheDateForPlaying`
13. ✅ `ZOOM_MINUTES{1440,720,360,120,60,30}` (Batch 3)
14. ✅ `rebuildRecordingGrid` 重構成 minute-range
15. ⏳ Robolectric: zoom + cache 已補；端到端 instrumentation 等 dvr.db 重建後再跑
16. ✅ 砍 selector / DayTimelineView / dialog_unified_playback (Batch 3 / e46a3a4)

---

## 8. 不在本次範圍

- 拖時間軸本體（Google Maps 式平移）
- Pinch 縮放
- 事件顏色區分（卡 DVR 韌體回傳事件類型）
- Scrub Preview 縮圖（卡 SDK thumbnail API）
- 跨日連續播放（播完今天自動接明天）
- 多鏡頭回放 layout 變更

---

## 9. 風險與回滾

| 風險 | 減緩 |
|---|---|
| Async 30 query 拖慢 UX | 並發 4 + cancel + cache + 漸進填 |
| 切月舊請求晚到污染 UI | requestGen 比對 |
| `rebuildRecordingGrid` 改動破壞既有 24H/12H/6H/1H | Robolectric 測 + 手動回歸 |
| selector 砍掉後有 deeplink 走丟 | §5 (a) 必須先做 |
| Senior mode 下日曆爆版 | 用 ConstraintLayout + dp，不寫死 px |

回滾方式：每步獨立 commit，出問題 revert 對應 commit 即可。Selector 整批
刪除安排在最後（步驟 16），即使後面被退回也不影響前面已上線的日期列改進。

---

## 10. 變更歷史

| 日期 | 變更 | 來源 |
|---|---|---|
| 2026-04-07 | 初版 | 與使用者討論本日結論 |
