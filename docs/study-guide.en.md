**English** | [한국어](study-guide.ko.md) | [README](../README.md)

# Study Guide

This page walks through what the app actually does, screen by screen. The rules behind the review intervals, grading, and stats are on [SRS & Stats Rules](srs-and-stats-rules.en.md).

## 1. First launch

- On first launch **100 elementary starter words** are seeded as **four** themed decks so the app is usable right away. Each deck holds 25 words, and the deck names come from string resources that follow the device language (`starter_deck_animals_nature`, `starter_deck_school_family`, `starter_deck_food_home`, `starter_deck_actions_colors_feelings`).

| Deck | Words | Examples |
| --- | --- | --- |
| Animals & Nature (`동물과 자연`) | 25 | `cat`, `bird`, `tree` |
| School & Family (`학교와 가족`) | 25 | `teacher`, `family`, `friend` |
| Food & Home (`음식과 집`) | 25 | `apple`, `water`, `house` |
| Actions, Colors & Feelings (`동작 · 색 · 마음`) | 25 | `run`, `blue`, `happy` |

- Meanings are in Korean, examples in English, and each memo is a one-line note on what children trip over (plurals, past tense). They are study content, so both languages hold the same text; only the deck names follow the device language. All 100 spellings are different.
- The starter decks are seeded **once**. A fresh install gets them when the database is created, and an existing install fills in only the decks it is missing the first time the app opens. Once the flag (`SharedPreferences` `vocabook_prefs` / `starter_decks_100_seeded`) is on, deleting a starter deck or renaming it does not bring it back on the next launch. Delete the deck if you do not want it.

## 2. Home screen

From top to bottom the home screen shows these cards.

| Card | What it shows | Tapping it |
| --- | --- | --- |
| Learner profile | A 48dp round avatar and `%1$s's wordbook`, or `Set up your learner profile` · `Add a photo and a name` before registering | The learner profile dialog |
| My progress | `%1$d words in total` · `%1$d words memorized` · progress `%` | — |
| Study stats | `%1$d-day streak · %2$d%% accuracy` | The study stats dashboard |
| Today's review | `%1$d words due for review`, or `Nothing to review today` when 0 | `Start review` opens Today's review flashcards |
| Missed words | How many misses are waiting (`%1$d missed`) | The missed words list |
| Study all words | The word count across every deck | Pick an answer type, then flashcards or a quiz |
| My decks | Each deck's `%1$d words`, `%1$d memorized`, and progress | The deck detail screen |

- The app name and tagline at the top and the learner profile card are always shown.
- The `Today's review` card appears when there is at least one word, and the `Missed words` card when there are words or waiting misses.
- The answer type you pick under `Study all words` (`Multiple choice` / `Spelling`) is stored on the device and kept after restarting the app.
- The study stats card is always shown, even with no records yet.

### Learner profile (photo · name)

- There is one profile, because the wordbook is for one learner. Tap the card at the top of the home screen to open the `Learner profile` dialog with a name field and `Choose photo` (`Change photo` once a photo is set), `Remove photo`, and `Crop & adjust` buttons. Nothing is applied until you press `Save`.
- The photo comes from the Android photo picker (`PickVisualMedia`), so the app asks for no storage permission and reads only the photo you pick.
- Picking a photo opens the `Adjust your photo` dialog right away. Drag to move it, pinch to zoom (1–4×), and the area inside the white circle is what lands in the round avatar (the four corners outside the circle are cut and shown darker). `Reset` returns to the starting position and `Apply` updates the preview. While the photo is being read, a progress indicator takes the place of the preview.
- On save, that square is scaled into a **512×512 JPEG** in app-internal storage (`filesDir/vocabook_profile/`). The source is read at a long edge of `1536px` first, so a 4× zoom still comes close to the original pixels and uses less memory. Changing or removing the photo deletes the previous file (deleting the original photo leaves the profile photo alone).
- With a name set the home card reads `Jiu's wordbook`, and the quiz result title and praise line and the flashcard completion screen address you by name (`Jiu, perfect! …`). Clearing the name brings back `Set up your learner profile` and the generic wording.
- Saving reports `Profile saved`; if the photo cannot be read, the name is saved alone and the app says the previous photo is still in use. The name and photo stay on the device and are never sent anywhere.

