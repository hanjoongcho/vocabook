**English** | [한국어](srs-and-stats-rules.ko.md) | [README](../README.md)

# SRS & Stats Rules

This page lays out, with numbers and examples, **when the app shows a word again**, **how an answer is graded**, and **how the study stats are counted**. The rules live in pure Kotlin with no Android dependency (`domain/ReviewScheduler.kt`, `domain/SpellingRules.kt`, `domain/StudyStats.kt`), and the UI only draws their results.

The rules were checked against the code of `v0.10.0` (2026-12-23, commit `2ee2ff9`). The rules on this page (review intervals, grading, hints, missed words, stats) have stood since `v0.3.0`, so the starter decks, learner profile, photo cropping, clipboard JSON, launcher icon, and app-name change added in `v0.4.0`\~`v0.10.0` do not change any calculation below.

## 1. How the schedule is computed

A word's schedule is four values in the `words` table.

| Value | Column | Meaning |
| --- | --- | --- |
| Due date | `next_review_at` | **Midnight (00:00)** of the due date as epoch millis. `0` means due right away |
| Interval | `review_interval_days` | Current interval in days. `0` means not rated yet |
| Mastery | `mastery_level` | Step 0\~6, one-to-one with the interval ladder |
| Last review | `last_reviewed_at` | When the word was last rated (epoch millis) |

- The whole computation is `ReviewScheduler.schedule(current, result, now, zoneId)`: current state, rating outcome, current time, and time zone go in, and the **next state** comes out. It is a pure function, so tests pin `Asia/Seoul` and a fixed clock.
- There is exactly one write path, `VocabookRepository.recordReview(wordId, result)`. Flashcards (`Got it` / `Review again`), multiple choice, spelling, and focused review all go through it.

## 2. Interval steps

| Mastery | Interval (days) | Note |
| --- | --- | --- |
| 0 | — | Not rated yet (`review_interval_days = 0`) |
| 1 | 1 | A new word after its first rating |
| 2 | 3 | |
| 3 | 7 | |
| 4 | 14 | |
| 5 | 30 | |
| 6 | 60 | Highest step; it does not grow further |

- The ladder is `INTERVAL_STEPS_DAYS = [1, 3, 7, 14, 30, 60]`, and mastery never goes above `INTERVAL_STEPS_DAYS.size` (6).
- `Got it` and a correct quiz answer raise mastery by one and set the next due date to **the interval of the new step**. At mastery 3 (7 days), a correct answer makes it mastery 4 and the next review is 14 days later.
- At mastery 6 a correct answer keeps the interval at 60 days.
- Rating the same word more than once in a day moves mastery up or down each time. Nothing stops you from rating a word twice in one day.

## 3. The three rating outcomes

| Outcome | When | Mastery | Interval | Next due | Score | Missed words |
| --- | --- | --- | --- | --- | --- | --- |
| `Remembered` | `Got it`, correct quiz answer, correct focused-review answer | +1 (max 6) | The new step | Today + that interval | Counted correct | Released (focused review) |
| `Forgot` | `Review again`, wrong quiz answer, hinted-and-wrong spelling | −1 (never below 0) | 1 day | Tomorrow | Counted wrong | Miss count raised |
| `Hinted` | Spelling **answered correctly with a hint** | Unchanged | 1 day | Tomorrow | **Not counted** | Not added |

- A new word's first rating makes it mastery 1 with a 1-day interval, so it comes back **the next day**.
- A miss at mastery 0 stays at 0 and comes back tomorrow.
- `Hinted` means "you knew the spelling but the hint helped", so it neither raises nor lowers mastery and only pushes the word out by one day.

## 4. Date boundary and Today's review

- The date boundary is **midnight in the device time zone**. `next_review_at` stores that midnight, and `isDue` checks `next_review_at <= today's midnight`.
- So tapping `Got it` at 23:59 still puts the next review at **tomorrow's midnight**, and a word whose date has passed stays due the following day too.
- Dates are computed with `LocalDate.plusDays()` + `atStartOfDay(zoneId)`, so a region with daylight saving time does not slip a day. A different zone has a different midnight for the same instant (test `dateBoundary_dependsOnTheGivenZone`).
- `next_review_at = 0` means "due right away". Words saved before the schedule existed, words you add, and words imported from CSV all start here, so they are targets of the first `Today's review`.
- `Today's review` orders by earliest due time, then by id (`ORDER BY next_review_at ASC, id ASC`).
- A word row's label comes from `daysUntilReview()`: `Review today` when the date is today or past, otherwise `Review in %1$d days`.

## 5. Spelling grading

Both sides are normalized with `SpellingRules.normalize()` before comparison.

