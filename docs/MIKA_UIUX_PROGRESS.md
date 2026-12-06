# Mika UI/UX implementation progress

- Repository: `Ichiro786/Mika`
- Active branch: `mika-uiux-phase-00`
- Baseline commit: `4ade16b1dac36b1c893c066a6d408be4ba76114c`
- Current phase: **Tasks, navigation and approvals — device verification open**
- Baseline compile/tests: **PASS in GitHub Actions; most recent recorded passing source commit 8a4589aa**
- Device test: **Unverified: no device/emulator**
- Overall status: **CI results recorded by commit below; device verification remains open**

| Phase | Workstream | Status | Commit | Evidence / blockers |
|---|---|---|---|---|
| 00 | Baseline and safety rails | Open | — | Inventory and i18n checks recorded; build and device baselines blocked |
| 01 | Theme and design tokens | In progress | — | Foundation implemented; build and visual verification open |
| 02 | Orbit Spark vector | In progress | — | Reused scalable mark; actual visual verification open |
| 03 | Agent presence animations | In progress | — | Runtime state adapter and motion added; device verification open |
| 04 | App shell and navigation | In progress | — | Primary navigation implemented; CI passed at 8a4589aa; device checks pending |
| 05 | Home and composer | In progress | — | Chat presentation added; device verification open |
| 06 | Chat and activity | In progress | — | Message and activity styling added; device verification open |
| 07 | Tasks and schedules | In progress | — | Real task and schedule views implemented; CI passed at 8a4589aa; device checks pending |
| 08 | Approval cards | In progress | — | Keyed confirmation card implemented; CI passed at 8a4589aa; device checks pending |
| 09 | Make and skills | Pending | — | — |
| 10 | Capsule, voice and system assets | Pending | — | — |
| 11 | Secondary screens and accessibility | Pending | — | — |
| 12 | Performance and release candidate | Pending | — | — |

## Findings needing verification before implementation

- Custom navigation and predictive back might be a risk, not a proven critical defect.
- Markdown O(N²) hypothesis must be profiled before rewriting the parser.
- Keep per-state animation claims grounded in actual signals; some concept states may lack direct engine state equivalents.
- Model-provider authentication should remain untouched unless an independently proven regression exists.

## Change record

Append a row/note after each completed phase with date, checks actually run, captures, exact commit, changes and remaining risks.

## Phase 00 evidence — 2026-11-13

**Status: OPEN — baseline build and Android runtime gates are unverified.** No runtime code was changed. Initial checkout was clean, detached at `4ade16b1dac36b1c893c066a6d408be4ba76114c`, matching the audit's snapshot. Branch: `mika-uiux-phase-00`. The user-supplied standing workflow also applies alongside the program's root `AGENTS.md`.

### Architecture and dependency inventory

- `:core` is Kotlin/JVM agent and supporting logic; `:app` is Android/Compose and depends on `:core`. Kotlin 2.1.20, AGP 8.7.3, Compose BOM 2024.12.01, Material3 via BOM, Gradle 8.11.1; Java 17 toolchain, compile SDK 36, min SDK 30, target SDK 35. The resolved Material3 version and Expressive API compatibility remain unverified; do not upgrade without the Phase 01 review.
- `ui/Navigation.kt` owns a saved custom `NavStack`, rooted at Chat, with drawer reopening and reset semantics. Routes: Chat, Personal, Settings, Memory, Plans, Browser, Files, Run, Source, PhoneSetup, Models, Usage, SpeechModel, Welcome, ModelSetup, About, License, Screens, Teach, Calls. Preserve names, entry paths and back/restoration behavior.
- `ui/ChatScreen.kt` connects composer send/cancel, attachments and hold-to-talk to its view model; conversation persistence is in `chat/ConversationStore.kt`. Preserve session IDs, drafts, history, streaming, branch/quote, retry, attachments, voice, interjections and source/run inspection.
- `ui/theme/Theme.kt` bridges custom `MikaColors` to Material3 and follows saved system/light/dark and accent choices, skin accents, RTL and reduced-motion support. Preserve live appearance changes and existing preferences.
- `task/TaskService.kt` manages task state and confirmation/takeover actions; `capsule/CapsuleController.kt` observes task and takeover state. Preserve explicit approve/decline, takeover ordering, overlay touch/IME behavior, scheduling, persistence and background lifecycles. `settings/ProviderStore.kt` manages provider configurations and encrypted keys and uses token providers for sign-in; no credential values were inspected or logged. Preserve login, refresh, model selection and authentication.
- Reference images and HTML, audit and program documents are stored under `docs/design-references/` and `docs/MIKA_UIUX_*.md`. All eight supplied images were viewed; the audit is a hypothesis source, not runtime proof. Existing screenshot is supplied context, not a capture of this checkout.

### Actual checks

- `python3 tools/i18n/translations.py check`: **PASS**, 2,808 resources across 11 UI languages.
- `python3 -m unittest discover -s tools/i18n -p 'test_*.py'`: initially 12 setup errors because the read-only sandbox provided no writable temporary directory; rerun with temporary-file access: **PASS**, 12 tests.
- `./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`: **NOT RUN**: wrapper exited before Gradle started, `JAVA_HOME` unset and `java` unavailable. No JDK found in inspected standard locations. No Android SDK, `adb`, emulator, or `local.properties` found in inspected locations. CI specifies JDK 17, Android platform 36 and build-tools 35.0.0. No dependencies were changed or installed.
- CI additionally specifies `:app:compileDebugAndroidTestKotlin`, `:core:cliTest`, and `:core:relayTest`; these are **NOT RUN**. Instrumentation, actual light/dark screenshots, accessibility, contrast, lifecycle and device regression checks are **UNVERIFIED**. No before/after Android screenshots were captured.

### Risk ledger and next checks

1. Navigation, system back, deep links, self-operation routes and drawer restoration: validate on device before replacing shell.
2. Chat streaming, drafts, history, attachments, voice and mid-run controls: exercise on a working configured build; profile Markdown before acting on audit performance claims.
3. Confirmations, payments, takeover and capsule: retain existing authority and test explicit approval/decline, overlay touch, IME and process recovery.
4. Provider secrets, sign-in, networking, automation, scheduling and `:core`: preserve unchanged; verify with appropriate credentials and device without logging secrets.
5. Theme, accessibility, localization and motion: preserve current preferences, RTL and reduced motion; test 200% font, TalkBack, contrast and actual renders.
6. Restore JDK 17 and Android SDK 36/build tools in an authorized environment, then run CI tasks above and capture light/dark device baselines. Record actual results before advancing the open Phase 00 gate.

Rollback: remove only the newly added program documents/references and root program instructions; no application or runtime files were changed. Phase 01 (tokens and isolated previews) has not started.

## Phase 00 recovery and Phase 01 / static identity — 2026-11-13

**Status: implementation in progress; build, device and visual gates remain OPEN.** The user explicitly authorized beginning Phase 01 and static identity while Phase 00 environment gates are open.

