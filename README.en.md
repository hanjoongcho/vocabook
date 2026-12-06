# vocabook

[한국어](./README.md) | English

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)

An English wordbook I build for myself. Type words in by hand or import them in bulk from a CSV file, group them into decks, flip through them as flashcards with pronunciation, and check how well you know them with a multiple-choice or spelling quiz. Words you miss collect in **Missed words** for a focused review, a **spaced repetition (SRS)** schedule decides when each word comes back and shows it in **Today's review**, and the **study stats dashboard** shows your last 7 or 30 days of study, accuracy, and streak. The interface comes in **Korean and English** and follows your device language. There is no server, no account, and no network: every word stays on your device.

Current version: **v0.2.0**.

## Features

### Deck management

- Create as many decks as you like, rename them, or delete them.
- On first launch the app seeds a sample deck with **10 essential English words** so you can start right away.
- The home screen shows each deck's word count, memorized count, and progress at a glance.
- Deleting a deck also deletes its words (after a confirmation dialog).

### Word CRUD

- Add, edit, and delete words with a term, meaning, example, and memo.
- A word with the same spelling cannot be stored twice in the same deck.
- Each word has a `Memorized` / `Needs review` state you can toggle by hand; it is the same value as `Got it` / `Review again` on flashcards.
- Term and meaning are required; example and memo are optional.

### CSV import · export

- On a deck's detail screen you can **Import CSV** (SAF file picker) and **Export CSV** (SAF save location).
- The format is a `word,meaning,example,memo` header line followed by data lines.

  ```csv
  word,meaning,example,memo
  apple,a round fruit with red or green skin,I eat an apple every morning.,plural: apples
  triage,"sorting patients by urgency, severity","Nurses triage patients first.","also a noun"
  ```

- Values containing commas, line breaks, or double quotes are wrapped in double quotes and inner `"` becomes `""` (standard CSV). Files with a UTF-8 BOM are read as-is.
- Header names accept English and Korean aliases such as `word`/`단어`, `meaning`/`뜻`, `example`/`예문`, `memo`/`메모`; without a header the columns are read as `word,meaning,example,memo`.
- Duplicate words and lines with an empty term are skipped, and the app tells you how many were imported and skipped.

### Flashcards

- Tap a card to flip it in 3D between the term and the meaning, example, and memo.
- **Play pronunciation** reads the term with the Android system TTS (US English, slightly slower).
- `Got it` marks the word as memorized; `Review again` sends it back to needs-review and moves on to the next card.
- Start with a single deck, or mix the words of every deck from the home screen.

### Quiz (multiple choice · spelling)

- Choose the **answer type** on the home screen or a deck's detail screen: `Multiple choice` or `Spelling`. The choice is stored on the device and kept after restarting the app.
- Up to 10 random questions are drawn from the selected deck (or all words).
- **Multiple choice**: the choices are the meanings of four different words, and the correct position is shuffled every time. You need at least 4 words to build the choices.
- **Spelling**: you see the meaning (and an example with the answer masked) and type the English spelling. Submit with the keyboard `Done` or the `Submit` button. A single word is enough to start.
- Grading ignores case, leading/trailing spaces, and repeated spaces between words. Hyphens and apostrophes are part of the spelling (`ice cream` ≠ `icecream`, `well-known` ≠ `well known`). The rules live in `domain/SpellingRules.kt` and `SpellingRulesTest`.
- **Hint** shows the first letter and the letter count (`v _ _ _ _ _ _ _ _ _`). A question answered with a hint **does not count toward your score** (and is not added to missed words). If you use a hint and get it wrong, it is recorded as a miss.
- After you answer, correct/incorrect is shown immediately by color, and a wrong answer also reveals the correct spelling.
- After the last question you get the number correct, accuracy, and an encouraging line, with `Try again` starting a fresh round. Both answer types share the same result screen.
- If there are too few words (4 for multiple choice, 1 for spelling), the app explains and offers a way to add words.

### Review schedule (SRS) · Today's review

- Every word stores its **next review date, interval (days), mastery level, and last review time**, and each answer decides the next review date (Room DB v4 `words` table, `domain/ReviewScheduler.kt`).
- Intervals grow in steps of `1 → 3 → 7 → 14 → 30 → 60` days. `Got it` and correct quiz answers move up a step; `Review again` and wrong quiz answers reset the interval to 1 day and lower mastery by one step. A new word starts with a review the next day after its first rating.
- The date boundary is **midnight in the device time zone**. A word that became due stays due the next day too, so you never lose a missed review.
- The **Today's review** card on the home screen shows `%1$d words due for review` with a `Start review` button, or `Nothing to review today` when the count is 0.
- `Start review` puts the due words into a flashcard session ordered by the earliest due time. Each `Got it` / `Review again` immediately sets the next review date.
- Word rows in a deck show the next review as `Review today` / `Review in %1$d days`.
- A spelling answer that used a hint does not raise mastery and comes back the next day, because it does not count toward the score.
- Words migrated from older versions and newly added or imported words start with `next_review_at = 0` (due right away).

### Missed words · Focused review

- Words you miss in the multiple-choice and spelling quizzes collect in **Missed words** (for spelling, the spelling you typed is kept as `Last answer`). Missing the same word again keeps one row and only raises `%1$d misses`.
- Words you mark `Review again` on a flashcard collect there too.
- The **Missed words** card on the home screen and a deck's detail screen shows how many are waiting (`%1$d missed`) and opens the list. With none, it says `No missed words to review`.
- The list shows word, meaning, miss count, last missed date, and the last answer, ordered by the most misses.
- Each entry can be released with **Done**, and the whole list can be cleared after a confirmation dialog. Miss counts stay on record.
- **Focused review** draws up to 10 questions from the waiting words without duplicates. Choices are filled from all words; a correct answer releases the word from the list and a miss raises its count.
- At the end, **Review results** shows the number correct and accuracy, with a way back to the list or another round.
- With fewer than 4 words in total, the app explains that it cannot build the choices.

