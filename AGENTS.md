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
| 버전 | `versionCode` 1 / `versionName` `0.0.1` (기본값, `-PversionCode` / `-PversionName`으로 덮어씀) | `app/build.gradle.kts` |
| 데이터 | Room 2.8.5 + KSP 2.3.15, DB `vocabook.db`, 테이블 `decks` · `words` · `wrong_answers` (버전 2), 스키마 `app/schemas` | `data/local/VocabookDatabase.kt` |
| 음성 | Android `TextToSpeech`(Locale.US) — 플래시카드 발음 | `ui/VocabookApp.kt` |
| 테스트 | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — JVM 테스트 77개, 모두 `app/src/test` | `gradle/libs.versions.toml` |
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
│   ├── CsvCodec.kt            # CSV 파서/포매터 (따옴표·줄바꿈·BOM·헤더 별칭)
│   ├── QuizEngine.kt          # 4지선다·스펠링 문제 생성, 채점(힌트 포함), 다음 문제
│   ├── SpellingRules.kt       # 스펠링 정규화·채점, 첫 글자 힌트, 예문 속 정답 가리기
│   └── WrongAnswerRules.kt    # 오답 기록·누적·해제, 정렬, 집중 복습 문제 고르기
├── data/
│   ├── VocabookRepository.kt  # 인터페이스 + DefaultVocabookRepository + Entity↔Model 매퍼
│   ├── QuizInputModeStore.kt  # 퀴즈 입력 방식 선택을 SharedPreferences에 저장·복원
│   └── local/
│       ├── DeckEntity.kt      # decks 테이블
│       ├── WordEntity.kt      # words 테이블
│       ├── WrongAnswerEntity.kt # wrong_answers 테이블(단어당 한 행)
│       ├── DeckDao.kt         # 단어장 CRUD
│       ├── WordDao.kt         # 단어 CRUD·암기 상태·Flow 관찰
│       ├── WrongAnswerDao.kt  # 오답 기록 조회·누적·해제
│       └── VocabookDatabase.kt# @Database v2, MIGRATION_1_2, 첫 실행 샘플 단어장 시드
└── ui/
    ├── VocabookApp.kt         # 홈·단어장 상세·플래시카드·퀴즈·오답 노트 화면과 다이얼로그
    ├── VocabookViewModel.kt   # 화면 상태(StateFlow)와 사용자 동작
    └── theme/Theme.kt         # Material 3 색·테마
```

---

## 3. 계층 규칙

1. **`model/`과 `domain/`에는 `android`, `androidx` import를 넣지 않습니다.** 순수 Kotlin이어야 JVM 테스트가 빠르고, UI 없이 규칙을 검증할 수 있습니다.
2. `model/`은 데이터와 화면 상태만 담고, 저장소나 Android API를 알지 못합니다. 사용자에게 보여 줄 문자열(리소스 id 포함)도 넣지 않습니다.
3. `domain/`은 입력을 받아 결과를 돌려주는 규칙만 담습니다. `CsvCodec`은 `String` ↔ `CsvWordRow`, `QuizEngine`은 `List<Word>` → `List<QuizQuestion>`·채점된 `QuizSession`, `SpellingRules`는 `String` → 정규화된 철자·힌트·가려진 예문, `WrongAnswerRules`는 `WrongAnswer?` + 단어 id → 갱신된 `WrongAnswer`처럼 값만 주고받습니다. 화면에 보여 줄 날짜 형식 같은 표현도 `ui/`에 둡니다.
4. `data/`만 Room을 압니다. 화면은 `VocabookRepository` 인터페이스만 사용하고 DAO를 직접 호출하지 않습니다.
5. `ui/`는 `VocabookUiState` 하나를 그리고, 사용자 동작은 `VocabookViewModel`의 함수로 올려 보냅니다. 화면에서 DB·파일을 직접 만지지 않습니다(SAF 입출력만 예외적으로 Compose에서 처리하고, CSV 변환은 `CsvCodec`·저장소에 맡깁니다).
6. 모든 사용자 노출 문구는 `res/values/strings.xml`에 두고 `stringResource()`로 참조합니다. ViewModel과 model에는 한국어 문구를 하드코딩하지 않습니다.
7. 화면 전환은 `Screen` sealed interface를 `when`으로 분기하고, 뒤로 가기는 `VocabookViewModel.goBack()`이 화면별 목적지를 정합니다.

---

## 4. DB 스키마 (버전 2)

`vocabook.db` — `app/schemas/me.blog.korn123.vocabook.data.local.VocabookDatabase/`에 버전별 JSON(`1.json`, `2.json`)으로 내보냅니다.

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

- 인덱스: `index_words_deck_id`, `index_words_deck_id_term`(UNIQUE) — 같은 단어장 안에서 같은 철자의 단어는 한 번만 저장합니다.
- 처음 실행할 때 `SeedCallback`이 `기초 필수 영단어` 단어장과 샘플 10개를 넣습니다. 앱을 지웠다 다시 설치하지 않는 한 다시 넣지 않습니다.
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
- 버전 1 → 2: `MIGRATION_1_2`가 `wrong_answers`와 인덱스를 만들고 기존 단어장·단어는 그대로 둡니다. `WrongAnswerMigrationTest`가 버전 1 스키마를 만든 뒤 Room으로 열어 스키마 검증과 CASCADE를 확인합니다.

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

- Room DAO 테스트는 Robolectric으로 실제 SQLite를 씁니다(`@RunWith(RobolectricTestRunner::class)`). 마이그레이션 테스트도 같은 JVM 테스트에서 돌립니다(`WrongAnswerMigrationTest`).
- 새 규칙(CSV·퀴즈·오답·저장소)에는 같은 커밋에 단위 테스트를 추가합니다. 현재 JVM 테스트는 77개입니다.
- 퀴즈 입력 방식 저장은 SharedPreferences를 쓰므로 `QuizInputModeStoreTest`가 Robolectric으로 실제 저장·복원(deprecated 값 fallback 포함)을 확인합니다. 스펠링 규칙·힌트·예문 가리기는 순수 JVM 테스트(`SpellingRulesTest`)로 검증합니다.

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
