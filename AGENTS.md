# AGENTS.md

이 저장소에서 코드를 고치는 **AI 코딩 에이전트**(Claude Code, Codex, Gemini CLI, Cursor 등)가 따르는 규칙입니다.
사람을 위한 소개·사용법은 [README.md](./README.md)에 있고, 이 문서는 "어디에 무엇을 어떤 규칙으로 넣을지"만 다룹니다.

문서와 실제 코드가 어긋나는 항목은 **현재 상태**로 표시했습니다. 표시가 없으면 지금 코드가 이미 그렇게 되어 있는 규칙입니다.

---

## 0. 작업 전 30초 체크

1. `README.md`의 `주요 기능` · `빌드 · 테스트` · `프로젝트 구조`를 먼저 읽고 앱이 무엇을 하는지 확인합니다.
2. 기준 브랜치는 `main`입니다. `git fetch origin` 후 `origin/main`에서 새 브랜치를 땁니다.
3. 손대기 전에 `./gradlew testDebugUnitTest`로 기준선이 통과하는지 확인합니다.
4. 요청 범위를 넘는 리팩터링·의존성 추가·버전업은 하지 않습니다. 필요해 보이면 이슈나 PR 설명에 제안으로 적습니다.

---

## 1. 프로젝트 개요 & 기술 스택

직접 입력과 CSV 가져오기로 만드는 개인 영어 단어장 앱입니다. 단어장(덱) 관리, 단어 CRUD, CSV 가져오기/내보내기, TTS 발음이 붙은 플래시카드, 4지선다·스펠링 입력 퀴즈, 오답 노트와 집중 복습을 제공합니다. 서버·계정·네트워크가 없고 모든 데이터가 기기 안 Room DB에 있습니다.

| 항목 | 실제 값 | 근거 파일 |
| --- | --- | --- |
| 언어 | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| AndroidX | `core-ktx` 1.16.0, `activity-compose` 1.13.0, `lifecycle-*` 2.11.0 | `gradle/libs.versions.toml` |
| 아키텍처 | MVVM — `AndroidViewModel` + `StateFlow<VocabookUiState>`, 단일 모듈 `:app` | `ui/VocabookViewModel.kt` |
| 빌드 | AGP 9.4.1, Gradle 9.6.0, JDK 17 | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| 네임스페이스 | `me.blog.korn123.vocabook` (`applicationId` 동일) | `app/build.gradle.kts` |
| 버전 | `versionCode` 6 / `versionName` `0.5.0` (기본값, `-PversionCode` / `-PversionName`으로 덮어씀) | `app/build.gradle.kts` |
| 데이터 | Room 2.8.5 + KSP 2.3.15, DB `vocabook.db`, 테이블 `decks` · `words` · `wrong_answers` · `study_logs` (버전 4), 스키마 `app/schemas` | `data/local/VocabookDatabase.kt` |
| 음성 | Android `TextToSpeech`(Locale.US) — 플래시카드 발음 | `ui/VocabookApp.kt` |
| 다국어 | 한국어 `values/`(기본) · 영어 `values-en/` 1:1, 앱별 언어(Android 13+) `res/xml/locales_config.xml`(`ko`·`en`) + 매니페스트 `android:localeConfig` | `app/src/main/res/values*/strings.xml`, `app/src/main/AndroidManifest.xml` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — JVM 테스트 198개(24클래스), 모두 `app/src/test` | `gradle/libs.versions.toml` |
| CI | GitHub Actions — `v*` 태그 푸시 시 테스트 + 서명 Release APK 빌드·첨부 | `.github/workflows/vocabook-release-apk.yml` |
| 라이선스 | GPL-3.0 | `LICENSE` |

### 이 저장소에 **없는** 것

아래 기술은 현재 코드·의존성에 없습니다. "있는 것처럼" 쓰거나 설명하지 마세요.

- Hilt / Dagger — DI는 `VocabookApplication` 기반 **수동 DI**입니다.
- Navigation Compose — 화면 전환은 `model/Screen` sealed interface + `when` 분기입니다.
- UseCase 클래스 계층 — 도메인 규칙은 `object`(예: `CsvCodec`, `QuizEngine`)와 확장 함수로 표현합니다.
- Retrofit·OkHttp 등 네트워크, DataStore, WorkManager, 멀티모듈, `app/src/androidTest` 소스셋, `@Preview` 함수.

---

## 2. 패키지 구조

