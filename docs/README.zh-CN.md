<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <a href="README.zh-TW.md">繁體中文</a>  ·  <strong>简体中文</strong>  ·  <a href="README.ja.md">日本語</a>  ·  <a href="README.ko.md">한국어</a>  ·  <a href="README.fr.md">Français</a>  ·  <a href="README.es.md">Español</a></p>

<p align="center"><strong>在 Android 上将 MP4 分成短片，直接复制原始音视频流，无需重新编码。</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ 下载 APK · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">发布说明</a> &nbsp; · &nbsp; Android 10+</p>

| 选择视频 | 预览与分割 | 设置 |
| :---: | :---: | :---: |
| ![从首页选择 MP4 视频](images/zh-CN/home.png) | ![预览 Sunset.mp4 并调整分割段数](images/zh-CN/preview.png) | ![深色模式下的语言和外观设置](images/zh-CN/settings.png) |

_画面截取自 Android 15 模拟器，使用 12 秒的演示视频 `Sunset.mp4`。_

## 安装与更新

在 Android 10 或更高版本的设备上下载上方已签名的 APK。打开文件，根据系统提示允许此来源安装应用。

> 正式版沿用测试通过的 Beta 4 安装包，Android 会显示 `1.1.0-beta.4`。已安装 Beta 4 则无需重装。Beta 3 可直接更新。v1.0.1 签名不同，请先备份重要视频并卸载旧版。Beta 1、2 是可共存的独立预览版。

## 第一次分割

1. 点击「**选择视频**」，在系统文件选择器中打开 MP4。可播放或暂停预览，点击文件名查看分辨率、帧率和音视频轨道信息。
2. 选择「**按段数均分**」（2–10 段）或「**指定时长**」（每段秒数）。拖动滑块，再通过时间轴核对分割位置。
3. 点击「**开始分割**」。请让应用保持在前台并保持屏幕开启。完成后，在文件管理器中打开 `Movies/VideoSplitter/` 查看各段视频。

### 用 12 秒短片试试

| 分割方式 | 设置值 | 各段预计时长 |
| --- | --- | --- |
| 按段数均分 | 3 段 | 4 秒＋4 秒＋4 秒 |
| 指定时长 | 5 秒 | 5 秒＋5 秒＋2 秒 |

<details>
<summary>展开查看两种分割方式和输出结果</summary>

| 按段数均分 | 指定时长 | 分割完成 |
| :---: | :---: | :---: |
| ![均分成三段的时间轴](images/zh-CN/plan.png) | ![每段五秒并保留较短尾段](images/zh-CN/duration.png) | ![分割完成提示和保存位置](images/zh-CN/done.png) |

</details>

不足指定时长的尾段也会保留。均分成三段时会生成以下文件，若有同名文件，会添加 `_2` 等后缀以免覆盖。

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## 语言与外观

点击右上角齿轮，外观可选「**浅色**」「**深色**」或「**跟随系统**」。语言可单独跟随 Android，或指定繁体中文、简体中文、英语、日语。设置自动保存。在 Android 13 及以上也会与系统的应用语言设置同步。

## 使用限制

- **输入格式**　支持单个 H.264／AVC 或 H.265／HEVC 视频轨道的 MP4，可含 AAC 音频或无音频。不支持加密样本、其他音频格式或多个视频轨道。
- **分割精度**　切点对齐关键帧，各段时长和 AAC 音频边界可能略有差异。若关键帧间隔过长，请减少段数或增加每段时长。时间戳倒退时可能无法输出，部分含 B 帧的视频会出现此情况。
- **输出检查**　取消、切换应用或锁屏可能中止任务。已完成的片段会保留，未完成的片段会清除。程序检查轨道、片头关键帧及时长。相机专属元数据和 HDR 信息不一定完整保留，删除源文件前请逐段检查播放和音画同步。

## 构建与测试

请安装 JDK 17 或更高版本、Android SDK 37 和 Gradle 9.7.0，在项目根目录执行以下命令。项目未附 Gradle Wrapper。

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

调试版 APK → `app/build/outputs/apk/debug/app-debug.apk`

发布签名使用本机 Gradle 属性，请勿将凭证提交到仓库。

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
