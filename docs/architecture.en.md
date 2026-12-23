**English** | [한국어](architecture.ko.md) | [README](../README.md)

# Architecture & Database

## 1. Project overview

- A single **`:app` module** split into four packages — `ui` / `domain` / `data` / `model` — in an MVVM structure.
- The launcher app name is `단어장` in Korean and `VocaBook` in English.
- Screen state has one source of truth (SSOT): `StateFlow<VocabookUiState>` in `VocabookViewModel`. The UI reads the state and only reports upward through callbacks.
- DI is **manual**, wired by `VocabookApplication`. There is no server, no account, and no network: every word, miss, review schedule, and study record stays in the on-device Room DB, while the quiz answer type, the learner profile (name and photo path), and the starter-deck seed flag live in `SharedPreferences` and an app-internal photo file.

## 2. Tech stack

| Item | Actual value | Source file |
| --- | --- | --- |
| Language | Kotlin 2.4.21 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM `2026.09.00`), Material 3 `1.4.0`, `material-icons-extended` `1.7.8` | `gradle/libs.versions.toml` |
| AndroidX | `core-ktx` 1.16.0, `activity-compose` 1.13.0, `lifecycle-*` 2.11.0 | `gradle/libs.versions.toml` |
| Architecture | `AndroidViewModel` + `StateFlow<VocabookUiState>` one-way data flow, single `:app` module | `ui/VocabookViewModel.kt` |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 | `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts` |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 | `app/build.gradle.kts` |
| Namespace | `me.blog.korn123.vocabook` (same for `applicationId`) | `app/build.gradle.kts` |
| Version | `versionCode` 11 / `versionName` `v0.10.0` (override with `-PversionCode` / `-PversionName`) | `app/build.gradle.kts` |
| Data | Room 2.8.5 + KSP 2.3.15, DB `vocabook.db`, version 4, tables `decks` · `words` · `wrong_answers` · `study_logs` | `data/local/VocabookDatabase.kt` |
| Starter-deck seed | 4 decks × 25 words = 100 words, `SeedCallback.onCreate` on a fresh install and `StarterDeckSeeder` on an update | `data/local/StarterDeckContent.kt`, `data/local/StarterDeckSeeder.kt` |
| Settings | `SharedPreferences` `vocabook_settings` (key `quiz_input_mode`), `vocabook_prefs` (keys `learner_name` · `learner_photo_path` · `starter_decks_100_seeded`) | `data/QuizInputModeStore.kt`, `data/LearnerProfileStore.kt`, `data/local/StarterDeckSeeder.kt` |
| Profile photo | Android photo picker (`PickVisualMedia`) → drag and 1\~4× pinch crop → 512×512 JPEG in `filesDir/vocabook_profile/` | `data/LearnerProfileStore.kt`, `data/LearnerPhotoCrop.kt`, `ui/VocabookApp.kt` |
| Clipboard JSON | Android standard `org.json` turns clipboard text into a word draft (code fence stripped, required keys checked) | `domain/ClipboardWordParser.kt` |
| Speech | Android `TextToSpeech` (`Locale.US`, rate 0.9) for flashcard pronunciation | `ui/VocabookApp.kt` |
| Languages | Korean `values/` (default) · English `values-en/` 1:1, per-app language (Android 13+) `res/xml/locales_config.xml` (`ko`·`en`) + manifest `android:localeConfig` | `app/src/main/res/values*/strings.xml`, `app/src/main/AndroidManifest.xml` |
| Tests | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — 198 JVM `@Test` methods (24 classes in 22 files), all in `app/src/test` | `gradle/libs.versions.toml` |
| CI | GitHub Actions — tests, signed APK build, and release attachment on `v*` tags | `.github/workflows/vocabook-release-apk.yml` |
| License | GPL-3.0 | `LICENSE` |

## 3. Repository layout