```text
app/src/main/java/me/blog/korn123/vocabook/
├── VocabookApplication.kt     # 수동 DI: Room DB → DefaultVocabookRepository
├── MainActivity.kt            # Compose 진입점, ViewModel 콜백 연결
├── model/
│   └── VocabookModels.kt      # Deck, Word, WrongAnswer, WrongNote, DeckSummary, Screen, FlashcardSession,
│                              #   QuizInputMode, QuizQuestion, QuizSession, QuizAnswerOutcome, QuizState,
│                              #   WrongReviewState, ImportSummary, Notice, VocabookUiState
├── domain/                    # Android 의존 없는 순수 Kotlin
│   ├── ClipboardWordParser.kt # 클립보드 JSON → 단어 초안 파서(코드펜스 제거·필수 키 검사)
│   ├── CsvCodec.kt            # CSV 파서/포매터 (따옴표·줄바꿈·BOM·헤더 별칭)
│   ├── QuizEngine.kt          # 4지선다·스펠링 문제 생성, 채점(힌트 포함), 다음 문제
│   ├── ReviewScheduler.kt     # 복습 주기(SRS) 간격·숙련도·날짜 경계(ZoneId) 계산, 오늘 복습 대상 고르기
│   ├── SpellingRules.kt       # 스펠링 정규화·채점, 첫 글자 힌트, 예문 속 정답 가리기
│   ├── StudyStats.kt          # 일별 학습량 그룹화·빈 날 0 채우기·streak·정답률 계산
│   └── WrongAnswerRules.kt    # 오답 기록·누적·해제, 정렬, 집중 복습 문제 고르기
├── data/
│   ├── VocabookRepository.kt  # 인터페이스 + DefaultVocabookRepository + Entity↔Model 매퍼
│   ├── StudyStatsRepository.kt # 일별 학습 기록 관찰·판 단위 누적 저장
│   ├── QuizInputModeStore.kt  # 퀴즈 입력 방식 선택을 SharedPreferences에 저장·복원
│   ├── LearnerProfileStore.kt # 학습자 프로필(이름·사진) — SharedPreferences `vocabook_prefs` + `filesDir/vocabook_profile/` 사진 복사·자르기·삭제·디코드
│   ├── LearnerPhotoCrop.kt    # 사진 옮기기·확대·정사각형 자르기 계산(`PhotoCropTransform`, `applyGesture`, `cropSquareBitmap`)
│   └── local/
│       ├── DeckEntity.kt      # decks 테이블
│       ├── WordEntity.kt      # words 테이블
│       ├── WrongAnswerEntity.kt # wrong_answers 테이블(단어당 한 행)
│       ├── StudyLogEntity.kt  # study_logs 테이블(날짜당 한 행)
│       ├── DeckDao.kt         # 단어장 CRUD
│       ├── WordDao.kt         # 단어 CRUD·암기 상태·Flow 관찰
│       ├── WrongAnswerDao.kt  # 오답 기록 조회·누적·해제
│       ├── StudyLogDao.kt     # 학습 기록 조회·날짜별 누적(upsert)
│       ├── VocabookDatabase.kt# @Database v4, MIGRATION_1_2·2_3·3_4, 새 설치에 기초 단어장 4권 시드
│       ├── StarterDeckContent.kt # 기초 단어장 4권 × 25단어 = 100단어 콘텐츠(STARTER_DECKS)
│       └── StarterDeckSeeder.kt  # 업데이트 설치에서 빠진 기초 단어장 채우기(1회 확인)
└── ui/
    ├── VocabookApp.kt         # 홈·단어장 상세·플래시카드·퀴즈·오답 노트·오늘의 복습·학습 통계 화면과 다이얼로그
    ├── VocabookViewModel.kt   # 화면 상태(StateFlow)와 사용자 동작
    └── theme/Theme.kt         # Material 3 색·테마

app/src/main/res/
├── values/strings.xml        # 한국어(기본) UI 문구 — 모든 키의 원본
├── values-en/strings.xml     # 영어 UI 문구 — values와 1:1(키·포맷 인자 동일)
└── xml/locales_config.xml    # Android 13+ 앱별 언어 설정(ko·en)
```

---

## 3. 계층 규칙

1. **`model/`과 `domain/`에는 `android`, `androidx` import를 넣지 않습니다.** 순수 Kotlin이어야 JVM 테스트가 빠르고, UI 없이 규칙을 검증할 수 있습니다.
2. `model/`은 데이터와 화면 상태만 담고, 저장소나 Android API를 알지 못합니다. 사용자에게 보여 줄 문자열(리소스 id 포함)도 넣지 않습니다.
3. `domain/`은 입력을 받아 결과를 돌려주는 규칙만 담습니다. `CsvCodec`은 `String` ↔ `CsvWordRow`, `QuizEngine`은 `List<Word>` → `List<QuizQuestion>`·채점된 `QuizSession`, `SpellingRules`는 `String` → 정규화된 철자·힌트·가려진 예문, `ReviewScheduler`는 `ReviewState` + `ReviewResult` + 현재 시각 → 다음 `ReviewState`, `WrongAnswerRules`는 `WrongAnswer?` + 단어 id → 갱신된 `WrongAnswer`처럼 값만 주고받습니다. 화면에 보여 줄 날짜 형식 같은 표현도 `ui/`에 둡니다.
4. `data/`만 Room을 압니다. 화면은 `VocabookRepository` 인터페이스만 사용하고 DAO를 직접 호출하지 않습니다.
5. `ui/`는 `VocabookUiState` 하나를 그리고, 사용자 동작은 `VocabookViewModel`의 함수로 올려 보냅니다. 화면에서 DB·파일을 직접 만지지 않습니다(SAF 입출력만 예외적으로 Compose에서 처리하고, CSV 변환은 `CsvCodec`·저장소에 맡깁니다).
6. 모든 사용자 노출 문구는 `res/values/strings.xml`(한국어)에 두고 `stringResource()`로 참조합니다. 문구를 추가·수정하면 `res/values-en/strings.xml`(영어)도 **같은 키·같은 포맷 인자**로 함께 고칩니다(§11). ViewModel과 model에는 한국어·영어 문구를 하드코딩하지 않습니다.
7. 화면 전환은 `Screen` sealed interface를 `when`으로 분기하고, 뒤로 가기는 `VocabookViewModel.goBack()`이 화면별 목적지를 정합니다.

---

## 4. DB 스키마 (버전 4)