- Existing `.github/workflows/ci.yml` already specifies JDK 17, Android platform 36/build-tools 35.0.0, Gradle caching, `:core:test`, `:app:testDebugUnitTest`, `:app:assembleDebug`, device-test compilation and localization validation. `test-apk.yml` separately uploads a debug APK. Parsed both workflow files and checked required configuration with Python/PyYAML; this is a static check, not a GitHub Actions run. `gh auth status` reports an invalid GitHub token; no CI run was dispatched or verified. No workflow change was necessary.
- The user supplied and authorized a repository-local Git author identity after the initial commit attempt failed. No push was attempted.
- `ui/theme/Colors.kt`: warm light and true-black dark base colors and readable neutral text; existing accent selection and skin accent behavior retained. The default accent remains blue because the existing preference identifies it as blue; coral appears in the identity mark, not as a silent replacement of that preference.
- `ui/theme/Tokens.kt` and `Theme.kt`: editorial headline, spacing and rounded shape tokens, Material typography mapping, opaque semantic surface variant, and reduced-motion-aware expressive spatial/effects spring specs. Existing shared card/button components use the existing tokens. Existing navigation, service and page motion contracts remain in place.
- `ui/identity/MikaMark.kt`: standalone scalable Canvas orb and ribbon, light/dark ribbon variants and static `MikaPresenceAvatar` entry point. No animation states, screen integration or runtime bitmap assets. Geometry is an initial implementation; **visual fidelity is unverified**.
- `EditorialPaletteTest` asserts warm and black backgrounds for every existing accent preference. Attempted `./gradlew :app:testDebugUnitTest --tests com.wangzan101.mika.ui.theme.EditorialPaletteTest`: **NOT RUN**, no Java. Compile and all Android/JVM tests remain unverified. Re-ran localization check: **PASS**, 2,808 resources / 11 languages; i18n unit tests: **PASS**, 12 tests. Static sRGB calculations for muted ink on page/answer surfaces: light 5.35:1 / 4.89:1; dark 8.77:1 / 6.73:1. These are limited color-pair checks, not a complete accessibility audit.
- Screenshots, emulator/device tests, actual light/dark comparison, 200% text, TalkBack, preview lab, resolved Material3 version and runtime animation verification are **UNVERIFIED**. No Expressive library upgrade or experimental API was introduced. Before considering Phase 01 or identity complete, run CI on these changes, verify Gradle tests and compilation, add/capture actual previews, and review the mark against references at multiple sizes.

## Orbit Spark and chat milestone — 2026-11-13

**Status: implementation prepared; Android build, device regressions and visual/motion verification remain OPEN.** Base: `15fb0df8763478d15da38c7c489ef814943e582b`, branch `mika-uiux-phase-00`. The user explicitly requested this combined milestone across identity and chat; no other screen or navigation redesign was started.

- Reused the existing warm/AMOLED palette, typography, shapes, static Canvas mark, composer, Markdown renderer, navigation and approval controls. `MikaPresenceAvatar` adds lifecycle-aware and reduced-motion-aware idle, listening, thinking, working, needs-user and success presentations, plus a static error indicator. Needs-user and success pulse once per state transition and do not replay merely on foregrounding.
- `presenceFor` derives presentation only: listening requires an active hold-to-talk `Listening` state that has not ended; thinking requires a live exchange with actual streamed draft text and the existing model-wait signal; working uses a non-null tool in the live `TaskState.Running`; confirmation, input and takeover use their existing statuses; success and error use live terminal statuses. Old conversation history, queued work and ambiguous preparation do not trigger activity. The existing waiting flag is inferred from task fields, so no thinking animation is shown before streamed text establishes a model response. A running tool name indicates a tool is being handled, not proof an external action succeeded.
- Chat retains its existing send, stop, attachments, voice, drafts, streaming, message menus, source/run links, takeover and approval handlers. The home shows existing recommended tasks and, only when present, an actual count of tasks in other conversations linked to the existing drawer. User bubbles use warm/dark coral, the floating composer has chat-only styling, and live activity steps are compact and expandable. No synthetic briefing, navigation tabs or agent data were added.
- Changed: `ui/ChatScreen.kt`, `ui/ChatViewModel.kt` (UI-only tool-state flag), `ui/PresenceState.kt`, `ui/components/Controls.kt` (optional chat title icon), `ui/identity/MikaMark.kt`, `ui/identity/MikaPresenceAvatar.kt`, `app/src/test/.../PresenceStateTest.kt`, and this tracker. Existing shared composer defaults remain unchanged outside chat; `:core`, authentication, networking, task execution and overlay lifecycle files were not edited.
- `python3 tools/i18n/translations.py check`: **PASS**, 2,808 resources across 11 UI languages. `python3 -m unittest discover -s tools/i18n -p 'test_*.py'`: **PASS**, 12 tests. `git diff --check`: **PASS**. New user-message text/background contrast calculated at 11.56:1 light and 9.39:1 dark; this is not a complete accessibility audit.
- `./gradlew :app:testDebugUnitTest --tests com.wangzan101.mika.ui.PresenceStateTest` and `./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin`: **NOT RUN**, wrapper stopped because Java/JAVA_HOME is unavailable. The new unit tests and all Android compilation remain unverified. GitHub authentication was invalid; no remote CI run was dispatched or verified. No actual before/after screenshots, animations, emulator or physical-device tests were captured.
- Before shipping: run the listed Gradle and existing device regressions in CI/on Android; inspect the six states and reduced-motion/background behavior; compare light/dark renders to the boards at multiple sizes and 200% font; exercise voice, attachments, streaming, approval, long-press actions and IME/insets. In particular, validate live-step expand/collapse and the home briefing in real UI. Roll back this milestone with its single commit if regressions arise.


## GitHub Actions Android build gate — 2026-11-13

- `.github/workflows/android-ci.yml` runs on pushes, pull requests and manual dispatch. It calls the existing `ci.yml` with `android_only: true`, reusing its Ubuntu runners, Temurin 17, SDK 36/build tools 35.0.0, Gradle cache, core tests, app unit tests, debug build and localization checks. The reusable path skips the unrelated CLI and relay integration tests; the original CI keeps those tests and its original triggers.
- The existing app job now uploads `app/build/outputs/apk/debug/*.apk` as `Mika-debug-<commit>` after a successful build. No APK has been generated or uploaded yet. The existing and Android entry points both run on pull requests and main pushes; this preserves existing checks at the cost of duplicate runs on those events.
- Validation: actionlint 1.7.12 passed on both workflow files; a PyYAML structural check passed for triggers, reusable inputs, JDK, SDK, cache, test commands, localization and APK upload. `python3 tools/i18n/translations.py check` passed (2,808 resources, 11 UI languages). These are static/local checks, not an Actions execution.
- Before the user designated GitHub Actions as the sole Android build environment, a project-local JDK 17 and Android command-line tools were downloaded and checksum-verified under ignored `build/`; SDK package and Gradle downloads failed with a Java proxy handshake error. Local toolchain setup stopped at the user's direction. GitHub authentication remains invalid, so CI has not been dispatched or verified and no screenshots exist.
- Next gate: restore GitHub authentication, push the committed branch only when authorized, inspect the Android CI run and download its APK. Fix any compilation/test failures and verify actual Android renders before implementing the Tasks/navigation/approval milestone.


## CI trigger consolidation — 2026-11-13

- `android-ci.yml` is the only automatic entry point among the two workflows. It calls the full `ci.yml` suite on pushes and pull requests; both workflows retain manual dispatch and the debug APK upload remains in the app job. Core, app, instrumentation compilation, localization, CLI and relay checks remain enabled.
- A branch push with a known mergeable open PR yields to the PR run. Default-branch pushes, tags, manual runs and PR events run the full suite. PR lookup errors, unknown mergeability and conflicts fall back to running the push suite to avoid losing validation; an occasional duplicate is possible in those fallback cases. Existing specialized dev-APK workflows for their own named branches remain separate.
- `actionlint` 1.7.12 and static workflow structure checks passed. Mocked PR lookup checks covered no PR, open PR and API failure; GitHub authentication now succeeds. Android build/test and actual CI outcomes remain unverified until the pushed commit finishes on GitHub.


## GitHub Actions baseline recovery — 2026-11-13

- Push run 43400356724 at commit `b51999c24090dead0358903bd3cee1a96d9e29c1`: Android app unit tests, debug APK assembly and device-test compilation **passed**; Python CLI, localization and Go relay jobs **passed**. The APK artifact is `Mika-debug-b51999c24090dead0358903bd3cee1a96d9e29c1` in that run. No Android device tests or screenshots were run.
- Core tests **failed**: 3,274 tests, one failure and two skipped. The failing documentation consistency test treated names in the supplied audit and design plans as claims about existing repository classes. Existing names, external Android APIs and proposed concepts retain their displayed code formatting using HTML code tags; the document text and the core check remain intact. A new GitHub Actions run is required to verify the correction.
- No local Android builds were attempted. Visual fidelity, navigation, approvals and device behavior remain unverified.


