**한국어** | [English](release-history.en.md) | [README](../README_ko.md)

# 릴리스 히스토리

`hanjoongcho/vocabook`은 SemVer 형식의 `v*` 태그로 배포합니다. 태그를 푸시하면 GitHub Actions가 단위 테스트와 서명된 릴리스 APK 빌드를 수행하고 `app-release.apk`를 Release에 첨부합니다. 아래 날짜는 GitHub Release 공개 시각을 한국 시간(Asia/Seoul)으로 옮긴 값이고, versionCode·DB 버전은 각 태그의 `app/build.gradle.kts`와 `VocabookDatabase.kt`를 직접 확인했습니다.

| 버전 | versionCode | 배포(KST) | DB 버전 | 주요 변경 | PR |
| --- | --- | --- | --- | --- | --- |
| [v0.0.1](https://github.com/hanjoongcho/vocabook/releases/tag/v0.0.1) | 1 | 2026-12-06 08:42 | 2 | 첫 릴리스. 오답 노트 및 집중 복습 모드(이슈 [#1](https://github.com/hanjoongcho/vocabook/issues/1))와 블루 플래시카드·발음 스피커 런처 아이콘. `wrong_answers` 테이블 도입. | [#6](https://github.com/hanjoongcho/vocabook/pull/6), [#7](https://github.com/hanjoongcho/vocabook/pull/7) |
| [v0.1.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.1.0) | 2 | 2026-12-06 10:56 | 3 | 스펠링 직접 입력 퀴즈 모드(이슈 [#2](https://github.com/hanjoongcho/vocabook/issues/2))와 복습 주기(SRS)·오늘의 복습(이슈 [#3](https://github.com/hanjoongcho/vocabook/issues/3)). `words`에 복습 일정 4개 컬럼과 `MIGRATION_2_3` 추가. | [#8](https://github.com/hanjoongcho/vocabook/pull/8), [#9](https://github.com/hanjoongcho/vocabook/pull/9) |
| [v0.2.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.2.0) | 3 | 2026-12-06 11:35 | 4 | 학습 통계 대시보드(이슈 [#4](https://github.com/hanjoongcho/vocabook/issues/4)). `study_logs` 테이블과 `MIGRATION_3_4` 추가. | [#10](https://github.com/hanjoongcho/vocabook/pull/10) |
| [v0.3.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.3.0) | 4 | 2026-12-06 12:13 | 4 | 한국어·영어 다국어 지원(이슈 [#5](https://github.com/hanjoongcho/vocabook/issues/5)). `values-en/strings.xml`을 `values/`와 1:1로 두고, Android 13+ 앱별 언어(`locales_config.xml`·`android:localeConfig`)와 문자열 키·포맷 인자 일치 테스트 추가. | [#11](https://github.com/hanjoongcho/vocabook/pull/11) |
| [v0.4.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.4.0) | 5 | 2026-12-09 21:54 | 4 | 초등 저학년 기초 단어장 4권(100단어) 시드. `StarterDeckContent`·`StarterDeckSeeder`가 주제별 25단어씩(동물과 자연·학교와 가족·음식과 집·동작·색·마음)을 만들고, 이미 쓰던 앱에는 `starter_decks_100_seeded` 플래그로 빠진 기초 단어장만 한 번 채웁니다. 이 릴리스에 한·영 실기기 스크린샷 10장도 처음 들어갔습니다. | [#12](https://github.com/hanjoongcho/vocabook/pull/12) |
| [v0.5.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.5.0) | 6 | 2026-12-09 22:32 | 4 | 학습자 프로필(사진·이름). `LearnerProfileStore`가 이름과 사진 경로를 `SharedPreferences`(`vocabook_prefs`)에, 사진 파일을 앱 내부 저장소에 두고, 홈 맨 위 아바타와 퀴즈 결과·플래시카드 완료(`Screen.FlashcardResult`) 화면이 등록한 이름으로 인사합니다. | [#13](https://github.com/hanjoongcho/vocabook/pull/13) |
| [v0.6.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.6.0) | 7 | 2026-12-10 00:36 | 4 | 프로필 사진을 드래그·1\~4배 핀치로 위치를 잡아 원형 아바타에 맞춰 자르는 다이얼로그(`LearnerPhotoCrop`, 512×512 JPEG). 실기기에서 사진을 읽지 못하던 `decodeBounded` 버그를 고치고, 사진을 읽는 동안 진행 표시와 가로 모드 뷰포트 보정을 넣었습니다. | [#14](https://github.com/hanjoongcho/vocabook/pull/14) |
| [v0.7.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.7.0) | 8 | 2026-12-16 12:37 | 4 | 단어 추가 팝업을 열 때 클립보드의 JSON(`{"word","meaning","example","memo"}`)을 초안으로 채웁니다. `ClipboardWordParser`가 코드블록으로 감싼 JSON도 읽고, JSON 객체 뒤에 글자가 더 붙어 있으면 무시하며, 이미 있는 단어를 수정할 때는 클립보드를 읽지 않습니다. | [#16](https://github.com/hanjoongcho/vocabook/pull/16) |
| [v0.8.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.8.0) | 9 | 2026-12-23 05:58 | 4 | 고양이 단어카드 런처 아이콘 적용과 앱 primary 색을 런처 청록 계열로 맞춘 테마 변경. README에 런처 아이콘 추가. | [#18](https://github.com/hanjoongcho/vocabook/pull/18) |
| [v0.9.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.9.0) | 10 | 2026-12-23 06:39 | 4 | 앱 테마를 원래 인디고(`#4F46E5`)로 되돌리고 고양이 런처 아이콘 배경을 인디고 컬러로 맞춤. | [#20](https://github.com/hanjoongcho/vocabook/pull/20) |
| [v0.10.0](https://github.com/hanjoongcho/vocabook/releases/tag/v0.10.0) | 11 | 2026-12-23 07:06 | 4 | 런처 앱 이름 변경 — 한국어 `단어장`, 영어 `VocaBook`. **현재 최신 릴리스.** | [#21](https://github.com/hanjoongcho/vocabook/pull/21) |

- 열한 릴리스 모두 `app-release.apk`(12.5\~12.7MB)를 첨부합니다.
- 릴리스 노트는 GitHub의 자동 생성 방식을 쓰므로 PR 제목이 그대로 변경 목록이 됩니다. v0.4.0만 예외로, 버전 상향 커밋이 든 PR 브랜치에 먼저 태그를 찍어 배포하고 그 뒤에 PR `#12`를 `main`에 머지해 노트에는 `Full Changelog` 링크만 남았습니다.
- 태그의 `versionName` 기본값은 v0.2.0부터 `0.2.0` 형식입니다. v0.1.0 태그만 `v0.1.0`처럼 `v`가 붙어 있습니다(`v0.2.0`에서 바로잡음).

## 흐름 요약

- **2026-12-05 밤 \~ 12-06 낮** — 첫 배포(v0.0.1)부터 다국어(v0.3.0)까지 하루 안에 네 번 배포했습니다.
  - v0.0.1 오답 노트·집중 복습 → v0.1.0 스펠링 퀴즈 + SRS·오늘의 복습 → v0.2.0 학습 통계 → v0.3.0 한·영 다국어.
- **2026-12-09 밤 \~ 12-16 낮** — 기초 단어장부터 클립보드 채우기까지 네 번 더 배포했습니다. v0.4.0(12-09 21:54)에서 v0.6.0(12-10 00:36)까지는 두 시간 반 사이에 세 번 나갔습니다.
  - v0.4.0 초등 저학년 기초 단어장 4권(100단어) → v0.5.0 학습자 프로필(사진·이름) → v0.6.0 사진 자르기와 실기기 사진 로딩 수정 → v0.7.0 클립보드 JSON 자동 채우기.
- **2026-12-23** — 고양이 단어카드 런처 아이콘과 청록 테마(v0.8.0) → 인디고 테마 원복과 인디고 고양이 아이콘(v0.9.0) → 런처 앱 이름 `단어장`·`VocaBook` 변경(v0.10.0) 순으로 세 번 배포했습니다.
- **DB는 v0.0.1의 2 → v0.1.0의 3 → v0.2.0의 4**로 두 번 확장했고, v0.3.0부터 v0.10.0까지 여덟 릴리스는 DB를 바꾸지 않았습니다.
  - 버전 1(`decks`·`words`만 있던 첫 스키마)은 릴리스로 나가지 않았습니다. 오답 노트가 첫 릴리스에 함께 들어가 v0.0.1이 곧 버전 2입니다. `1.json`과 `MIGRATION_1_2`는 그 경로를 검증하려고 남겨 두었습니다.
  - 매번 `CREATE TABLE IF NOT EXISTS`·`ALTER TABLE` 마이그레이션과 스키마 JSON(`app/schemas/.../N.json`), Robolectric 마이그레이션 테스트를 함께 넣었습니다. 자세한 스키마는 [아키텍처 및 DB 스키마](architecture.ko.md)에 있습니다.
  - v0.4.0 이후 늘어난 데이터는 Room 밖에 있습니다. 프로필 이름·사진은 `SharedPreferences`와 앱 내부 사진 파일에, v0.7.0의 클립보드 파서는 저장소 없는 도메인 로직(`ClipboardWordParser`)에 두어 스키마 변경이 없었습니다.
- **테스트는 릴리스마다 늘렸습니다** — v0.0.1 `@Test` 41개 → v0.1.0 95개 → v0.2.0 118개 → v0.3.0 128개 → v0.4.0 145개 → v0.5.0 161개 → v0.6.0 182개 → v0.7.0 198개이고, v0.8.0~v0.10.0은 198개를 그대로 유지했습니다. 기능마다 규칙 테스트를 같은 커밋에 넣었고, 지금은 CSV·퀴즈·스펠링·복습 주기·학습 통계·오답 규칙·기초 단어장 시드·학습자 프로필·사진 자르기·클립보드 파서·Room·마이그레이션·문자열 리소스까지 모두 JVM 테스트로 덮습니다.

## 릴리스 만들기

```bash
git tag v0.10.0
git push origin v0.10.0
```

1. GitHub Actions가 JDK 17과 Android SDK(플랫폼 37)를 준비하고, `KEYSTORE_BASE64` 시크릿을 디코딩해 키스토어를 만듭니다.
2. 태그 이름에서 `v`를 뗀 값을 `versionName`으로 사용해 `./gradlew testDebugUnitTest assembleRelease`를 실행합니다(`v0.10.0` → `0.10.0`). `versionCode`는 그 커밋의 `app/build.gradle.kts` 기본값을 씁니다.
3. `apksigner`로 APK 서명을 검증하고 `app-release.apk`를 아티팩트로 올린 뒤, 태그 이름으로 GitHub Release를 만들어 APK와 자동 생성된 릴리스 노트를 첨부합니다.

- 수동 실행(`workflow_dispatch`)에서는 `release_tag` 입력에 태그를 넣으면 같은 과정을 거쳐 Release가 만들어지고, 비워 두면 APK 아티팩트만 업로드합니다.
- 필요한 시크릿은 `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` 네 가지입니다.
- 각 릴리스의 전체 변경 목록은 Release 페이지의 `Full Changelog` 링크(예: [v0.9.0...v0.10.0](https://github.com/hanjoongcho/vocabook/compare/v0.9.0...v0.10.0))에서 볼 수 있습니다.