`vocabook.db` — `app/schemas/me.blog.korn123.vocabook.data.local.VocabookDatabase/`에 버전별 JSON(`1.json`, `2.json`, `3.json`, `4.json`)으로 내보냅니다.

### `decks`

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | 단어장 id |
| `name` | TEXT NOT NULL | 단어장 이름 |
| `created_at` | INTEGER NOT NULL | 만든 시각(epoch millis) |

### `words`

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | 단어 id |
| `deck_id` | INTEGER NOT NULL | `decks.id` FK, `ON DELETE CASCADE` |
| `term` | TEXT NOT NULL | 영단어 |
| `meaning` | TEXT NOT NULL | 뜻 |
| `example` | TEXT NOT NULL | 예문(빈 문자열 허용) |
| `memo` | TEXT NOT NULL | 메모(빈 문자열 허용) |
| `is_memorized` | INTEGER NOT NULL | 0/1, 플래시카드 `외웠어요` 상태 |
| `created_at` | INTEGER NOT NULL | 만든 시각 |
| `updated_at` | INTEGER NOT NULL | 마지막 수정 시각 |
| `next_review_at` | INTEGER NOT NULL DEFAULT 0 | 복습 예정일의 자정(epoch millis). `0` = 바로 복습 가능 |
| `review_interval_days` | INTEGER NOT NULL DEFAULT 0 | 현재 복습 간격(일). `0` = 아직 평가 전 |
| `mastery_level` | INTEGER NOT NULL DEFAULT 0 | 숙련도 단계(0~6). 간격 단계와 1:1 |
| `last_reviewed_at` | INTEGER NOT NULL DEFAULT 0 | 마지막으로 평가한 시각(epoch millis) |

- 인덱스: `index_words_deck_id`, `index_words_deck_id_term`(UNIQUE) — 같은 단어장 안에서 같은 철자의 단어는 한 번만 저장합니다.
- 복습 일정은 `WordDao.getDue(dueBefore)`가 `next_review_at <= 오늘 자정`으로 걸러 냅니다. 오늘의 복습 플래시카드는 이 쿼리 결과(예정 시각이 이른 순서)를 씁니다.
- 단어 내용을 수정해도 복습 일정(`next_review_at` 등)은 그대로 둡니다. 일정은 플래시카드·퀴즈 평가에서만 바뀝니다.
- 새 설치에서는 DB를 만드는 `SeedCallback.onCreate`가 초등 저학년 기초 단어장 4권(권당 25단어, 모두 100단어)을 넣고 SharedPreferences `vocabook_prefs`의 `starter_decks_100_seeded`를 켭니다.
- 이미 DB가 있는 업데이트 설치에서는 `onCreate`가 불리지 않으므로 `VocabookApplication.onCreate`가 `Dispatchers.IO`에서 `StarterDeckSeeder.seedIfNeeded()`를 부릅니다. 이 함수는 위 깃발이 꺼져 있을 때만 단어장 이름(`values`·`values-en` 양쪽 이름)으로 이미 있는지 확인해 빠진 권만 넣습니다. 그래서 사용자가 기초 단어장을 지우거나 이름을 바꿔도 앱을 열 때마다 되살아나지 않습니다.
- 단어장 이름은 `values/strings.xml`·`values-en/strings.xml`의 `starter_deck_*` 리소스이고, 단어 뜻(한국어)·예문(영어)·메모는 학습 콘텐츠라 두 언어가 같습니다. 콘텐츠는 `StarterDeckContent.kt`의 `STARTER_DECKS` 하나에만 두고 100개 철자는 모두 다릅니다(`StarterDeckContentTest`).
- 스키마를 바꾸면 버전을 올리고 `MIGRATION_n_n+1`을 추가한 뒤 `app/schemas`에 새 JSON을 함께 커밋합니다.

### `wrong_answers` (버전 2에서 추가)

| 컨럼 | 타입 | 설명 |
| --- | --- | --- |
| `word_id` | INTEGER PK | `words.id` FK, `ON DELETE CASCADE` — 단어 하나에 행 하나 |
| `wrong_count` | INTEGER NOT NULL | 누적 오답 횟수(해제해도 유지) |
| `is_active` | INTEGER NOT NULL | 1 = 복습 대기, 0 = 해제(복습 완료·전체 비우기) |
| `last_wrong_answer` | TEXT NOT NULL | 마지막에 고른 보기(플래시카드 ‘다시 볼래요’는 빈 문자열) |
| `last_wrong_at` | INTEGER NOT NULL | 마지막 오답 시각(epoch millis) |
| `updated_at` | INTEGER NOT NULL | 마지막으로 행을 바꾼 시각 |

- 인덱스: `index_wrong_answers_is_active` — 활성 오답만 세고 거릅니다.
- 같은 단어를 또 틀리면 행을 새로 만들지 않고 `wrong_count`·`last_wrong_answer`·`last_wrong_at`만 갱신합니다(`WrongAnswerRules.record`).

### `study_logs` (버전 4에서 추가)

| 컬럼 | 타입 | 설명 |
| --- | --- | --- |
| `date` | TEXT PK | 기기 시간대 기준 로컬 날짜 `yyyy-MM-dd` — 하루에 한 행 |
| `questions_answered` | INTEGER NOT NULL | 그날 퀴즈(4지선다·스펠링·집중 복습)로 푼 문제 수 누적 |
| `questions_correct` | INTEGER NOT NULL | 그날 점수에 들어간 정답 수 누적(힌트를 쓴 답은 제외) |
| `flashcards_viewed` | INTEGER NOT NULL | 그날 플래시카드(일반·오늘의 복습)로 넘긴 카드 수 누적 |
| `newly_memorized` | INTEGER NOT NULL | 그날 `외웠어요`로 새로 외운 카드 수 누적(이미 외운 카드는 제외) |
| `updated_at` | INTEGER NOT NULL | 마지막으로 그날 행을 더한 시각(epoch millis) |

