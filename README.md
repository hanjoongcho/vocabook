# vocabook

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)

내가 직접 만드는 영어 단어장입니다. 단어를 손으로 입력하거나 CSV로 한꺼번에 가져와 단어장(덱)별로 모으고, 플래시카드로 앞뒤를 뒤집어 보며 발음을 듣고, 4지선다 또는 스펠링 직접 입력 퀴즈로 외운 정도를 확인합니다. 틀린 단어는 오답 노트에 모여 집중 복습으로 다시 풀 수 있습니다. 서버·계정·네트워크 없이 모든 단어가 기기 안에 저장됩니다.

현재 버전은 첫 MVP인 **v0.0.1**입니다.

## 주요 기능

### 단어장(덱) 관리

- 단어장을 여러 개 만들고 이름을 바꾸거나 지울 수 있습니다.
- 앱을 처음 실행하면 바로 써 볼 수 있도록 **기초 필수 영단어 10개**가 든 샘플 단어장이 자동으로 만들어집니다.
- 홈 화면에서 단어장마다 전체 단어 수와 외운 단어 수, 진행률을 한눈에 봅니다.
- 단어장을 지우면 그 안의 단어도 함께 지워집니다(확인 다이얼로그를 거칩니다).

### 단어 CRUD

- 영단어, 뜻, 예문, 메모를 입력해 단어를 추가·수정·삭제합니다.
- 같은 단어장 안에서 철자가 같은 단어는 두 번 저장되지 않습니다.
- 단어마다 `외움` / `복습 필요` 상태를 직접 바꿀 수 있고, 이 상태는 플래시카드의 `외웠어요` / `다시 볼래요`와 같은 값입니다.
- 영단어와 뜻은 필수, 예문과 메모는 선택입니다.

### CSV 가져오기 · 내보내기

- 단어장 상세 화면에서 **CSV 가져오기**(SAF 파일 선택)와 **CSV 내보내기**(SAF 저장 위치 선택)를 쓸 수 있습니다.
- 형식은 `word,meaning,example,memo` 헤더 한 줄 + 데이터 줄입니다.

  ```csv
  word,meaning,example,memo
  apple,사과,I eat an apple every morning.,복수형 apples
  triage,"우선순위 분류, 중증도 선별","Nurses triage patients first.","발음: 트리아쥬"
  ```

- 쉼표·줄바꿈·큰따옴표가 든 값은 큰따옴표로 감싸고 내부 `"`는 `""`로 씁니다(표준 CSV). UTF-8 BOM이 붙은 파일도 그대로 읽습니다.
- 헤더 이름은 `word`/`단어`, `meaning`/`뜻`, `example`/`예문`, `memo`/`메모` 등 한국어·영어 별칭을 받아들이고, 헤더가 없으면 `word,meaning,example,memo` 순서로 읽습니다.
- 이미 있는 단어, 영단어가 비어 있는 줄은 건너뛰고, 가져온 수와 건너뛴 수를 알려 줍니다.

### 플래시카드

- 카드를 탭하면 앞면(영단어)과 뒷면(뜻·예문·메모)이 3D로 뒤집힙니다.
- **발음 듣기** 버튼으로 안드로이드 기본 TTS가 영어 발음을 읽어 줍니다(미국식, 약간 천천히).
- `외웠어요`는 그 단어를 외움으로 저장하고, `다시 볼래요`는 복습 필요로 되돌린 뒤 다음 카드로 넘어갑니다.
- 단어장을 골라 시작하거나, 홈에서 전체 단어장의 단어를 한 번에 섞어 복습할 수 있습니다.

### 퀴즈 (4지선다 · 스펠링 입력)

- 홈과 단어장 상세에서 **답 입력 방식**을 `4지선다` / `스펠링 입력` 중에 고릅니다. 고른 방식은 기기에 저장되어 앱을 다시 열어도 그대로 쓰입니다.
- 고른 단어장(또는 전체 단어)에서 최대 10문제를 무작위로 냅니다.
- **4지선다**: 보기는 서로 다른 단어의 뜻 4개로 만들고, 정답 위치도 매번 섞입니다. 보기를 만들려면 단어가 4개 이상 필요합니다.
- **스펠링 입력**: 뜻(과 정답 단어를 가려 둔 예문)을 보고 영단어 철자를 직접 입력합니다. 키보드 `Done`이나 `제출` 버튼으로 냅니다. 단어가 1개만 있어도 출제할 수 있습니다.
- 채점은 대소문자·앞뒤 공백·단어 사이의 연속 공백을 무시합니다. 하이픈·아포스트로피는 철자의 일부로 봅니다(`ice cream` ≠ `icecream`, `well-known` ≠ `well known`). 규칙은 `domain/SpellingRules.kt`와 `SpellingRulesTest`에 남겨 두었습니다.
- **힌트** 버튼은 첫 글자와 글자 수(`v _ _ _ _ _ _ _ _ _`)를 보여 줍니다. 힌트를 쓴 문제는 철자를 맞혀도 **점수에 들어가지 않습니다**(오답 노트에도 넣지 않습니다). 힌트를 쓰고 틀리면 오답이므로 오답 노트에 기록됩니다.
- 답을 내면 즉시 정답/오답을 색으로 보여 주고, 오답이면 정답 철자를 함께 알려 줍니다.
- 마지막 문제를 풀면 정답 수·정확도·격려 문구가 나오고 `다시 풀기`로 새 판을 시작합니다. 결과 화면은 두 방식이 같습니다.
- 출제에 필요한 단어가 모자라면(4지선다 4개 / 스펠링 1개) 안내하고 단어 추가로 이어 줍니다.