## 3. Deck management

- Create a deck with the **`New deck`** button on the right of `My decks`. The name cannot be empty.
- The deck card's **more (⋮)** menu offers `Rename` and `Delete deck`.
- Deleting a deck deletes its words too, after a confirmation dialog that says the deck and its words will be deleted and that this cannot be undone.
- A deck's detail screen shows `%1$d words · %1$d memorized` at the top, then `Add word`, `Flashcards`, `Quiz` (or `Spelling quiz` when that answer type is selected), `Import CSV`, `Export CSV`, and that deck's missed words card.

## 4. Adding and editing words

- `Add word` (or `Add word` on the deck detail screen) opens the editor.

| Field | Required | Example |
| --- | --- | --- |
| Term | Required | `vocabulary` |
| Meaning | Required | `어휘, 단어` |
| Example (optional) | — | `Reading builds your vocabulary.` |
| Memo (optional) | — | `pronounced vuh-KAB-yuh-lair-ee` |

- If the term or meaning is empty the app blocks the save with `Enter both the word and its meaning`.
- A word with the **same spelling** cannot be stored twice in the same deck; the app says the word is already in that deck. Spelling comparison is case-sensitive. The same word can live in different decks.
- Tap the `Memorized` / `Needs review` badge on a word row to change its state directly. It is the same value as `Got it` / `Review again` on flashcards.
- Each word row also shows when it is next due: `Review today` if the date has passed, otherwise `Review in %1$d days`.
- The row's more (⋮) menu offers `Edit` and `Delete`; deleting goes through a confirmation dialog.
- Editing a word's content leaves its review schedule untouched. The schedule changes only when you rate the word on a flashcard or in a quiz.

### Filling from clipboard JSON

- Copy one JSON object like the line below from a chat or translation app, then open **Add word**: the term, meaning, example, and memo fields are pre-filled.

  ```json
  {"word": "resilient", "meaning": "able to bounce back", "example": "She is resilient.", "memo": "adjective"}
  ```

- A Markdown code block around the JSON (three backticks, with or without a `json` label) is stripped first. `word` and `meaning` must be non-empty strings; `example` and `memo` stay empty when they are missing. Anything else — plain text, an array, JSON without the required keys, or a JSON object with extra text after it — is ignored silently and the dialog opens with empty fields as before.
- The clipboard is read only when adding a new word, never when **editing** an existing one, so the values you are editing are not overwritten. Only when the fill worked does a single `Filled from clipboard JSON` line appear above the fields; clearing or changing the values works as usual.
- On Android 12 and later the clipboard can be read only while the app is on screen, so it is read once as the dialog opens, and the system may show its own “pasted” notice once. What is read never leaves the device.

## 5. CSV import and export

- `Import CSV` and `Export CSV` on a deck detail screen use the Android file picker (SAF). The app never asks for whole-storage permission; it reads or writes only the file you pick.
- The format is a header line followed by data lines.

  ```csv
  word,meaning,example,memo
  apple,a round fruit with red or green skin,I eat an apple every morning.,plural: apples
  triage,"sorting patients by urgency, severity","Nurses triage patients first.","also a noun"
  ```

- Values containing commas, line breaks, or double quotes are wrapped in double quotes and inner `"` becomes `""` (standard CSV). Files with a UTF-8 BOM, CRLF/LF/CR line breaks, and blank lines are all read as-is.
- If the first line is a header, the columns are matched by name. All of these aliases are accepted.

| Column | Accepted header names |
| --- | --- |
| Term | `word`, `words`, `term`, `english`, `단어`, `영단어` |
| Meaning | `meaning`, `definition`, `뜻`, `의미` |
| Example | `example`, `examples`, `sentence`, `예문`, `예시` |
| Memo | `memo`, `note`, `notes`, `메모`, `노트` |

- Without a header the columns are read as `word,meaning,example,memo`.
- Lines with an empty term and words **already in the deck (ignoring case)** are skipped, and the app reports both counts (`Imported %1$d words and skipped %2$d`).
- Imported words start with `next_review_at = 0` (due right away), so they are targets of the first `Today's review`.
- Export writes the deck's words with the `word,meaning,example,memo` header, and names the file after the deck (`<deck name>.csv`).
- If the file cannot be read or written, the app says so instead of failing silently.