- 판을 마칠 때마다 `StudyLogDao.accumulate()`가 `INSERT … ON CONFLICT(date) DO UPDATE`로 같은 날 행에 값을 더합니다. 문제별이 아니라 **판 단위 요약**만 저장합니다.
- `date`는 문자열(`yyyy-MM-dd`)이라 사전순 정렬이 곧 날짜순입니다. `getSince(fromDate)`가 최근 구간만 읽습니다.
- 단어·단어장·오답과 외래키로 묶지 않았습니다. 단어장을 지워도 지난 학습 기록은 남습니다.

### 마이그레이션 이력

- 버전 1 → 2: `MIGRATION_1_2`가 `wrong_answers`와 인덱스를 만들고 기존 단어장·단어는 그대로 둡니다. `WrongAnswerMigrationTest`가 버전 1 스키마를 만든 뒤 Room으로 열어 스키마 검증과 CASCADE를 확인합니다.
- 버전 2 → 3: `MIGRATION_2_3`가 `words`에 `next_review_at`·`review_interval_days`·`mastery_level`·`last_reviewed_at`을 `DEFAULT 0`으로 더합니다. 기존 단어는 `next_review_at = 0`(바로 복습 가능)이 되어 첫 복습 대상이 되고, `ReviewMigrationTest`가 버전 2 스키마를 만든 뒤 Room으로 열어 스키마·기본값·`getDue` 쿼리·CASCADE를 확인합니다. `WrongAnswerMigrationTest`는 1 → 2 → 3 → 4 경로를 함께 검증합니다.
- 버전 3 → 4: `MIGRATION_3_4`가 `study_logs`(`date` PK + 누적 카운터 4개 + `updated_at`)를 만듭니다. 기존 단어장·단어·오답·복습 일정은 그대로 두고, `StudyLogMigrationTest`가 버전 3 스키마를 만든 뒤 Room으로 열어 스키마·누적 upsert·기존 데이터 보존을 확인합니다.

---

## 5. CSV 규약

- 헤더: `word,meaning,example,memo` (UTF-8, BOM 허용).
- 값에 `,` `"` 줄바꿈이 있으면 큰따옴표로 감싸고 내부 `"`는 `""`로 씁니다.
- 헤더가 있으면 열 이름으로 순서를 맞춥니다(`word`/`term`/`단어`, `meaning`/`뜻`, `example`/`예문`, `memo`/`메모` 등). 헤더가 없으면 기본 순서로 읽습니다.
- 단어가 비어 있는 줄은 건너뛰고 `skipped`로 셉니다. 이미 있는 단어(대소문자 무시)도 건너뜁니다.
- 포맷터는 헤더 한 줄을 먼저 쓰고 각 단어를 한 줄씩 씁니다. 필요할 때만 큰따옴표로 감쌉니다.

---

## 6. 빌드 · 테스트 명령

```bash
./gradlew testDebugUnitTest          # JVM 단위 테스트 (CSV, 퀴즈 엔진, Room DAO)
./gradlew assembleDebug              # 디버그 APK
./gradlew testDebugUnitTest assembleDebug
```

- Room DAO 테스트는 Robolectric으로 실제 SQLite를 씁니다(`@RunWith(RobolectricTestRunner::class)`). 마이그레이션 테스트도 같은 JVM 테스트에서 돌립니다(`WrongAnswerMigrationTest`, `ReviewMigrationTest`, `StudyLogMigrationTest`).
- 새 규칙(CSV·퀴즈·오답·복습 주기·학습 통계·저장소·사진 자르기·기초 단어장 시드·클립보드 JSON)에는 같은 커밋에 단위 테스트를 추가합니다. 현재 JVM 테스트는 198개입니다.
- 기초 단어장 시드는 `StarterDeckContentTest`(콘텐츠 규칙)·`StarterDeckSeedTest`(빈 DB·빠진 권·깃발·중단 후 재시도)·`StarterDeckSeedCallbackTest`(새 설치 `onCreate`)가 확인합니다. `VocabookApplication.onCreate`가 시드를 부르므로 이 테스트들은 `@Config(application = Application::class)`로 앱 콜백을 끄고 직접 시드합니다.
- 학습 통계 규칙은 순수 JVM 테스트(`StudyStatsTest`)로 날짜 경계·빈 날 0 채우기·streak·정답률·빈 데이터를 고정하고, 저장 경로는 `StudyLogRoomTest`가 실제 SQLite에서 날짜별 누적을 확인합니다.
- 복습 주기 규칙은 순수 JVM 테스트(`ReviewSchedulerTest`)로 간격·숙련도·`Asia/Seoul` 날짜 경계·오늘 복습 대상 필터링을 고정하고, 저장소 경로는 `ReviewRoomTest`가 실제 SQLite에서 확인합니다.
- 문자열 리소스는 `StringsResourceParityTest`가 `values/strings.xml`과 `values-en/strings.xml`의 키 집합·포맷 인자 일치, 빈 값·영어 문구 속 한글, `locales_config.xml`·매니페스트 연결을 소스 XML에서 검사합니다.
- `EnglishResourcesTest`(`qualifiers = "en"`)·`KoreanResourcesTest`(`qualifiers = "ko"`)는 Robolectric으로 실제 리소스 해석을 확인합니다. 이를 위해 `app/build.gradle.kts`의 `testOptions.unitTests.isIncludeAndroidResources = true`가 켜져 있으니 끄지 마세요.
- 퀴즈 입력 방식 저장은 SharedPreferences를 쓰므로 `QuizInputModeStoreTest`가 Robolectric으로 실제 저장·복원(deprecated 값 fallback 포함)을 확인합니다. 스펠링 규칙·힌트·예문 가리기는 순수 JVM 테스트(`SpellingRulesTest`)로 검증합니다.
- 학습자 프로필은 `LearnerProfileStoreTest`가 가짜 사진 저장소(`LearnerPhotoFiles`)로 이름 저장·사진 교체·삭제 순서와 자르기 값 전달을, `LearnerPhotoFilesTest`가 실제 파일로 512×512 자르기·고유 파일명·삭제를 확인합니다. 사진 자르기 계산은 `LearnerPhotoCropTest`가 기본·확대·끝까지 민 위치·범위 제한·화면에 그리는 영역과 자르는 영역의 일치를 확인합니다.
- 클립보드 JSON 파서는 `ClipboardWordParserTest`가 코드펜스 제거·필수 키·비문자열 값·주변 텍스트 무시를 확인합니다. 파서가 Android 표준 `org.json`을 쓰므로 이 테스트도 Robolectric으로 돌립니다.

