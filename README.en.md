[한국어](README.md) | **English** | [Wiki](https://github.com/hanjoongcho/vocabook/wiki/Home-en)

# vocabook

[![GitHub Release](https://img.shields.io/github/v/release/hanjoongcho/vocabook?sort=semver&label=release)](https://github.com/hanjoongcho/vocabook/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)
[![Wiki](https://img.shields.io/badge/docs-wiki-blue)](https://github.com/hanjoongcho/vocabook/wiki/Home-en)

<img src="screenshots/ic_launcher.png" >

An English wordbook I build for myself. Type words in by hand or import them in bulk from a CSV file, group them into decks, flip through them as flashcards with pronunciation, and check how well you know them with a multiple-choice or spelling quiz. Words you miss collect in **Missed words** for a focused review, a **spaced repetition (SRS)** schedule decides when each word comes back and shows it in **Today's review**, and the **study stats dashboard** shows your last 7 or 30 days of study, accuracy, and streak. Register a **learner photo and name** at the top of the home screen and the home card, quiz results, and flashcard completion screens greet you by name. The interface comes in **Korean and English** and follows your device language. There is no server, no account, and no network: every word stays on your device.

Current version: **v0.7.0**.

## Documentation

More detail on usage, rules, and internals lives in the [wiki](https://github.com/hanjoongcho/vocabook/wiki/Home-en). This README introduces the app and covers installation and building; the wiki goes deeper into the rules and the implementation.

| Page | What it covers |
| --- | --- |
| [Study Guide](https://github.com/hanjoongcho/vocabook/wiki/Study-Guide) | Screen-by-screen usage, deck and word management, CSV, flashcards and TTS, multiple-choice and spelling quizzes, missed words, Today's review, study stats |
| [SRS & Stats Rules](https://github.com/hanjoongcho/vocabook/wiki/SRS-and-Stats-Rules) | Review interval steps, the date boundary, spelling grading and hint policy, how streak, accuracy, and memorized ratio are computed |
| [Architecture & Database](https://github.com/hanjoongcho/vocabook/wiki/Architecture-and-Database) | Tech stack, repository and package layout with layer rules, Room DB v1→v4 tables and migrations, test strategy, build and CI |
| [Release History](https://github.com/hanjoongcho/vocabook/wiki/Release-History) | Release tags, dates, and highlights |

## Download

[![Download APK](https://img.shields.io/badge/Download-APK-FF6B35)](https://github.com/hanjoongcho/vocabook/releases)

- Get the latest APK as `app-release.apk` from [GitHub Releases](https://github.com/hanjoongcho/vocabook/releases/latest). The latest release is [v0.7.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.7.0) and the first release is [v0.0.1](https://github.com/hanjoongcho/vocabook/releases/tag/v0.0.1).
- Releases ship as SemVer `v*` tags; pushing a tag makes GitHub Actions run the unit tests and a signed build, then attach the APK to the release. The minimum supported version is Android 8.0 (API 26).
- To build yourself, open the repository in Android Studio and press `Run`, or make a debug APK with `./gradlew assembleDebug`.

## Screenshots

<table>
  <tr>
    <td align="center" width="20%"><img src="./docs/images/en-01-home-top.png" height="420" alt="Home top - Your progress, Study stats, and Today's review cards"></td>
    <td align="center" width="20%"><img src="./docs/images/en-02-home-decks.png" height="420" alt="Home bottom - Answer type, Study all words, Flashcards and Quiz, My decks"></td>
    <td align="center" width="20%"><img src="./docs/images/en-03-deck-detail.png" height="420" alt="Deck detail - word and memorized counts, Flashcards and Quiz buttons, Missed words, Import/Export CSV, word cards with Review today"></td>
    <td align="center" width="20%"><img src="./docs/images/en-04-flashcard-front.png" height="420" alt="Flashcard front - the word with a Play pronunciation button"></td>
    <td align="center" width="20%"><img src="./docs/images/en-05-flashcard-back.png" height="420" alt="Flashcard back - meaning, example, memo, and Review again / Got it buttons"></td>
  </tr>
  <tr>
    <td align="center" width="20%"><b>Home · Progress</b><br>Progress, study stats,<br>and today's review</td>
    <td align="center" width="20%"><b>Home · Decks</b><br>Answer type and<br>study all words</td>
    <td align="center" width="20%"><b>Deck detail</b><br>Flashcards, quiz, CSV,<br>and the word list</td>
    <td align="center" width="20%"><b>Flashcard front</b><br>The word and<br>play pronunciation</td>
    <td align="center" width="20%"><b>Flashcard back</b><br>Meaning, example, memo,<br>and got it / review again</td>
  </tr>
</table>

## Features

Below is a summary. The full screen-by-screen guide is in the [Study Guide](https://github.com/hanjoongcho/vocabook/wiki/Study-Guide).

### Decks and words

- Create several decks, rename them, or delete them (deleting asks for confirmation and takes the words with it). On first launch **100 elementary starter words** are seeded as four themed decks (**Animals & Nature**, **School & Family**, **Food & Home**, **Actions, Colors & Feelings**, 25 words each). Updating an existing install fills in only the starter decks it is missing, once.
- Add, edit, and delete words with a term, meaning, example, and memo, and switch each word between `Memorized` and `Needs review`. Term and meaning are required; example and memo are optional. If you copy JSON like the line below from a chat or translation app, opening **Add word** pre-fills the term, meaning, example, and memo (JSON wrapped in a code block works too). Editing an existing word never reads the clipboard.

  `{"word": "resilient", "meaning": "able to recover quickly", "example": "She is resilient.", "memo": "adjective"}`
- A word with the same spelling cannot be stored twice in the same deck. The home screen shows each deck's word count, memorized count, and progress.

### Learner profile (photo · name)

- Tap the profile card at the top of the home screen to change the photo and name. **Choose photo** uses the Android photo picker (`PickVisualMedia`), so no storage permission is requested.
- After you pick a photo, the **Crop & adjust** screen opens. Drag to move it and pinch to zoom (1–4×) until the face sits inside the white circle; only that square area is saved into the app's internal storage as a 512×512 JPEG (the four corners outside the circle are cut by the round avatar). Deleting the original keeps the profile photo, and changing or removing the photo deletes the previous file. Tap **Crop & adjust** again later to reposition it.
- With a name registered the home card reads `Jiu's wordbook`, and the quiz result (`Jiu, perfect! …`) and flashcard completion (`Jiu, all done!`) screens address you by name. Clearing the name brings back the generic wording.
- The name and photo live only in `SharedPreferences` (`vocabook_prefs`) and app-internal storage, and are never sent anywhere.

### CSV import and export

- Use **Import CSV** and **Export CSV** on a deck's detail screen; the Android file picker (SAF) reads or writes only the file you pick.
- The format is a `word,meaning,example,memo` header line followed by data lines, and Korean and English header aliases such as `word`/`단어`, `meaning`/`뜻`, `example`/`예문`, `memo`/`메모`, a UTF-8 BOM, and quoted commas or line breaks are all accepted.
- Duplicate words and lines with an empty term are skipped, and the app reports both counts. The full format is in [Study Guide › CSV import and export](https://github.com/hanjoongcho/vocabook/wiki/Study-Guide#5-csv-import-and-export).

### Flashcards

- Tap a card to flip it in 3D between the term and the meaning, example, and memo, and use **Play pronunciation** to hear the term with the Android system TTS (US English, slightly slower).
- `Got it` stores the word as memorized; `Review again` sends it back to needs-review and moves on to the next card.
- Start with a single deck, or mix the words of every deck from the home screen.
- Finishing the last card opens a completion screen with the number of cards viewed and words newly learned, cheering you on by learner name when one is registered (today's review ends the same way).

### Quiz (multiple choice · spelling)

- Choose the **answer type** on the home screen or a deck's detail screen: `Multiple choice` or `Spelling`. The choice is stored on the device and kept after restarting the app.
- Up to 10 random questions come from the selected deck (or all words). Multiple choice builds the choices from four meanings (4 words needed), while spelling shows the meaning and an example with the answer masked and asks you to type it (1 word is enough).
- **Hint** shows the first letter and the letter count (`v _ _ _ _ _ _ _ _ _`), and a question answered with a hint does not count toward your score even when the spelling is right.
- After the last question you get the number correct, accuracy, and an encouraging line, with `Try again` starting a fresh round. With a learner name registered, the result title and encouragement use it. The grading and hint rules are in [SRS & Stats Rules › Spelling grading](https://github.com/hanjoongcho/vocabook/wiki/SRS-and-Stats-Rules#5-spelling-grading).

### Review schedule (SRS) · Today's review

- Every word stores its next review date, interval, mastery level, and last review time, and the interval grows in steps of `1 → 3 → 7 → 14 → 30 → 60` days. `Got it` and correct quiz answers move up a step; `Review again` and wrong quiz answers reset it to 1 day.
- The date boundary is **midnight in the device time zone**, and a word that became due stays due the next day too.
- The **Today's review** card on the home screen shows `%1$d words due for review` with a `Start review` button and puts due words in earliest-due order. Word rows read `Review today` / `Review in %1$d days`.

The full rules are laid out in [SRS & Stats Rules](https://github.com/hanjoongcho/vocabook/wiki/SRS-and-Stats-Rules).

### Missed words · Focused review

- Words you miss in a quiz and words you mark `Review again` on a flashcard collect in **Missed words**. Missing the same word again keeps one row and only raises the count.
- The **Missed words** card on the home screen and a deck's detail screen shows how many are waiting, where you can release an entry with `Done` or clear them all with `Clear all` (miss counts stay on record).
- **Focused review** draws up to 10 questions without duplicates from the waiting words, using multiple choice. A correct answer releases the word; a miss raises its count.

### Study stats dashboard

- Open it from the **Study stats** card and switch the daily study bar chart between `Last 7 days` and `Last 30 days`. A bar is quiz questions answered plus flashcards viewed that day, drawn with Compose `Canvas` and no chart library.
- It shows **accuracy** overall and for the last 7 days, the **day streak** (which does not break when today has no record yet but yesterday did), **study days**, and the **memorized ratio per deck**.
- Finishing a quiz, focused review, or flashcard round (including Today's review) adds a round-level summary to that day's record (nothing is stored per question).

How each number is computed is in [SRS & Stats Rules › Study stats](https://github.com/hanjoongcho/vocabook/wiki/SRS-and-Stats-Rules#7-study-stats).

### Language support (Korean · English)

- Every user-facing string lives in `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English), and the app never forces a locale. An English device shows English; any other language falls back to Korean.
- On Android 13 (API 33) and later you can set a per-app language in Settings → Apps → vocabook → Language, and tests check that both files share the same keys and format arguments and that `en` and `ko` really pick their own strings.

## Tech stack

An MVVM app on Kotlin 2.4.21 and Jetpack Compose (Material 3). Every word, miss, review schedule, and study record is kept only on the device, in Room 2.8.5 (DB v4), while the learner profile (name and photo) lives in `SharedPreferences` and app-internal storage. The build uses Android Gradle Plugin 9.4.1, Gradle 9.6.0 and JDK 17 with `compileSdk` 37 / `minSdk` 26, and the JVM tests are 24 JUnit and Robolectric classes (198 `@Test` methods).

The full table, covering dependency versions, the DB schema, tests and CI, is in [Architecture & Database › Tech stack](https://github.com/hanjoongcho/vocabook/wiki/Architecture-and-Database#2-tech-stack).

## Project structure

A single `app` module split into `ui` / `domain` / `data` / `model`: pure Kotlin rules in `domain`, Room entities, DAOs and repository implementations in `data`, and Compose screens and the ViewModel in `ui`.

The whole folder layout is in [Architecture & Database › Repository layout](https://github.com/hanjoongcho/vocabook/wiki/Architecture-and-Database#3-repository-layout), and the per-package files and layer rules are in [Package structure](https://github.com/hanjoongcho/vocabook/wiki/Architecture-and-Database#4-package-structure). Working conventions are in [AGENTS.md](./AGENTS.md) (in Korean).

## Build and test

Android SDK (platform 37) and JDK 17 are required.

```bash
./gradlew testDebugUnitTest     # unit tests (CSV, quiz, spelling, review schedule, study stats, miss rules, Room and migrations, string resources)
./gradlew assembleDebug        # debug APK → app/build/outputs/apk/debug/
./gradlew assembleRelease      # release APK → app/build/outputs/apk/release/
```

The release build is signed only when all four of `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` are set. Override the version with `-PversionCode` and `-PversionName`; without them the build uses `versionCode 8` and `versionName 0.7.0`.

```bash
./gradlew assembleRelease -PversionCode=9 -PversionName=0.8.0
```

## Publishing a release

Release tags, dates, and highlights so far are in [Release History](https://github.com/hanjoongcho/vocabook/wiki/Release-History). Pushing a SemVer `v*` tag makes `.github/workflows/vocabook-release-apk.yml` set up JDK 17 and SDK 37, run `./gradlew testDebugUnitTest assembleRelease`, verify the signature with `apksigner`, and create a GitHub Release for the tag with the APK and generated release notes.

```bash
git tag v0.7.0
git push origin v0.7.0
```

A manual run (`workflow_dispatch`) with a `release_tag` input does the same and creates the release; leaving it empty uploads the APK artifact only. The required secrets are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.

## Roadmap

Features after the MVP were tracked as repository issues and shipped in order.

1. ~~Missed words and focused review~~ — done
2. ~~Spelling input quiz mode~~ — done
3. ~~Review schedule (SRS) / Today's review~~ — done
4. ~~Study stats dashboard~~ — done
5. ~~Korean · English language support~~ — done

## License

GPL-3.0. See [LICENSE](./LICENSE) for details.