### Study stats dashboard

- Tap the **Study stats** card on the home screen to open the dashboard, which shows your recent study pace and accuracy in one place.
- **Daily study bar chart**: switch between `Last 7 days` and `Last 30 days`; a bar is quiz questions answered plus flashcards viewed that day. If you have not studied today yet, today's bar is 0. The chart is drawn with Compose `Canvas`, without a chart library (`study_logs` in Room DB v4).
- **Accuracy**: overall accuracy and last-7-day accuracy. As in the quiz scoring rule, answers that used a hint are not counted as correct.
- **Day streak**: if there is a record today it counts from today, otherwise from yesterday backwards through the days you studied. Missing today does not break a streak that ran through yesterday. **Study days** is the number of days with a record.
- **Memorized by deck**: each deck's `memorized / total` words and percentage.
- Finishing a quiz, focused review, or flashcard round (including Today's review) adds a round-level summary to that day's record (nothing is stored per question).
- With no study records at all, an empty-state card appears instead of the chart.

### Language support (Korean · English)

- Every user-facing string lives in `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English). An English device shows English; any other language falls back to the Korean strings. The app never forces a locale.
- On Android 13 (API 33) and later you can also set a **per-app language**: `res/xml/locales_config.xml` lists `ko` and `en` and `AndroidManifest.xml` links it with `android:localeConfig`, so **Settings → Apps → vocabook → Language** can change the language for this app only.
- Snackbars, dialogs, `contentDescription` (accessibility), the CSV file name, and the date format in Missed words all come from resources. Dates use the device language's format (`date_pattern`), and weekday headers follow the screen language.
- `maxLines`, `overflow`, and `weight` were reviewed so that longer English text does not clip or wrap awkwardly on the home study cards, deck detail buttons, quiz choices, and stat chips.
- `StringsResourceParityTest` checks that both files have **the same key set and the same format arguments (`%1$d`, `%2$s`, `%%`)**, and `EnglishResourcesTest` / `KoreanResourcesTest` (Robolectric) confirm that an `en` or `ko` locale really picks the English or Korean strings. When you add a string, you must update both files to keep the tests green.

## Download · install

- There is no GitHub Release yet. Pushing a `v*` tag makes GitHub Actions (`Release APK`) build and attach a signed APK to the release.
- The minimum supported version is Android 8.0 (API 26).
- To build yourself, open this repository in Android Studio and press `Run`, or build a debug APK with:

```bash
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## Build · test

| Item | Value |
| --- | --- |
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2026.09.00), Material 3 1.4.0, material-icons-extended 1.7.8 |
| Architecture | MVVM — `AndroidViewModel` + `StateFlow<VocabookUiState>` single source of state, single `:app` module |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 |
| Data | Room 2.8.5 + KSP 2.3.15 (`vocabook.db`, tables `decks`·`words`·`wrong_answers`·`study_logs`, DB version 4, review schedule columns on `words`) |
| Languages | Korean `values/` (default) · English `values-en/`, per-app language `res/xml/locales_config.xml` (`ko`·`en`) — keys and format arguments checked 1:1 |
| Tests | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — 128 JVM tests (CSV, quiz, spelling rules, input-mode storage, miss rules, review schedule, study stats, string resource parity, locale selection, Room DAO, migrations), all in `app/src/test` |
| License | GPL-3.0 |

```bash
./gradlew testDebugUnitTest assembleDebug
```

The release version uses the `appVersionCode` / `appVersionName` defaults in `app/build.gradle.kts`; override them with
`-PversionCode=3 -PversionName=0.2.0` when needed. Release signing is enabled only when all of
`ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` are set.

## Project structure

```text
app/src/main/java/me/blog/korn123/vocabook/
├── VocabookApplication.kt   # manual DI entry point (Room DB → Repository)
├── MainActivity.kt          # Compose entry point, ViewModel wiring
├── model/                   # pure Kotlin models and state (Deck, Word, Screen, quiz sessions, UiState)
├── domain/                  # pure Kotlin rules (CsvCodec, QuizEngine, ReviewScheduler, SpellingRules, StudyStats, WrongAnswerRules) — no Android dependencies
├── data/                    # VocabookRepository + Room DAO/Entity/Database, StudyStatsRepository, QuizInputModeStore (SharedPreferences)
└── ui/                      # Compose screens, VocabookViewModel, theme

app/src/main/res/
├── values/strings.xml        # Korean (default) UI strings — the source of every key
├── values-en/strings.xml     # English UI strings — 1:1 with values (same keys and format arguments)
└── xml/locales_config.xml    # per-app language on Android 13+ (ko·en)
```

Layer rules, the DB schema, and the string conventions are documented in [AGENTS.md](./AGENTS.md) (in Korean).

## Roadmap

Features after the MVP are tracked as repository issues and shipped in order.

1. ~~Missed words and focused review~~ — done
2. ~~Spelling input quiz mode~~ — done
3. ~~Review schedule (SRS) / Today's review~~ — done
4. ~~Study stats dashboard~~ — done
5. ~~Korean · English language support~~ — done

## License

GPL-3.0. See [LICENSE](./LICENSE) for details.