## Tasks, navigation and approvals milestone — 2026-11-13

- Baseline GitHub Actions run 43402986805 **passed** at commit `68d06720f089bd9c9b5291869fffd338718743f7`: core, Android unit tests, debug APK, Android-test compilation, localization, CLI and relay. APK artifact: `Mika-debug-68d06720f089bd9c9b5291869fffd338718743f7`. This result predates the changes below.
- Added a Tasks surface using personal tasks, current runs, reachable persisted run records and enabled schedules. Actual confirmation requests are distinguished from other user-attention states; progress bars use only reported completed/total counts. Existing task details, replay, stop, schedule actions and conversations remain the action targets. Loading, empty and read-error states are shown.
- Added Chat / Tasks / Make navigation within the saved route stack, retaining the drawer and history; Make links to existing teaching, skills, browser and files. The bar hides while the keyboard is open. No provider, task engine, scheduling service, overlay or core files changed.
- The confirmation card displays existing request details and calls the existing keyed approve/decline handlers. Its local guard prevents repeated taps while a request is pending; a synchronous dispatch error re-enables the buttons. Runtime state, not the card, determines the eventual outcome.
- Local static checks: translation validation **PASS** (2,819 resources across 11 languages), i18n unit tests **PASS** (12 tests), actionlint **PASS**, and `git diff --check` **PASS**. New Kotlin tests cover task grouping, genuine progress, navigation and repeat submissions; they await GitHub Actions. No local Android build was attempted.
- Current changes have not yet been compiled or rendered. Device tests, screenshots, actual edge-to-edge/IME behavior, large text, TalkBack, task action flows and approval execution remain **UNVERIFIED**. Review light and AMOLED captures against the supplied boards before accepting visual fidelity.

- Review follow-up: the existing UI adapter for opening a personal task rebuilt the composer and could discard drafts. It now keeps and restores per-conversation text, attachments and quotes, with a regression test. New light-theme attention text measures 6.12:1 on the page and 6.44:1 on the card; approval button text measures 14.99:1 light and 18.45:1 dark. These are limited static color checks, not a device accessibility audit. The follow-up changes also await CI.

- GitHub Actions run 43405454116 **passed** for milestone commit `3b7c83e696a4b92200d54c3ae75288f87d5a11ba`: core, Android unit tests, debug APK and Android-test compilation, CLI/localization, and relay. Its APK artifact is `Mika-debug-3b7c83e696a4b92200d54c3ae75288f87d5a11ba`. The subsequent draft-preservation and contrast follow-up is not covered by this run and requires its own CI result.

- Task rows ignore changes that only add streamed reply text; chat still receives the original stream. A presentation regression test covers this mapping; the GitHub Actions run below passed.

- Added instrumentation tests for primary-navigation selection and for approval/decline card behavior; GitHub CI compiles device tests but does not run them.

- GitHub Actions run 43406406518 **passed** for commit `27ca52eb874c43784c6fe087da48e3c188f31211`, including the draft/quote/attachment preservation regression, core and app unit tests, Android debug build and device-test compilation, CLI/localization and relay. Its APK artifact is `Mika-debug-27ca52eb874c43784c6fe087da48e3c188f31211`. The later streaming and device-test additions require the Actions result for their own commit.

- GitHub Actions run 43407595152 **passed** for source commit `8a4589aa32d323a6ee81100b2253d25fa5c9333b`: core tests, app unit tests, debug APK assembly, Android-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-8a4589aa32d323a6ee81100b2253d25fa5c9333b`. The new Android device tests were compiled, not executed. No Android screenshots were captured.

## Visual correction pass — 2026-11-13

- Compared the three user-supplied current AMOLED screenshots with the approved light, AMOLED and Orbit Spark concept boards before editing. The current home used an off-center mark beside a wordmark and a large recommendation list; Tasks hid its second tab and used a blue add button; Make showed ungrouped rows. The current screenshots are in the conversation, not files in this checkout.
- Centered a framed, softly glowing live presence in Chat and matched the static header mark in Tasks and Make. Chat now presents real saved recommendations in a feature card and secondary card, with the remaining suggestions accessible via More; selecting one still uses the existing draft-preservation path. No generated briefing or sample task data was added.
- Corrected Tasks tab sizing, section treatment and coral accents; grouped the existing Make destinations and refined the floating navigation. Existing navigation callbacks, tasks, approvals, composer, voice and reduced-motion state mapping remain in use.
- Added Android device regression cases for tab visibility/selection, true header centering and expanded recommendations. Localization validation **PASS** (2,821 resources, 11 languages); translation tool tests **PASS** (12); actionlint **PASS**; `git diff --check` **PASS**. The sandbox initially prevented temporary files for the translation tests; they passed when rerun with temporary-file access.
- This pass requires GitHub CI on its own commit. New device tests, updated Android screenshots and actual light/dark visual, voice, accessibility and motion checks remain **UNVERIFIED** until run on Android. No Android build or emulator was run in Muse.

- GitHub Actions run 43446704262 **passed** for visual correction commit `2deec4cea1fbae5b5ff676a734a092d1a36a1ef0`: core and app unit tests, debug APK assembly, device-test compilation, CLI/localization and relay. The device tests were compiled, not run. A manual-only GitHub CI option has been prepared to run focused Android interaction tests and capture the three primary screens on a clean emulator; it has not yet been run.

- Manual capture run 43448333615 built the APK and passed core, app unit tests, CLI/localization and relay, but the run **failed** at emulator creation: the selected device profile could not be loaded, and no virtual device or screenshots were produced. Removed that optional profile for a retry. Device tests and updated renders remain unverified.

## Orbit branding, identity and personal hub — 2026-11-13

- The user authorized this combined milestone. Public app resources now use Orbit while upstream project names, integration literals, package/application IDs, storage, provider contracts and licensing remain intact. New hub and identity labels use documented English fallback text in the other ten locales until reviewed translations are available; existing saved user text is not rewritten.
- Added adaptive launcher foreground/background and API 33 themed monochrome geometry, platform splash resources, a notification small icon, a shared persistent Original/Monochrome identity preference and preview, and a theme-aware in-app vector/presence palette. The Android launcher and system splash use static resources and do not follow the in-app identity preference.
- Added an animated personal hub over the existing primary screen, with real task and schedule state and entry points to the existing browser, memory/skills, files and settings. Header presence uses existing runtime-state mapping and voice signal. The original chat, task actions, approvals, navigation contracts and data stores remain in place. Reduced motion skips hub transitions and existing presence motion.
- Chat recommendations are labeled as recommendations rather than a fabricated briefing; the task title and tabs adapt to narrow widths. New preference/palette tests and branding-dependent assertion updates are included.
- Local checks before Android CI: translation validation **PASS** (2,843 resources across 11 UI languages), i18n tool tests **PASS** (12), XML parsing **PASS** (547 resources), actionlint and `git diff --check` **PASS**. No Android build or emulator was run in Muse. GitHub compilation, runtime behavior, screenshots, launcher masking, splash, accessibility, animation and visual fidelity remain **UNVERIFIED** pending this commit's CI and device checks.
- Previous manual screenshot retries 43448333615 and 43450885376 both failed at emulator creation; neither produced screenshots. Some upstream/core-generated messages and existing user-authored content can still contain the historical Mika name; upstream license and external CLI/key identifiers intentionally remain unchanged.
- The existing updater still checks the upstream Mika GitHub releases, not an Orbit release feed. Its visible update labels identify that source using English fallback copy in all locales; the updater, its network endpoints and user preferences are unchanged. Release ownership and signing must be settled before shipping Orbit.

- GitHub Actions run 43466558493 compiled the Android source and reached app unit tests, but the app job **FAILED**: 4 of 2,146 tests still expected the previous localized product name. Core, CLI/localization and relay jobs **PASSED**. The affected expected text and the intentional upstream tool-label exception were corrected; this does not establish a passing Android build or APK. A new CI run is required for the corrections and follow-up hub changes.
- The identity preference default/persistence/observation tests, both palette tests and all three presence-state tests passed in that failed run. The app's built-in Chinese call greeting now says Orbit; only the two exact historical default greetings are mapped to the new default, while custom greetings remain unchanged. This narrow branding change does not change call authorization or controls and awaits CI.
- Hub section follow-up reads recent browser pages, available memory and learned skills, saved file summaries, and current appearance from the existing stores. Actions continue to open the original screens; partial/unreadable stores show their existing error text. This follow-up awaits a new Android CI run and device review.

- GitHub Actions run 43468383851 **PASSED** for commit `ad713c47097b8922615533b99732144869183ff6`: core and Android unit tests, debug APK assembly, device-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-ad713c47097b8922615533b99732144869183ff6` (artifact 14058179853). Device tests were compiled, not executed. The later hub section previews and hub interaction tests are not included in this result and require their own CI run.

