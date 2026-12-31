<p align="center"><img src="images/mark.svg" alt="MP4 Video Splitter" width="76"></p>

<h1 align="center">MP4 Video Splitter</h1>

<p align="center"><a href="../README.md">English</a>  ·  <a href="README.zh-TW.md">繁體中文</a>  ·  <a href="README.zh-CN.md">简体中文</a>  ·  <a href="README.ja.md">日本語</a>  ·  <strong>한국어</strong>  ·  <a href="README.fr.md">Français</a>  ·  <a href="README.es.md">Español</a></p>

<p align="center"><strong>Android에서 MP4 동영상을 짧은 클립으로 나눕니다. 원본 영상과 음성을 다시 인코딩하지 않고 복사합니다.</strong></p>

<p align="center"><a href="https://github.com/7mentori/MP4VideoSplitter/releases/download/v1.1.0/MP4VideoSplitter-v1.1.0.apk"><strong>↓ APK 다운로드 · v1.1.0</strong></a> &nbsp; · &nbsp; <a href="https://github.com/7mentori/MP4VideoSplitter/releases/tag/v1.1.0">릴리스 노트</a> &nbsp; · &nbsp; Android 10+</p>

| 동영상 선택 | 미리보기와 분할 | 설정 |
| :---: | :---: | :---: |
| ![홈 화면에서 MP4 선택](images/en/home.png) | ![Sunset.mp4 미리보기와 분할 개수 조정](images/en/preview.png) | ![다크 모드의 언어 및 화면 설정](images/en/settings.png) |

_Android 15 에뮬레이터에서 12초짜리 예제 영상 `Sunset.mp4`로 촬영했습니다. 앱은 한국어를 지원하지 않아 영어 화면과 버튼 이름을 사용합니다._

## 설치와 업데이트

Android 10 이상 기기에서 위의 서명된 APK를 내려받아 엽니다. Android에서 요청하면 해당 출처의 앱 설치를 허용하세요.

> 정식 버전은 검증한 Beta 4와 같은 APK입니다. Android에는 `1.1.0-beta.4`로 표시됩니다. Beta 4는 재설치할 필요가 없고 Beta 3는 바로 업데이트할 수 있습니다. v1.0.1은 서명이 다르므로 중요한 영상을 백업하고 기존 앱을 먼저 삭제하세요. Beta 1과 2는 별도 앱으로 함께 사용할 수 있습니다.

## 첫 동영상 나누기

1. **Choose video**를 누르고 시스템 파일 선택기에서 MP4를 엽니다. 미리보기를 재생하거나 일시 정지할 수 있습니다. 파일 이름을 누르면 해상도, 프레임 속도와 트랙 정보가 나타납니다.
2. **Equal parts**(2~10개로 균등 분할) 또는 **Duration**(클립당 초 단위 길이)을 선택합니다. 슬라이더를 조절하고 타임라인에서 분할 지점을 확인하세요.
3. **Start splitting**을 누릅니다. 화면을 켜고 앱을 열어 두세요. 완료되면 파일 관리자에서 `Movies/VideoSplitter/`를 열어 각 클립을 재생합니다.

### 12초 영상으로 연습하기

| 분할 방식 | 설정 | 예상 클립 길이 |
| --- | --- | --- |
| Equal parts | 3개 | 4초 + 4초 + 4초 |
| Duration | 5초 | 5초 + 5초 + 2초 |

<details>
<summary>두 가지 분할 방식과 저장 결과 보기</summary>

| 균등 분할 | 길이 지정 | 저장 완료 |
| :---: | :---: | :---: |
| ![세 구간으로 균등하게 나눈 타임라인](images/en/plan.png) | ![5초 간격으로 나눈 클립과 짧은 마지막 구간](images/en/duration.png) | ![분할 완료 안내와 저장 위치](images/en/done.png) |

</details>

남은 구간도 마지막 클립으로 저장됩니다. 세 개로 나누면 아래 파일이 생성됩니다. 같은 이름이 있으면 `_2` 등을 붙여 덮어쓰기를 방지합니다.

```text
Movies/VideoSplitter/
├── Sunset_001.mp4
├── Sunset_002.mp4
└── Sunset_003.mp4
```

## 언어와 화면 설정

오른쪽 위 톱니바퀴를 누르고 **Light**(라이트), **Dark**(다크), **Follow system**(시스템 설정 사용) 중 하나를 선택합니다. 언어는 별도로 시스템을 따르거나 영어, 중국어 번체, 중국어 간체, 일본어 중에서 고를 수 있습니다. 설정은 자동으로 저장되며 Android 13 이상에서는 시스템의 앱 언어 설정과 동기화됩니다.

## 지원 형식과 제한 사항

- **입력** — H.264/AVC 또는 H.265/HEVC 영상 트랙이 하나인 MP4를 지원합니다. 음성은 AAC이거나 없어야 합니다. 암호화된 샘플, 다른 오디오 형식, 여러 영상 트랙은 지원하지 않습니다.
- **분할 위치** — 키프레임에 맞추므로 실제 길이와 AAC 음성 경계가 조금 달라질 수 있습니다. 키프레임 간격이 너무 넓으면 클립 개수를 줄이거나 길이를 늘려 보세요. B 프레임 등으로 타임스탬프가 역행하면 내보낼 수 없습니다.
- **출력** — 취소, 앱 전환, 화면 잠금으로 작업이 중지될 수 있습니다. 완료된 클립은 남고 미완성 클립은 삭제됩니다. 앱에서 트랙, 첫 키프레임과 길이를 검사합니다. 카메라 고유 메타데이터나 HDR 정보가 누락될 수 있으므로 원본을 삭제하기 전에 재생 상태와 음성 동기화를 확인하세요.

## 빌드와 테스트

JDK 17 이상, Android SDK 37과 Gradle 9.7.0을 설치한 뒤 프로젝트 루트에서 실행합니다. Gradle Wrapper는 포함되어 있지 않습니다.

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

디버그 APK → `app/build/outputs/apk/debug/app-debug.apk`

배포 서명에는 로컬 Gradle 속성을 사용합니다. 인증 정보를 저장소에 커밋하지 마세요.

```text
~/.gradle/gradle.properties
  MP4SPLITTER_STORE_FILE
  MP4SPLITTER_STORE_PASSWORD
  MP4SPLITTER_KEY_ALIAS
  MP4SPLITTER_KEY_PASSWORD
```

[Android · 技術說明（繁體中文）](android.zh-TW.md)
