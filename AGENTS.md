# AGENTS.md

이 저장소에서 문서를 읽고, 코드를 고치고, 문서를 쓰는 **AI 에이전트**(Claude Code, Codex, Copilot, Cursor, Gemini 등)가 따르는 규칙입니다. 규칙 자체를 다시 적기보다 **어느 규칙이 어디에 있는지**를 알려 주는 진입점이며, 4절에 PR 전 순서, 5절에 코드 작업 컨벤션을 둡니다.

## 1. 저장소가 단일 진실 공급원(SSOT)

이 저장소에 커밋된 Markdown 문서가 프로젝트의 **단일 진실 공급원(SSOT)**입니다. 앱이 무엇이고, 어떻게 빌드·릴리스하며, 코드를 어떻게 조직하고, 기여가 무엇을 따라야 하고, 문서를 어떻게 쓰는지는 이 파일들에서만 정합니다. 문서는 소스와 함께 저장소에 있습니다.

문서는 두 층으로 나뉘고, 원본은 첫째 층뿐입니다.

- **SSOT — 정본 문서 (1.1).** 저장소 루트와 `docs/` 아래의 프로젝트 Markdown입니다. 규칙, 버전, 경로, 결정은 여기서 정의하고 다른 곳에는 없습니다.
- **파생·가이드 문서 (1.2).** `AGENTS.md`와 GitHub Wiki입니다. SSOT를 따르고, 그 규칙이나 값을 가져와야 하면 인용하거나 링크하며, SSOT가 비워 둔 부분 — 작업을 어떻게 수행하는지, 체크리스트, 작업 방법 — 은 자유롭게 정의할 수 있습니다. 다만 SSOT가 소유한 사실을 결정하는 자리가 되어서는 안 됩니다. 둘이 어긋나면 SSOT가 옳고 가이드 문서를 고칩니다.

### 1.1 SSOT 문서

| 저장소 문서 | 무엇의 원본인가 |
| --- | --- |
| `README.md`, `README_ko.md` | English·한국어 README: 앱 소개, 주요 기능, 스크린샷, 다운로드, 빌드·릴리스 요약 |
| `docs/study-guide.en.md`, `docs/study-guide.ko.md` | 학습 가이드: 기초 단어장, 홈·학습자 프로필, 단어장 관리, 단어 추가와 클립보드 JSON, CSV, 플래시카드와 TTS, 퀴즈 2종, 오답 노트, 오늘의 복습, 학습 통계, 언어 설정 |
| `docs/srs-and-stats-rules.en.md`, `docs/srs-and-stats-rules.ko.md` | SRS 복습 간격·날짜 경계, 스펠링 채점·힌트 정책, 연속 학습일·정답률·암기율 계산 |
| `docs/architecture.en.md`, `docs/architecture.ko.md` | 아키텍처 및 DB 스키마: 기술 스택, 저장소·패키지 구조와 계층 규칙, 수동 DI, Room DB v1→v4 테이블·마이그레이션, 기초 단어장 시드, `SharedPreferences`, 테스트 전략, 빌드·CI |
| `docs/release-history.en.md`, `docs/release-history.ko.md` | 릴리스 태그·versionCode·날짜·주요 변경사항 |
| `LICENSE` | GPL-3.0 라이선스 |

### 1.2 파생·가이드 문서

| 문서 | 하는 일 |
| --- | --- |
| `AGENTS.md` | 이 파일: 규칙이 어디 있는지 가리키는 지도, PR 전에 따르는 순서(4절), 코드 작업 컨벤션(5절) |
| GitHub Wiki | SSOT 문서를 열람용으로 요약한 미러. SSOT를 뒤따라 유지합니다(2절) |

## 2. GitHub Wiki는 미러이지 정본이 아니다

- 위키(`vocabook.wiki`)는 GitHub만 제공하는 별도 git 저장소입니다. 클론·릴리스 tarball·오프라인 체크아웃에는 들어오지 않으므로 코드를 오프라인에서 읽는 사람에게는 닿지 않습니다.
- 저장소 문서를 열람용으로 요약한 미러로 읽고, 저장소 문서보다 늦을 수 있다고 여기세요.
- 위키 페이지와 저장소 문서가 어긋나면 **저장소 문서가 이깁니다.** 위키를 고칩니다.
- 프로젝트 규칙·아키텍처 결정·기여 정책을 위키에만 적지 않습니다. 먼저 저장소 문서를 바꾸고, 이어서 맞는 위키 페이지에 반영합니다.

## 3. 문서 규칙