```text
vocabook/
├── app/
│   ├── build.gradle.kts                     # app module (SDK, release signing, version, dependencies)
│   ├── proguard-rules.pro
│   ├── schemas/
│   │   └── me.blog.korn123.vocabook.data.local.VocabookDatabase/
│   │       ├── 1.json                       # version 1 · decks · words
│   │       ├── 2.json                       # version 2 · wrong_answers added (MIGRATION_1_2)
│   │       ├── 3.json                       # version 3 · 4 schedule columns on words (MIGRATION_2_3)
│   │       └── 4.json                       # version 4 · study_logs added (MIGRATION_3_4)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # links android:localeConfig
│       │   ├── java/me/blog/korn123/vocabook/  # see section 4
│       │   └── res/                         # strings.xml (ko/en), icons, theme, xml/locales_config.xml
│       └── test/java/me/blog/korn123/vocabook/
│           ├── ClipboardWordParserTest.kt   # (14) code fence, required keys, non-string values, trailing text
│           ├── CsvCodecTest.kt              # (9) CSV parsing/formatting, quotes, BOM, header aliases
│           ├── LearnerPhotoCropTest.kt      # (16) default, zoom, offsets to the edge, limits, preview matches crop
│           ├── LearnerPhotoFilesTest.kt     # (10) real 512×512 crop, unique file names, deletion, device-like decode
│           ├── LearnerProfileStoreTest.kt   # (9) name save, photo replace, removal order, crop passed through
│           ├── LocalizedResourcesTest.kt    # (8) EnglishResourcesTest · KoreanResourcesTest — locale selection
│           ├── QuizEngineTest.kt            # (24) question generation, duplicate choices, grading, hints, results
│           ├── QuizInputModeStoreTest.kt    # (5) answer-type storage and restore
│           ├── ReviewMigrationTest.kt       # (1) 2 → 3 migration
│           ├── ReviewRoomTest.kt            # (6) review schedule persistence on Robolectric
│           ├── ReviewSchedulerTest.kt       # (11) intervals, mastery, date boundary, due selection
│           ├── SpellingRulesTest.kt         # (17) grading, hint, example masking
│           ├── StarterDeckContentTest.kt    # (6) 4 decks × 25 words, unique spellings, content rules
│           ├── StarterDeckSeedTest.kt       # (11) empty DB, missing decks, flag, retry + StarterDeckSeedCallbackTest (fresh install)
│           ├── StringsResourceParityTest.kt # (6) keys, format arguments, locales_config
│           ├── StudyLogMigrationTest.kt     # (1) 3 → 4 migration
│           ├── StudyLogRoomTest.kt          # (9) per-date accumulate upsert
│           ├── StudyStatsTest.kt            # (13) chart windows, streak, accuracy
│           ├── VocabookRoomTest.kt          # (6) deck/word CRUD, UNIQUE, CASCADE
│           ├── WrongAnswerMigrationTest.kt  # (1) 1 → 2 → 3 → 4 path
│           ├── WrongAnswerRoomTest.kt       # (8) missed-words persistence on Robolectric
│           └── WrongAnswerRulesTest.kt      # (7) accumulation, release, ordering, review targets
├── docs/                                    # canonical documents (1:1 English/Korean pairs)
│   ├── study-guide.ko.md / study-guide.en.md # Study Guide
│   ├── srs-and-stats-rules.ko.md / .en.md   # SRS & Stats Rules
│   ├── architecture.ko.md / architecture.en.md # Architecture & Database (this document)
│   ├── release-history.ko.md / release-history.en.md # Release History
│   └── images/                              # README screenshots (deck detail, flashcards and more; Korean/English)
├── gradle/
│   ├── libs.versions.toml                   # dependency version catalogue
│   └── wrapper/gradle-wrapper.properties (+ gradle-wrapper.jar)
├── .github/workflows/vocabook-release-apk.yml # release APK build and publication
├── AGENTS.md                                # SSOT rules and working conventions for AI coding agents
├── README.md                                # README (English)
├── README_ko.md                             # README (Korean)
├── LICENSE                                  # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

- Tests live only in `app/src/test` (JVM). There is no `app/src/androidTest` source set and no Compose UI tests.
- The schema JSON is exported to `app/schemas` by KSP's `room.schemaLocation`; a DB change adds a new `N+1.json` in the same commit.

## 4. Package structure

```text
app/src/main/java/me/blog/korn123/vocabook/
├── VocabookApplication.kt      # manual DI entry point (Room DB → Repository)
├── MainActivity.kt             # Compose entry point, ViewModel callback wiring
├── model/
│   └── VocabookModels.kt       # Deck, Word, WrongAnswer, WrongNote, DeckSummary, Screen (sealed interface),
│                               #   FlashcardSession, QuizInputMode, QuizQuestion, QuizSession, QuizAnswerOutcome,
│                               #   QuizState, WrongReviewState, ImportSummary, Notice, VocabookUiState
├── domain/                     # pure Kotlin rules (no Android dependency)
│   ├── ClipboardWordParser.kt  # clipboard JSON → word draft (strip code fence, check required keys, reject trailing text)
│   ├── CsvCodec.kt             # CSV parser/formatter (quotes, line breaks, BOM, header aliases)
│   ├── QuizEngine.kt           # multiple-choice and spelling question building, grading (hints included), advancing
│   ├── ReviewScheduler.kt      # review interval, mastery, date boundary (ZoneId), due selection
│   ├── SpellingRules.kt        # spelling normalisation and grading, first-letter hint, example masking
│   ├── StudyStats.kt           # daily grouping, zero-filling empty days, streak, accuracy
│   └── WrongAnswerRules.kt     # miss recording, accumulation, release, ordering, focused-review targets
├── data/
│   ├── VocabookRepository.kt   # interface + DefaultVocabookRepository + Entity↔Model mappers
│   ├── StudyStatsRepository.kt # observe daily study logs, accumulate per round
│   ├── QuizInputModeStore.kt   # store and restore the quiz answer type in SharedPreferences
│   ├── LearnerProfileStore.kt  # learner profile (name, photo) — `vocabook_prefs` + copy/decode/delete in `filesDir/vocabook_profile/`
│   ├── LearnerPhotoCrop.kt     # move, 1\~4× zoom and square crop maths (`PhotoCropTransform`, `applyGesture`, `cropSquareBitmap`)
│   └── local/
│       ├── DeckEntity.kt       # decks table
│       ├── WordEntity.kt       # words table
│       ├── WrongAnswerEntity.kt # wrong_answers table (one row per word)
│       ├── StudyLogEntity.kt   # study_logs table (one row per date)
│       ├── DeckDao.kt          # deck CRUD
│       ├── WordDao.kt          # word CRUD, memorized flag, due lookup, Flow observation
│       ├── WrongAnswerDao.kt   # miss lookup, accumulation, release
│       ├── StudyLogDao.kt      # study log lookup, per-date accumulate (upsert)
│       ├── VocabookDatabase.kt # @Database v4, MIGRATION_1_2 · 2_3 · 3_4, seeds the four starter decks on a fresh install
│       ├── StarterDeckContent.kt # starter content: 4 decks × 25 = 100 words (`STARTER_DECKS`)
│       └── StarterDeckSeeder.kt  # fills in missing starter decks on an update (checked once by flag)
└── ui/
    ├── VocabookApp.kt          # home (profile card), deck detail, flashcard, completion, quiz, missed words, Today's review, study stats, dialogs (word editor, profile, crop)
    ├── VocabookViewModel.kt    # screen state (StateFlow) and user actions
    └── theme/Theme.kt          # Material 3 colours and theme

