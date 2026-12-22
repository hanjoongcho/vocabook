**한국어** | [English](README.en.md) | [위키](https://github.com/hanjoongcho/vocabook/wiki)

# vocabook

[![GitHub Release](https://img.shields.io/github/v/release/hanjoongcho/vocabook?sort=semver&label=release)](https://github.com/hanjoongcho/vocabook/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)
[![Wiki](https://img.shields.io/badge/docs-wiki-blue)](https://github.com/hanjoongcho/vocabook/wiki)

<img src="screenshots/ic_launcher.png" >

내가 직접 만드는 영어 단어장입니다. 단어를 손으로 입력하거나 CSV로 한꺼번에 가져와 단어장(덱)별로 모으고, 플래시카드로 앞뒤를 뒤집어 보며 발음을 듣고, 4지선다 또는 스펠링 직접 입력 퀴즈로 외운 정도를 확인합니다. 틀린 단어는 오답 노트에 모여 집중 복습으로 다시 풀 수 있고, **복습 주기(SRS)** 가 단어마다 다시 볼 날을 정해 홈의 **오늘의 복습**으로 알려 줍니다. **학습 통계 대시보드**에서는 최근 7·30일 학습량과 정답률·연속 학습일을 확인합니다. 홈 맨 위에서 **학습자 사진과 이름**을 등록하면 홈·퀴즈 결과·플래시카드 완료 화면이 그 이름으로 말을 걸어 줍니다. 화면 문구는 **한국어와 영어**를 지원해 기기 언어를 따라갑니다. 서버·계정·네트워크 없이 모든 단어가 기기 안에 저장됩니다.

현재 버전은 **v0.7.0**입니다.

## 문서

더 자세한 사용법과 규칙, 내부 구조는 [위키](https://github.com/hanjoongcho/vocabook/wiki)에 정리해 두었습니다. 이 README는 앱 소개와 설치·빌드를 다루고, 위키는 규칙과 구현 설명을 더 깊게 다룹니다.

| 페이지 | 내용 |
| --- | --- |
| [학습 가이드](https://github.com/hanjoongcho/vocabook/wiki/학습-가이드) | 화면별 사용법, 단어장·단어 관리, CSV, 플래시카드와 TTS, 4지선다·스펠링 퀴즈, 오답 노트, 오늘의 복습, 학습 통계 |
| [SRS 복습 및 통계 규칙](https://github.com/hanjoongcho/vocabook/wiki/SRS-복습-및-통계-규칙) | 복습 간격 단계, 날짜 경계, 스펠링 채점·힌트 정책, 연속 학습일·정답률·암기율 계산 |
| [아키텍처 및 DB 스키마](https://github.com/hanjoongcho/vocabook/wiki/아키텍처-및-DB-스키마) | 기술 스택, 저장소·패키지 구조와 계층 규칙, Room DB v1→v4 테이블·마이그레이션, 테스트 전략, 빌드·CI |
| [릴리스 히스토리](https://github.com/hanjoongcho/vocabook/wiki/릴리스-히스토리) | 릴리스 태그·날짜·주요 변경사항 |

## 다운로드

[![Download APK](https://img.shields.io/badge/Download-APK-07ABB3)](https://github.com/hanjoongcho/vocabook/releases)

- 최신 APK는 [GitHub Releases](https://github.com/hanjoongcho/vocabook/releases/latest)에서 `app-release.apk`로 내려받습니다. 최신 릴리스는 [v0.7.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.7.0), 첫 릴리스는 [v0.0.1](https://github.com/hanjoongcho/vocabook/releases/tag/v0.0.1)입니다.
- 릴리스는 SemVer `v*` 태그로 배포하고, 태그를 푸시하면 GitHub Actions가 단위 테스트·서명 APK 빌드를 거쳐 Release에 APK를 첨부합니다. 최소 지원 버전은 Android 8.0(API 26)입니다.
- 직접 빌드하려면 Android Studio에서 저장소를 열고 `Run`을 실행하거나 `./gradlew assembleDebug`로 디버그 APK를 만듭니다.

## 스크린샷

<table>
  <tr>
    <td align="center" width="20%"><img src="./docs/images/ko-01-home-top.png" height="420" alt="홈 상단 - 내 학습 현황 진행률, 학습 통계, 오늘의 복습 카드"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-02-home-decks.png" height="420" alt="홈 하단 - 답 입력 방식 선택, 전체 단어로 공부, 플래시카드·4지선다 퀴즈, 내 단어장"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-03-deck-detail.png" height="420" alt="단어장 상세 - 단어 수·외운 수, 플래시카드·퀴즈 버튼, 오답 노트, CSV 가져오기·내보내기, 단어 카드와 오늘 복습"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-04-flashcard-front.png" height="420" alt="플래시카드 앞면 - 영단어와 발음 듣기 버튼"></td>
    <td align="center" width="20%"><img src="./docs/images/ko-05-flashcard-back.png" height="420" alt="플래시카드 뒷면 - 뜻·예문·메모와 다시 볼래요·외웠어요 버튼"></td>
  </tr>
  <tr>
    <td align="center" width="20%"><b>홈 · 학습 현황</b><br>진행률·학습 통계와<br>오늘의 복습</td>
    <td align="center" width="20%"><b>홈 · 단어장</b><br>답 입력 방식과<br>전체 단어로 공부</td>
    <td align="center" width="20%"><b>단어장 상세</b><br>플래시카드·퀴즈<br>CSV와 단어 목록</td>
    <td align="center" width="20%"><b>플래시카드 앞면</b><br>영단어와<br>발음 듣기</td>
    <td align="center" width="20%"><b>플래시카드 뒷면</b><br>뜻·예문·메모와<br>외웠어요·다시 볼래요</td>
  </tr>
</table>

## 주요 기능

아래는 요약입니다. 화면별 사용법 전체는 [학습 가이드](https://github.com/hanjoongcho/vocabook/wiki/학습-가이드)에 있습니다.

### 단어장과 단어

- 단어장을 여러 개 만들고 이름을 바꾸거나 지웁니다(삭제는 확인 다이얼로그를 거치고 안의 단어도 함께 지워집니다). 처음 실행하면 **초등 저학년 기초 단어 100개**가 주제별 단어장 4권(**동물과 자연**·**학교와 가족**·**음식과 집**·**동작 · 색 · 마음**, 권당 25단어)으로 만들어집니다. 이미 쓰던 앱을 업데이트하면 빠진 기초 단어장만 한 번 채웁니다.
- 영단어·뜻·예문·메모로 단어를 추가·수정·삭제하고, 단어마다 `외움` / `복습 필요` 상태를 직접 바꿉니다. 영단어와 뜻은 필수, 예문과 메모는 선택입니다. 채팅·번역 앱에서 아래 같은 JSON을 복사해 두고 **단어 추가** 팝업을 열면 영단어·뜻·예문·메모가 미리 채워집니다(코드블록으로 감싼 JSON도 읽습니다). 이미 있는 단어를 수정할 때는 클립보드를 읽지 않습니다.

  `{"word": "resilient", "meaning": "회복력 있는", "example": "She is resilient.", "memo": "형용사"}`
- 같은 단어장 안에서 철자가 같은 단어는 두 번 저장되지 않습니다. 홈에서는 단어장마다 단어 수·외운 수·진행률을 봅니다.

### 학습자 프로필 (사진 · 이름)

- 홈 맨 위의 프로필 카드를 탭하면 사진과 이름을 고치는 다이얼로그가 열립니다. **사진 선택**은 안드로이드 사진 선택기(`PickVisualMedia`)를 쓰므로 저장소 권한을 요청하지 않습니다.
- 사진을 고르면 **자르기·위치 조절** 화면이 열립니다. 드래그로 옮기고 두 손가락으로 확대·축소(1~4배)해 흰 원 안에 얼굴을 맞추면, 그 정사각형 부분만 앱 내부 저장소에 512×512 JPEG로 저장됩니다(원형 아바타에서 원 밖 네 모서리는 잘림). 원본을 지워도 프로필 사진은 남고, 사진을 바꾸거나 지우면 이전 파일은 삭제됩니다. 나중에 **자르기·위치 조절**을 다시 눌러 위치를 고칠 수도 있습니다.
- 이름을 등록하면 홈 카드가 `○○님의 단어장`이 되고, 퀴즈 결과(`○○님, 완벽해요! …`)와 플래시카드 완료 화면(`○○님, 플래시카드 완료!`)이 이름을 불러 줍니다. 이름을 비우면 예전처럼 일반 안내 문구로 돌아갑니다.
- 이름과 사진은 `SharedPreferences`(`vocabook_prefs`)와 앱 내부 파일에만 저장되고 어디로도 전송되지 않습니다.

### CSV 가져오기 · 내보내기

- 단어장 상세에서 **CSV 가져오기**·**CSV 내보내기**를 쓰고, 안드로이드 파일 선택기(SAF)로 고른 파일 하나만 읽고 씁니다.
- 형식은 `word,meaning,example,memo` 헤더 한 줄 + 데이터 줄이고, `word`/`단어`, `meaning`/`뜻`, `example`/`예문`, `memo`/`메모` 같은 한국어·영어 헤더 별칭과 UTF-8 BOM, 따옴표로 감싼 쉼표·줄바꿈을 모두 받습니다.
- 이미 있는 단어와 영단어가 빈 줄은 건너뛰고, 가져온 수와 건너뛴 수를 알려 줍니다. 자세한 형식은 [학습 가이드 › CSV 가져오기와 내보내기](https://github.com/hanjoongcho/vocabook/wiki/학습-가이드#5-csv-가져오기와-내보내기)에 있습니다.

### 플래시카드

- 카드를 탭하면 앞면(영단어)과 뒷면(뜻·예문·메모)이 3D로 뒤집히고, **발음 듣기**로 안드로이드 기본 TTS의 영어 발음(미국식, 약간 천천히)을 듣습니다.
- `외웠어요`는 외움으로 저장하고, `다시 볼래요`는 복습 필요로 되돌린 뒤 다음 카드로 넘어갑니다.
- 단어장 하나를 골라 시작하거나, 홈에서 전체 단어장의 단어를 한 번에 섞어 볼 수 있습니다.
- 마지막 카드를 넘기면 완료 화면으로 바뀌어 본 카드 수와 새로 외운 단어 수를 보여 주고, 학습자 이름을 등록해 두었으면 그 이름으로 격려합니다(오늘의 복습을 마쳤을 때도 같은 화면).

### 퀴즈 (4지선다 · 스펠링 입력)

- 홈과 단어장 상세에서 **답 입력 방식**을 `4지선다` / `스펠링 입력` 중에 고르고, 그 선택은 기기에 저장되어 앱을 다시 열어도 유지됩니다.
- 고른 단어장(또는 전체 단어)에서 최대 10문제를 무작위로 냅니다. 4지선다는 뜻 4개로 보기를 만들고(단어 4개 이상 필요), 스펠링 입력은 뜻과 정답을 가린 예문을 보고 철자를 직접 입력합니다(단어 1개부터).
- **힌트**는 첫 글자와 글자 수(`v _ _ _ _ _ _ _ _ _`)를 보여 주고, 힌트를 쓴 문제는 철자를 맞혀도 점수에 들어가지 않습니다.
- 마지막 문제를 풀면 정답 수·정확도·격려 문구가 나오고 `다시 풀기`로 새 판을 시작합니다. 학습자 이름을 등록해 두었으면 결과 화면 제목과 격려 문구가 그 이름을 부릅니다. 채점·힌트 규칙은 [SRS 복습 및 통계 규칙 › 스펠링 채점 정책](https://github.com/hanjoongcho/vocabook/wiki/SRS-복습-및-통계-규칙#5-스펠링-채점-정책)에 있습니다.

### 복습 주기(SRS) · 오늘의 복습

- 단어마다 복습 예정일·간격·숙련도·마지막 복습 시각을 저장하고, 간격은 `1 → 3 → 7 → 14 → 30 → 60`일 단계로 늘어납니다. `외웠어요`·퀴즈 정답은 단계를 올리고 `다시 볼래요`·퀴즈 오답은 1일로 되돌립니다.
- 날짜 경계는 기기 시간대의 **자정**이고, 예정일이 지난 단어는 하루가 지나도 계속 복습 대상으로 남습니다.
- 홈의 **오늘의 복습** 카드에 `오늘 복습할 단어 N개`와 `복습 시작` 버튼이 나오고, 예정일이 지난 단어를 예정 시각이 이른 순서로 보여 줍니다. 단어 행에는 `오늘 복습` / `N일 뒤 복습`이 붙습니다.

전체 규칙은 [SRS 복습 및 통계 규칙](https://github.com/hanjoongcho/vocabook/wiki/SRS-복습-및-통계-규칙)에 표로 정리했습니다.

### 오답 노트 · 집중 복습

- 퀴즈에서 틀린 단어와 플래시카드에서 `다시 볼래요`를 누른 단어가 오답 노트에 모입니다. 같은 단어를 또 틀리면 행은 하나로 두고 누적 횟수만 올라갑니다.
- 홈과 단어장 상세의 **오답 노트** 카드에서 복습 대기 중인 오답 수를 보고 들어가, 항목마다 `복습 완료`로 해제하거나 `전체 비우기`로 한 번에 해제합니다(해제해도 누적 이력은 남음).
- **집중 복습**은 복습 대기 중인 오답에서 중복 없이 최대 10문제를 4지선다로 냅니다. 맞히면 목록에서 해제되고, 틀리면 누적 횟수가 올라갑니다.

### 학습 통계 대시보드

- 홈의 **학습 통계** 카드로 열고, 일별 학습량 막대 그래프를 `최근 7일` / `최근 30일`로 바꿔 봅니다. 막대 높이는 그날 퀴즈로 푼 문제와 플래시카드로 본 카드를 더한 값입니다(Compose `Canvas`로 직접 그림).
- 전체·최근 7일 **정답률**, **연속 학습일**(오늘 기록이 없어도 어제까지 이어졌으면 끊기지 않음), **총 학습일**, **단어장별 암기율**을 함께 보여 줍니다.
- 퀴즈·집중 복습·플래시카드(오늘의 복습 포함)를 한 판 마치면 그날 기록에 판 단위 요약이 더해집니다(문제별 저장 없음).

계산 방식은 [SRS 복습 및 통계 규칙 › 학습 통계 계산](https://github.com/hanjoongcho/vocabook/wiki/SRS-복습-및-통계-규칙#7-학습-통계-계산)에 있습니다.

### 다국어 지원 (한국어 · English)

- 모든 화면 문구가 `res/values/strings.xml`(한국어)과 `res/values-en/strings.xml`(영어)에 있고, 앱은 로케일을 강제하지 않습니다. 기기 언어가 영어면 영어로, 그 밖에는 한국어로 보입니다.
- Android 13(API 33) 이상에서는 **설정 → 앱 → vocabook → 언어**에서 앱 언어만 따로 고를 수 있고, 두 파일의 키·포맷 인자가 1:1로 같은지와 `en`·`ko` 로캘의 실제 문구 선택을 테스트가 검사합니다.

## 기술 스택

Kotlin 2.4.21과 Jetpack Compose(Material 3) 기반의 MVVM 앱입니다. 단어·오답·복습 일정·학습 기록은 모두 기기 안 Room 2.8.5(DB v4)에만 저장하고, 학습자 프로필(이름·사진)은 `SharedPreferences`와 앱 내부 저장소에 둡니다. 빌드는 Android Gradle Plugin 9.4.1·Gradle 9.6.0·JDK 17에 `compileSdk` 37 / `minSdk` 26이며, 테스트는 JUnit·Robolectric 기반 JVM 테스트 24개 클래스(`@Test` 198개)입니다.

의존성 버전과 DB 스키마·테스트·CI까지 담은 전체 표는 [아키텍처 및 DB 스키마 › 기술 스택](https://github.com/hanjoongcho/vocabook/wiki/아키텍처-및-DB-스키마#2-기술-스택)에 있습니다.

## 프로젝트 구조

`app` 단일 모듈을 `ui` / `domain` / `data` / `model` 네 패키지로 나눴습니다. 순수 Kotlin 규칙은 `domain`, Room Entity·DAO와 Repository 구현은 `data`, Compose 화면과 ViewModel은 `ui`에 있습니다.

폴더 전체 구성은 [아키텍처 및 DB 스키마 › 저장소 구조](https://github.com/hanjoongcho/vocabook/wiki/아키텍처-및-DB-스키마#3-저장소-구조), 패키지별 파일과 계층 규칙은 [패키지 구조](https://github.com/hanjoongcho/vocabook/wiki/아키텍처-및-DB-스키마#4-패키지-구조)에 정리해 두었습니다. 작업 컨벤션은 [AGENTS.md](./AGENTS.md)에 있습니다.

## 빌드 · 테스트

Android SDK(플랫폼 37)와 JDK 17이 필요합니다.

```bash
./gradlew testDebugUnitTest     # 단위 테스트 (CSV, 퀴즈, 스펠링, 복습 주기, 학습 통계, 오답 규칙, 학습자 프로필, Room·마이그레이션, 문자열 리소스)
./gradlew assembleDebug        # 디버그 APK → app/build/outputs/apk/debug/
./gradlew assembleRelease      # 릴리스 APK → app/build/outputs/apk/release/
```

릴리스 빌드는 `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` 네 환경 변수가 모두 있을 때만 서명됩니다. 버전은 `-PversionCode`, `-PversionName`으로 덮어쓸 수 있고, 값이 없으면 `versionCode 8`, `versionName 0.7.0`으로 빌드됩니다.

```bash
./gradlew assembleRelease -PversionCode=9 -PversionName=0.8.0
```

## 릴리스 배포

지금까지의 릴리스 태그·날짜·주요 변경사항은 [릴리스 히스토리](https://github.com/hanjoongcho/vocabook/wiki/릴리스-히스토리)에 정리해 두었습니다. `v*` 형식의 SemVer 태그를 푸시하면 `.github/workflows/vocabook-release-apk.yml`이 JDK 17·SDK 37을 준비하고 `./gradlew testDebugUnitTest assembleRelease`를 실행한 뒤, `apksigner`로 서명을 검증하고 태그 이름으로 GitHub Release를 만들어 APK와 자동 생성된 릴리스 노트를 첨부합니다.

```bash
git tag v0.7.0
git push origin v0.7.0
```

수동 실행(`workflow_dispatch`)에서는 `release_tag` 입력에 태그를 넣으면 같은 과정을 거치고, 비워 두면 APK 아티팩트만 업로드합니다. 필요한 시크릿은 `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` 네 가지입니다.

## 로드맵

MVP 이후 기능은 저장소 이슈로 등록해 순서대로 진행했습니다.

1. ~~오답 노트 및 집중 복습 모드~~ — 구현 완료
2. ~~스펠링 직접 입력 퀴즈 모드~~ — 구현 완료
3. ~~복습 주기(SRS) / 오늘의 복습~~ — 구현 완료
4. ~~학습 통계 대시보드~~ — 구현 완료
5. ~~한·영 다국어 지원~~ — 구현 완료

## 라이선스

GPL-3.0. 자세한 내용은 [LICENSE](./LICENSE)를 참고하세요.
