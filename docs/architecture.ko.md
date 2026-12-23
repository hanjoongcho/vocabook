**한국어** | [English](architecture.en.md) | [README](../README_ko.md)

# 아키텍처 및 DB 스키마

## 1. 프로젝트 개요

- **단일 모듈** `:app` 안에서 `ui` / `domain` / `data` / `model` 네 패키지로 나눈 MVVM 구조입니다.
- 런처에 보이는 앱 이름은 한국어 `단어장`, 영어 `VocaBook`입니다.
- 화면 상태는 `VocabookViewModel`의 `StateFlow<VocabookUiState>` 하나가 유일한 진실 공급원(SSOT)이고, UI는 상태를 읽고 콜백으로만 위로 알립니다.
- DI는 `VocabookApplication`이 만드는 **수동 DI**입니다. 서버·계정·네트워크가 없고 모든 단어·오답·복습 일정·학습 기록이 기기 안 Room DB에, 퀴즈 답 입력 방식·학습자 프로필(이름·사진 경로)·기초 단어장 시드 표시가 `SharedPreferences`와 앱 내부 사진 파일에 남습니다.

## 2. 기술 스택

| 항목 | 실제 값 | 근거 파일 |
| --- | --- | --- |
| 언어 | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| AndroidX | `core-ktx` 1.16.0, `activity-compose` 1.13.0, `lifecycle-*` 2.11.0 | `gradle/libs.versions.toml` |
| 아키텍처 | `AndroidViewModel` + `StateFlow<VocabookUiState>` 단방향 데이터 흐름, 단일 모듈 `:app` | `ui/VocabookViewModel.kt` |
| 빌드 | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| 네임스페이스 | `me.blog.korn123.vocabook` (`applicationId` 동일) | `app/build.gradle.kts` |
| 버전 | `versionCode` 11 / `versionName` `v0.10.0` (`-PversionCode`·`-PversionName`으로 덮어쓰기 가능) | `app/build.gradle.kts` |
| 데이터 | Room 2.8.5 + KSP 2.3.15, DB `vocabook.db`, 버전 4, 테이블 `decks`·`words`·`wrong_answers`·`study_logs` | `data/local/VocabookDatabase.kt` |
| 기초 단어장 시드 | 4권 × 25단어 = 100단어, 새 설치 `SeedCallback.onCreate` · 업데이트 설치 `StarterDeckSeeder` | `data/local/StarterDeckContent.kt`, `data/local/StarterDeckSeeder.kt` |
| 설정 | `SharedPreferences` `vocabook_settings`(키 `quiz_input_mode`), `vocabook_prefs`(키 `learner_name`·`learner_photo_path`·`starter_decks_100_seeded`) | `data/QuizInputModeStore.kt`, `data/LearnerProfileStore.kt`, `data/local/StarterDeckSeeder.kt` |
| 프로필 사진 | 안드로이드 사진 선택기(`PickVisualMedia`) → 드래그·1\~4배 핀치 자르기 → `filesDir/vocabook_profile/`에 512×512 JPEG | `data/LearnerProfileStore.kt`, `data/LearnerPhotoCrop.kt`, `ui/VocabookApp.kt` |
| 클립보드 JSON | Android 표준 `org.json`으로 클립보드 텍스트를 단어 초안으로 파싱(코드펜스 제거·필수 키 검사) | `domain/ClipboardWordParser.kt` |
| 음성 | Android `TextToSpeech`(`Locale.US`, 속도 0.9) — 플래시카드 발음 | `ui/VocabookApp.kt` |
| 다국어 | 한국어 `values/`(기본) · 영어 `values-en/` 1:1, 앱별 언어(Android 13+) `res/xml/locales_config.xml`(`ko`·`en`) + 매니페스트 `android:localeConfig` | `app/src/main/res/values*/strings.xml`, `app/src/main/AndroidManifest.xml` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — JVM 테스트 `@Test` 198개(24클래스·22파일), 모두 `app/src/test` | `gradle/libs.versions.toml` |
| CI | GitHub Actions — `v*` 태그 푸시 시 테스트·서명 APK 빌드·Release 첨부 | `.github/workflows/vocabook-release-apk.yml` |
| 라이선스 | GPL-3.0 | `LICENSE` |

## 3. 저장소 구조

