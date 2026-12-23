**English** | [한국어](release-history.ko.md) | [README](../README.md)

# Release History

`hanjoongcho/vocabook` ships as SemVer `v*` tags. Pushing a tag makes GitHub Actions run the unit tests and a signed release build, then attach `app-release.apk` to the GitHub Release. The dates below are the GitHub Release publication times converted to Korea Standard Time (Asia/Seoul); versionCode and DB version were read from `app/build.gradle.kts` and `VocabookDatabase.kt` at each tag.

| Version | versionCode | Released (KST) | DB version | Highlights | PRs |
| --- | --- | --- | --- | --- | --- |
| [v0.0.1](https://github.com/hanjoongcho/vocabook/releases/tag/v0.0.1) | 1 | 2026-12-06 08:42 | 2 | First release. Missed words and focused review (issue [#1](https://github.com/hanjoongcho/vocabook/issues/1)) plus the blue-flashcard, speaker launcher icon. Introduced the `wrong_answers` table. | [#6](https://github.com/hanjoongcho/vocabook/pull/6), [#7](https://github.com/hanjoongcho/vocabook/pull/7) |
| [v0.1.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.1.0) | 2 | 2026-12-06 10:56 | 3 | Spelling quiz mode (issue [#2](https://github.com/hanjoongcho/vocabook/issues/2)) and the review schedule (SRS) with Today's review (issue [#3](https://github.com/hanjoongcho/vocabook/issues/3)). Four schedule columns on `words` and `MIGRATION_2_3`. | [#8](https://github.com/hanjoongcho/vocabook/pull/8), [#9](https://github.com/hanjoongcho/vocabook/pull/9) |
| [v0.2.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.2.0) | 3 | 2026-12-06 11:35 | 4 | Study stats dashboard (issue [#4](https://github.com/hanjoongcho/vocabook/issues/4)). Added the `study_logs` table and `MIGRATION_3_4`. | [#10](https://github.com/hanjoongcho/vocabook/pull/10) |
| [v0.3.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.3.0) | 4 | 2026-12-06 12:13 | 4 | Korean and English support (issue [#5](https://github.com/hanjoongcho/vocabook/issues/5)). `values-en/strings.xml` kept 1:1 with `values/`, Android 13+ per-app language (`locales_config.xml` · `android:localeConfig`), and tests for key/format-argument parity. | [#11](https://github.com/hanjoongcho/vocabook/pull/11) |
| [v0.4.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.4.0) | 5 | 2026-12-09 21:54 | 4 | Seeded four starter decks of 100 elementary-school words. `StarterDeckContent` · `StarterDeckSeeder` build 25 words per topic (animals and nature, school and family, food and home, actions · colors · feelings), and on an existing install the `starter_decks_100_seeded` flag fills in only the missing starter decks, once. The ten Korean and English device screenshots also landed in this release. | [#12](https://github.com/hanjoongcho/vocabook/pull/12) |
| [v0.5.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.5.0) | 6 | 2026-12-09 22:32 | 4 | Learner profile (photo and name). `LearnerProfileStore` keeps the name and photo path in `SharedPreferences` (`vocabook_prefs`) and the photo file in app-internal storage, and the avatar at the top of Home plus the quiz result and flashcard result (`Screen.FlashcardResult`) screens greet the learner by that name. | [#13](https://github.com/hanjoongcho/vocabook/pull/13) |
| [v0.6.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.6.0) | 7 | 2026-12-10 00:36 | 4 | A crop dialog (`LearnerPhotoCrop`, 512×512 JPEG) where the profile photo is dragged and pinched at 1\~4× to fit the round avatar. It fixes the `decodeBounded` bug that stopped photos loading on a real device, and adds a progress indicator while the photo is read plus a viewport fix for landscape. | [#14](https://github.com/hanjoongcho/vocabook/pull/14) |
| [v0.7.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.7.0) | 8 | 2026-12-16 12:37 | 4 | Opening the add-word dialog pre-fills it from a JSON object on the clipboard (`{"word","meaning","example","memo"}`). `ClipboardWordParser` also reads JSON wrapped in a code block, ignores a JSON object followed by extra text, and is not consulted when editing an existing word. | [#16](https://github.com/hanjoongcho/vocabook/pull/16) |
| [v0.8.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.8.0) | 9 | 2026-12-23 05:58 | 4 | Cat vocabulary-card launcher icon and the app primary color aligned to the launcher teal tone. Added the launcher icon to the README. | [#18](https://github.com/hanjoongcho/vocabook/pull/18) |
| [v0.9.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.9.0) | 10 | 2026-12-23 06:39 | 4 | Restored the app theme to its original indigo (`#4F46E5`) and recolored the cat launcher icon background to match. | [#20](https://github.com/hanjoongcho/vocabook/pull/20) |
| [v0.10.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.10.0) | 11 | 2026-12-23 07:06 | 4 | Launcher app name changed — `단어장` in Korean, `VocaBook` in English. **Current latest release.** | [#21](https://github.com/hanjoongcho/vocabook/pull/21) |

- All eleven releases attach `app-release.apk` (12.5\~12.7 MB).
- Release notes use GitHub's auto-generated form, so the PR titles are the change list. v0.4.0 is the exception: the tag was pushed on the pull-request branch that carried the version-bump commit, and PR `#12` was merged into `main` afterwards, so its notes carry only the `Full Changelog` link.
- From v0.2.0 the tag's `versionName` default is the plain `0.2.0` form. The v0.1.0 tag alone carries the `v` prefix (`v0.1.0`), which was corrected in v0.2.0.

## Timeline at a glance

- **2026-12-05 night to 12-06 midday** — four releases within a day, from the first release (v0.0.1) to bilingual UI (v0.3.0):
  - v0.0.1 missed words and focused review → v0.1.0 spelling quiz plus SRS and Today's review → v0.2.0 study stats → v0.3.0 Korean and English.
- **2026-12-09 night to 12-16 midday** — four more releases, from the starter decks to the clipboard fill. v0.4.0 (12-09 21:54) through v0.6.0 (12-10 00:36) went out three times in two and a half hours.
  - v0.4.0 four starter decks of 100 elementary-school words → v0.5.0 learner profile (photo and name) → v0.6.0 photo crop and the real-device photo loading fix → v0.7.0 clipboard JSON fill.
- **2026-12-23** — Three more releases: cat vocabulary-card launcher icon and teal theme (v0.8.0) → indigo theme restored with an indigo cat icon (v0.9.0) → launcher app name changed to `단어장` / `VocaBook` (v0.10.0).
- **The DB grew twice**: 2 in v0.0.1 → 3 in v0.1.0 → 4 in v0.2.0, and the eight releases from v0.3.0 to v0.10.0 left it unchanged.
  - Version 1 (the first schema with only `decks` and `words`) never shipped: the missed-words notebook landed in the first release, so v0.0.1 is already version 2. `1.json` and `MIGRATION_1_2` stay in the repository to cover that path in tests.
  - Every step added a `CREATE TABLE IF NOT EXISTS` / `ALTER TABLE` migration, a schema JSON (`app/schemas/.../N.json`), and a Robolectric migration test. The schema itself is on [Architecture & Database](architecture.en.md).
  - Data added after v0.4.0 lives outside Room: the profile name and photo sit in `SharedPreferences` and an app-internal photo file, and the v0.7.0 clipboard parser is storage-free domain logic (`ClipboardWordParser`), so neither changed the schema.
- **Tests grew with every release** — `@Test` 41 in v0.0.1 → 95 in v0.1.0 → 118 in v0.2.0 → 128 in v0.3.0 → 145 in v0.4.0 → 161 in v0.5.0 → 182 in v0.6.0 → 198 in v0.7.0, and v0.8.0 through v0.10.0 stayed at 198. Each feature brought its rule tests in the same commit, and today CSV, quiz, spelling, review schedule, study stats, miss rules, starter deck seeding, learner profile, photo crop, clipboard parsing, Room, migrations, and string resources are all covered by JVM tests.

## Publishing a release

```bash
git tag v0.10.0
git push origin v0.10.0
```

1. GitHub Actions sets up JDK 17 and Android SDK (platform 37) and decodes the `KEYSTORE_BASE64` secret into a keystore.
2. It takes the tag name minus `v` as `versionName` and runs `./gradlew testDebugUnitTest assembleRelease` (`v0.10.0` → `0.10.0`). `versionCode` comes from the `app/build.gradle.kts` default at that commit.
3. It verifies the APK signature with `apksigner`, uploads `app-release.apk` as an artifact, and creates a GitHub Release for the tag with the APK and generated release notes.

- A manual run (`workflow_dispatch`) with a `release_tag` input does the same and creates the release; leaving it empty uploads the APK artifact only.
- The required secrets are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.
- The full change list for each release is behind the `Full Changelog` link on its Release page (for example [v0.9.0...v0.10.0](https://github.com/hanjoongcho/vocabook/compare/v0.9.0...v0.10.0)).
