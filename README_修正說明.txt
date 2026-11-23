MP4 Video Splitter v1.0.1 - MediaExtractor 首個 Sample 漏讀修正

修正內容：
1. KeyframeScanner.kt：將掃描流程改成先檢查目前 sampleTrackIndex，再呼叫 advance()，避免漏掉影片最前面的 0-us Sync Sample。
2. Mp4SplitEngine.kt：輸出驗證時同樣先檢查第一個影片 Sample 及第一個 AAC Sample，再 advance()，避免驗證器自行跳過第一個 Sample。

套用方式：
1. 解壓縮本修正 ZIP。
2. 將 app 資料夾內的目錄覆蓋到 Android Studio 專案的 app 資料夾。
   只會取代以下兩個 Kotlin 檔，不會覆蓋 build.gradle.kts、gradle.properties、Wrapper 或其他設定：
   - app/src/main/java/com/example/mp4videosplitter/media/KeyframeScanner.kt
   - app/src/main/java/com/example/mp4videosplitter/media/Mp4SplitEngine.kt
3. 在專案根目錄執行：
   .\gradlew.bat :app:assembleDebug
4. APK 路徑：
   app\build\outputs\apk\debug\app-debug.apk
5. 安裝新 APK 後，重新匯入原本那支 4K/30 影片，測試 3 段切割。

注意：
- 這是針對首個 MediaExtractor Sample 漏讀的程式修正。
- 本修正 ZIP 不包含完整 Android 專案或 APK。
- 目前修正已檢查程式碼變更，但尚未在使用者的 Android 平板上實測。
- 若套用後仍顯示相同警示，請提供影片資訊（播放器詳細資料或影片檔），以確認實際第一個 Sync Sample 的時間戳是否真的大於 100 ms。