```text
vocabook/
├── app/
│   ├── build.gradle.kts                     # 앱 모듈 설정 (SDK, 릴리스 서명, 버전, 의존성)
│   ├── proguard-rules.pro
│   ├── schemas/
│   │   └── me.blog.korn123.vocabook.data.local.VocabookDatabase/
│   │       ├── 1.json                       # 버전 1 · decks·words
│   │       ├── 2.json                       # 버전 2 · wrong_answers 추가 (MIGRATION_1_2)
│   │       ├── 3.json                       # 버전 3 · words에 복습 일정 4개 컬럼 (MIGRATION_2_3)
│   │       └── 4.json                       # 버전 4 · study_logs 추가 (MIGRATION_3_4)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # android:localeConfig 연결
│       │   ├── java/me/blog/korn123/vocabook/  # 4절 패키지 구조 참고
│       │   └── res/                         # strings.xml(한/영), 아이콘, 테마, xml/locales_config.xml
│       └── test/java/me/blog/korn123/vocabook/
│           ├── ClipboardWordParserTest.kt   # (14) 코드펜스·필수 키·비문자열 값·뒤에 붙은 글자
│           ├── CsvCodecTest.kt              # (9) CSV 파싱·포매팅·따옴표·BOM·헤더 별칭
│           ├── LearnerPhotoCropTest.kt      # (16) 기본·확대·끝까지 민 위치·범위 제한·미리보기와 자르기 일치
│           ├── LearnerPhotoFilesTest.kt     # (10) 실제 파일 512×512 자르기·고유 파일명·삭제·실기기 디코드
│           ├── LearnerProfileStoreTest.kt   # (9) 이름 저장·사진 교체·삭제 순서·자르기 값 전달
│           ├── LocalizedResourcesTest.kt    # (8) EnglishResourcesTest·KoreanResourcesTest — 로캘별 문구 선택
│           ├── QuizEngineTest.kt            # (24) 문제 생성·보기 중복·채점·힌트·결과
│           ├── QuizInputModeStoreTest.kt    # (5) 입력 방식 저장·복원
│           ├── ReviewMigrationTest.kt       # (1) 2 → 3 마이그레이션
│           ├── ReviewRoomTest.kt            # (6) Robolectric 위 복습 일정 영속성
│           ├── ReviewSchedulerTest.kt       # (11) 간격·숙련도·날짜 경계·복습 대상
│           ├── SpellingRulesTest.kt         # (17) 채점·힌트·예문 가리기
│           ├── StarterDeckContentTest.kt    # (6) 4권×25단어·철자 중복 없음·콘텐츠 규칙
│           ├── StarterDeckSeedTest.kt       # (11) 빈 DB·빠진 권·깃발·중단 후 재시도 + StarterDeckSeedCallbackTest(새 설치)
│           ├── StringsResourceParityTest.kt # (6) 두 strings.xml 키·포맷 인자·locales_config
│           ├── StudyLogMigrationTest.kt     # (1) 3 → 4 마이그레이션
│           ├── StudyLogRoomTest.kt          # (9) 날짜별 누적 upsert
│           ├── StudyStatsTest.kt            # (13) 그래프 구간·streak·정답률
│           ├── VocabookRoomTest.kt          # (6) 단어장·단어 CRUD, UNIQUE·CASCADE
│           ├── WrongAnswerMigrationTest.kt  # (1) 1 → 2 → 3 → 4 경로
│           ├── WrongAnswerRoomTest.kt       # (8) Robolectric 위 오답 노트 영속성
│           └── WrongAnswerRulesTest.kt      # (7) 누적·해제·정렬·집중 복습 대상
├── docs/                                    # 정본 문서 (영어·한국어 1:1 쌍)
│   ├── study-guide.ko.md / study-guide.en.md # 학습 가이드
│   ├── srs-and-stats-rules.ko.md / .en.md   # SRS 복습 및 통계 규칙
│   ├── architecture.ko.md / architecture.en.md # 아키텍처 및 DB 스키마 (이 문서)
│   ├── release-history.ko.md / release-history.en.md # 릴리스 히스토리
│   └── images/                              # README 스크린샷 (단어장 상세·플래시카드 등, 한국어/영어)
├── gradle/
│   ├── libs.versions.toml                   # 의존성 버전 카탈로그
│   └── wrapper/gradle-wrapper.properties (+ gradle-wrapper.jar)
├── .github/workflows/vocabook-release-apk.yml # 릴리스 APK 빌드·배포 워크플로
├── AGENTS.md                                # AI 코딩 에이전트용 SSOT 규약과 작업 컨벤션
├── README.md                                # README (English)
├── README_ko.md                             # README (한국어)
├── LICENSE                                  # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

- 테스트는 `app/src/test`(JVM)에만 있고, `app/src/androidTest` 소스셋과 Compose UI 테스트는 없습니다.
- 스키마 JSON은 KSP의 `room.schemaLocation`이 `app/schemas`로 내보내고, DB를 바꿀 때마다 새 `N+1.json`을 같은 커밋에 넣습니다.

## 4. 패키지 구조

```text
app/src/main/java/me/blog/korn123/vocabook/
├── VocabookApplication.kt      # 수동 DI 진입점 (Room DB → Repository)
├── MainActivity.kt             # Compose 진입점, ViewModel 콜백 연결
├── model/
│   └── VocabookModels.kt       # Deck, Word, WrongAnswer, WrongNote, DeckSummary, Screen(sealed interface),
│                               #   FlashcardSession, QuizInputMode, QuizQuestion, QuizSession, QuizAnswerOutcome,
│                               #   QuizState, WrongReviewState, ImportSummary, Notice, VocabookUiState
├── domain/                     # 순수 Kotlin 규칙 (Android 의존 없음)
│   ├── ClipboardWordParser.kt  # 클립보드 JSON → 단어 초안 파서 (코드펜스 벗기기·필수 키 검사·뒤에 붙은 글자 거부)
│   ├── CsvCodec.kt             # CSV 파서·포매터 (따옴표·줄바꿈·BOM·헤더 별칭)
│   ├── QuizEngine.kt           # 4지선다·스펠링 문제 생성, 채점(힌트 포함), 다음 문제
│   ├── ReviewScheduler.kt      # 복습 간격·숙련도·날짜 경계(ZoneId), 오늘 복습 대상 고르기
│   ├── SpellingRules.kt        # 스펠링 정규화·채점, 첫 글자 힌트, 예문 속 정답 가리기
│   ├── StudyStats.kt           # 일별 학습량 그룹화·빈 날 0 채우기·streak·정답률
│   └── WrongAnswerRules.kt     # 오답 기록·누적·해제, 정렬, 집중 복습 대상 고르기
├── data/
│   ├── VocabookRepository.kt   # 인터페이스 + DefaultVocabookRepository + Entity↔Model 매퍼
│   ├── StudyStatsRepository.kt # 일별 학습 기록 관찰·판 단위 누적 저장
│   ├── QuizInputModeStore.kt   # 퀴즈 입력 방식 선택을 SharedPreferences에 저장·복원
│   ├── LearnerProfileStore.kt  # 학습자 프로필(이름·사진) — SharedPreferences `vocabook_prefs` + `filesDir/vocabook_profile/` 사진 복사·디코드·삭제
│   ├── LearnerPhotoCrop.kt     # 사진 옮기기·1~4배 확대·정사각형 자르기 계산(`PhotoCropTransform`, `applyGesture`, `cropSquareBitmap`)
│   └── local/
│       ├── DeckEntity.kt       # decks 테이블
│       ├── WordEntity.kt       # words 테이블
│       ├── WrongAnswerEntity.kt # wrong_answers 테이블 (단어당 한 행)
│       ├── StudyLogEntity.kt   # study_logs 테이블 (날짜당 한 행)
│       ├── DeckDao.kt          # 단어장 CRUD
│       ├── WordDao.kt          # 단어 CRUD·암기 상태·복습 예정 조회·Flow 관찰
│       ├── WrongAnswerDao.kt   # 오답 기록 조회·누적·해제
│       ├── StudyLogDao.kt      # 학습 기록 조회·날짜별 누적(upsert)
│       ├── VocabookDatabase.kt # @Database v4, MIGRATION_1_2·2_3·3_4, 새 설치에 기초 단어장 4권 시드
│       ├── StarterDeckContent.kt # 기초 단어장 4권 × 25단어 = 100단어 콘텐츠(STARTER_DECKS)
│       └── StarterDeckSeeder.kt  # 업데이트 설치에서 빠진 기초 단어장 채우기(깃발로 1회 확인)
└── ui/
    ├── VocabookApp.kt          # 홈(프로필 카드)·단어장 상세·플래시카드·완료 화면·퀴즈·오답 노트·오늘의 복습·학습 통계 화면과 다이얼로그(단어 입력·프로필·사진 자르기)
    ├── VocabookViewModel.kt    # 화면 상태(StateFlow)와 사용자 동작
    └── theme/Theme.kt          # Material 3 색·테마

