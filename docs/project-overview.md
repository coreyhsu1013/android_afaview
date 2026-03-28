# Android AFAView DVR App - 專案概覽

## 概述
遠端 DVR 監控 Android App，透過 Gradle Product Flavors 管理兩個品牌：**AFA View** (主要) 和 **BADVR**。

## 模組結構

| 模組 | 用途 |
|---|---|
| `:app` | 主應用 (88 Java files, ~20K lines) — Activities, UI, Services |
| `:dvr` | DVR 核心功能庫 (168 Java files) — 串流、P2P、JNI |
| `:timelineview` | 時間軸 UI 元件庫 |

## 品牌差異

| | **BADVR** | **AFA View** (主要) |
|---|---|---|
| Application ID | `remote.iWatchDVR.Badvr` | `remote.iWatchDVR.AFA` |
| Version | 2.7 (code 1901015023) | 1.43 (code 143) |
| OEM ID | `xvr` | `xvr2` |
| In-App Billing | 有 | 無 |
| Backup 功能 | 有 | 無 |
| 配色 | 預設深色 | 橘棕色系 |
| JNI libs | 共用 | 有額外 (含 P2P SDK ~64MB) |

Flavor 資源路徑：`/app/src/badvr/`, `/app/src/afa/`, `/dvr/src/afa/`

## 主要功能
- 即時多頻道監看、錄影回放（時間軸搜尋）
- QR code 裝置配對、裝置管理
- PTZ 雲台控制、IR 遙控、遠端滑鼠
- Firebase FCM 推播通知
- P2P 連線 (TUTK 協議)
- 影片下載 / Google Drive 備份 (BADVR only)
- 廣告系統 (AdMob + 自建廣告伺服器)
- 訂閱制 (Google Play Billing, BADVR only)

## 技術規格
- compileSdk 36 / minSdk 23 / targetSdk 36
- NDK 29.0.13599879
- Java 8, Multi-DEX
- Gradle 8.11.1
- 主要依賴：Firebase 全家桶, OkHttp3, Retrofit2, RxJava2, Glide 5, Google Play Billing 8.0

## 主要 Activities

| Activity | 用途 |
|----------|------|
| `FakeRootActivity` | 啟動頁，導向 MainActivity |
| `MainActivity` | 主畫面 (即時監看 + 播放控制) |
| `ManageDvrActivity` | DVR 裝置管理 |
| `AddDvrActivity` | 新增裝置 (含 QR scan) |
| `MyTimeSearchActivity` | 時間軸搜尋錄影 |
| `DownloadManageActivity` | 下載管理 |
| `SettingsActivity` | 設定 |
| `DvrInformationActivity` | 裝置資訊 |
| `MyRemoteIRActivity` | IR 遙控器 |
| `PlayLocalVideoActivity` | 本機影片播放 |