---

## 7. 릴리스 · 커밋

- 버전은 SemVer입니다. 기능 추가는 MINOR, 버그 수정은 PATCH, 첫 MVP가 `0.0.1`입니다.
- `v*` 태그를 푸시하면 `.github/workflows/vocabook-release-apk.yml`이 `testDebugUnitTest assembleRelease`를 실행하고 서명 APK를 Release에 첨부합니다.
- 서명에는 저장소 Secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`가 필요합니다. 키스토어 파일(`*.jks`)과 비밀번호는 절대 커밋하지 않습니다(`.gitignore`에 등록됨).
- 커밋은 목적 단위로 나누고, 커밋 메시지는 `feat:`, `fix:`, `docs:`, `test:`, `chore:` 접두사를 씁니다.

---

## 8. 퀴즈 입력 방식 · 스펠링 정책

- 답 입력 방식은 `QuizInputMode.MultipleChoice`(4지선다) / `QuizInputMode.Spelling`(스펠링 입력)이고, 사용자가 홈·단어장 상세에서 고른 값을 `data/QuizInputModeStore`(SharedPreferences `vocabook_settings` / 키 `quiz_input_mode`)에 저장합니다. ViewModel은 `VocabookUiState.quizInputMode`로 읽고 `setQuizInputMode()`로 저장합니다. 저장 값의 문자열은 `QuizInputMode.storageValue` 하나만 쓰고, 모르는 값은 `MultipleChoice`로 돌아갑니다.
- 최소 단어 수는 방식마다 다릅니다. 4지선다는 `QuizEngine.MIN_WORDS`(4), 스펠링은 `QuizEngine.MIN_SPELLING_WORDS`(1)이며, 스펠링은 뜻이 비어 있는 단어를 문제에서 뺍니다.
- 스펠링 채점은 `SpellingRules.normalize()`를 거칩니다. 대소문자·앞뒤 공백·연속 내부 공백은 무시하고, 하이픈·아포스트로피·글자 사이 공백은 철자의 일부로 봐 오답 처리합니다. 정책을 바꾸면 같은 커밋에서 `SpellingRulesTest`를 고칩니다.
- 힌트는 `QuizEngine.useHint()`가 `QuizSession.hinted`·`hintedCount`를 올리고, `SpellingRules.hint()`가 `v _ _ _ _ _ _ _ _ _` 형태의 문자열을 만듭니다(화면에서는 `FontFamily.Monospace`). **힌트를 쓴 문제는 철자를 맞혀도 `correctCount`에 들어가지 않으며 오답 노트에도 기록하지 않습니다.** 힌트를 쓰고 틀리면 오답이므로 `recordWrongAnswer`에 입력한 철자를 남깁니다. 이 정책은 `QuizEngineTest`(submitSpelling·useHint)에서 검증합니다.
- 스펠링 문제의 예문은 `SpellingRules.maskTermInExample()`로 정답 단어를 `___`로 가린 뒤 보여 주고, 정답 철자는 제출 후 피드백에서만 드러냅니다.
- 정답/오답/힌트 미인정 피드백과 결과 화면(점수·정확도·재시도)은 두 방식이 같은 컴포저블을 쓰며, 결과 화면에는 힌트를 쓴 문제 수를 따로 안내합니다.
- 오답 노트의 집중 복습은 지금은 4지선다로 고정입니다(오답 노트 화면에 방식 선택이 없음). 방식 선택을 복습에도 넓히려면 이슈로 먼저 제안합니다.

---

## 9. 복습 주기(SRS) · 오늘의 복습

- 규칙은 `domain/ReviewScheduler.kt` 하나에 있습니다. `ReviewState`(`nextReviewAt`·`intervalDays`·`masteryLevel`·`lastReviewedAt`)와 `ReviewResult`(`Forgot`·`Hinted`·`Remembered`)를 받아 다음 `ReviewState`를 돌려주는 순수 함수 `schedule(current, result, now, zoneId)`가 중심입니다. 시간(`now: Long`)과 시간대(`ZoneId`, 기본 `ZoneId.systemDefault()`)를 인자로 받으므로 테스트는 `Asia/Seoul`을 고정해 검증합니다(`ReviewSchedulerTest`).
- 간격 단계는 `INTERVAL_STEPS_DAYS = [1, 3, 7, 14, 30, 60]`일이고 `masteryLevel` 0~6과 1:1입니다.
  - `외웠어요`·퀴즈 정답·집중 복습 정답 → `Remembered`: 숙련도 +1(최대 6), 그 단계의 간격으로 다음 복습일 지정.
  - `다시 볼래요`·퀴즈 오답 → `Forgot`: 간격 1일, 숙련도 -1(0 아래로는 안 내려감).
  - 스펠링에서 **힌트를 쓰고 맞힌 답** → `Hinted`: 점수에 넣지 않는 답이므로 숙련도는 그대로 두고 내일(1일) 다시 냅니다. 오답 노트에도 넣지 않습니다(§8 정책과 같음).
  - 새 단어를 처음 평가하면 1일 간격, 즉 **다음날 복습**으로 시작합니다.
- 날짜 경계는 기기 시간대의 **자정**입니다. `next_review_at`에는 복습 예정일의 자정(epoch millis)을 저장하고, `isDue`는 `next_review_at <= 오늘 자정`으로 판단합니다. 그래서 23시 59분에 외워도 다음 복습일은 내일 자정이고, 예정일이 지난 단어는 하루가 지나도 계속 오늘의 복습 대상으로 남습니다. 날짜 계산은 `LocalDate.plusDays()` + `atStartOfDay(zoneId)`로 해 DST가 있는 시간대도 어긋나지 않습니다.
- `next_review_at = 0`은 “바로 복습 가능”입니다. 마이그레이션된 기존 단어와 새로 추가·가져온 단어가 여기에 해당해 첫 오늘의 복습 대상이 됩니다.
- `VocabookUiState.reviewDueBefore`가 오늘 자정을 들고 있고, `dueReviewWords`/`dueReviewCount`가 그 기준으로 단어를 거릅니다. `VocabookViewModel.refreshReviewWindow()`가 앱이 화면을 처음 그릴 때 기준일을 다시 잡습니다.
- 홈의 **오늘의 복습** 카드는 `오늘 복습할 단어 N개`와 `복습 시작` 버튼을 보여 주고, 0개면 `오늘 복습할 단어가 없어요`를 보여 줍니다. `복습 시작`은 `VocabookRepository.dueWords(오늘 자정)`로 예정 시각이 이른 순서의 플래시카드(`Screen.DailyReview`, `FlashcardSession.reviewMode = true`)를 엽니다. 평가할 때마다 `recordReview()`가 일정을 갱신하고, 마지막 카드 뒤에는 홈으로 돌아갑니다.
- 플래시카드·4지선다·스펠링·집중 복습의 평가는 모두 `VocabookRepository.recordReview(wordId, result)`를 거칩니다. 일정을 직접 만지지 말고 이 함수를 쓰세요.
- 단어장 상세의 단어 행은 `ReviewScheduler.daysUntilReview()`로 `오늘 복습` / `N일 뒤 복습`을 표시합니다.

---

## 10. 학습 통계 대시보드

- 규칙은 `domain/StudyStats.kt` 하나에 있습니다. `StudyLog` 목록 + 현재 시각(`now`) + `ZoneId` + 그래프 구간(7·30일)을 받아 `StudySummary`(일별 학습량·전체/최근 7일 정답률·streak·총 학습일)를 돌려주는 순수 함수 `build()`가 중심입니다.
- 날짜는 기기 시간대의 로컬 날짜(`yyyy-MM-dd`, `LocalDate.toString()`)입니다. `study_logs.date`도 같은 문자열이라 사전순이 날짜순입니다.
- 그래프는 **오늘을 포함한 최근 7일/30일**이고, 기록이 없는 날은 0으로 채웁니다. 오늘 아직 학습하지 않았으면 오늘 막대가 0입니다. 막대 높이는 `푼 문제 + 본 플래시카드`(`StudyLog.studyAmount`)입니다.
- **streak 정책**: 오늘 기록이 있으면 오늘부터, 없으면 어제부터 하루씩 거슬러 올라가며 기록이 있는 날을 셉니다. 오늘 아직 학습하지 않아도 어제까지 이어졌으면 끊지 않고(자정 전에 학습하면 이어짐), 오늘도 어제도 기록이 없으면 0입니다. 정책을 바꾸면 `StudyStatsTest`를 같은 커밋에서 고칩니다.
- 정답률은 `정답 수 * 100 / 푼 문제 수`의 내림 정수입니다(퀴즈 결과 화면과 같은 계산). 힌트를 쓰고 맞힌 답은 퀴즈 점수 규칙과 같이 `questions_correct`에 넣지 않습니다.
- 저장 시점은 **판을 마칠 때 한 번**입니다. 퀴즈·집중 복습은 `advanceQuiz()`/`advanceWrongReview()`가 마지막 문제에서 `Finished`로 넘어갈 때 `StudyStatsRepository.recordQuizSession(total, correctCount)`, 플래시카드·오늘의 복습은 `markFlashcard()`가 마지막 카드에서 `recordFlashcardSession(본 카드 수, 새로 외운 수)`를 부릅니다. 문제별로 저장하지 않습니다.
- 대시보드는 홈의 `학습 통계` 카드에서 `Screen.Stats`로 열고, `7일/30일` 전환은 `VocabookViewModel.setStatsRange()`가 `StudySummary`를 다시 계산합니다. 기록이 전혀 없으면(`hasStudyData = false`) 빈 상태 안내를, 그 밖에는 일별 막대 그래프(Compose `Canvas`)·정답률·streak·총 학습일·단어장별 암기율을 보여 줍니다.
- 차트는 외부 라이브러리 없이 `Canvas`에 막대를 직접 그립니다. 문구는 모두 `values/strings.xml`의 `stats_*`입니다.

---

## 11. 다국어(한국어 · 영어) 규칙

- 기준 문자열은 `app/src/main/res/values/strings.xml`(한국어)이고, 영어는 `values-en/strings.xml`에 **모든 키를 1:1로** 둡니다. 한쪽에만 키를 추가하면 `StringsResourceParityTest`가 실패합니다.
- 포맷 인자는 두 파일에서 개수·순서·타입이 같아야 합니다(`%1$d`, `%1$s`, `%1$d%%`). 영어에서 어순이 달라지면 인자 순서를 바꾸지 말고 위치 지정자(`%2$d` …)를 그대로 쓰면서 문장만 재배치합니다. 예: `wrong_notes_clear_confirm_body_deck`는 한국어가 `%1$s`(단어장 이름)·`%2$d`(개수)이므로 영어도 같은 번호를 씁니다.
- 직역 대신 화면에서 자연스러운 영어를 씁니다(`외웠어요` → `Got it`, `다시 볼래요` → `Review again`, `오답 노트` → `Missed words`). `StringsResourceParityTest.flashcardActionsUseNaturalEnglish`가 대표 문구를 고정합니다.
- 앱은 로케일을 강제하지 않습니다. `res/xml/locales_config.xml`의 `ko`·`en`과 매니페스트 `android:localeConfig`로 Android 13+ 앱별 언어 설정만 지원하고, 그 밖의 기기 언어는 기본값(한국어)으로 보입니다.
- 날짜·요일은 화면 로캘을 따릅니다. 오답 날짜는 `date_pattern` 리소스(한국어 `yyyy.MM.dd`, 영어 `MMM d, yyyy`)로, 통계 요일 머리글은 `DateTimeFormatter.ofPattern("E", 로캘)`로 만듭니다. `Locale.KOREAN` 같은 고정 로캘을 코드에 다시 넣지 마세요.
- `ScreenHeader` 제목, 홈 학습 카드, 단어장 상세 액션 버튼(플래시카드·퀴즈·CSV), 플래시카드 평가 버튼, 통계 칩처럼 두 칸으로 나뉜 UI는 영어 문구가 길어질 수 있으므로 `maxLines`·`overflow = TextOverflow.Ellipsis`·`weight`·`contentPadding`을 함께 확인합니다.
- 처음 실행 때 넣는 기초 단어장 4권의 이름은 `starter_deck_animals_nature`·`starter_deck_school_family`·`starter_deck_food_home`·`starter_deck_actions_colors_feelings` 리소스를 기기 언어에 맞춰 쓰고, 단어 뜻(한국어)·예문(영어)·메모는 학습 콘텐츠이므로 두 언어가 같습니다.
- TTS 발음은 학습 대상이 영어이므로 UI 언어와 무관하게 `Locale.US`를 씁니다.

---

## 12. 학습자 프로필 (사진 · 이름)

- 혼자 쓰는 단어장이라 프로필은 하나입니다. 이름과 사진 경로는 `data/LearnerProfileStore.kt`의 `SharedPreferencesLearnerProfileStore`가 `SharedPreferences`(`vocabook_prefs`, 키 `learner_name`·`learner_photo_path`)에 저장하고, 사진 파일은 `filesDir/vocabook_profile/`에 둡니다.
- 사진은 저장소 권한 없이 안드로이드 사진 선택기(`ActivityResultContracts.PickVisualMedia`)로 고르고, 고른 Uri는 `FileLearnerPhotoFiles.import()`가 **자르기 값(`PhotoCropTransform`)이 가리키는 정사각형**을 잘라 512×512 JPEG로 저장합니다(EXIF 회전은 자르기 전에 픽셀에 반영). 자르기 전 원본은 긴 변 `LearnerPhotoCrop.SOURCE_MAX_SIZE`(1536px)로 줄여 읽어 최대 4배 확대한 부분도 원본 픽셀에 가깝게 나오고, 메모리도 적게 씁니다. 저장할 때마다 `File.createTempFile()`로 새 이름을 쓰므로 같은 경로의 이전 이미지가 다시 그려지는 캐시 문제가 없고, 사진을 바꾸거나 `clearPhoto()`하면 이전 파일을 지웁니다.
- 사진 옮기기·확대 계산은 `data/LearnerPhotoCrop.kt`의 `LearnerPhotoCrop` 하나에 있습니다. `PhotoCropTransform(zoom, offsetX, offsetY)`은 **화면 크기·사진 해상도와 무관한 상대값**(zoom 1~4배, offset -1~1)이라 미리보기에서 맞춘 값을 저장할 때 읽는 큰 사진에 그대로 쓸 수 있습니다. `applyGesture()`가 제스처 한 번을 새 값으로 바꾸고(손가락 아래 지점 유지·사진 밖으로 나가지 않게 제한), `cropRect()`가 원본에서 잘라 낼 정사각형을, `cropSquareBitmap()`이 실제 비트맵을 만듭니다. 자르는 모양이 정사각형이고 화면에는 그 정사각형에 내접하는 원을 그려 실제 원형 아바타에서 잘리는 부분(네 모서리)을 어둡게 보여 줍니다.
- 자르기 화면은 `ui/VocabookApp.kt`의 `LearnerPhotoCropDialog`·`LearnerPhotoCropViewport`입니다. 사진을 고르면 바로 열리고, `detectTransformGestures`로 드래그·핑치(1~4배)를 받아 `applyGesture()`에 넘깁니다. `Canvas`에 사진을 그리고 원 밖은 반투명 검정으로, 원 테두리는 흰 선으로 그립니다. `초기화`는 `PhotoCropTransform()`으로 되돌리고, `적용`은 자른 결과를 아바타 미리보기로 보여 줍니다(프로필 다이얼로그의 **자르기·위치 조절** 버튼으로 다시 열 수 있습니다).
- 사진 디코드는 `decodeBounded()`가 맡습니다. 크기만 재는 첫 디코드(`inJustDecodeBounds = true`)에서 `BitmapFactory.decodeStream()`은 **실기기에서 늘 `null`을 돌려주고** `outWidth`·`outHeight`만 채우므로, 그 반환값을 "읽지 못했다"로 보면 안 됩니다. 스트림을 열었는지와 채워진 크기로만 판단하고, Robolectric은 그 자리에서 더미 Bitmap을 돌려줘 버그를 가리므로 `LearnerPhotoFilesTest`가 실기기 동작을 흉내 내는 디코드 함수로 이 규칙을 확인합니다.
- 화면은 `VocabookUiState.learnerName`(문자열)과 `VocabookViewModel.learnerPhoto`(`ImageBitmap?`)를 씁니다. `model/`은 androidx를 모르므로 Bitmap은 ui 계층(ViewModel)에만 두고, `VocabookApp`·`MainActivity`가 `ImageBitmap`을 받아 그립니다. 사진 디코드는 IO 디스패처에서 한 번만 하고, 자르기 화면의 원본은 `decodeLearnerPhotoPreview()`로 고른 Uri를 줄여 읽습니다.
- 이름이 비어 있으면 홈 카드가 `학습자 프로필 설정`, 설정돼 있으면 `○○님의 단어장`(`profile_greeting`)입니다. 이름은 퀴즈 결과(`quiz_result_title_named`·`quiz_result_perfect_named` 등)와 플래시카드 완료 화면(`flashcard_result_title_named`·`flashcard_result_praise_named`)에서만 불리며, 빈 이름이면 기존 일반 문구를 그대로 씁니다.
- 플래시카드는 마지막 카드를 넘기면 `Screen.FlashcardResult`(완료 화면)로 바뀌고, 끝난 판은 `uiState.flashcard`에 그대로 남겨 본 카드 수·새로 외운 수를 보여 줍니다. 뒤로 가기는 `goBack()`이 그 판의 단어장 상세(없으면 홈)로 돌려보냅니다.
- 프로필 저장은 `VocabookViewModel.saveLearnerProfile(name, pickedPhoto, removePhoto, crop)` 하나로 처리합니다(사진 읽기 실패 시 이름만 저장하고 `Notice.ProfilePhotoFailed`).

---

## 13. 단어 추가 팝업 · 클립보드 JSON

- 단어 추가 팝업(`ui/VocabookApp.kt`의 `WordEditorDialog`)은 **새 단어(`word == null`)로 처음 열릴 때 한 번만** 클립보드를 읽어, 아래 JSON이 있으면 영단어·뜻·예문·메모를 미리 채웁니다. 기존 단어 수정에는 읽지 않습니다(수정 중인 값이 덮이면 안 됨).

  `{"word": "resilient", "meaning": "회복력 있는", "example": "She is resilient.", "memo": "형용사"}`

- 파싱 규칙은 `domain/ClipboardWordParser` 하나에 있습니다. 앞뒤 공백을 지우고 마크다운 코드펜스(`json` 표시가 붙은 것 포함)를 벗긴 뒤, JSON **객체**이고 `word`·`meaning`이 비어 있지 않은 문자열일 때만 값을 돌려줍니다. `example`·`memo`는 선택(없거나 문자열이 아니면 빈 문자열)이고, 일반 텍스트·배열·다른 구조·필수 키 누락은 `null`로 조용히 무시합니다.
- 채웠을 때만 입력칸 위에 `word_editor_clipboard_filled`(`클립보드 JSON에서 불러왔어요` / `Filled from clipboard JSON`) 한 줄을 보여 줍니다. `비우기` 버튼은 두지 않습니다.
- 클립보드 읽기는 `ui/VocabookApp.kt`의 `readClipboardText()`가 Android `ClipboardManager`로 합니다. Android 12+에서는 앱이 화면에 떠 있을 때만 읽을 수 있어 팝업이 그려지는 시점에 한 번 읽고, 시스템이 "붙여넣음" 안내를 한 번 띄울 수 있습니다. 읽은 내용은 기기 밖으로 보내지 않습니다.
- `org.json`은 Android 표준 라이브러리라 `domain/`이 android·androidx를 import하지 않는 규칙에는 걸리지 않지만, 순수 JVM에는 없으므로 `ClipboardWordParserTest`는 Robolectric으로 실행합니다.
