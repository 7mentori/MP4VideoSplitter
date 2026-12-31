<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <strong>繁體中文</strong>  ·  <a href="README.zh-CN.md">简体中文</a>  ·  <a href="README.ja.md">日本語</a>  ·  <a href="README.ko.md">한국어</a>  ·  <a href="README.fr.md">Français</a>  ·  <a href="README.es.md">Español</a></p>

<p align="center"><strong>在 Android 上將 MP4 分成短片，直接複製原始影音串流，不重新編碼。</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ 下載 APK · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">發行說明</a> &nbsp; · &nbsp; Android 10+</p>

| 選擇影片 | 預覽與切割 | 設定 |
| :---: | :---: | :---: |
| ![從首頁選擇 MP4 影片](images/zh-TW/home.png) | ![預覽 Sunset.mp4 並調整切割段數](images/zh-TW/preview.png) | ![深色模式下的語言與外觀設定](images/zh-TW/settings.png) |

_畫面擷取自 Android 15 模擬器，使用 12 秒的示範影片 `Sunset.mp4`。_

## 安裝與更新

請在 Android 10 以上裝置下載上方已簽章的 APK，開啟後依系統提示允許此來源安裝應用程式。

> 正式版沿用測試通過的 Beta 4 安裝檔，Android 會顯示 `1.1.0-beta.4`。已裝 Beta 4 就不必重裝。Beta 3 可直接更新。v1.0.1 的簽章不同，請先備份重要影片並解除安裝舊版。Beta 1、2 是可並存的獨立預覽版。

## 第一次切割

1. 點「**選擇影片**」，從系統檔案選擇器開啟 MP4。可播放、暫停預覽，點檔名查看解析度、幀率與影音軌道資訊。
2. 選「**依段數均分**」（2–10 段）或「**指定時長**」（每段秒數）。拖曳滑桿，再用時間軸核對分段位置。
3. 點「**開始切割**」。請讓 App 留在前景並保持螢幕開啟。完成後，用檔案管理器開啟 `Movies/VideoSplitter/` 即可播放各段影片。

### 用 12 秒短片試試看

| 切割方式 | 設定值 | 各段預估時長 |
| --- | --- | --- |
| 依段數均分 | 3 段 | 4 秒＋4 秒＋4 秒 |
| 指定時長 | 5 秒 | 5 秒＋5 秒＋2 秒 |

<details>
<summary>展開查看兩種切割方式與輸出結果</summary>

| 依段數均分 | 指定時長 | 切割完成 |
| :---: | :---: | :---: |
| ![均分成三段的時間軸](images/zh-TW/plan.png) | ![每段五秒並保留較短尾段](images/zh-TW/duration.png) | ![切割完成提示與儲存位置](images/zh-TW/done.png) |

</details>

不足指定時長的尾段也會保留。均分成三段時會產生以下檔案，若有同名檔案，會加上 `_2` 等後綴避免覆寫。

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## 語言與外觀

點右上角齒輪，外觀可選「**淺色**」、「**深色**」或「**跟隨系統**」。語言可獨立跟隨 Android，或指定繁體中文、簡體中文、英文、日文。選擇會自動儲存。Android 13 以上也會與系統的應用程式語言設定同步。

## 使用限制

- **輸入格式**　支援單一 H.264／AVC 或 H.265／HEVC 影片軌道的 MP4，可含 AAC 音訊或無音訊。不支援加密樣本、其他音訊格式或多個影片軌道。
- **切割精度**　切點會對齊關鍵影格，各段時長與 AAC 音訊邊界可能略有差異。若關鍵影格間隔太長，請減少段數或延長每段時間。時間戳倒退時可能無法輸出，部分含 B 影格的影片會有此情況。
- **輸出檢查**　取消、切換 App 或鎖定螢幕可能中止工作。已完成的片段會保留，未完成的片段會清除。程式會檢查軌道、片頭關鍵影格及時長。相機專屬中繼資料與 HDR 資訊不一定完整保留，刪除原檔前請逐段確認播放與影音同步。

## 建置與測試

請安裝 JDK 17 以上、Android SDK 37 和 Gradle 9.7.0，並在專案根目錄執行下列指令。專案未附 Gradle Wrapper。

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

偵錯版 APK → `app/build/outputs/apk/debug/app-debug.apk`

發行簽章使用本機 Gradle 屬性，請勿將憑證提交到版本庫。

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