app/src/main/res/
├── values/strings.xml          # Korean (default) UI strings — the source of every key
├── values-en/strings.xml       # English UI strings — 1:1 with values (same keys and format arguments)
└── xml/locales_config.xml      # per-app language on Android 13+ (ko · en)
```

## 5. Layer rules

1. **`model/` and `domain/` must not import `android` or `androidx`.** Pure Kotlin keeps JVM tests fast and lets the rules be verified without a UI.
2. `model/` holds data and screen state only; it knows nothing about repositories or Android APIs, and it holds no user-facing strings (not even resource ids).
3. `domain/` holds only rules that take values and return values: `CsvCodec` (`String` ↔ `CsvWordRow`), `ClipboardWordParser` (clipboard `String?` → `ClipboardWord?`), `QuizEngine` (`List<Word>` → `List<QuizQuestion>` and a graded `QuizSession`), `SpellingRules` (`String` → normalised spelling, hint, masked example), `ReviewScheduler` (`ReviewState` + `ReviewResult` + now → the next `ReviewState`), `StudyStats` (`StudyLog` list + now → `StudySummary`), `WrongAnswerRules` (`WrongAnswer?` + word id → the updated `WrongAnswer`).
4. Only `data/` knows Room. Screens use the `VocabookRepository` interface and never call a DAO directly.
5. `ui/` draws one `VocabookUiState` and pushes user actions up to `VocabookViewModel` functions. Screens do not touch the DB or files directly; only SAF input/output is handled in Compose, and CSV conversion belongs to `CsvCodec` and the repository.
6. Every user-facing string lives in `res/values/strings.xml` (Korean) and is referenced with `stringResource()`. When you add or change a string, change `values-en/strings.xml` too, with **the same key and the same format arguments**.
7. Time- and date-dependent work goes through an injected `clock: () -> Long` and `ZoneId`, so tests can pin `Asia/Seoul` and a fixed instant.
8. Photos need `Bitmap` (`android.graphics`), so they never enter `model/` or `domain/`. The crop maths live in `data/LearnerPhotoCrop.kt`, decoding and saving in `data/LearnerProfileStore.kt`, and the screen-facing `ImageBitmap` is held by `ui/VocabookViewModel`. `ClipboardWordParser` uses the Android standard `org.json` but imports neither `android` nor `androidx`, so the `domain/` rule still holds (the pure JVM has no `org.json`, so `ClipboardWordParserTest` runs on Robolectric).

## 6. State management and navigation

- Screens are a `Screen` sealed interface: `Home`, `DeckDetail(deckId)`, `Flashcard(deckId?)`, `FlashcardResult`, `Quiz(deckId?)`, `DailyReview`, `WrongNotes(deckId?)`, `Stats`. A `null` `deckId` means every deck. `FlashcardResult` is the completion screen shown after a flashcard or Today's review round and draws the finished round (`uiState.flashcard`) to report the cards viewed and the newly memorized count.
- `VocabookApp` picks the screen with `when (state.screen)`, and `VocabookViewModel.goBack()` decides where back goes for each screen. The system back gesture is handled with `BackHandler`.
- `VocabookUiState` is built by `combine`-ing four flows — decks, words, missed answers, study logs — and derived values such as `dueReviewCount`, `allProgressFraction`, and the focused-review targets are computed as state extensions.
- Quizzes, focused review, and flashcards keep their progress in `QuizState` (Idle · InProgress · Finished · NotEnoughWords), `WrongReviewState`, and `FlashcardSession`, so leaving the screen ends that round.
- The learner name reaches the screens as `VocabookUiState.learnerName` (a string), and the profile photo as `VocabookViewModel.learnerPhoto` (`ImageBitmap?`). `model/` knows nothing of androidx, so decoding and holding the photo happen only in the `ui` layer, and the read runs once on the IO dispatcher.
- Snackbar messages travel as a `Notice` sealed value in the state; the screen shows it once and clears it with `consumeNotice()`.

## 7. Manual dependency injection

- `VocabookApplication` builds `vocabookRepository`, `studyStatsRepository`, `quizInputModeStore`, and `learnerProfileStore` once, with `by lazy`. Its `onCreate` also calls `StarterDeckSeeder.seedIfNeeded()` once on a `Dispatchers.IO` scope, which fills in starter decks an update install is missing.
- `VocabookViewModel` takes them from `application as VocabookApplication`, along with default arguments for `Random`, `clock`, and `zoneId`. Tests inject fake repositories and a fixed clock to verify rules without a UI.
- No DI framework such as Hilt or Dagger is used.

## 8. Room DB schema (v1 → v4)

`vocabook.db` — the schema is exported per version to `app/schemas/me.blog.korn123.vocabook.data.local.VocabookDatabase/`. The eight releases from `v0.3.0` to `v0.10.0` changed nothing in the schema, so it is still **version 4** (the starter decks, the profile, photo cropping, clipboard JSON, the launcher icon, and the app-name change all live outside Room).

### `decks` (version 1)

| Column | Type | Description |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | Deck id |
| `name` | TEXT NOT NULL | Deck name |
| `created_at` | INTEGER NOT NULL | Created time (epoch millis) |

### `words` (version 1, schedule added in version 3)

| Column | Type | Description |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | Word id |
| `deck_id` | INTEGER NOT NULL | `decks.id` FK, `ON DELETE CASCADE` |
| `term` | TEXT NOT NULL | English word |
| `meaning` | TEXT NOT NULL | Meaning |
| `example` | TEXT NOT NULL | Example (may be empty) |
| `memo` | TEXT NOT NULL | Memo (may be empty) |
| `is_memorized` | INTEGER NOT NULL | 0/1, the `Got it` state |
| `created_at` | INTEGER NOT NULL | Created time |
| `updated_at` | INTEGER NOT NULL | Last edited time |
| `next_review_at` | INTEGER NOT NULL DEFAULT 0 | Midnight of the due date (epoch millis). `0` = due right away |
| `review_interval_days` | INTEGER NOT NULL DEFAULT 0 | Current interval in days. `0` = not rated yet |
| `mastery_level` | INTEGER NOT NULL DEFAULT 0 | Mastery step (0\~6) |
| `last_reviewed_at` | INTEGER NOT NULL DEFAULT 0 | Last rated time |

- Indexes: `index_words_deck_id` and `index_words_deck_id_term` (UNIQUE) — a word with the same spelling is stored only once per deck.
- Due words come from `WordDao.getDue(dueBefore)`, which filters on `next_review_at <= today's midnight` (`ORDER BY next_review_at ASC, id ASC`).
- Editing a word leaves its schedule alone; only a flashcard or quiz rating changes it.
- Starter-deck seed: a fresh install gets the four starter decks (100 words in all) inserted as raw SQL by `SeedCallback.onCreate` (`insertStarterDecks`), which also turns on `starter_decks_100_seeded` in `vocabook_prefs`. An update install does not run `onCreate`, so `VocabookApplication.onCreate` calls `StarterDeckSeeder.seedIfNeeded()`; while the flag is off it compares the existing deck names, inserts only the missing decks, then sets the flag. Deleting or renaming a starter deck therefore does not bring it back on the next launch, and a failed insert is retried on the next run.
- Starter deck names come from the `starter_deck_*` resources in both `values` and `values-en`, so they follow the device language, while the meanings (Korean), examples (English), and memos are study content shared by both languages. The content lives only in `STARTER_DECKS` in `StarterDeckContent.kt`, and all 100 spellings are different (`StarterDeckContentTest`).

