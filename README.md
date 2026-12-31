# MP4 Video Splitter

繁體中文 Android MP4 影片分割工具。此專案依照需求採用 Android 原生 `MediaExtractor` + `MediaMuxer` 串流複製，不進行影片或音訊重新編碼。

## 預覽版

GitHub Pre-release 的 `*-preview.apk` 會顯示為「MP4 Splitter Beta」。預覽版使用獨立套件名稱 `com.example.mp4videosplitter.preview` 與本機測試簽章，可與 v1.0.1 共存。兩者都輸出至 `Movies/VideoSplitter/`。

使用 `gradle :app:assemblePreview` 建置預覽版。正式版使用 `:app:assembleRelease`，簽章設定從使用者的 `~/.gradle/gradle.properties` 讀取 `MP4SPLITTER_STORE_FILE`、`MP4SPLITTER_STORE_PASSWORD`、`MP4SPLITTER_KEY_ALIAS`、`MP4SPLITTER_KEY_PASSWORD`。請勿將金鑰或密碼提交到版本庫。

## 專案資訊

| 項目 | 版本 / 設定 |
|---|---|
| App | MP4 Video Splitter 1.1.0-beta.1 |
| Kotlin | 2.4.21 |
| Android Gradle Plugin | 9.3.1 |
| Gradle | 9.7.0 |
| Compose BOM | 2026.09.00 |
| AndroidX Media3 | 1.11.1 |
| Lifecycle | 2.11.0 |
| compileSdk | 37 |
| targetSdk | 36 |
| minSdk | 29 (Android 10) |
| JVM target | 17 |

## 功能

- 以淺色介面為主，跟隨 Android 系統切換深色模式。
- 點選檔名可展開影片資訊，切割前可在時間軸查看各段相對長度。
- 使用 Android Storage Access Framework 選取單一 `video/mp4`。
- Media3 ExoPlayer 預覽影片，只提供播放及暫停。
- 讀取影片軌道、編碼、解析度、幀率、方向、時長及關鍵影格時間。
- 支援 H.264 / AVC、H.265 / HEVC 及 AAC 音訊串流複製。
- 支援依數量均分（2–10 段，預設 3 段）及依秒數分割（預設 15 秒）。
- 以 Sync Sample 作為每段影片的起始邊界。
- 寫入 `Movies/VideoSplitter/`，採用 MediaStore `IS_PENDING`，驗證後才公開。
- 發生取消或錯誤時刪除目前未完成檔案，保留先前已驗證的片段。

## 重要技術限制

1. Stream copy 不可能任意精確地落在使用者指定的時間。計畫會依可用 Sync Sample 對齊邊界；如果關鍵影格太稀疏、邊界重疊或片段為零長度或邊界重疊，會拒絕輸出。
2. AAC 音訊封包邊界不保證與影片關鍵影格完全重合。實作依來源 Sample 時間戳將音訊分配至相應區段；封包時間粒度可能造成極短的邊界偏差。
3. Android `MediaExtractor` / `MediaMuxer` 不提供完整 MP4 metadata 逐項複製的通用保證。本版會傳遞可由 `MediaFormat` 提供的軌道格式資訊，並設定影片方向；不宣稱保留 Insta360 專屬或所有 HDR/色彩 metadata。
4. 目前保守支援單一影片軌道、H.264/H.265 影片與 AAC 音訊軌道。加密 Sample、其他音訊編碼、特殊軌道格式會拒絕處理。
5. **B-frame 限制：** `MediaExtractor.getSampleTime()` 提供 PTS，不提供獨立 DTS；`MediaMuxer.writeSampleData()` 要求單一軌道按時間順序寫入。若來源在 Sample／解碼順序中出現 PTS 倒退（常見於 B-frame），本版會在分析階段拒絕切割，而不是排序或硬寫出可能損壞的影片。若必須支援這類檔案，需要改用能讀取 MP4 原始 DTS／CTTS composition offset 並重新封裝 MP4 box 的 remux 實作，或採用具備等效能力的原生 libavformat；單靠 MediaExtractor + MediaMuxer 無法保證。
6. `MediaExtractor` 取得的 Sync Sample 標記不等於對所有相機封裝方式都能證明是完全封閉 GOP。即使時間戳單調，也必須以實際 Insta360 H.264/H.265 樣本在目標 Android 裝置測試獨立播放、音訊同步及長影片。
7. 目前的輸出驗證包含重新開啟、軌道格式、首個影片 Sample Sync 標記、Sample 存在及時長範圍檢查；它不是逐畫格解碼器，不能取代實機播放驗收。
8. App 不使用 Foreground Service / WorkManager。切割時若 Activity 進入 `onStop`（例如切換 App 或關閉螢幕），會取消目前工作、刪除未完成片段並保留已發布片段；程序遭系統終止後，下一次選取影片時也會清除本 App 留下的 `IS_PENDING` 暫存項目。

## Android Studio 開啟

1. 安裝 Android Studio 穩定版，並安裝 JDK 17 或更新版本。
2. 安裝 Android SDK Platform 37、Android SDK Build-Tools 36.0.0 或 AGP 建置時要求的版本。
3. 解壓縮專案 ZIP。
4. Android Studio 選擇 **Open**，開啟 `MP4VideoSplitter` 專案根目錄（包含 `settings.gradle.kts` 的資料夾）。
5. 允許 Gradle Sync 下載 Android Gradle Plugin、Kotlin Plugin、Compose、Media3 及其他相依套件。

> 此交付環境沒有 Android SDK、Gradle 執行檔或 `android.jar`，且無法連線下載建置套件。因此本次無法在此環境執行 Gradle Sync、`assembleDebug`、單元測試或產生 APK。此專案 ZIP 是原始碼交付，不是已驗證可編譯的 APK 交付。

## 建置 Debug APK

在 Android Studio：

1. 等待 Gradle Sync 完成。
2. 選擇 **Build > Make Project**。
3. 選擇 **Build > Build Bundle(s) / APK(s) > Build APK(s)**。
4. 成功後 APK 預期位於：

   `app/build/outputs/apk/debug/app-debug.apk`

若在有 Gradle 9.5.0 的命令列環境：

```bash
gradle :app:assembleDebug
```

本專案 ZIP 目前不含 Gradle Wrapper JAR，因執行環境沒有預先安裝的 Wrapper JAR 且無法下載。可使用 Android Studio 的 Gradle 安裝／同步功能，或在已安裝 Gradle 9.5.0 的環境執行上述指令。

## 安裝與驗收

1. 將 `app-debug.apk` 傳送至 Android 10 以上裝置並安裝。
2. 啟動 App，選取一支 H.264/H.265 + AAC 的一般平面 MP4。
3. 確認預覽、解析度、幀率、總時長及編碼資訊。
4. 先使用短片測試 3 段均分，再測試 15 秒區間及尾段不足 15 秒的情況。
5. 在檔案管理器／相簿確認 `Movies/VideoSplitter/` 的輸出檔案。
6. 將每一段獨立播放，檢查片頭是否黑畫面、是否亂碼、音訊是否存在及影音同步。
7. 額外測試長時間 4K60 H.265/AAC、H.264/AAC、切割中取消、重複檔名、儲存空間不足及 App 進入背景。