### 오답 노트 · 집중 복습

- 4지선다 퀴즈와 스펠링 퀴즈에서 틀린 단어가 오답 노트에 쌓입니다(스펠링은 입력한 철자를 `마지막 선택`으로 남깁니다). 같은 단어를 또 틀리면 행은 하나로 두고 `누적 N회 오답`만 올라갑니다.
- 플래시카드에서 `다시 볼래요`를 누른 단어도 오답 노트에 함께 모입니다.
- 홈과 단어장 상세의 **오답 노트** 카드에서 복습 대기 중인 오답 수(`오답 12개`)를 보고 바로 들어갑니다. 오답이 없으면 `복습할 오답이 없어요`로 표시합니다.
- 오답 노트는 누적 오답이 많은 순서로 단어·뜻·누적 횟수·마지막 오답 날짜·마지막에 고른 보기를 보여 줍니다.
- 항목마다 **복습 완료**로 해제할 수 있고, 확인 다이얼로그를 거쳐 **전체 비우기**도 할 수 있습니다. 해제해도 누적 횟수 이력은 남습니다.
- **집중 복습**은 복습 대기 중인 오답에서 중복 없이 최대 10문제를 냅니다. 보기는 전체 단어에서 채우고, 맞히면 그 단어를 오답 노트에서 해제하며 틀리면 누적 횟수가 올라갑니다.
- 끝나면 `오답 복습 결과`로 정답 수·정확도를 보여 주고, 오답 노트로 돌아가거나 다시 복습할 수 있습니다.
- 전체 단어가 4개보다 적으면 보기를 만들 수 없다고 안내합니다.

## 다운로드 · 설치

- 아직 GitHub Release가 없습니다. 서명 APK는 `v*` 태그를 푸시하면 GitHub Actions(`Release APK`)가 빌드해 Release에 첨부합니다.
- 최소 지원 버전은 Android 8.0(API 26)입니다.
- 직접 빌드하려면 Android Studio에서 이 저장소를 열고 `Run`을 실행하거나, 아래 명령으로 디버그 APK를 만듭니다.

```bash
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## 빌드 · 테스트

| 항목 | 값 |
| --- | --- |
| 언어 | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2026.09.00), Material 3 1.4.0, material-icons-extended 1.7.8 |
| 아키텍처 | MVVM — `AndroidViewModel` + `StateFlow<VocabookUiState>` 단방향 상태 관리, 단일 모듈 `:app` |
| 빌드 | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 |
| 데이터 | Room 2.8.5 + KSP 2.3.15 (`vocabook.db`, `decks`·`words`·`wrong_answers` 테이블, DB 버전 2) |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — JVM 테스트 77개(CSV·퀴즈·스펠링 규칙·입력 방식 저장·오답 규칙·Room DAO·마이그레이션), 모두 `app/src/test` |
| 라이선스 | GPL-3.0 |

```bash
./gradlew testDebugUnitTest assembleDebug
```

릴리스 버전은 `app/build.gradle.kts`의 `appVersionCode` / `appVersionName` 기본값을 쓰고, 필요하면
`-PversionCode=2 -PversionName=0.0.2`로 덮어쓸 수 있습니다. 서명은 `ANDROID_KEYSTORE_PATH`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` 환경변수가 모두 있을 때만 켜집니다.

## 프로젝트 구조

```text
app/src/main/java/me/blog/korn123/vocabook/
├── VocabookApplication.kt   # 수동 DI 진입점 (Room DB → Repository)
├── MainActivity.kt          # Compose 진입점, ViewModel 연결
├── model/                   # 순수 Kotlin 모델·상태 (Deck, Word, Screen, 퀴즈 세션·입력 방식, UiState)
├── domain/                  # 순수 Kotlin 규칙 (CsvCodec, QuizEngine, SpellingRules, WrongAnswerRules) — Android 의존 없음
├── data/                    # VocabookRepository + Room DAO·Entity·Database, QuizInputModeStore(SharedPreferences)
└── ui/                      # Compose 화면, VocabookViewModel, 테마
```

자세한 계층 규칙·DB 스키마·문자열 규약은 [AGENTS.md](./AGENTS.md)에 정리해 두었습니다.

## 로드맵

MVP 이후 기능은 저장소 이슈로 등록해 순서대로 진행합니다.

1. ~~오답 노트 및 집중 복습 모드~~ — 구현 완료
2. ~~스펠링 직접 입력 퀴즈 모드~~ — 구현 완료
3. 복습 주기(SRS) / 오늘의 복습
4. 학습 통계 대시보드
5. 한·영 다국어 지원

## 라이선스

GPL-3.0. 자세한 내용은 [LICENSE](./LICENSE)를 참고하세요.
