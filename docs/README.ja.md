<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <a href="README.zh-TW.md">繁體中文</a>  ·  <a href="README.zh-CN.md">简体中文</a>  ·  <strong>日本語</strong>  ·  <a href="README.ko.md">한국어</a>  ·  <a href="README.fr.md">Français</a>  ·  <a href="README.es.md">Español</a></p>

<p align="center"><strong>Android で MP4 動画を短いクリップに分割できます。元の映像と音声を再エンコードせずにコピーします。</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ APK をダウンロード · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">リリースノート</a> &nbsp; · &nbsp; Android 10+</p>

| 動画を選択 | プレビューと分割 | 設定 |
| :---: | :---: | :---: |
| ![ホーム画面で MP4 を選択](images/ja/home.png) | ![Sunset.mp4 のプレビューと分割数の調整](images/ja/preview.png) | ![ダークモードでの言語と外観の設定](images/ja/settings.png) |

_Android 15 エミュレーターで、12 秒のデモ動画 `Sunset.mp4` を使って撮影した画面です。_

## インストールと更新

Android 10 以降の端末で上の署名済み APK をダウンロードして開きます。確認画面が表示されたら、この提供元からのインストールを許可します。

> 正式版は検証済みの Beta 4 と同じ APK です。Android では `1.1.0-beta.4` と表示されます。Beta 4 の再インストールは不要です。Beta 3 からは直接更新できます。v1.0.1 は署名鍵が異なるため、大切な動画をバックアップしてから旧版を削除してください。Beta 1、2 は別アプリとして併用できます。

## 初めての分割

1. 「**動画を選択**」をタップし、ファイル選択画面で MP4 を開きます。プレビューの再生と一時停止ができます。ファイル名をタップすると解像度、フレームレート、トラック情報を確認できます。
2. 「**均等に分割**」（2～10 本）または「**長さを指定**」（秒単位）を選びます。スライダーを調節し、タイムラインで分割位置を確認します。
3. 「**分割を開始**」をタップします。画面を消さずにアプリを開いたままにしてください。完了後はファイル管理アプリで `Movies/VideoSplitter/` を開くと再生できます。

### 12 秒の動画で試す

| 分割方法 | 設定値 | 各クリップの長さの目安 |
| --- | --- | --- |
| 均等に分割 | 3 本 | 4 秒＋4 秒＋4 秒 |
| 長さを指定 | 5 秒 | 5 秒＋5 秒＋2 秒 |

<details>
<summary>2 種類の分割方法と保存結果を表示</summary>

| 均等に分割 | 長さを指定 | 分割完了 |
| :---: | :---: | :---: |
| ![3 等分したタイムライン](images/ja/plan.png) | ![5 秒ごとの分割と短い最後のクリップ](images/ja/duration.png) | ![分割完了のメッセージと保存先](images/ja/done.png) |

</details>

余った時間も最後のクリップとして保存します。3 分割した場合のファイル名は次のとおりです。重複する場合は `_2` などを付けて上書きを防ぎます。

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## 言語と外観

右上の歯車から「**ライト**」「**ダーク**」「**システムに合わせる**」を選択します。言語は外観とは別にシステムに合わせるか、繁体字中国語、簡体字中国語、英語、日本語から選べます。設定は自動保存され、Android 13 以降ではシステムのアプリ言語設定と同期します。

## 対応形式と制限

- **入力**　映像が H.264／AVC または H.265／HEVC の 1 トラックで、音声が AAC または音声なしの MP4 に対応します。暗号化されたサンプル、他の音声形式、複数の映像トラックには対応していません。
- **分割位置**　キーフレームに合わせるため、長さと AAC 音声の境界に若干のずれが生じます。キーフレームの間隔が広いときは分割数を減らすか、各区間を長くします。B フレームなどでタイムスタンプが逆行すると出力できない場合があります。
- **出力**　キャンセル、アプリの切り替え、画面ロックで処理が中止される場合があります。完了した動画を残し、処理中の動画を削除します。トラック、先頭キーフレーム、長さを検証しますが、カメラ固有のメタデータや HDR 情報が失われることがあります。元の動画を消す前に再生と音声の同期を確認してください。

## ビルドとテスト

JDK 17 以降、Android SDK 37、Gradle 9.7.0 をインストールし、プロジェクト直下で実行します。Gradle Wrapper は同梱していません。

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

デバッグ版 APK → `app/build/outputs/apk/debug/app-debug.apk`

署名にはローカルの Gradle プロパティを使います。認証情報をリポジトリに登録しないでください。

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