- `README.md`(English)와 `README_ko.md`(한국어)는 1:1로 유지합니다. 한쪽을 바꾸면 같은 변경에서 다른 쪽도 같은 섹션·링크·이미지로 바꿉니다.
- `docs/*.en.md`와 `docs/*.ko.md`도 1:1 쌍입니다. 한쪽을 바꾸면 다른 쪽도 같은 변경에서 바꿉니다.
- 복사하지 말고 링크합니다. 규칙은 하나의 집만 있습니다(1.1절 표). 다른 문서는 가리키기만 하며, 규칙이 옮겨지면 두 벌을 남기지 말고 포인터를 고칩니다.
- `docs/architecture.*.md`의 기술 스택·저장소 구조·DB 스키마 표처럼 사실을 담은 표는 그 문서 하나에만 둡니다. `AGENTS.md`는 그 문서를 인용·링크합니다.
- 화면 문구는 문서가 아닙니다. 사용자에게 보이는 문구는 `app/src/main/res/values/strings.xml`과 `values-en/strings.xml`(1:1)에 있습니다(5.6절).
- 저장소 Markdown은 GitHub에서 렌더링됩니다. 상대 링크는 저장소 기준 경로(`./docs/...`)로 씁니다.

## 4. PR 전에

1. 손대는 영역의 정본 문서를 먼저 읽습니다 — 사용법·화면 동작은 `docs/study-guide.*.md`, 복습·채점·통계 규칙은 `docs/srs-and-stats-rules.*.md`, 구조·스택·DB는 `docs/architecture.*.md`, 릴리스는 `docs/release-history.*.md`.
2. 기준 브랜치는 `main`입니다. `origin/main`에서 브랜치를 따고 PR base도 `main`입니다. 머지는 사람이 합니다. (사용자가 요청한 문서 작업은 예외로 `main`에 직접 반영할 수 있습니다 — 5.8절)
3. 코드를 바꾸면 `./gradlew testDebugUnitTest assembleDebug`가 통과해야 하고, 바꾼 로직에 대응하는 테스트를 같은 커밋에 넣습니다.
4. 사용자에게 보이는 문구는 `values/strings.xml`과 `values-en/strings.xml`에 같은 키·포맷 인자로 함께 넣습니다.
5. DB 스키마를 바꾸면 `version` 증가 · `Migration` · `app/schemas/*.json` · 마이그레이션 테스트를 함께 넣습니다.
6. 버전(`versionCode`/`versionName`)은 요청받지 않았으면 올리지 않습니다.
7. 문서가 바뀌면 `README.md` ↔ `README_ko.md`, `docs/*.en.md` ↔ `docs/*.ko.md`의 1:1과 깨진 링크가 없는지 확인하고, 위키 요약도 바뀌면 위키 미러를 고치거나 PR 본문에 남깁니다.
8. `model/`·`domain/`에 `import android` / `import androidx`가 새로 들어가지 않았는지 확인합니다.

## 5. 코드 작업 컨벤션

아래는 코드를 고칠 때 따르는 작업 방법입니다. 구조·기술 스택·DB 스키마·기능 규칙 같은 사실의 원본은 [아키텍처 및 DB 스키마](./docs/architecture.ko.md), [SRS 복습 및 통계 규칙](./docs/srs-and-stats-rules.ko.md), [학습 가이드](./docs/study-guide.ko.md)입니다.

### 5.1 손대기 전에

- [docs/architecture.ko.md](./docs/architecture.ko.md)의 1·2·4·5절(개요, 기술 스택, 패키지 구조, 계층 규칙)과 손대는 기능의 정본 문서를 먼저 읽습니다.
- `git fetch origin` 후 `origin/main`에서 브랜치를 땁니다: `feat/`·`fix/`·`docs/`·`build/`·`test/`·`refactor/` 접두사 + kebab-case.
- 손대기 전에 `./gradlew testDebugUnitTest`로 기준선이 통과하는지 확인합니다.
- 요청 범위를 넘는 리팩터링·의존성 추가·버전업은 하지 않습니다. 필요해 보이면 이슈나 PR 설명에 제안으로 적습니다.
- 이 저장소에 없는 기술(Hilt, Navigation Compose, UseCase 클래스 계층, Retrofit·OkHttp, DataStore, WorkManager, 멀티모듈, `app/src/androidTest`, `@Preview`, 다중 프로필·로그인, 앱 자체 백업)은 만들지 않습니다. 목록은 [docs/architecture.ko.md §14](./docs/architecture.ko.md)에 있습니다.

### 5.2 계층 규칙