### `wrong_answers` (version 2)

| Column | Type | Description |
| --- | --- | --- |
| `word_id` | INTEGER PK | `words.id` FK, `ON DELETE CASCADE` — one row per word |
| `wrong_count` | INTEGER NOT NULL | Total misses (kept even after release) |
| `is_active` | INTEGER NOT NULL | 1 = waiting for review, 0 = released (done or cleared) |
| `last_wrong_answer` | TEXT NOT NULL | Last choice picked (empty string for a flashcard `Review again`) |
| `last_wrong_at` | INTEGER NOT NULL | Last miss time |
| `updated_at` | INTEGER NOT NULL | Last time the row changed |

- Index: `index_wrong_answers_is_active` — counting and filtering touch active misses only.
- Missing the same word again does not create a row; `WrongAnswerRules.record` updates `wrong_count`, `last_wrong_answer`, and `last_wrong_at`.

### `study_logs` (version 4)

| Column | Type | Description |
| --- | --- | --- |
| `date` | TEXT PK | Local date in the device zone, `yyyy-MM-dd` — one row per day |
| `questions_answered` | INTEGER NOT NULL | Questions answered that day (multiple choice, spelling, focused review) |
| `questions_correct` | INTEGER NOT NULL | Correct answers that counted that day (hinted answers excluded) |
| `flashcards_viewed` | INTEGER NOT NULL | Cards advanced that day (regular and Today's review) |
| `newly_memorized` | INTEGER NOT NULL | Cards newly marked `Got it` that day |
| `updated_at` | INTEGER NOT NULL | Last time the row was added to |

- At the end of each round `StudyLogDao.accumulate()` adds the values to that day's row with `INSERT … ON CONFLICT(date) DO UPDATE`.
- `date` is a string, so lexical ordering is date ordering, and `getSince(fromDate)` reads only the recent window.
- The table has no foreign key to words or decks, so deleting a deck keeps past study records.

### Migration history

| Version | Change | Test |
| --- | --- | --- |
| 1 → 2 | Create `wrong_answers` and the `is_active` index. Existing decks and words untouched | `WrongAnswerMigrationTest` |
| 2 → 3 | Add `next_review_at`, `review_interval_days`, `mastery_level`, `last_reviewed_at` to `words` with `DEFAULT 0`. Existing words become due right away | `ReviewMigrationTest` |
| 3 → 4 | Create `study_logs` (`date` PK + four counters + `updated_at`). Existing data untouched | `StudyLogMigrationTest` |

- Migration tests build the previous schema, then open it with Room and verify the schema, defaults, CASCADE, and preserved data. `WrongAnswerMigrationTest` walks the whole 1 → 2 → 3 → 4 path.

### DAO rules

- Reads are `Flow<T>` (observation) or `suspend` (one-shot); writes are `suspend`. App code never enables `allowMainThreadQueries()`.
- Per-date accumulation is a single `INSERT … ON CONFLICT(date) DO UPDATE` query (`accumulate`).
- A schema change bumps the version, adds `MIGRATION_n_n+1`, and commits the new JSON in `app/schemas`.

## 9. SharedPreferences

| File | Key | Stored value | Written by |
| --- | --- | --- | --- |
| `vocabook_settings` | `quiz_input_mode` | The chosen answer type (`MULTIPLE_CHOICE` / `SPELLING` string) | `data/QuizInputModeStore.kt` |
| `vocabook_prefs` | `learner_name` | The learner name (trimmed on save, empty by default) | `data/LearnerProfileStore.kt` |
| `vocabook_prefs` | `learner_photo_path` | Absolute path of the cropped profile photo in app-internal storage (the key is removed with no photo) | `data/LearnerProfileStore.kt` |
| `vocabook_prefs` | `starter_decks_100_seeded` | Whether the four starter decks were already checked and filled (boolean, seeded once) | `data/local/StarterDeckSeeder.kt`, `VocabookDatabase.SeedCallback` |

- Only `QuizInputMode.storageValue` is written, and an unknown value (including one left by an older version) falls back to `Multiple choice`.
- No other app state is stored — not the selected deck, the screen position, or the chart range — so the app always starts on the home screen.

### Profile photo file

- The original is never copied: the picked `Uri` is read once and only the cropped result is saved to `filesDir/vocabook_profile/` as a **512×512 JPEG** (`LearnerPhotoCrop.OUTPUT_SIZE` / `LearnerProfileStore.MAX_SIZE`). Every save uses a new name via `File.createTempFile()` so a previous image at the same path cannot be redrawn from cache, and changing the photo or calling `clearPhoto()` deletes the previous file.
- The source is read at a long edge of `LearnerPhotoCrop.SOURCE_MAX_SIZE` (1536px), which keeps a 4× zoom close to the original pixels and uses less memory.
- Decoding belongs to `decodeBounded()`. On a real device `BitmapFactory.decodeStream()` returns `null` in the size-only pass (`inJustDecodeBounds = true`) and fills only the dimensions, so that return value must not be read as a failure — the bug that broke photo loading on devices in v0.5.0, fixed in v0.6.0.
- `PhotoCropTransform(zoom, offsetX, offsetY)` holds values relative to the screen and photo size (zoom 1\~4, offset -1\~1), so the position set on the small preview applies to the full-size photo unchanged. The crop shape is a square, and the screen draws the circle inscribed in it, dimming the four corners the round avatar cuts off.

## 10. Input formats: CSV and clipboard JSON

### CSV codec

- `CsvCodec.parse()` handles a UTF-8 BOM, CRLF/LF/CR, and blank lines, and keeps commas, line breaks, and `""` inside quoted values.
- If the first line is a known header, its column order is used; otherwise the columns are read as `word,meaning,example,memo`. The alias list lives in `columnAliases`.
- `CsvCodec.formatWords()` writes a header line, then one line per word, quoting only when needed.
- Duplicate detection belongs to `VocabookRepository.importCsv()`: it collects the deck's existing spellings in lower case and skips any row with the same spelling (case-insensitive), adding it to `skipped`. Rows rejected by the UNIQUE index are counted as `skipped` too.

### Clipboard JSON parser

- `ClipboardWordParser.parse(raw)` is an `object` that turns a clipboard `String?` into `ClipboardWord(term, meaning, example, memo)?` (no repository, no Android API).
- It trims the text, strips a wrapping triple-backtick code fence (including the `json` label), and parses with `JSONObject` only when the text starts with `{` and ends with `}` with nothing left over (`JSONTokener.nextClean()` checks the end, because `JSONObject` alone ignores trailing text).
- `word` and `meaning` must be non-empty strings; `example` and `memo` are used only when they are strings (numbers, `null`, and objects become empty). Plain text, arrays, and JSON without the required keys return `null`.
- On screen, `WordEditorDialog` reads the clipboard once through `readClipboardText()` (Android `ClipboardManager`) the first time it is drawn for a **new word** (`word == null`) and uses the result as initial values. Only a successful fill shows the `word_editor_clipboard_filled` line.

## 11. Strings and localisation

- Every user-facing string exists twice, in `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English), with identical key sets and format arguments (244 lines and 207 keys each as of 2026-12-23).
- `StringsResourceParityTest` checks, **from the source XML**, that the keys and format arguments (`%1$d`, `%2$s`, `%%`) match, that neither file has empty values or Korean text in English strings, and that `locales_config.xml` and the manifest are wired up.
- `EnglishResourcesTest` (`qualifiers = "en"`) and `KoreanResourcesTest` (`qualifiers = "ko"`) confirm real resource resolution through Robolectric. That is why `testOptions.unitTests.isIncludeAndroidResources = true` must stay on.
- English is written as the screen would say it, not translated word for word (`외웠어요` → `Got it`, `다시 볼래요` → `Review again`, `오답 노트` → `Missed words`).
- Dates use the `date_pattern` resource (Korean `yyyy.MM.dd`, English `MMM d, yyyy`), and the stats weekday headers use `DateTimeFormatter.ofPattern("E", locale)` from the screen locale.

## 12. Test strategy

All tests are in `app/src/test` (JVM), **198 `@Test` methods** in 24 classes across 22 files, as of `origin/main` commit `2ee2ff9` (`v0.10.0`) on 2026-12-23.

| Target | Approach | Representative files |
| --- | --- | --- |
| `domain` rules | Pure JUnit, no Android, sub-second runs | `CsvCodecTest`, `QuizEngineTest`, `SpellingRulesTest`, `ReviewSchedulerTest`, `StudyStatsTest`, `WrongAnswerRulesTest` |
| `data/local` (real SQL and persistence) | Robolectric + in-memory Room | `VocabookRoomTest`, `ReviewRoomTest`, `WrongAnswerRoomTest`, `StudyLogRoomTest` |
| DB migrations | Build the previous schema, then open with Room | `WrongAnswerMigrationTest`, `ReviewMigrationTest`, `StudyLogMigrationTest` |
| Settings persistence | Robolectric + real `SharedPreferences` | `QuizInputModeStoreTest` |
| Starter-deck seed | Pure JUnit + in-memory Room (the app callback is off with `@Config(application = Application::class)`) | `StarterDeckContentTest`, `StarterDeckSeedTest` (holds `StarterDeckSeedCallbackTest`) |
| Learner profile and photo | Fake and real file stores + Robolectric | `LearnerProfileStoreTest`, `LearnerPhotoFilesTest`, `LearnerPhotoCropTest` |
| Clipboard JSON parsing | Robolectric + real `org.json` | `ClipboardWordParserTest` |
| String resources | Source XML checks + Robolectric locale resolution | `StringsResourceParityTest`, `LocalizedResourcesTest` |

- Randomised logic takes an injected `Random(seed)` so tests are reproducible (`QuizEngine.buildQuiz(words, random = Random(42))`).
- Time-dependent logic pins `clock` and `ZoneId` and is verified in `Asia/Seoul`.

```bash
./gradlew testDebugUnitTest                   # all unit tests
./gradlew testDebugUnitTest assembleDebug     # minimum check after a change
```

## 13. Build and CI

- JDK 17 and Android SDK platform 37 are required. `compileSdk` is 37, so the build fails early without that platform.
- Release signing turns on only when all of `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` are set; otherwise an unsigned APK is produced (expected behaviour).
- `.github/workflows/vocabook-release-apk.yml` runs on a `v*` tag push (or manually with a `release_tag` input), sets up JDK 17 and SDK 37, runs `./gradlew testDebugUnitTest assembleRelease`, verifies the signature with `apksigner`, uploads the APK as an artifact, and creates a GitHub Release for the tag with the APK and generated release notes.
- The tag name minus `v` becomes `versionName` (`v0.10.0` → `0.10.0`), while `versionCode` comes from the `app/build.gradle.kts` default at that tag. The required secrets are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.

## 14. What this repository does not have

These technologies are not in the current code or dependencies. Do not describe them as if they were.

- Hilt / Dagger (DI is manual)
- Navigation Compose / type-safe routes (navigation is `Screen` + `when`)
- A UseCase class hierarchy (rules are `object`s and extension functions)
- Retrofit/OkHttp or any network, DataStore, WorkManager
- Multiple modules, `app/src/androidTest`, `@Preview` functions
- A learner-profile table, multiple profiles, or sign-in (there is one profile, and it lives only in `SharedPreferences` and an app-internal photo file)
- Built-in backup or restore (use `Export CSV` to move a deck)