| Input | Answer | Result | Why |
| --- | --- | --- | --- |
| `Apple` | `apple` | Correct | Case is ignored |
| `  apple  ` | `apple` | Correct | Leading and trailing spaces are ignored |
| `ice   cream` | `ice cream` | Correct | A run of spaces inside a word boundary counts as one |
| `icecream` | `ice cream` | Wrong | The space between words is part of the spelling |
| `well known` | `well-known` | Wrong | A hyphen is part of the spelling |
| `dont` | `don't` | Wrong | An apostrophe is part of the spelling |
| `v o c a b` | `vocab` | Wrong | Spaces inside letters are not a word boundary |
| (empty) | anything | Wrong | An empty answer is never submitted |

- Spaces are only allowed **at word boundaries**, and only the number of spaces at such a boundary is flexible.
- If you change the rules, change `SpellingRulesTest` (17 tests) in the same commit.

## 6. Hint policy

- A hint shows **the first letter and the letter count** only: `vocabulary` → `v _ _ _ _ _ _ _ _ _`.
- Letters and digits become `_` except the first, word boundaries stay as spaces, and hyphens and apostrophes stay visible.
- **A question answered with a hint is not accepted as correct.** Even with the right spelling it does not raise `correctCount` and is not added to missed words.
- Using a hint and getting it wrong is simply a miss: it is recorded in missed words and lowers mastery.
- The screen warns as soon as you tap the hint (`Questions answered with a hint don't count toward your score`) and the result screen adds how many questions did not count.
- A spelling question masks the answer in its example with `___`. An inflected form such as `vocabularies` for `vocabulary` is not masked, because keeping the context helps learning.

## 7. Study stats

### Daily study volume

- Dates are local dates in the device time zone, `yyyy-MM-dd`. `study_logs.date` uses the same string, so lexical order is date order.
- The chart covers **the last 7 or 30 days including today**, and days without a record are filled with 0. If you have not studied today, today's bar is 0.
- Bar height = that day's `questions_answered` + `flashcards_viewed`.
- The axis maximum is the largest day in the chosen range, labelled `Peak %1$d a day`.

### Accuracy

- Accuracy = `correct × 100 ÷ answered`, floored to an integer, the same calculation as the quiz result screen. With no questions it is 0.
- `Overall accuracy` sums every stored day; `7-day accuracy` always uses **the last 7 days**, independent of the chart range.
- Answers that used a hint are not added to `questions_correct` (same rule as the quiz score).

### Day streak

- If there is a record today the count starts **today**; otherwise it starts **yesterday** and walks back one day at a time.
- Not having studied today does not break a streak that ran through yesterday (studying before midnight keeps it alive). With no record today and none yesterday the streak is 0.
- `Study days` is the number of days with a record, counting all of them even when they are not consecutive.

### Memorized by deck

- Each deck shows memorized ÷ total words as a percentage. Deleting a deck leaves `study_logs` alone, but the ratio only counts decks that exist now.

## 8. When records are stored

- Study records are written **once per finished round**, never per question.
- A quiz or focused review records when the last question moves to the result screen (`recordQuizSession(answered, correct)`).
- Flashcards and Today's review record when the last card is rated (`recordFlashcardSession(viewed, newlyMemorized)`). `newlyMemorized` counts only cards that changed to memorized in that round (already-memorized cards are not counted).
- Several rounds on the same day **add up** in that day's row through `INSERT … ON CONFLICT(date) DO UPDATE`.
- Closing the app before finishing a round means that round is not recorded.

## 9. Worked examples

Say you first learn `triage` on 6 December (device zone Asia/Seoul).

| Date | What happened | Mastery | Interval | Next due |
| --- | --- | --- | --- | --- |
| 12-06 | Added; due right away | 0 | 0 | `0` (due today) |
| 12-06 | `Got it` in Today's review | 1 | 1 day | 12-07 |
| 12-07 | `Got it` in Today's review | 2 | 3 days | 12-10 |
| 12-10 | Wrong in a multiple-choice quiz | 1 | 1 day | 12-11 |
| 12-11 | Correct spelling answer with a hint | 1 | 1 day | 12-12 |
| 12-12 | `Got it` again | 2 | 3 days | 12-15 |

- The miss on 12-10 dropped the interval back to 1 day, and the hinted correct answer on 12-11 left mastery unchanged.
- Finishing a quiz in the same period adds that round's questions and answers to the matching day's `study_logs` row.

## Where the rules live

| Rule | File | Tests |
| --- | --- | --- |
| Review interval, mastery, date boundary | `domain/ReviewScheduler.kt` | `ReviewSchedulerTest`, `ReviewRoomTest`, `ReviewMigrationTest` |
| Spelling grading, hint, example masking | `domain/SpellingRules.kt` | `SpellingRulesTest`, `QuizEngineTest` |
| Quiz generation and grading | `domain/QuizEngine.kt` | `QuizEngineTest` |
| Study stats, streak, accuracy | `domain/StudyStats.kt` | `StudyStatsTest`, `StudyLogRoomTest`, `StudyLogMigrationTest` |
| Miss recording, release, focused-review targets | `domain/WrongAnswerRules.kt` | `WrongAnswerRulesTest`, `WrongAnswerRoomTest`, `WrongAnswerMigrationTest` |