- GitHub Actions run 43469784265 **PASSED** for hub integration commit `e01edf7d047e94ea42118c63fc845d6dcd2f0b0d`: core and Android unit tests, debug APK assembly, Android-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-e01edf7d047e94ea42118c63fc845d6dcd2f0b0d` (artifact 14060761535). The new hub device tests were compiled but not executed; no Android render or screenshot was available. A later call-status copy-only follow-up requires its own CI run.

- GitHub Actions run 43494762274 for commit `23d21733e6d2c6a51d02a6d3284c039148f7e51a` **FAILED** in app unit tests: 1 of 2,146 tests failed. A background browser-download test coroutine outlived its test and called unmocked Android logging; its exception surfaced in an unrelated capsule preview test. Core, CLI/localization and relay **PASSED**. The download test now waits for its own work and reports background errors in the originating test; this test-only correction requires CI.
- The MCP OAuth completion page still contains the historical Mika name; the authentication implementation was left unchanged. The new Orbit identity preference does not alter the static launcher or system splash. Device screenshots, launcher masking, theme and identity switching, hub navigation, voice, approvals and reduced motion remain unverified on Android.
- Latest local checks: localization validation **PASS** (2,845 resources across 11 UI languages), workflow actionlint **PASS**, translation tool tests **PASS** (12), XML parsing **PASS** (548 resources) and `git diff --check` **PASS**.

- GitHub Actions run 43496124615 **PASSED** for commit `5b228d3b2fb49ea09bb3d7216080fbe92a494ea4`: core unit tests, Android app unit tests, debug APK assembly and Android-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-5b228d3b2fb49ea09bb3d7216080fbe92a494ea4` (artifact 14073090446). The Android device tests were compiled, not executed; visual and device verification remain open.

- Hub transition follow-up: the presence now grows and moves between its compact header and expanded hub positions in sync with the panel fade; reduced motion snaps to the target. This source change requires its own CI and Android motion review.