app/src/main/res/
├── values/strings.xml          # 한국어(기본) UI 문구 — 모든 키의 원본
├── values-en/strings.xml       # 영어 UI 문구 — values와 1:1(키·포맷 인자 동일)
└── xml/locales_config.xml      # Android 13+ 앱별 언어 설정(ko·en)
```

## 5. 계층 규칙

1. **`model/`과 `domain/`에는 `android`, `androidx` import를 넣지 않습니다.** 순수 Kotlin이어야 JVM 테스트가 빠르고, UI 없이 규칙을 검증할 수 있습니다.
2. `model/`은 데이터와 화면 상태만 담고, 저장소나 Android API를 알지 못합니다. 사용자에게 보여 줄 문구(리소스 id 포함)도 넣지 않습니다.
3. `domain/`은 값을 받아 값을 돌려주는 규칙만 담습니다. `CsvCodec`은 `String` ↔ `CsvWordRow`, `ClipboardWordParser`는 클립보드 `String?` → `ClipboardWord?`, `QuizEngine`은 `List<Word>` → `List<QuizQuestion>`·채점된 `QuizSession`, `SpellingRules`는 `String` → 정규화된 철자·힌트·가려진 예문, `ReviewScheduler`는 `ReviewState` + `ReviewResult` + 현재 시각 → 다음 `ReviewState`, `StudyStats`는 `StudyLog` 목록 + 현재 시각 → `StudySummary`, `WrongAnswerRules`는 `WrongAnswer?` + 단어 id → 갱신된 `WrongAnswer`처럼 값만 주고받습니다.
4. `data/`만 Room을 압니다. 화면은 `VocabookRepository` 인터페이스만 쓰고 DAO를 직접 호출하지 않습니다.
5. `ui/`는 `VocabookUiState` 하나를 그리고, 사용자 동작은 `VocabookViewModel`의 함수로 올려 보냅니다. 화면에서 DB·파일을 직접 만지지 않습니다(SAF 입출력만 Compose에서 처리하고, CSV 변환은 `CsvCodec`·저장소에 맡깁니다).
6. 모든 사용자 노출 문구는 `res/values/strings.xml`(한국어)에 두고 `stringResource()`로 참조합니다. 문구를 추가·수정하면 `values-en/strings.xml`도 **같은 키·같은 포맷 인자**로 함께 고칩니다.
7. 숫자·날짜 계산은 `clock: () -> Long`과 `ZoneId`를 주입받아 처리합니다. 덕분에 테스트가 `Asia/Seoul`과 고정 시각으로 검증할 수 있습니다.
8. 사진은 `Bitmap`(`android.graphics`)이 필요하므로 `model/`·`domain/`에 넣지 않습니다. 자르기 계산은 `data/LearnerPhotoCrop.kt`, 디코드·저장은 `data/LearnerProfileStore.kt`, 화면용 `ImageBitmap`은 `ui/VocabookViewModel`이 들고 있습니다. `ClipboardWordParser`는 Android 표준 `org.json`을 쓰지만 `android`·`androidx` import는 없어 `domain/` 규칙에 걸리지 않습니다(다만 순수 JVM에는 `org.json`이 없어 `ClipboardWordParserTest`는 Robolectric에서 돌립니다).

## 6. 상태 관리와 화면 전환

- 화면은 `Screen` sealed interface로 표현합니다: `Home`, `DeckDetail(deckId)`, `Flashcard(deckId?)`, `FlashcardResult`, `Quiz(deckId?)`, `DailyReview`, `WrongNotes(deckId?)`, `Stats`. `deckId`가 `null`이면 전체 단어장이 대상입니다. `FlashcardResult`는 플래시카드·오늘의 복습 한 판을 마쳤을 때 보여 주는 완료 화면이고, 끝난 판(`uiState.flashcard`)을 그대로 들어 본 카드 수·새로 외운 수를 그립니다.
- `VocabookApp`이 `when (state.screen)`으로 화면을 고르고, 뒤로 가기는 `VocabookViewModel.goBack()`이 화면별 목적지를 정합니다. 시스템 뒤로 가기는 `BackHandler`로 받습니다.
- `VocabookUiState`는 단어장·단어·오답·학습 기록 네 Flow를 `combine`해 만들고, `dueReviewCount`·`allProgressFraction`·집중 복습 대상 같은 파생 값은 상태 확장으로 계산합니다.
- 퀴즈·집중 복습·플래시카드는 진행 상태를 `QuizState`(Idle·InProgress·Finished·NotEnoughWords)·`WrongReviewState`·`FlashcardSession`으로 따로 들고 있어, 화면을 빠져나가면 그 판은 끝납니다.
- 학습자 이름은 `VocabookUiState.learnerName`(문자열)으로, 프로필 사진은 `VocabookViewModel.learnerPhoto`(`ImageBitmap?`)로 화면에 전달합니다. `model/`은 androidx를 모르므로 사진 디코드와 상태 보관은 `ui` 계층에서만 하고, 읽기는 IO 디스패처에서 한 번만 합니다.
- 스낵바 안내는 `Notice` sealed 값을 상태에 실어 보내고, 화면이 한 번 보여 준 뒤 `consumeNotice()`로 지웁니다.

## 7. 수동 DI

- `VocabookApplication`이 `vocabookRepository`, `studyStatsRepository`, `quizInputModeStore`, `learnerProfileStore`를 `by lazy`로 만들어 둡니다. `onCreate`에서는 `Dispatchers.IO` 범위에서 `StarterDeckSeeder.seedIfNeeded()`를 한 번 부릅니다(업데이트 설치에서 빠진 기초 단어장 채우기).
- `VocabookViewModel`은 `application as VocabookApplication`에서 이들을 받고, `Random`·`clock`·`zoneId`도 기본 인자로 주입받습니다. 테스트는 가짜 저장소와 고정 시계를 넣어 ViewModel 없이도 규칙을 검증합니다.
- Hilt·Dagger 같은 DI 프레임워크는 쓰지 않습니다.

## 8. Room DB 스키마 (v1 → v4)

`vocabook.db` — 스키마는 `app/schemas/me.blog.korn123.vocabook.data.local.VocabookDatabase/`에 버전별 JSON으로 내보냅니다. `v0.3.0`부터 `v0.10.0`까지 여덟 릴리스는 스키마를 바꾸지 않아 **버전 4 그대로**입니다(기초 단어장·프로필·사진 자르기·클립보드 JSON·런처 아이콘·앱 이름 변경은 모두 Room 밖에 있습니다).

### `decks` (버전 1)

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | 단어장 id |
| `name` | TEXT NOT NULL | 단어장 이름 |
| `created_at` | INTEGER NOT NULL | 만든 시각(epoch millis) |

### `words` (버전 1, 버전 3에서 복습 일정 추가)

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | 단어 id |
| `deck_id` | INTEGER NOT NULL | `decks.id` FK, `ON DELETE CASCADE` |
| `term` | TEXT NOT NULL | 영단어 |
| `meaning` | TEXT NOT NULL | 뜻 |
| `example` | TEXT NOT NULL | 예문(빈 문자열 허용) |
| `memo` | TEXT NOT NULL | 메모(빈 문자열 허용) |
| `is_memorized` | INTEGER NOT NULL | 0/1, `외웠어요` 상태 |
| `created_at` | INTEGER NOT NULL | 만든 시각 |
| `updated_at` | INTEGER NOT NULL | 마지막 수정 시각 |
| `next_review_at` | INTEGER NOT NULL DEFAULT 0 | 복습 예정일의 자정(epoch millis). `0` = 바로 복습 가능 |
| `review_interval_days` | INTEGER NOT NULL DEFAULT 0 | 현재 복습 간격(일). `0` = 아직 평가 전 |
| `mastery_level` | INTEGER NOT NULL DEFAULT 0 | 숙련도 단계(0\~6) |
| `last_reviewed_at` | INTEGER NOT NULL DEFAULT 0 | 마지막으로 평가한 시각 |

- 인덱스: `index_words_deck_id`, `index_words_deck_id_term`(UNIQUE) — 같은 단어장 안에서 같은 철자의 단어는 한 번만 저장합니다.
- 복습 대상은 `WordDao.getDue(dueBefore)`가 `next_review_at <= 오늘 자정`으로 걸러 냅니다(`ORDER BY next_review_at ASC, id ASC`).
- 단어 내용을 수정해도 복습 일정은 그대로 둡니다. 일정은 플래시카드·퀴즈 평가에서만 바뀝니다.
- 기본 단어장 시드: 새 설치는 DB를 만드는 `SeedCallback.onCreate`가 기초 단어장 4권(모두 100단어)을 SQL로 직접 넣고(`insertStarterDecks`), `vocabook_prefs`의 `starter_decks_100_seeded`를 켭니다. 이미 DB가 있는 업데이트 설치는 `onCreate`가 불리지 않으므로 `VocabookApplication.onCreate`가 `StarterDeckSeeder.seedIfNeeded()`를 부르고, 이 함수가 깃발이 꺼져 있을 때만 기존 단어장 이름과 견줘 빠진 권을 넣은 뒤 깃발을 켭니다. 그래서 사용자가 기초 단어장을 지우거나 이름을 바꿔도 앱을 열 때마다 되살아나지 않고, 넣는 도중에 실패하면 다음 실행에서 다시 시도합니다.
- 기초 단어장 이름은 `values`·`values-en` 양쪽의 `starter_deck_*` 리소스라 기기 언어에 맞춰지고, 단어의 뜻(한국어)·예문(영어)·메모는 학습 콘텐츠로 두 언어가 같습니다. 콘텐츠는 `StarterDeckContent.kt`의 `STARTER_DECKS` 한 곳에만 있고, 100개 철자는 모두 다릅니다(`StarterDeckContentTest`).

### `wrong_answers` (버전 2)

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `word_id` | INTEGER PK | `words.id` FK, `ON DELETE CASCADE` — 단어 하나에 행 하나 |
| `wrong_count` | INTEGER NOT NULL | 누적 오답 횟수(해제해도 유지) |
| `is_active` | INTEGER NOT NULL | 1 = 복습 대기, 0 = 해제(복습 완료·전체 비우기) |
| `last_wrong_answer` | TEXT NOT NULL | 마지막에 고른 보기(플래시카드 `다시 볼래요`는 빈 문자열) |
| `last_wrong_at` | INTEGER NOT NULL | 마지막 오답 시각 |
| `updated_at` | INTEGER NOT NULL | 마지막으로 행을 바꾼 시각 |

- 인덱스: `index_wrong_answers_is_active` — 활성 오답만 세고 거릅니다.
- 같은 단어를 또 틀리면 행을 새로 만들지 않고 `wrong_count`·`last_wrong_answer`·`last_wrong_at`만 갱신합니다(`WrongAnswerRules.record`).

### `study_logs` (버전 4)

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `date` | TEXT PK | 기기 시간대 기준 로컬 날짜 `yyyy-MM-dd` — 하루에 한 행 |
| `questions_answered` | INTEGER NOT NULL | 그날 퀴즈(4지선다·스펠링·집중 복습)로 푼 문제 수 누적 |
| `questions_correct` | INTEGER NOT NULL | 그날 점수에 들어간 정답 수 누적(힌트를 쓴 답은 제외) |
| `flashcards_viewed` | INTEGER NOT NULL | 그날 플래시카드(일반·오늘의 복습)로 넘긴 카드 수 누적 |
| `newly_memorized` | INTEGER NOT NULL | 그날 `외웠어요`로 새로 외운 카드 수 누적 |
| `updated_at` | INTEGER NOT NULL | 마지막으로 그날 행을 더한 시각 |

- 판을 마칠 때마다 `StudyLogDao.accumulate()`가 `INSERT … ON CONFLICT(date) DO UPDATE`로 같은 날 행에 값을 더합니다.
- `date`가 문자열이라 사전순 정렬이 곧 날짜순이고, `getSince(fromDate)`가 최근 구간만 읽습니다.
- 단어·단어장·오답과 외래키로 묶지 않았습니다. 단어장을 지워도 지난 학습 기록은 남습니다.

### 마이그레이션 이력

| 버전 | 변경 | 테스트 |
| --- | --- | --- |
| 1 → 2 | `wrong_answers` 테이블과 `is_active` 인덱스 생성. 기존 단어장·단어는 그대로 | `WrongAnswerMigrationTest` |
| 2 → 3 | `words`에 `next_review_at`·`review_interval_days`·`mastery_level`·`last_reviewed_at`을 `DEFAULT 0`으로 추가. 기존 단어는 `0`이라 바로 복습 대상 | `ReviewMigrationTest` |
| 3 → 4 | `study_logs`(`date` PK + 누적 카운터 4개 + `updated_at`) 생성. 기존 데이터는 그대로 | `StudyLogMigrationTest` |

- 마이그레이션 테스트는 이전 버전 스키마를 만든 뒤 Room으로 실제로 열어 스키마 검증·기본값·CASCADE·기존 데이터 보존을 확인합니다. `WrongAnswerMigrationTest`는 1 → 2 → 3 → 4 경로를 한 번에 검증합니다.

### DAO 규칙

- 조회는 `Flow<T>`(관찰) 또는 `suspend`(단발), 쓰기는 `suspend`입니다. 앱 코드에 `allowMainThreadQueries()`는 없습니다.
- 날짜별 누적은 `INSERT … ON CONFLICT(date) DO UPDATE` 쿼리 하나(`accumulate`)로 처리합니다.
- 스키마를 바꾸면 버전을 올리고 `MIGRATION_n_n+1`을 추가한 뒤 `app/schemas`에 새 JSON을 함께 커밋합니다.

## 9. SharedPreferences

| 파일 | 키 | 저장 값 | 쓰는 곳 |
| --- | --- | --- | --- |
| `vocabook_settings` | `quiz_input_mode` | 고른 답 입력 방식(`MULTIPLE_CHOICE` / `SPELLING` 문자열) | `data/QuizInputModeStore.kt` |
| `vocabook_prefs` | `learner_name` | 학습자 이름(저장할 때 trim, 없으면 빈 문자열) | `data/LearnerProfileStore.kt` |
| `vocabook_prefs` | `learner_photo_path` | 앱 내부 저장소에 자른 프로필 사진 파일의 절대 경로(사진이 없으면 키를 지움) | `data/LearnerProfileStore.kt` |
| `vocabook_prefs` | `starter_decks_100_seeded` | 기초 단어장 4권을 이미 확인해 채웠는지(불리언, 한 번만 시드) | `data/local/StarterDeckSeeder.kt`, `VocabookDatabase.SeedCallback` |

- 저장 문자열은 `QuizInputMode.storageValue` 하나만 쓰고, 모르는 값(예전 버전이 남긴 값 포함)은 `4지선다`로 되돌립니다.
- 이 밖의 앱 상태(선택한 단어장, 화면 위치, 통계 구간)는 저장하지 않아 앱을 다시 열면 홈부터 시작합니다.

### 프로필 사진 파일

- 사진 원본은 복사하지 않고, 고른 Uri를 그때 읽어 자른 결과만 `filesDir/vocabook_profile/`에 **512×512 JPEG**로 저장합니다(`LearnerPhotoCrop.OUTPUT_SIZE`·`LearnerProfileStore.MAX_SIZE`). 저장할 때마다 `File.createTempFile()`로 새 이름을 써서 이전 이미지가 다시 그려지는 캐시 문제를 피하고, 사진을 바꾸거나 `clearPhoto()`하면 이전 파일을 지웁니다.
- 자르기 전 원본은 긴 변 `LearnerPhotoCrop.SOURCE_MAX_SIZE`(1536px)로 줄여 읽습니다. 최대 4배 확대한 부분도 원본 픽셀에 가깝고 메모리도 적게 씁니다.
- 디코드는 `decodeBounded()`가 맡습니다. 크기만 재는 단계(`inJustDecodeBounds = true`)에서 `BitmapFactory.decodeStream()`은 **실기기에서 늘 `null`을 돌려주고** 크기만 채우므로, 그 반환값을 실패로 보면 안 됩니다(이 버그로 v0.5.0에서 실기기 사진 로딩이 실패했고 v0.6.0에서 고쳤습니다).
- 자르기 값 `PhotoCropTransform(zoom, offsetX, offsetY)`은 화면 크기·사진 해상도와 무관한 상대값(zoom 1~4, offset -1~1)이라 작은 미리보기에서 맞춘 위치를 원본에 그대로 씁니다. 자르는 모양은 정사각형이고, 화면에는 그 정사각형에 내접하는 원을 그려 원형 아바타에서 잘리는 네 모서리를 어둡게 보여 줍니다.

## 10. 입력 형식: CSV와 클립보드 JSON

### CSV 코덱

- `CsvCodec.parse()`는 UTF-8 BOM·CRLF·LF·CR·빈 줄을 처리하고, 큰따옴표로 감싼 값 안의 쉼표·줄바꿈·`""`를 그대로 담습니다.
- 첫 줄이 알려진 헤더 이름이면 그 순서를 따르고, 아니면 `word,meaning,example,memo` 순서로 읽습니다. 헤더 별칭 목록은 `columnAliases`에 있습니다.
- `CsvCodec.formatWords()`는 헤더 한 줄을 먼저 쓰고 단어마다 한 줄씩 쓰며, 필요할 때만 큰따옴표로 감쌉니다.
- 중복 판정은 `VocabookRepository.importCsv()`가 합니다. 단어장의 기존 철자를 소문자로 모아 두고, 같은 철자(대소문자 무시)는 건너뛰어 `skipped`에 더합니다. UNIQUE 인덱스에 걸려 들어가지 못한 행도 `skipped`로 셉니다.

### 클립보드 JSON 파서

- `ClipboardWordParser.parse(raw)`는 클립보드 `String?`을 `ClipboardWord(term, meaning, example, memo)?`로 바꾸는 `object`입니다(저장소·Android API 없음).
- 앞뒤 공백을 지우고, 백틱 세 개 코드펜스가 전체를 감싸면 언어 표시(`json`)까지 벗깁니다. 그 뒤 `{`로 시작해 `}`로 끝나고 남은 글자가 없을 때만 `JSONObject`로 읽습니다(`JSONObject`가 객체 뒤 글자를 무시하는 것을 막으려고 `JSONTokener.nextClean()`으로 끝을 확인).
- `word`·`meaning`이 비어 있지 않은 문자열이어야 하고, `example`·`memo`는 문자열일 때만 쓰며 그 밖(숫자·`null`·객체)은 빈 문자열입니다. 일반 텍스트·배열·필수 키 누락은 `null`입니다.
- 화면 쪽은 `WordEditorDialog`가 **새 단어(`word == null`)로 처음 그릴 때 한 번만** `readClipboardText()`(Android `ClipboardManager`)로 읽어 초기값으로 씁니다. 채웠을 때만 `word_editor_clipboard_filled` 한 줄을 보여 줍니다.

## 11. 문자열과 다국어

- 화면 문구는 `res/values/strings.xml`(한국어)과 `res/values-en/strings.xml`(영어) 두 벌이고, 키 집합과 포맷 인자가 1:1로 같습니다(각 244줄·키 207개, 2026-12-23 기준).
- `StringsResourceParityTest`가 두 파일의 키·포맷 인자(`%1$d`, `%2$s`, `%%`) 일치, 빈 값·영어 문구 속 한글, `locales_config.xml`·매니페스트 연결을 **소스 XML에서** 검사합니다.
- `EnglishResourcesTest`(`qualifiers = "en"`)·`KoreanResourcesTest`(`qualifiers = "ko"`)는 Robolectric으로 실제 리소스 해석을 확인합니다. 그래서 `testOptions.unitTests.isIncludeAndroidResources = true`를 끄면 안 됩니다.
- 직역 대신 화면에서 자연스러운 영어를 씁니다(`외웠어요` → `Got it`, `다시 볼래요` → `Review again`, `오답 노트` → `Missed words`).
- 날짜는 `date_pattern` 리소스(한국어 `yyyy.MM.dd`, 영어 `MMM d, yyyy`)를 쓰고, 통계 요일 머리글은 화면 로캘의 `DateTimeFormatter.ofPattern("E", locale)`로 만듭니다.

## 12. 테스트 전략

테스트는 모두 `app/src/test`(JVM)에 있고 `@Test` **198개**(24클래스·22파일)입니다(2026-12-23 `origin/main` 커밋 `2ee2ff9`, `v0.10.0` 기준).

| 대상 | 방식 | 대표 파일 |
| --- | --- | --- |
| `domain` 규칙 | 순수 JUnit. Android 없이 초 단위로 실행 | `CsvCodecTest`, `QuizEngineTest`, `SpellingRulesTest`, `ReviewSchedulerTest`, `StudyStatsTest`, `WrongAnswerRulesTest` |
| `data/local` (실제 SQL·영속성) | Robolectric + in-memory Room | `VocabookRoomTest`, `ReviewRoomTest`, `WrongAnswerRoomTest`, `StudyLogRoomTest` |
| DB 마이그레이션 | 이전 버전 스키마를 직접 만들고 Room으로 열어 검증 | `WrongAnswerMigrationTest`, `ReviewMigrationTest`, `StudyLogMigrationTest` |
| 설정 영속성 | Robolectric + 실제 `SharedPreferences` | `QuizInputModeStoreTest` |
| 기초 단어장 시드 | 순수 JUnit + in-memory Room (앱 콜백은 `@Config(application = Application::class)`로 끔) | `StarterDeckContentTest`, `StarterDeckSeedTest`(안에 `StarterDeckSeedCallbackTest`) |
| 학습자 프로필·사진 | 가짜·실제 파일 저장소 + Robolectric | `LearnerProfileStoreTest`, `LearnerPhotoFilesTest`, `LearnerPhotoCropTest` |
| 클립보드 JSON 파싱 | Robolectric + 실제 `org.json` | `ClipboardWordParserTest` |
| 문자열 리소스 | 소스 XML 검사 + Robolectric 로캘 해석 | `StringsResourceParityTest`, `LocalizedResourcesTest` |

- 무작위성이 끼는 로직은 `Random(seed)`를 주입해 재현 가능하게 테스트합니다(`QuizEngine.buildQuiz(words, random = Random(42))`).
- 시간이 끼는 로직은 `clock`과 `ZoneId`를 고정해 `Asia/Seoul` 기준으로 검증합니다.

```bash
./gradlew testDebugUnitTest                   # 전체 단위 테스트
./gradlew testDebugUnitTest assembleDebug     # 변경 후 최소 검증
```

## 13. 빌드와 CI

- JDK 17과 Android SDK 플랫폼 37이 필요합니다. `compileSdk`가 37이라 플랫폼이 없으면 빌드가 먼저 실패합니다.
- 릴리스 서명은 환경 변수 `ANDROID_KEYSTORE_PATH`·`ANDROID_KEYSTORE_PASSWORD`·`ANDROID_KEY_ALIAS`·`ANDROID_KEY_PASSWORD`가 모두 있을 때만 켜지고, 없으면 서명되지 않은 APK가 나옵니다(정상 동작).
- `.github/workflows/vocabook-release-apk.yml`은 `v*` 태그 푸시(또는 수동 실행 `release_tag`) 시 JDK 17·SDK 37을 준비하고 `./gradlew testDebugUnitTest assembleRelease`를 실행합니다. 이어 `apksigner`로 서명을 검증하고 APK를 아티팩트로 올린 뒤, 태그 이름으로 GitHub Release를 만들어 APK와 자동 생성된 릴리스 노트를 첨부합니다.
- 태그 이름에서 `v`를 뗀 값이 `versionName`으로 들어가고(`v0.10.0` → `0.10.0`), `versionCode`는 그 태그의 `app/build.gradle.kts` 기본값을 씁니다. 필요한 시크릿은 `KEYSTORE_BASE64`·`KEYSTORE_PASSWORD`·`KEY_ALIAS`·`KEY_PASSWORD` 네 가지입니다.

## 14. 이 저장소에 없는 것

아래 기술은 현재 코드·의존성에 없습니다. 있는 것처럼 설명하지 않습니다.

- Hilt / Dagger (DI는 수동)
- Navigation Compose / Type-safe routes (화면 전환은 `Screen` + `when`)
- UseCase 클래스 계층 (규칙은 `object`·확장 함수)
- Retrofit·OkHttp 등 네트워크, DataStore, WorkManager
- 멀티모듈, `app/src/androidTest`, `@Preview` 함수
- 학습자 프로필 DB 테이블·다중 프로필·로그인 (프로필은 하나이고 `SharedPreferences`와 앱 내부 사진 파일에만 있음)
- 앱 자체 백업·복원 기능 (단어장을 옮기려면 `CSV 내보내기`를 씁니다)