- 계층별 책임·금지 import·값 흐름은 [docs/architecture.ko.md §5](./docs/architecture.ko.md)가 원본입니다. 요약하면 `model/`·`domain/`은 순수 Kotlin(Android 의존 없음), `data/`만 Room을 알고, `ui/`는 `VocabookUiState` 하나를 그리고 사용자 동작은 `VocabookViewModel` 함수로 올려 보냅니다.
- `model/`은 데이터와 화면 상태만 담고 사용자에게 보여 줄 문구(리소스 id 포함)도 넣지 않습니다. `domain/`은 값을 받아 값을 돌려주는 규칙만 담습니다(`CsvCodec`, `ClipboardWordParser`, `QuizEngine`, `SpellingRules`, `ReviewScheduler`, `StudyStats`, `WrongAnswerRules`).
- 숫자·날짜 계산은 `clock: () -> Long`과 `ZoneId`를 주입받아 처리해 테스트가 `Asia/Seoul`과 고정 시각으로 검증하게 합니다.
- 사진 `Bitmap`(`android.graphics`)은 `model/`·`domain/`에 넣지 않습니다. 자르기 계산은 `data/LearnerPhotoCrop.kt`, 디코드·저장은 `data/LearnerProfileStore.kt`, 화면용 `ImageBitmap`은 `ui/VocabookViewModel`이 들고 있습니다.
- `ClipboardWordParser`는 Android 표준 `org.json`을 쓰지만 `android`·`androidx` import는 없어 `domain/` 규칙에 걸리지 않습니다. 순수 JVM에는 `org.json`이 없어 `ClipboardWordParserTest`는 Robolectric으로 실행합니다.
- `VocabookApp`은 `when (state.screen)`으로 화면을 고르고, 뒤로 가기는 `VocabookViewModel.goBack()`이 화면별 목적지를 정합니다. 화면 목록과 상태 흐름은 [docs/architecture.ko.md §6](./docs/architecture.ko.md)에 있습니다.

### 5.3 DI와 영속성

- DI는 `VocabookApplication`이 `by lazy`로 만드는 **수동 DI**입니다. `VocabookViewModel`은 `application as VocabookApplication`에서 의존성을 받고, `Random`·`clock`·`zoneId`도 기본 인자로 주입받습니다. Hilt·Dagger를 쓰지 않습니다.
- Room: `vocabook.db`, 테이블 `decks`·`words`·`wrong_answers`·`study_logs`, 스키마 JSON `1.json`~`4.json`의 내용은 [docs/architecture.ko.md §8](./docs/architecture.ko.md)이 원본입니다.
- **스키마 변경 절차**: ① Entity 수정 → ② `@Database(version = N + 1)` → ③ `Migration` 작성·등록 → ④ `app/schemas/.../N+1.json` 커밋 포함 → ⑤ 마이그레이션 테스트 추가. `fallbackToDestructiveMigration()`을 추가하지 않습니다.
- DAO 조회는 `Flow<T>`(관찰) 또는 `suspend`(단발), 쓰기는 `suspend`입니다. 앱 코드에 `allowMainThreadQueries()`는 없습니다. 날짜별 누적은 `INSERT … ON CONFLICT(date) DO UPDATE` 쿼리 하나(`accumulate`)로 처리합니다.
- 단어 내용을 수정해도 복습 일정(`next_review_at` 등)은 그대로 둡니다. 일정은 플래시카드·퀴즈 평가에서만 `VocabookRepository.recordReview(wordId, result)`를 거쳐 바뀝니다. 일정을 직접 만지지 마세요.
- `SharedPreferences` 파일·키(`vocabook_settings` / `quiz_input_mode`, `vocabook_prefs` / `learner_name`·`learner_photo_path`·`starter_decks_100_seeded`)는 [docs/architecture.ko.md §9](./docs/architecture.ko.md)가 원본입니다. 저장 문자열은 `QuizInputMode.storageValue` 하나만 쓰고, 모르는 값은 `MultipleChoice`로 되돌립니다.
- 프로필 사진은 `PickVisualMedia`로 고르고 `filesDir/vocabook_profile/`에 512×512 JPEG로 저장합니다. `decodeBounded()`는 **크기만 재는 단계(`inJustDecodeBounds = true`)의 `null` 반환을 성공으로 봐야** 합니다(실기기에서 `outWidth`·`outHeight`만 채우고 `null`을 돌려줌 — `LearnerPhotoFilesTest`가 이 규칙을 확인).

### 5.4 기능 규칙의 집