## 6. Flashcards and pronunciation

- There are two entry points: `Study all words › Flashcards` on the home screen (every deck mixed together) and `Flashcards` on a deck detail screen (that deck only).
- Tapping a card flips it in 3D between the term and the meaning, example, and memo. The progress label at the top is `current / total`.
- **`Play pronunciation`** reads the term with the Android system TTS. The language is fixed to English (`Locale.US`) because that is the study target, and the rate is slightly slow at `0.9`. On a device without TTS the app says it cannot play English pronunciation.
- **`Got it`** stores the word as memorized, and **`Review again`** sends it back to needs-review. Both move on to the next card and reschedule the word.
- Words marked `Review again` also go into the missed words list.
- After the last card the screen becomes a completion screen (`Flashcards complete` / `Jiu, all done!`) that reports `You went through all %1$d cards` and `%1$d words newly learned` (hidden when 0) and says `Great work today!`. **`Go through again`** starts the same round over, and `Home` leaves.
- The completion screen is where that day's study record gets the cards viewed and the newly memorized count. With a learner name and photo registered, the name is shown above it.

## 7. Quizzes

### Answer type

Pick `Multiple choice` or `Spelling` under `Answer type` on the home screen or a deck detail screen. The choice is stored on the device (`SharedPreferences` `vocabook_settings` / `quiz_input_mode`) and kept after restarting the app.

### Multiple choice

- **Up to 10 questions** are drawn at random from the selected deck (or all words). A deck with fewer than 10 words asks as many as it has.
- The choices are the meanings of four different words, and the correct position is shuffled every time. Choices are de-duplicated by meaning so that two words with the same meaning cannot produce the same choice twice.
- Building the choices needs **four different words with four different meanings**. Otherwise the app explains that at least 4 words are needed, shows the current count, and offers a way to add words.
- Answering shows correct/incorrect immediately by color, and a wrong answer also reveals the correct meaning.

### Spelling