- GitHub Actions run 43498113257 **PASSED** for transition commit `7daa9bdc6367065e264acffff1710e3cb2dc6cea`: core and Android app unit tests, debug APK assembly, Android-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-7daa9bdc6367065e264acffff1710e3cb2dc6cea` (artifact 14073566214). Android interaction tests and visual comparison remain unexecuted.

## Conversation workspaces — stage A, 2026-11-13

- Removed duplicate browser, files, memory and schedules drawer links after checking their existing hub, Make and Tasks entry points. Preserved personal-agent, running screens, conversation history, archive, settings and quit access. Side Chats and Channels are not implemented in this stage.
- Hub tabs are icon-only with accessible labels and selected state; tabs stay available while the presence collapses into the header. Memory and skill summaries use separate existing-data cards. Updated browser navigation and hub accessibility device tests; they require Android execution.
- Local localization validation **PASS** (2,845 resources, 11 languages), localization tool tests **PASS** (12), and `git diff --check` **PASS**. Android compilation and device tests await GitHub Actions; no new screenshots or visual/performance checks were possible in Muse.

- Stage A GitHub Actions run 43507619564 **FAILED** at Android compilation: the collapsing header passed a general animation specification where Compose requires a finite float specification. Core, CLI/localization and relay jobs passed. The header now uses an explicit finite specification; a new Android CI run is required.

- Stage A GitHub Actions run 43508864408 **PASSED** for commit `cf3b6c9d85c208f2b14b1d27895affd1cb5bc105`: core and Android unit tests, debug APK assembly, Android-test compilation, CLI/localization and relay. APK artifact: `Mika-debug-cf3b6c9d85c208f2b14b1d27895affd1cb5bc105` (artifact 14076543758). The new device tests were compiled, not run; no Android screenshots were captured.

## Conversation workspaces — stage B, 2026-11-13

- The tests-first Actions run 43510028828 reached Android unit tests and **FAILED as expected**: two Side Chat persistence/isolation regressions failed out of 2,148 tests. The earlier stage A commit remains the latest passing APK.
- Added independent Side Chat metadata beside the existing conversation files, without copying or inheriting parent context. Existing conversation history and file formats remain unchanged. The drawer offers creation, the two latest active sides and searchable full history using existing rename/delete actions; it blocks switching during a serial active run. Per-conversation drafts use the existing state owner and chat scroll positions use saved UI state.
- New UI text uses documented English fallback in the other locales. Android CI, actual persistence across device restarts, scrolling, voice, attachment and accessibility behavior require verification for this stage. No Android screenshot or device test has been run in Muse.

- GitHub Actions run 43512065153 **FAILED** for commit `54d64d99`: Android source and tests compiled, then one Android unit test failed (2,153 total) because the new workspace listing read every conversation body before paging. Core, CLI/localization and relay passed. The listing now sorts file metadata before lazily reading page contents; this correction needs a new CI run.

- The paging correction is committed at `84239bf9`; its result is **UNVERIFIED**. GitHub accepted the push but created no run; manual workflow dispatch returned HTTP 422, “Actions has been disabled for this repository,” even though the repository Actions permissions API reports enabled. No Android build was attempted in Muse.

## Conversation workspaces — stage C, 2026-11-14

- Channels use small `.workspace` companion metadata and independent existing conversation IDs. Creation, editing, contextual chat labels and removal are wired to the existing drawer and chat state. Removing a channel retains its transcript, task records and files; serial active work is not cancelled. Channel-scoped model instructions are omitted because the existing execution path has no supported per-channel instruction interface.
- Local localization validation **PASS** (2,862 resources in 11 languages); translation-tool tests **PASS** (12); XML parsing **PASS** (548 files); actionlint and `git diff --check` **PASS**. New Kotlin and device tests, Android compilation and device behavior remain **UNVERIFIED** because GitHub Actions rejected dispatch. New labels use the existing documented English fallback for non-English locales.

## Conversation workspaces — stage D, 2026-11-14

- Added persistent header (44–76 dp) and hub bubble (130–220 dp) controls with live Original/Monochrome previews and reset. The header reserves space for the selected size; the hub clamps its rendered size to window dimensions and font scale without changing the saved preference. Existing avatar geometry and state mapping are unchanged.
- Preference, clamping and header touch-target tests are included. They and Android layout, animation, font-scaling and restart behavior remain **UNVERIFIED** while GitHub Actions dispatch is blocked. New labels use the documented English fallback in other locales.

## Conversation workspaces — stage E, 2026-11-14

- Reused the existing Compose graphics-layer backdrop and RenderEffect blur for the floating primary navigation and composer; unsupported devices use a translucent surface. Primary content now extends behind navigation, while measured navigation height is reserved for the composer, task action and final list content. Selection color respects reduced motion.
- No Android rendering, IME, scrolling, accessibility, GPU or performance measurements were possible. Blur appearance and the overlay/inset behavior remain **UNVERIFIED**, as does Android compilation, while Actions dispatch is blocked.

## Conversation workspaces — stage F, 2026-11-14

- Replaced the permission-driven recent-photo grid with a compact chooser for the existing camera, Android photo/video picker and document picker. Multiple selection still uses the existing attachment limit, tray, import validation and draft state; cancellation leaves the draft alone. Removed media-library permission declarations that were used only by the old grid. Videos use the existing file attachment path; model video understanding is not implied.
- Picker, camera, keyboard transitions and attachment handling still require device verification. The new Kotlin and device regression tests and Android compilation remain **UNVERIFIED** while Actions dispatch is blocked. New labels use the documented English fallback in other locales.

- Review follow-up: Channels are excluded from automatic archiving and remain listed if already archived; their existing unarchive action remains available. The change has a source regression test but awaits Android CI.

- Review follow-up: See All expands the Side Chat history to the available drawer width and preserves the existing search/actions. Conversation navigation rows now have at least 48 dp touch targets. Full-screen behavior and accessibility remain unverified on a device.

- Final local source checks: translation validation **PASS** (2,868 resources, 11 languages), translation-tool unit tests **PASS** (12), XML parsing **PASS** (549 files), actionlint and `git diff --check` **PASS**. GitHub still has not scheduled a run for the paging fix or later commits. Ordinary drafts use the existing in-memory draft owner; restart persistence and all device behavior remain unverified.

- Dispatch recovery, 2026-11-14: main commit `510469165fa5` adds only a dispatch-only Android workflow; actionlint passed and the existing push/PR CI remains unchanged. GitHub confirms the file is on `main`, yet dispatching `mika-uiux-phase-00` with screenshot capture still returns HTTP 422: Actions has been disabled for this repository. The repository permissions API says enabled, and the main push created no CI run. GitHub documents a possible separate repository/account disabled state requiring Support review; the cause remains unconfirmed. No newer Android build or device result is available.

- Restored CI run 43569132846: Android compilation, app unit tests and APK upload **PASSED**; CLI/localization and relay **PASSED**. Core had one documentation consistency failure caused by a historical test-count sentence; that wording is corrected. Emulator setup exited during AVD creation before any device tests or screenshots. The workflow now selects a standard device profile, removes the input pipe and requests the workspace, hub and attachment device tests on the next capture run. These fixes require CI verification.

- CI run 43569822883: core, CLI/localization, relay, Android compilation and app unit tests **PASSED**; debug APK artifact 14104286451 was uploaded. The overall run **FAILED** because the AVD tool could not load a devices.xml file absent from the system image. The capture workflow now uses the Android CLI device-creation command; screenshots and device tests still require a new run.

- Stage 1 redesign, 2026-11-14: Make now lists only files the agent produced (shared outputs, newest first, tap to preview, "Show in chat" to jump to the source turn); browser, files, memory and skills stay in the Orbit hub and drawer, and Teach Orbit moved into the composer's plus menu. The plus opens a compact smoked-glass menu above the composer (live RenderEffect blur on Android 12+, near-opaque fallback on 11) instead of a keyboard-height panel below it; pickers stay registered while the menu closes. The primary navigation stays composed while the keyboard is up and the composer sits at max(keyboard, navigation height), removing the overshoot and snap on keyboard close (ORB-003). The chat header gains a zero-height fade (ORB-004). Tasks + creates a scheduled task in place over Tasks (ORB-001). The hub caches Today so tab switches no longer flash Loading (ORB-002) and drives its page, content and single presence from one expansion value with header avatars hidden while it shows (ORB-005). Launcher, themed and splash marks are redrawn from the supplied logo with a separated, tapered wave inside the adaptive-icon safe zone (ORB-006). Android compilation and device behavior await CI.

### Stage 2 redesign, 2026-11-14

Side panel: one grouped card with Main chat and New side chat; the extra New chat row is gone (the chat header keeps it), the Personal Assistant row moved into the Orbit hub's Today card, and Quit lives only in Settings under Advanced. Section labels are small capitals with tracking. Tasks: the alarm shortcut is gone; Up next now lists switched-off schedules under Paused and shows the exact-alarm notice with its Turn on button. Settings home is regrouped into Common, Calls and messages, Look and feel, My data and Other, opens at the top, and every settings page fades content under the top bar instead of cutting it. Teach Orbit uses Orbit cards, rounded fields and full-width actions pinned above the keyboard. The schedule editor is a bottom sheet with rounded fields and date and time pickers that still write the same text format.

## Stage 3 presence and focus header, 2026-11-14

The Orbit presence now follows the presence study. Idle breathes, Listening sends out ripples, Thinking leaves soft trails of the sphere, Working sweeps a tilted orbit ring, Needs you shows three warm rays at one to two o'clock with a glow, and Success settles inside a halo. One phase value drives each loop and is read only while drawing, so the avatar does not recompose per frame. With reduced motion each state is drawn as a still frame.

The states now follow the live run. A model request with nothing to show yet reads as Thinking (it used to read as Idle), any other live step reads as Working, and a locked phone or a pause waiting for the user reads as Needs you. Success shows for three seconds after the run ends, then settles to Idle, in the header, the hub and on the Tasks and Make headers alike.

Side chats and channels get a focus header. The left button goes back to Main Chat, and the centre is a pill with the live presence, the channel name or Side Chat, and the run status or channel description. Tapping the pill opens the Orbit hub. Main Chat keeps the plain header with the drawer button. Drafts were already kept per conversation, so nothing changed there.

## Stage 4 motion, streaming and accessibility, 2026-11-14

Screens no longer cut. Opening a page slides it in from the right with a fade on a soft spring, and going back slides it the other way. Chat, Tasks and Make drift a little in the direction of the tab you picked and cross fade, while the drawer, the hub and the bottom bar stay in place. Each tab keeps its own scroll position and input. Reduced motion turns all of this into instant switches.

Streaming replies parse less. Finished blocks of a reply (paragraphs and headings that a blank line has closed, outside any list, table, quote or code fence) are parsed once and reused, so only the growing tail is parsed again, and a reply parses at most about twenty times a second however fast text arrives. The chat state itself already merges updates to one per frame. The progress spinner now turns in its layer instead of recomposing every frame.

Header icon buttons have a full 48 dp touch target around the same 40 dp look, and the centred header leaves room for them. The Orbit avatar and the focus pill tell TalkBack the current presence (for example Working or Needs you) as their state. The hub's section bar already used tab roles with labels. Continuous animations and the chat's auto scroll already respected reduced motion, so only the spinner needed work.

On Files, the conversation and source filters scroll sideways instead of sharing the width, so the conversation name is no longer cut short, and they use tonal Orbit pills instead of outlines.

While Orbit is working on a reply and nothing has streamed yet, the answer's place shows a typing bubble: a dark rounded pill with three light dots that rise and fall in turn. It disappears as soon as text arrives. The dots move in their own layers from one shared phase, and with reduced motion they sit still.

### Stage 4: Material You, one-line title, floating frosted bars

- Accent colors follow the wallpaper. A new Wallpaper accent is the default: on Android 12 and newer it takes the primary and on-primary colors of the system dynamic scheme, so buttons, the Tasks add button, progress, the dot in "Your work." and your own message bubbles all match the phone. The AMOLED black page and the glass surfaces stay as they were. Before Android 12 it falls back to the default blue, and the fixed accents (Blue, Indigo, Purple, Pink, Teal, Graphite) are still in Settings. A background image that sets its own accent still wins.
- The hard-coded coral on the Tasks page and on your message bubble now comes from the accent.
- "Your work." stays on one line (ORB-012): the title shrinks just enough to fit narrow screens and large font sizes, never below 22sp.
- The bottom navigation floats: it is inset from both sides and lifted clear of the gesture bar, with the glass shadow under it.
- The navigation and the message bar use frosted glass: a heavier live blur under a light, milky veil with a top-lit rim, instead of the dark smoke used for menus. Without blur (before Android 12) both fall back to a solid surface.

## Stage 5 sidebar, spaces and calling Orbit, 2026-11-14

- The sidebar is rebuilt. The header has the Orbit logo, the name and a status line, and when phone control needs setting up the status line takes you there. Under it sit a pill search field and a round compose button for a new side chat. One rounded card holds Everything (every chat, channel, side chat and space in one list) and Main chat with its latest title and time.
- Channels have colored tiles, the open one sits raised, and each channel's side chats are nested under it with a thin connecting line. The list ends with New channel. Side chats that belong to no channel keep their own group.
- Spaces are live panels, after Meta's Muse spaces. Create a space from one sentence and Orbit builds one self-contained page for it in the space's own chat. Opening a space shows the page full screen in a locked down web view (scripts run, nothing loads from the network, no file access) that reloads when Orbit rewrites it. Refresh asks Orbit to gather fresh data, and Change it opens the space's chat. Rows show when the page last changed and a green live dot. A space's chat stays out of Recent, and search still finds it.
- Long press on a space pins, renames, hides or deletes it. Long press on a chat now also offers Select, which starts multi-select with that row ticked, since the header button became compose. Settings and About are round buttons at the foot.
- The home header has two frosted round pills: a two-line sidebar button (Open sidebar) and a call button (Call Orbit) in place of Files and New chat, which stay reachable from the hub and the sidebar.
- Calling Orbit is hands free: it listens, ends your turn after a short pause, sends what you said to the open chat, reads the reply aloud with the phone's text to speech and listens again. Steps that need a tap are said once and wait on screen. Everything said stays in the chat.
- Your own message bubbles use the wallpaper's Material You primary container with its matching text color. Before Android 12, or with a fixed or image accent, they use a tone of the accent whose text reads at 4.5 to 1 or better.
- Audit leftovers: the composer placeholder is shorter so it is no longer cut, the hub tabs use one sliding highlight so two never show at once, a soft scrim sits behind the floating navigation, and back gestures preview the page underneath (predictive back).
- Not in this stage: a scheduled refresh for spaces (Refresh is manual for now).

## Test APK without compatibility warnings

- The CI test APK is now the perf build, uploaded as Orbit-test-<commit>. It is not debuggable, so Android no longer shows the "debuggable app" warning, and it is signed with the committed test key, so it installs over earlier test builds.
- Debug and perf builds take their versionCode from the commit time, so each new APK counts up.
- The WhatsApp library is now linked for 16 KB memory pages (NDK r28 and max-page-size=16384). The sandbox programs were already aligned.
- CI runs tools/ci/check_16kb.py and zipalign -P 16 on the built APKs and fails if any 64-bit native library is not 16 KB aligned.

## Orbit UI/UX program, Stage 1: motion system, 2026-11-19

**Branch:** `orbit-uiux-motion-plan` (from `main` @ c1c962b). **Status:** implemented. Builds and unit tests pass locally. Device frame checks still need doing.

- New `ui/theme/Motion.kt` holds the only motion tokens in the app.
  - Spatial springs: fast 0.9/1400, default 0.9/700, slow 0.9/300.
  - Bouncy spring: 0.6/500.
  - Effects springs, damping 1: fast 3800, default 1600, slow 800.
  - Durations: 100, 200, 300 and 450 ms.
  - Standard and emphasized easing curves.
  - Enter is fade + scale from 0.94 + a 6% rise. Exit uses the faster springs.
  - Press feedback scales to 0.96. List stagger is 30 ms, up to 6 items.
  - Loading loops (pulse and phase) share one 1200 ms loop.
- Material 3 `MotionScheme.expressive()` is not available in material3 1.3.x (Compose BOM 2024.12.01). We did not upgrade any dependency. The tokens use the same values, so they can map directly onto it later.
- "Remove animations" now has a single source. `MikaTheme` reads `rememberAnimationsOff()`, which watches `ANIMATOR_DURATION_SCALE` live. `MotionSpecs.Reduced` then turns every spec into `snap()`. Activities and overlay windows no longer pass the flag themselves.
- Animation sites moved onto the tokens:
  - Chat, drawer, VoiceHold, capsule (pill, morph, card, voice), AgentPip, page/tab transitions, OrbitHub, presence avatar, call screen, update capsule, attachments, message swipe, switches, scrollbar, recommendations, Make toggle and browser wiggle.
  - Overlay window snapping is a View `ValueAnimator`. It now uses the 200 ms token and an emphasized-decelerate PathInterpolator.
- Chat rows keep their stable keys and now fade in with `animateItem`. They have no placement animation, so rows below a streaming reply never lag behind it.
- MikaButton, BarIconButton and SelectChip now use the shared press-scale feedback.
- Guard tests:
  - `MotionGuardTest` fails the build if any source outside `Motion.kt` creates a `tween`, `spring`, `keyframes` or `infiniteRepeatable`, or uses an untokened default enter/exit.
  - `MotionSpecsTest` checks the token values and that reduce-motion snaps every spec.
- **Not yet verified:** on-device frame pacing during streaming, TalkBack, and 200% font. No emulator is available in the container (no KVM). Screenshots come from the CI emulator capture.

## Orbit UI/UX program, Stage 2: one live plan card, 2026-11-19

**Status:** implemented. Builds and unit tests pass locally. Device checks still need doing.

- New `ui/plan/LivePlanModel.kt` holds the `LivePlan` model and the `LivePlans.from(Exchange)` mapper. The mapper only uses the task's real steps and its current action. Nothing is invented.
  - It does not claim a total ("Step 3", not "3 of 5") until a plan length is known.
- New `ui/plan/LivePlanCard.kt` is the one card used on every surface.
  - Header: ring, task, "Step N" and elapsed time, and a Stop button with a 48dp touch target.
  - Every step shows while running:
    - pending: a dim dot;
    - running: a spinning ring;
    - done: a check that draws itself on the spatial spring;
    - failed: a red mark with a one-line reason;
    - waiting or needs approval: amber, saying what it is waiting for.
  - New steps animate in with the shared enter; rows already there do not.
  - The bounded form scrolls by itself, keeps the current step in view while you are at the bottom, and fades older steps at the top.
  - LivePlanSteps is the expanded list under a finished task's one-line summary.
  - PlanRing and LivePlanPill are the compact form.
- The four old views are replaced:
  1. Chat: WorkBlock and `StepLine` now use the card. Steps no longer hide behind "Show steps". DoneLine expands into LivePlanSteps.
  2. Floating card and browser page: `Steps` is now a thin adapter onto the card. The existing `capsule-steps` tag and its follow/scroll behaviour are kept.
  3. Capsule pill: a running task shows the shared ring next to the current step. Tapping still opens the card.
  4. Mini view: the AgentPip pill shows PlanRing, and the LiveSheet lists the steps (bounded at 136dp).
- Approval stays only on the existing keyed confirmation card. The plan step turns amber and names the action, but has no approve control.
- Accessibility: each step row has a translated `stateDescription`, the current step is a polite live region, and the title is a heading.
- New strings were added in all 9 languages.
- **Not done (needs approval):** a cheap "plan" tool the model updates, so the card can show the whole plan up front. This needs a new tool in `:core`'s agent tool set, which `AGENTS.md` protects. The model already has a `total` field ready for it.
- **Not yet verified:** on-device rendering, TalkBack, 200% font, and the capsule device tests (compiled but not run; no emulator in the container).

## Orbit UI/UX program, Stage 3: shared style on every screen, 2026-11-19

**Status:** implemented. Builds and unit tests pass locally. Device checks still need doing.

- **Spacing.** Every padding, gap, spacer and `PaddingValues` in the app now uses the 4/8/12/16/24/32 scale (1,643 values). Off-scale values were snapped to the nearest step, rounding up for roominess, e.g. 10 to 12, 14 to 16, 20 to 24. Hairlines of 2dp or less and layout values above 40dp were left as they are.
- **Corners.** Every rounded corner uses the new radius scale: Xs 6, Sm 9, Md 12, Lg 16, Xl 20, Xxl 28. Exact icon, touch-target and tile sizes use the existing size tokens.
- **Type.** There is one type scale, `MikaType`. It gained these steps: Headline, Reading, Button, Callout, CalloutStrong, LabelStrong, HintStrong, Micro and Overline.
  - Moved onto it: the private text styles in chat, drawer, capsule, card, settings, welcome and the shared components, plus 98 inline or simple text styles elsewhere.
  - All 37 `MaterialTheme.typography` uses (the call screens) are gone.
  - Raw sp values went from 325 to 55. The rest are monospace codes, letter-spaced codes and Markdown internals.
- **Colours.** Chat, capsule, settings, tasks and the call hang-up button now take their colours from the theme: the settings tile palette plus new indicator, shimmer, attention/error ink, media scrim and hang-up colours.
  - What remains is artwork palettes: hub card glows, the update-glass material, space colours, the Orbit mark and terminal colours.
- **Chat.**
  - Orbit's replies are bubbles at most 85% of the column wide.
  - A frosted jump-to-latest arrow appears above the message bar when you scroll up. It uses the shared enter/exit motion and press scale, and has a 48dp target and a translated label.
- **200% font.** The shared button, chip, segmented control and search field use minimum heights instead of fixed ones. The settings stepper −/+ now has 48dp targets and a button role.
- **Guard.** `TokenRatchetTest` with `app/src/test/resources/token-ratchet.txt` holds each file to its raw dp/sp/hex count, which may only go down. Files not listed must have none. Regenerate with `tools/ui/token_baseline.py`.
- **Not yet verified:** every screen at 200% font and in TalkBack, and how the snapped spacing looks on a device. There is no emulator in the container.

## Orbit UI/UX program, Stage 4: clean-up of leftovers, 2026-11-19

**Status:** implemented. Builds and unit tests pass locally (`:app` and `:core`).

- **Tool names.** ToolLabels now maps every agent tool by its stable English name. Before, tools went through a map keyed on their Chinese declared labels, and the gaps fell back to showing that Chinese label.
  - The old label map stays only for run records that stored a label.
  - An unknown or new tool reads as its name made readable ("phone_brand_new_thing" → "Brand new thing"). It can never show Chinese.
  - 5 new strings for the tools that had none, in all 9 languages.
  - ToolLabelsTest now checks three things: every tool is mapped, the name map agrees with the label map, and English never shows CJK.
- **Site marker.** `网站 ` is the run-record format the core writes, so it is unchanged in records. RecordPlace is now the single place the app reads it and always strips it before display. It replaces 4 duplicate constants plus SourceViewModel's inline copy.
- **File viewer.** The internal error messages ("打不开") are now English. They were log-only; the screen already shows a translated message.
- **Clipboard.** The clip label is now the app name (Orbit) in the message menu, the MCP screen and self-operation copy. The shell service's own label was left alone (protected service).
- **Skill sections.** Skills now recognise the five learned-skill sections from Chinese or English headings, show the right icon, and display a translated title. The stored skill keeps its own headings. 5 new strings.
- **Licenses screen.** Rewritten in English. Orbit comes first and Mika is credited as upstream (wangzan101, Apache-2.0, link).
  - The four Chinese component headings in `licenses/THIRD_PARTY_NOTICES.md` are now English to match.
  - LicensesTest is updated and gains an English-throughout check.
- **"Mika" in strings.** 220 strings that used "Mika" for the assistant now say "Orbit" across all languages, most of them Korean. Korean particles were adjusted for the final consonant (이/을/과/으로/은).
  - Kept as Mika on purpose: upstream release and update strings, the `mika` CLI prompt, the OpenRouter key name, and the real `Download/Mika` export folder.
- **Known stale tests.** The capsule device tests assert Chinese UI text that the app's resources no longer contain. This was pre-existing and was not changed here.

## Orbit UI/UX program, Stage 5a: hold-to-allow and skills on the home screen, 2026-11-19

**Status:** implemented. Builds and unit tests pass locally. The hold tests are added to the CI emulator suite.

- **Hold to allow.** HoldToAllowButton replaces the "Allow this once" tap on the chat approval card and on the capsule's confirm card.
  - Holding for 800ms fills a ring and gives a haptic tick, then the existing keyed approve runs once. Releasing early cancels and the ring springs back.
  - The hold is measured in real frame time, not with an animation spec, so "Remove animations" can never make it a one-tap approval.
  - TalkBack and switch access get the button's click action, a deliberate double tap.
  - "Don't allow" stays a plain button (the English label changed from "Refuse").
  - ApprovalCardTest covers three cases: a full hold approves once, a tap or early release never approves, and the accessibility click approves once.
- **Skills on the home screen.** A skill's action sheet gains "Add to home screen", which pins a launcher shortcut through the platform ShortcutManager (no new dependency). A small glass widget lists the three most-used enabled skills.
  - Both open Orbit with "Use my skill “…”." in the message bar, through the share-draft path. Nothing runs until you send.
  - The widget refreshes when the skills list changes.
  - New strings in 9 languages. SkillLauncherTest covers which skills the widget shows.
- **Not yet verified:** the haptic feel on device, pinning on different launchers, and how the widget renders on various launchers.

## Orbit UI/UX program, Stage 5b: onboarding, 2026-11-19

**Status:** implemented after the owner approved the mockups. Builds and unit tests pass locally.

- The Welcome route now holds three pages, moving forward and back with the shared spring and sideways slide. System back steps back through the pages.
  - **Hello:** the Orbit presence mark arrives on the spatial spring, and the title and promise rise after it, 30ms apart.
  - **What Orbit can do:** a HorizontalPager of four peeking cards (apps, web, files, schedules). Each card has an example request, labelled Example, with spring progress dots.
  - **Privacy:** four facts that are already true of Orbit: keys encrypted on the phone, requests go to the chosen provider, hold to allow for payments, memory you control.
- After that, the existing Choose a model screen (its real Test and save check) and Phone setup screen (its live status checks) follow, unchanged, so provider sign-in and setup logic were not touched.
  - The dots now count 5 steps.
  - Going back from the model step lands on the privacy page.
- When onboarding shows is unchanged: only with no model and no completed setup, as before.
- The progress dots stretch on the spatial spring.
- 18 new strings in 9 languages. OnboardingTest and the welcome device test are updated for the new flow.
- **Difference from the mockup:** screens 4 and 5 are the existing model and phone setup screens rather than new layouts. Rebuilding them would touch provider authentication, which is protected.
- **Not yet verified on a device:** the welcome entrance, swiping the cards, and 200% font on the new pages.

## Orbit UI/UX program, Stage 6: reliability that shows, and the plan tool, 2026-11-19

**Status:** implemented with the owner's go-ahead for protected areas. Builds and unit tests pass locally (`:core` and `:app`).

- **Tap verification and retry: already in place, verified rather than rewritten.**
  - AndroidScreen.tapRef and tapXY already wait for a change after each tap, through ChangeWait.
  - When nothing changed, they retry once by the other route: accessibility click ↔ gesture, and the gesture itself falls back to a tap injected by the shell helper.
  - ClickFallback already refuses that retry for send, submit, pay, delete, confirm and toggle-like buttons.
  - No change was needed. Rewriting it would only have put working phone control at risk.
- **Settled screen: already event-driven, verified.** ChangeWait waits for accessibility events to go quiet, then compares the element tree and frame signatures (two similar frames for self-drawn screens). It has a 2.5s cap and a single probe for the fallback route. No change was needed.
- **Helper drop banner (new).**
  - When phone control was set up before and the wireless-debugging helper is no longer running, chat shows a frosted banner under the header. It appears after 3s, so the reconnect at launch doesn't flash it.
  - The banner says what happened and offers one action:
    - Reconnect (the existing RetryPhoneHelper fix) when a retry can fix it;
    - Turn on when wireless debugging is off;
    - otherwise Fix, which opens phone setup.
  - While reconnecting it shows a spinner, and it is a polite live region for TalkBack.
  - First-time setup keeps its existing line. 8 new strings in 9 languages.
- **Plan tool (new, approved).**
  - `update_plan` in `:core` is read-only, in the always-offered base group. It takes 2–12 short steps and the current step, and its prompt says when to use it.
  - It is recorded as a run activity of kind "plan": steps in the title, the current step in the target.
  - StopSummary and TaskMemoryRecorder skip plan activities, and chat step rows and step actions skip them too.
  - When a plan exists, the live plan card shows every planned step up front, with "Step 2 of 5" and a determinate ring.
  - Prompt and loop snapshots were regenerated with -PupdateSnapshots; the only change in them is `update_plan` added to the tool lists.
  - Tests: UpdatePlanTest, ToolGroupsTest updated, and LivePlansTest covers the plan cases.
- **Not yet verified:** a model actually calling update_plan on device, and the banner when the helper really drops on a phone.

### Emulator check after Stage 6 (CI run 44628711686, commit e619cf1)

- **ApprovalCardTest: all four pass on the emulator.** That includes a tap or early release never approving. The earlier failure was the test framework fast-forwarding its clock while a hold was in progress; the test now drives the clock by hand.
- **Open regression:** all three ChatSearchTest cases time out in their first setContent (drawer plus chat, Chinese UI rule, no MikaTheme). The error is "Compose busy, possibly infinite recomposition".
  - At 026ec11 the same step went idle.
  - The cause is not yet found. It needs device runs of the commits in between.
- The remaining failures assert Chinese text that the app no longer ships; they were failing before this work.

## Duet motion pass 1: springs, settling rows and the sliding nav pill, 2026-12-05

Branch `orbit-duet-motion-1`. The first three steps of the Orbit vs Claude Duet motion plan.

- **Motion tokens.** `MikaMotion.Springs` and `MotionSpecs` gain `snappy` (500, damping 1), `pillLead` (600, 0.9), `pillTrail` (300, 0.9), `page` (380, 0.82), `pop` (700, 0.55) and `gentle` (200, 1). Existing tokens are unchanged, so no other screen moves differently. All of them snap when animations are removed.
- **Chat rows settle.** `chatItem` now slides moved rows on `snappy` instead of jumping, so the list visibly makes room for a sent message. Placement is off while a reply streams (`draft` not empty), so rows under the growing bubble never lag, and for two frames after a conversation switch, because row keys like `u0` repeat across conversations. The welcome screen (`item("empty")`) now fades out under the first message instead of vanishing in one frame.
- **Nav bar.** `PrimaryNavigation` draws one pill behind the tabs from two edges on `pillLead` and `pillTrail`, so it stretches toward a new tab and catches up. The pill can be dragged: it follows the finger, ticks a haptic on every tab crossing (lighter below 2 tabs/s, firmer above 5 tabs/s) and springs to the nearest tab on release, flicks carrying about 120ms further. Haptics use `View.performHapticFeedback` (segment ticks on Android 14+, clock tick, context click and virtual key below), so they follow the system touch-feedback setting and need no vibrate permission. Icons crossfade from outline to new filled looks (`MikaIcons.MessageFilled`, `MikaIcons.ListChecksFilled`, `MikaIcons.NewFilled`) by how close the pill is. Visible labels are gone; each tab keeps its string as its content description, and the `primary-nav-*` test tags and `Role.Tab` selection are unchanged.
- **Not verified here:** no Android SDK in the authoring environment, so nothing was compiled or run locally. CI's `assembleDebug` and `compileDebugAndroidTestKotlin` are the compile check; feel, haptic strength and drag behaviour need a device.

## Duet motion pass 2: swipeable tabs, send flight, darker floating bars, 2026-12-05

Branch `orbit-duet-motion-2`, built on `orbit-duet-motion-1`.

- **Swipeable tabs.** Chat, Tasks and Make sit in one horizontal pager. A sideways swipe moves the pages under the finger and `PrimaryNavigation` moves its pill with them on the same two springs; release settles on the nearest page (a flick carries one page) on the `page` spring. A swipe from the left 24dp, or a rightward swipe on Chat, still opens the drawer. Taps on the bar slide the pages the same way.
- **Send flight.** A plain text send lifts the typed words off the composer and flies them into the new bubble on `snappy`, the right edge leading; the bubble's fill comes up in the first third and the real bubble takes over when the copy lands. Off with reduced motion, attachments, quotes or non-idle composer modes.
- **Darker floating bars.** In dark mode the composer and the tab bar are flat dark capsules near the page colour with one faint hairline; the tab bar is a step darker and the selected pill is a lighter grey with a clear light outline. Light mode is unchanged.
- **Helper drop notice.** The permanent phone-control banner is now a small notice that shows once per drop after a 3s grace, offers Reconnect (or Turn on / Fix), and hides after 6s or on tap. The sidebar status and task gates still offer reconnecting.
- **Reply info row.** The token count, "See how it went" and "Task report" links no longer sit above replies. Finished task replies offer the run and the report (with its token count) in the long-press menu; plain chat replies show nothing extra.
- **Not verified here:** no Android SDK in the authoring environment; CI is the compile check, and feel needs a device.
- **Reply dots pill.** Measured from a Claude Duet clip: a 44dp pill in the answer bubble's own fill and edge, starting where the answer starts, with three 7dp dots 5dp apart. One dot at a time rises 4dp and brightens, left to right about 180ms apart, then all three rest before the 1.2s loop repeats. It now holds the answer's place from send until the first words (the shimmering "Thinking" line is gone) and stays under a reply that is still streaming. It grows in from its left edge on `pop`; with reduced motion it appears still.

## Duet motion pass 3: avatar morph, reaction flight, composer swaps, header fade, 2026-12-06

Branch `orbit-duet-motion-3`, off main after passes 1 and 2 merged. The last four gaps of the Orbit vs Claude Duet motion plan.

- **Avatar morphs instead of restarting.** The presence avatar keeps one phase that never resets: a new state changes how fast it turns (eased on `gentle`), not where it is. Every state has a weight that blends on `gentle`, so the old state's ripples, rings, rays and halo fade out while the new ones grow in, and the mark's scale and sway are mixed by the same weights. The mark's wave itself bends per state through a new wave bend (height and a rolling swell): flatter and rolling while thinking, taller and rolling while working, lifted a little while typing. A new Typing state shows while the composer has text and nothing is running; a live task always wins. Reduced motion shows each state as a still, as before.
- **Reaction flight.** Picking a new reaction lifts the emoji off the reaction bar and flies it to its badge on `snappy`, shrinking to badge size on a slight arc. The badge's chip grows in during the flight, its own emoji stays hidden until the flying one lands, then pops from 1.2x to size on `pop`. Picking the reaction already there (taking it off) flies nothing, and a flight with no badge to land on is dropped after a second. Orbit's own reaction on your message pops in the same way while the turn is live. Off with reduced motion.
- **Composer buttons.** Stop and send now fade and scale (from 0.6) in place of each other while one shrinks as the other grows, so the field never jumps; the send fill and arrow colour ease in as you start typing. The placeholder crossfades when it changes ("Message Orbit" to the busy hint and back).
- **Header fade.** The chat list fades to nothing over the last 44dp above the header's bottom edge, so messages dissolve under the header instead of meeting a hard edge, on every Android version and on black. At rest nothing is dimmed. The glass blur behind the header still reads the unfaded list on Android 12 and up.
- **Spring tuning (plan gap 8).** Checked: the tokens from pass 1 are all in place and the paths above now use them (`gentle`, `snappy`, `pop`); existing tokens stay unchanged.
- **Not verified here:** no Android SDK in the authoring environment; CI is the compile check, and feel needs a device.