- 복습 간격 단계(`1 → 3 → 7 → 14 → 30 → 60`일), 날짜 경계, 평가 결과(`Remembered`·`Forgot`·`Hinted`), 스펠링 채점·힌트 정책, 연속 학습일·정답률·암기율 계산은 [docs/srs-and-stats-rules.ko.md](./docs/srs-and-stats-rules.ko.md)가 원본입니다. 정책을 바꾸면 같은 커밋에서 그 문서와 대응 테스트(`ReviewSchedulerTest`, `SpellingRulesTest`, `StudyStatsTest`, `QuizEngineTest`)를 함께 고칩니다.
- CSV 형식·헤더 별칭·중복 판정, 클립보드 JSON 파싱 규칙, 학습자 프로필·단어장·오늘의 복습·학습 통계 화면 동작은 [docs/study-guide.ko.md](./docs/study-guide.ko.md)와 [docs/architecture.ko.md](./docs/architecture.ko.md) 10절이 원본입니다.
- 클립보드 JSON은 단어 추가 팝업이 **새 단어(`word == null`)로 처음 열릴 때 한 번만** 읽고, `word`·`meaning`이 비어 있지 않은 문자열인 JSON 객체만 받습니다. 기존 단어 수정에는 읽지 않습니다. 파싱은 `domain/ClipboardWordParser` 하나에만 둡니다.

### 5.5 테스트·빌드

- 테스트 전략·현재 테스트 수는 [docs/architecture.ko.md §12](./docs/architecture.ko.md), 빌드·CI는 13절, 명령은 [README_ko.md](./README_ko.md)가 원본입니다. 최소 검증은 `./gradlew testDebugUnitTest assembleDebug`입니다.
- 새 규칙(CSV·퀴즈·오답·복습 주기·학습 통계·저장소·사진 자르기·기초 단어장 시드·클립보드 JSON·문자열 리소스)에는 같은 커밋에 단위 테스트를 추가합니다.
- 무작위성이 끼는 로직은 `Random(seed)`를 주입해 재현 가능하게 테스트합니다(`QuizEngine.buildQuiz(words, random = Random(42))`). 시간이 끼는 로직은 `clock`과 `ZoneId`를 고정해 `Asia/Seoul` 기준으로 검증합니다.
- 기초 단어장 시드 테스트는 `VocabookApplication.onCreate`가 시드를 부르지 않도록 `@Config(application = Application::class)`로 앱 콜백을 끄고 직접 시드합니다. 문자열 리소스의 Robolectric 해석을 위해 `app/build.gradle.kts`의 `testOptions.unitTests.isIncludeAndroidResources = true`를 끄지 마세요.

### 5.6 다국어 규칙

- 기준은 `app/src/main/res/values/strings.xml`(한국어)이고, `values-en/strings.xml`에 **모든 키를 1:1로** 둡니다. 한쪽에만 키를 추가하면 `StringsResourceParityTest`가 실패합니다. 포맷 인자는 두 파일에서 개수·순서·타입이 같아야 하고, 어순을 바꾸려면 위치 지정자(`%2$d` …)를 그대로 쓰면서 문장만 재배치합니다.
- 직역 대신 화면에서 자연스러운 영어를 씁니다(`외웠어요` → `Got it`, `다시 볼래요` → `Review again`, `오답 노트` → `Missed words`). `StringsResourceParityTest.flashcardActionsUseNaturalEnglish`가 대표 문구를 고정합니다.
- 앱은 로케일을 강제하지 않습니다. `res/xml/locales_config.xml`의 `ko`·`en`과 매니페스트 `android:localeConfig`로 Android 13+ 앱별 언어 설정만 지원하고, 그 밖의 기기 언어는 기본값(한국어)으로 보입니다. 앱 이름은 한국어 `단어장`, 영어 `VocaBook`입니다.
- 날짜·요일은 화면 로캘을 따릅니다(오답 날짜 `date_pattern`, 통계 요일 `DateTimeFormatter.ofPattern("E", 로캘)`). `Locale.KOREAN` 같은 고정 로캘을 코드에 다시 넣지 마세요. TTS 발음만 학습 대상이 영어라서 UI 언어와 무관하게 `Locale.US`를 씁니다.
- 두 칸으로 나뉜 UI(제목, 홈 학습 카드, 단어장 상세 액션 버튼, 플래시카드 평가 버튼, 통계 칩)는 영어 문구가 길어질 수 있으므로 `maxLines`·`overflow = TextOverflow.Ellipsis`·`weight`·`contentPadding`을 함께 확인합니다.
- 처음 실행 때 넣는 기초 단어장 4권의 이름은 `starter_deck_*` 리소스를 기기 언어에 맞춰 쓰고, 단어 뜻(한국어)·예문(영어)·메모는 학습 콘텐츠이므로 두 언어가 같습니다.