- You see the meaning (and an example with the answer masked as `___`) and type the English spelling. Submit with the keyboard `Done` or the `Submit` button.
- **A single word with a meaning** is enough to start. Words without a meaning are left out of the quiz.
- **`Hint`** shows the first letter and the letter count in the form `v _ _ _ _ _ _ _ _ _`. Word boundaries stay as spaces, and hyphens and apostrophes stay visible.
- Using the hint warns on screen that the question will not count toward the score. **A question answered correctly with a hint does not count toward the score and is not added to missed words.** Using a hint and getting it wrong is a miss, so it is recorded in missed words.
- The grading rules (case, spaces, hyphens) are in [SRS & Stats Rules › Spelling grading](srs-and-stats-rules.en.md#5-spelling-grading).

### Result screen

- After the last question the result screen shows the number correct, the accuracy percentage, and an encouraging line, with `Try again` starting a fresh round. With a learner name registered the title reads `Jiu, here are your results` and the encouraging line addresses you by name too.
- There are three encouraging lines. If every scored answer was correct: `Perfect! You knew every word.` If the only non-scoring answers were hinted correct ones: `You spelled them all correctly. Try without hints next time?` Otherwise: `Nice work! A little more review will help.`
- If any question used a hint, the screen adds `%1$d questions answered with a hint didn't count toward your score` (with the actual count).
- Both answer types share the same result screen.

## 8. Missed words and focused review

### Where misses come from

- Words missed in the multiple-choice and spelling quizzes
- Words marked `Review again` on a flashcard
- Words answered with a hint and missed in the spelling quiz

A word that was released after a correct answer comes back on the list if you miss it again.

### The missed words screen

- The `Missed words` card on the home screen counts every deck's misses; the card on a deck detail screen counts only that deck's. With nothing waiting it says `No missed words to review`.
- The list is ordered by **most misses** (then the most recent miss). Each entry shows the term, meaning, `%1$d misses`, `Last missed %1$s`, and `Last answer: '…'`. Entries marked from a flashcard show `Flashcard 'Review again'` instead of the last answer.
- Missing the same word again keeps one row and only raises the count.
- `Done` releases a single entry, and `Clear all` releases the waiting misses in the range you are looking at after a confirmation dialog. **Releasing keeps the miss count and the last-miss history.**
- Dates follow the device language format (Korean `2026.12.06`, English `Dec 6, 2026`).

### Focused review

- `Start focused review (%1$d questions)` draws **up to 10 questions without duplicates** from the waiting misses. Questions come only from missed words, while the choices are filled from all words.
- The answer type is **fixed to multiple choice**. The missed words screen has no answer type selector.
- A correct answer releases that word from the list; a miss raises its count.
- At the end `Review results` shows the number correct and accuracy, with a way back to the list or another round.
- With fewer than 4 words in total, the app explains that it cannot build the choices.

## 9. Today's review

- The `Today's review` card on the home screen shows how many words are due. It counts words whose due date (that day's midnight) has arrived.
- `Start review` puts those words into a flashcard session **ordered by the earliest due time**.
- Each `Got it` / `Review again` immediately sets the next review date. After the last card the same completion screen as flashcards appears with the cards viewed, the newly memorized count, and `Great work today!` (`Jiu, great work today!` once a name is registered), and `Home` leaves. Today's review has no `Go through again` button.
- Missing a day does not lose the target: a word that became due stays due until you review it.
- How the interval grows and shrinks is laid out in [SRS & Stats Rules](srs-and-stats-rules.en.md).

## 10. Study stats dashboard

Open it from the `Study stats` card on the home screen. The screen title is `Study stats` and the subtitle is `Your recent study pace and accuracy`.

- **Daily study bar chart** — switch between `Last 7 days` and `Last 30 days`. A bar is that day's `quiz questions answered + flashcards viewed`. If you have not studied today yet, today's bar is 0, and `Peak %1$d a day` labels the axis maximum. The chart is drawn with Compose `Canvas`, without a chart library.
- **Accuracy** — `Overall accuracy` and `7-day accuracy` side by side, each with its `%1$d / %2$d questions` denominator.
- **Day streak** — if there is a record today it counts from today, otherwise from yesterday backwards through the days you studied. Missing today does not break a streak that ran through yesterday.
- **Study days** — the number of days with a record.
- **Memorized by deck** — each deck's `%1$d of %2$d memorized` and percentage.
- With no study records at all, an empty-state card appears instead of the chart.

## 11. Language settings

- Every user-facing string lives in `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English), and the app never forces a locale. An English device shows English; any other language falls back to Korean.
- On Android 13 (API 33) and later you can set a **per-app language** in Settings → Apps → VocaBook → Language (`ko` and `en` are registered in `res/xml/locales_config.xml`).
- Snackbars, dialogs, accessibility labels, and the CSV file name all come from resources, and dates use the device language's format.
- TTS pronunciation stays on `Locale.US` regardless of the UI language, because English is the study target.

## 12. Where data is stored

- Every word, deck, miss, review schedule, and study record lives in the on-device Room DB `vocabook.db`. There is no server, no account, and no network.

| Table | What it holds |
| --- | --- |
| `decks` | Decks |
| `words` | Words and their review schedule (due date, interval, mastery, last review time) |
| `wrong_answers` | Missed words (one row per word) |
| `study_logs` | Daily study summary (one row per date) |

- Values that are not part of those tables — the quiz answer type and the learner profile — live in `SharedPreferences` and app-internal files.

| Storage | Key | What it holds |
| --- | --- | --- |
| `SharedPreferences` `vocabook_settings` | `quiz_input_mode` | The chosen answer type (`MULTIPLE_CHOICE` / `SPELLING`) |
| `SharedPreferences` `vocabook_prefs` | `learner_name` · `learner_photo_path` | The learner name and the path of the profile photo file |
| `SharedPreferences` `vocabook_prefs` | `starter_decks_100_seeded` | Whether the four starter decks have already been checked and filled (seed once) |
| App-internal storage `filesDir/vocabook_profile/` | — | The cropped profile photo (512×512 JPEG) |

- Uninstalling the app deletes the DB, the settings, and the profile photo together. There is no built-in backup yet, so export any deck you want to keep with `Export CSV`.
- Table definitions and migrations are in [Architecture & Database](architecture.en.md).
