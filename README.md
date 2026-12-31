# MP4 Video Splitter

[繁體中文](#zh-tw) · [简体中文](#zh-cn) · [English](#en) · [日本語](#ja)

[GitHub Pre-releases](https://github.com/7mentori/MP4VideoSplitter/releases) · Android 10+ · v1.1.0-beta.4

<a id="zh-tw"></a>
## 繁體中文

**安裝**　從上方發行頁下載 Beta 4 的 APK，可直接更新 Beta 3。已安裝 v1.0.1 時，請先備份重要影片並解除安裝舊版。Beta 1、2 的「MP4 Splitter Beta」可與新版並存。

**使用方式**　選擇 MP4，預覽後依段數均分或指定每段秒數。確認時間軸後按「開始切割」。請保持畫面開啟並留在 App 內，完成後到 `Movies/VideoSplitter/` 查看影片。

**語言與外觀**　點首頁右上角的齒輪開啟「設定」。外觀可選淺色或深色，語言可選繁體中文、簡體中文、英文或日文。兩項預設都跟隨系統，可分別切換。選擇會立即套用並自動儲存。Android 13 以上的語言選擇與系統的應用程式語言設定同步。

<a id="zh-cn"></a>
## 简体中文

**安装**　从上方发布页下载 Beta 4 的 APK，可直接更新 Beta 3。如果安装了 v1.0.1，请先备份重要视频并卸载旧版。Beta 1、2 的 MP4 Splitter Beta 可与新版共存。

1. 选择一段 MP4，预览并点击文件名查看详情。支持单个 H.264 或 H.265 视频轨道，以及可选的 AAC 音轨。
2. 按段数均分（2–10 段）或指定每段时长。分割点会对齐关键帧，因此时长可能略有差异。末尾不足一段的部分仍会保留。
3. 查看时间轴，点击「开始分割」。音视频直接复制，无需重新编码。结果保存在 `Movies/VideoSplitter/`。
4. 分割时请保持屏幕开启并留在应用内。取消或切换应用会保留已完成的片段，删除未完成的片段。时间戳倒退或关键帧不足时，应用会停止分割。

**设置**　点首页右上角的齿轮，选择浅色或深色外观，以及繁体中文、简体中文、英语或日语。两项默认跟随系统，可分别切换，即时生效并自动保存。Android 13 及以上会同步系统的应用语言设置。

<a id="en"></a>
## English

**Install** the Beta 4 APK from the releases page above to update Beta 3 directly. If you have v1.0.1, back up important videos and uninstall it first. Beta 1 and 2 use a separate app called MP4 Splitter Beta and can stay installed.

1. Choose an MP4, preview it and tap its name for details. The app supports one H.264 or H.265 video track and optional AAC audio.
2. Choose 2–10 equal parts or set a clip length in seconds. Cuts snap to keyframes, so durations may vary. The last clip includes any remaining time.
3. Check the timeline and tap **Start splitting**. The app copies the original streams without re-encoding and saves clips to `Movies/VideoSplitter/`.
4. Keep the app visible and the screen on. Cancelling or switching apps keeps completed clips and discards the unfinished clip. The app stops if timestamps go backwards or too few keyframes are available.

**Settings**　Tap the gear at the top right of the home screen. Choose a light or dark theme and select Traditional Chinese, Simplified Chinese, English or Japanese. Both options default to **Follow system** and can be changed independently. Changes apply immediately and are saved automatically. On Android 13+, the language selection syncs with Android’s app language settings.

<a id="ja"></a>
## 日本語

**インストール**　上のリリースページから Beta 4 の APK をダウンロードしてください。Beta 3 からは直接更新できます。v1.0.1 をお使いの場合は大切な動画をバックアップし、旧版をアンインストールしてください。Beta 1、2 の MP4 Splitter Beta は併用できます。

1. MP4 を選択し、プレビューします。ファイル名をタップすると詳細を確認できます。映像は H.264 または H.265 の 1 トラック、音声は AAC または音声なしに対応しています。
2. 均等に分割（2～10 本）するか、長さを秒単位で指定します。キーフレームに合わせるため、各区間の長さには多少の差が出ます。余った部分も保存されます。
3. タイムラインを確認して「分割を開始」をタップします。再エンコードせずに `Movies/VideoSplitter/` に保存します。
4. 処理中は画面を消さず、アプリを開いたままにしてください。中止やアプリの切り替え時には、完了した動画を残し、処理中の動画を削除します。タイムスタンプの逆行やキーフレーム不足があると分割を停止します。

**設定**　ホーム画面右上の歯車をタップします。外観はライトまたはダーク、言語は繁体字中国語、簡体字中国語、英語、日本語から選べます。初期設定はどちらも「システムに合わせる」です。個別に変更でき、すぐに反映・保存されます。Android 13 以降ではシステムのアプリ言語設定と同期します。

## 建置與測試 · 构建和测试 · Build and test · ビルドとテスト

JDK 17+ · Android SDK 37 · Gradle 9.7.0

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Debug APK → `app/build/outputs/apk/debug/app-debug.apk`

Release signing · 發行簽章 · 发布签名 · 署名設定 → `~/.gradle/gradle.properties`
`MP4SPLITTER_STORE_FILE`, `MP4SPLITTER_STORE_PASSWORD`, `MP4SPLITTER_KEY_ALIAS`, `MP4SPLITTER_KEY_PASSWORD`

## 技術說明（繁體中文）

繁體中文 Android MP4 影片分割工具。此專案依照需求採用 Android 原生 `MediaExtractor` + `MediaMuxer` 串流複製，不進行影片或音訊重新編碼。

## 預覽版

Beta 1、2 的 `*-preview.apk` 會顯示為「MP4 Splitter Beta」。預覽版使用獨立套件名稱 `com.example.mp4videosplitter.preview` 與本機測試簽章。Beta 3 起使用 `com.example.mp4videosplitter` 和新的專用發行簽章。

使用 `gradle :app:assemblePreview` 建置預覽版。正式版使用 `:app:assembleRelease`，簽章設定從使用者的 `~/.gradle/gradle.properties` 讀取 `MP4SPLITTER_STORE_FILE`、`MP4SPLITTER_STORE_PASSWORD`、`MP4SPLITTER_KEY_ALIAS`、`MP4SPLITTER_KEY_PASSWORD`。請勿將金鑰或密碼提交到版本庫。

## 專案資訊

| 項目 | 版本 / 設定 |
|---|---|
| App | MP4 Video Splitter 1.1.0-beta.4 |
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

## 建置 Debug APK

在 Android Studio：

1. 等待 Gradle Sync 完成。
2. 選擇 **Build > Make Project**。
3. 選擇 **Build > Build Bundle(s) / APK(s) > Build APK(s)**。
4. 成功後 APK 預期位於：

   `app/build/outputs/apk/debug/app-debug.apk`

若在有 Gradle 9.7.0 的命令列環境：

```bash
gradle :app:assembleDebug
```

本專案未附 Gradle Wrapper，請使用已安裝的 Gradle。

## 安裝與驗收

1. 將 `app-debug.apk` 傳送至 Android 10 以上裝置並安裝。
2. 啟動 App，選取一支 H.264/H.265 + AAC 的一般平面 MP4。
3. 確認預覽、解析度、幀率、總時長及編碼資訊。
4. 先使用短片測試 3 段均分，再測試 15 秒區間及尾段不足 15 秒的情況。
5. 在檔案管理器／相簿確認 `Movies/VideoSplitter/` 的輸出檔案。
6. 將每一段獨立播放，檢查片頭是否黑畫面、是否亂碼、音訊是否存在及影音同步。
7. 額外測試長時間 4K60 H.265/AAC、H.264/AAC、切割中取消、重複檔名、儲存空間不足及 App 進入背景。