### 5.7 학습자 프로필·클립보드 (작업 메모)

- 프로필 저장은 `VocabookViewModel.saveLearnerProfile(name, pickedPhoto, removePhoto, crop)` 하나로 처리합니다(사진 읽기 실패 시 이름만 저장하고 `Notice.ProfilePhotoFailed`).
- 프로필 사진 자르기 UI는 `ui/VocabookApp.kt`의 `LearnerPhotoCropDialog`·`LearnerPhotoCropViewport`이고, 계산은 `data/LearnerPhotoCrop.kt`의 `LearnerPhotoCrop` 하나에 있습니다. 상대값(`PhotoCropTransform(zoom, offsetX, offsetY)`)으로 미리보기에서 맞춘 위치를 원본에 그대로 씁니다.
- 클립보드 읽기는 `ui/VocabookApp.kt`의 `readClipboardText()`(Android `ClipboardManager`)가 하고, 채웠을 때만 `word_editor_clipboard_filled` 한 줄을 보여 줍니다. 읽은 내용은 기기 밖으로 보내지 않습니다.

### 5.8 Git·커밋 규칙

- 기준 브랜치는 `main`입니다. `origin/main`에서 브랜치를 따고 PR base도 `main`입니다.
- 브랜치 이름: `feat/`, `fix/`, `docs/`, `build/`, `test/`, `refactor/` 접두사 + kebab-case.
- 커밋 메시지: `type: 한국어 요약` — Conventional Commits 접두사(`feat:`, `fix:`, `docs:`, `build:`, `test:`, `chore:`)를 쓰고 요약은 한국어로 씁니다.
- 커밋 작성자: `Bulbasaur <hanjoongcho@gmail.com>`.
- 커밋은 목적 단위로 나누고, PR 하나에는 논리적 변경 하나만 담습니다. **머지는 하지 않습니다.** PR 본문은 한국어로: 무엇을 왜 바꿨는지, 검증 명령과 결과, 스크린샷(UI 변경 시), 남은 리스크.
- 사용자가 "PR 없이 `main`에 바로" 반영하라고 하면 문서 변경은 `main`에 직접 커밋할 수 있습니다. 그 밖에는 `main`에 직접 push하거나 PR을 스스로 머지하지 않습니다.
- `git add -A`를 쓰지 말고 경로를 지정해 스테이징합니다. 커밋하면 안 되는 것: 빌드 산출물·캐시(`build/`, `app/build/`, `.gradle/`, `.kotlin/`), `local.properties`, 키스토어 파일(`*.jks`, `*.keystore`)과 비밀번호 파일(`.gitignore`에 등록됨), PR 본문 초안·스크래치 파일.

### 5.9 Do / Don't

| DO | DON'T |
| --- | --- |
| `model/`·`domain/`은 Android import 없는 순수 Kotlin으로 둔다 | `domain/`에 `Context`, Compose, Room, `android.*`를 import 한다 |
| 복습 일정은 `VocabookRepository.recordReview(wordId, result)`로만 바꾼다 | UI나 다른 저장소에서 복습 컬럼을 직접 만진다 |
| 새 화면 텍스트는 `values/strings.xml` + `values-en/strings.xml`에 같은 키·포맷 인자로 함께 넣는다 | 한쪽 로케일만 고치거나, ViewModel·model에 문구를 하드코딩한다 |
| DB 스키마를 바꾸면 Migration + `app/schemas/N+1.json` 커밋 + 테스트를 함께 넣는다 | `fallbackToDestructiveMigration()`으로 넘긴다 |
| DAO 조회는 `Flow`/`suspend`, 쓰기는 `suspend`로 둔다 | UI 스레드에서 블로킹 쿼리를 실행하거나 앱 코드에 `allowMainThreadQueries()`를 쓴다 |
| 변경 범위에 맞는 테스트를 같은 커밋에 넣는다 | 테스트 없이 규칙을 바꾸고 "나중에 추가"라고 적는다 |
| 요청 범위만 고치고, 더 나은 구조는 이슈·PR 설명에 제안한다 | 요청과 무관한 리팩터링·의존성 추가·버전업을 끼워 넣는다 |
| `main`에서 브랜치를 따 PR을 연다(사용자가 `main` 직접 반영을 요청한 문서 변경은 예외) | PR을 스스로 머지한다 |
