# Project Changes: File-by-File Record

**Last updated:** 2026-12-04
**Project state covered:** the `work` branch after the per-widget configuration milestone

This document records the project, documentation, build, and local development-environment changes made for the personal stock-price widget app. It is intended to help review or transfer the work to another repository.

## 1. Current product state

The repository now contains a buildable Android project shell and a local per-widget setup flow:

- Native Android app using Kotlin and Jetpack Compose.
- A dark placeholder app screen.
- A responsive, dark-first Jetpack Glance home-screen widget that appears in the launcher's widget picker and displays the saved ticker and chart range.
- A configuration activity for setting a ticker and 3-year or all-time range on each widget instance.
- Per-widget accent and display-field controls, stored with the ticker and chart range.
- App-private `SharedPreferences` settings keyed by Android widget ID, with deletion cleanup.
- An Android app ID of `com.llopezdev.stockwidgets`.
- A Gradle wrapper and Android build configuration.
- Product requirements, a refinement questionnaire, and a development prompt pack in `Docs/`.

The app and widget still display unavailable-data placeholders. **No stock quote provider, network access, API key, history data, local quote cache, or recurring refresh is implemented.** The Glance UI has loading, no-data, error, fresh, and stale presentation states, but the live app supplies the no-data state because there is no quote source. No fabricated prices or sparkline are shown. Ticker input is checked for a plausible US symbol format only; it is not verified against an exchange. The widget's update interval is set to zero.

The user reported that they successfully opened the app and placed a widget on their Galaxy S25+. The agent built the debug APK and verified widget registration on the emulator, but did not independently run a device test on the phone.

## 2. Source-controlled files

### Repository and Gradle configuration

| File | Changes and purpose |
|---|---|
| `.gitignore` | Added Android/Gradle exclusions for `.gradle/`, `.idea/`, Kotlin/Android build output, `local.properties`, native build output, captures, IDE files, signing keystores, and generated Gradle daemon JVM criteria. These prevent local SDK paths, build output, and signing material from entering Git. |
| `settings.gradle.kts` | Added plugin repositories (`google()`, Maven Central, and Gradle Plugin Portal), centralized dependency repositories, set the root project name to `StockWidgetApp`, and included the `:app` module. |
| `build.gradle.kts` | Added root aliases for the Android application and Kotlin Compose plugins, without applying them at the root project. |
| `gradle.properties` | Enabled AndroidX, selected the official Kotlin code style, and set a 2 GB Gradle JVM heap with UTF-8 file encoding. |
| `gradle/libs.versions.toml` | Added a Gradle version catalog. It pins Android Gradle Plugin `9.5.3`, Kotlin Compose plugin `2.2.10`, Compose BOM `2026.11.01`, Activity Compose `1.13.0`, Glance `1.2.0`, JUnit `4.13.2`, and Robolectric `4.17`; it declares app, Glance UI test, and Compose libraries. |
| `gradle/wrapper/gradle-wrapper.properties` | Configured the wrapper to download Gradle `9.6.0` and verify the distribution using its SHA-256 checksum. |
| `gradle/wrapper/gradle-wrapper.jar` | Added the official Gradle wrapper JAR so the project can bootstrap its pinned Gradle version without a separate system Gradle installation. |
| `gradlew` | Added the standard Unix Gradle wrapper launcher. |
| `gradlew.bat` | Added the standard Windows Gradle wrapper launcher. On this Windows machine, the build was run with `.\gradlew.bat`. |

### Android app module

| File | Changes and purpose |
|---|---|
| `app/build.gradle.kts` | Defines the Android app module. Namespace and application ID are `com.llopezdev.stockwidgets`; `minSdk` is 26; `targetSdk` is 36; `versionCode` is 1 and `versionName` is `0.1.0`. It enables Compose and Java/Kotlin JVM 17 bytecode. The compile SDK is Android API `37.1`, expressed with the Android Gradle Plugin `release(37) { minorApiLevel = 1 }` DSL. It includes Compose, Glance, JUnit, Robolectric, Glance testing dependencies, and Android resources for Robolectric tests. |
| `app/src/main/AndroidManifest.xml` | Declares the application, app label, and disabled Android backup; registers the exported launcher `MainActivity`, exported widget configuration activity for `APPWIDGET_CONFIGURE`, and exported `StockWidgetReceiver` for `APPWIDGET_UPDATE`. No `INTERNET` permission or market-data service is declared. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/MainActivity.kt` | Added the launcher activity and a small Compose screen with a dark Material 3 color scheme. The screen says the app shell is ready and explicitly states that no market-data provider is connected. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockPriceWidget.kt` | Loads the widget-ID-specific settings off the main thread, configures responsive Glance size buckets, and renders the no-data state. It does not fetch or invent quotes. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetContent.kt` | Defines a reusable dark-first Glance layout for compact and expanded sizes. It renders configured ticker/range, unavailable-data placeholders, quote fields when a real display model is supplied, loading/error/stale/fresh states, optional sparkline images, change colors, and per-widget accent/field visibility. The live widget currently receives `NoData`; no chart image or price fixture is generated. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetConfigurationActivity.kt` | Adds the launcher configuration screen. It validates and uppercases US-style ticker input, offers 3 Years or All Time, preloads saved settings, lets users choose an accent and show/hide change/chart/last-updated fields, saves on an IO dispatcher, updates the Glance widget, and returns `RESULT_OK` with the widget ID. It sets `RESULT_CANCELED` before setup so backing out cancels widget creation. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfiguration.kt` | Defines chart ranges, accent presets and their labels/colors, ticker normalization/format validation, and per-widget field-visibility settings with defaults. Ticker validation checks format only, not actual market listing. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfigurationStore.kt` | Reads and writes app-private `SharedPreferences` entries scoped by widget ID. It saves ticker, range, accent, and field visibility together; defaults newly added preferences for older saved configs; removes settings for deleted widget IDs; and logs malformed saved settings. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetReceiver.kt` | Connects the provider to `StockPriceWidget` and calls Glance's superclass deletion handler, then removes saved settings for deleted widget IDs. It logs if cleanup persistence fails. |
| `app/src/main/res/values/strings.xml` | Provides the app name, widget-picker description, configuration form labels/help/errors, chart range labels, and configured/unconfigured widget content. |
| `app/src/main/res/xml/stock_widget_info.xml` | Defines the widget's loading layout, 2-by-2 target cell size, 160-by-100 dp minimum size, horizontal/vertical resizing, home-screen category, and configuration activity. It allows reconfiguration and sets `updatePeriodMillis="0"` to disable periodic polling until a data source exists. |
| `app/src/test/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfigurationStoreTest.kt` | Adds five Robolectric tests for independent settings across two widget IDs, persistence across store recreation, per-widget setting deletion, ticker normalization/rejection, and invalid-ID setup cancellation. |
| `app/src/test/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetContentTest.kt` | Adds seven Glance UI tests for compact/expanded layouts, ticker and no-data messaging, no fabricated quote text, available/stale/error/loading rendering, and hidden display fields. |

### Product and development documentation

| File | Changes and purpose |
|---|---|
| `Docs/STOCK_WIDGET_APP_OVERVIEW.md` | Created the product/technical overview and updated it with confirmed preferences: US exchanges, free data with real-time preferred, 3-year and all-time chart ranges, one stock per widget, approximate 30-minute refresh target, stale quote labeling, phone-local settings, dark-first styling, personal APK distribution, and a preference to avoid a backend. It documents Android/Glance constraints, privacy, MVP criteria, testing, and remaining provider decisions. |
| `Docs/STOCK_WIDGET_APP_QA.md` | Created the requirements questionnaire, recorded the user's answers, and added a list of unresolved questions. The document distinguishes confirmed decisions from proposals, including the exact provider, example tickers, historical chart granularity, customization priorities, and Android version/launcher. |
| `Docs/STOCK_WIDGET_APP_DEVELOPMENT_PROMPTS.md` | Added a copy-paste prompt sequence for repository review, app scaffolding, per-widget setup, placeholder UI, charts with mock data, provider research and approval, provider integration, refresh/cache behavior, APK verification, and branch promotion. It includes explicit rules for secrets, provider approval, and branch safety. |
| `Docs/STOCK_WIDGET_APP_NEXT_STEPS.md` | Added a roadmap explaining how to continue the existing prompts without repeating setup. Updated it to mark Prompt 3 and the responsive Prompt 4 widget presentation as implemented while keeping data-provider work open. |
| `Docs/CHANGES_VS_DEV_FILE_BY_FILE.md` | Added a file-by-file comparison of the current `work` changes against the `dev` baseline merged in PR #1, for preparing a manually written follow-up PR. |
| `Docs/PROJECT_CHANGES_FILE_BY_FILE.md` | This file-by-file implementation record. It summarizes source files, repository history, local-only setup, verification, limitations, and transfer guidance. |

The overview and questionnaire were first created at the repository root, then moved into `Docs/`. Git records the move as a rename; there are no duplicate root-level copies.

## 3. Files and outputs that are intentionally not committed

These are local or generated files, not project source:

- `local.properties` contains the local Android SDK path. It is ignored by `.gitignore` and must not be copied to another computer or repository.
- `.idea/`, `.gradle/`, `app/build/`, and other build output are generated locally and ignored.
- `gradle/gradle-daemon-jvm.properties` was generated by the IDE during import. It was removed from the working tree and added to `.gitignore` because it records machine-specific toolchain criteria.
- The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. It is not committed; rebuild it from source.
- No API keys, provider credentials, or release signing keys were created or stored in the repository. The Android build tools manage any local debug-signing material outside the repository.

## 4. Local developer settings and machine setup

The following changes happened outside the repository and should **not** be copied into an app repository:

- VS Code user-level `settings.json` was changed to set `chat.tools.global.autoApprove` to `true`. This is a global Copilot approval setting, not an app setting.
- VS Code user-level `settings.json` was changed so `*.md` files open in the Markdown preview editor by default.
- Android Studio was already installed. Its bundled JDK was used, and the Gradle wrapper downloaded Gradle `9.6.0` into the local Gradle cache.
- The build installed Android SDK Build Tools `36.0.0` and Android Platform API `37.0`; API `37.1` was then installed in Android Studio's SDK Manager to meet the Compose BOM's compile SDK requirement. Android SDK Platform-Tools `37.0.3` supplied `adb`.
- The app was launched in the Android emulator, and Android's AppWidget service listed `StockWidgetReceiver`. The user subsequently reported successful use on their Galaxy S25+.

These machine-level settings, installed SDK components, caches, emulator data, and APK output are not part of Git and do not transfer when cloning another repository.

## 5. Build and verification record

### Successful build

After Android API `37.1` was available, the project built successfully with:

```powershell
.\gradlew.bat assembleDebug
```

The successful build produced:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The wrapper uses Gradle `9.6.0`. The build ran with Android Studio's bundled JDK. The environment used during the build can be set explicitly in PowerShell with:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:Path = $env:JAVA_HOME + '\bin;' + $env:Path
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
.\gradlew.bat assembleDebug
```

### Earlier build issues and fixes

The first build attempt exposed two scaffold issues:

1. The initial compile SDK configuration resolved to API `37.0-ext1`, but the Compose libraries required API `37.1`. `app/build.gradle.kts` now declares the full compile SDK minor API level using `release(37) { minorApiLevel = 1 }`.
2. The Glance widget imported `dp` and `sp` from a package where they do not resolve with the selected Glance version. `StockPriceWidget.kt` now imports them from `androidx.compose.ui.unit`.

Both issues were corrected, and the debug build then succeeded.

### Current validation

The widget setup and presentation implementation was validated with:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

The build succeeded. Robolectric and Glance reported 12 tests, 0 failures, and 0 errors: 5 configuration/store tests and 7 widget-content tests. Coverage includes independent settings, persistence through store recreation, deletion cleanup, ticker validation, invalid-ID cancellation, compact/expanded layouts, no-data/loading/error/stale/fresh presentations, and hidden fields.

### Other checks

- Android manifest and widget XML were parsed successfully.
- `gradle/libs.versions.toml` was parsed successfully.
- `git diff --check` passed for the implementation and documentation changes.
- No instrumentation test source files exist yet.
- No automated Galaxy S25+ test was run for the configuration flow. The user had previously reported successfully launching the app and adding the placeholder widget on that phone.

## 6. Git history and branch state

The private GitHub repository is [llopez-dev/stock-price-widgets](https://github.com/llopez-dev/stock-price-widgets). At the state recorded above:

| Branch | Tip | Contents |
|---|---|---|
| `work` | Current implementation branch | Android scaffold, API 37.1 build fix, and per-widget configuration flow/tests. |
| `main` | `d5bfde9` | Requirements documents moved into `Docs/`; no Android scaffold. |
| `dev` | `d5bfde9` | Same baseline as `main`. |
| `test` | `d5bfde9` | Same baseline as `main`. |
| `prod` | `d5bfde9` | Same baseline as `main`. |

Commits on `work`:

| Commit | Summary |
|---|---|
| `a48d828` | Initial commit with the product overview and requirements questionnaire. |
| `d5bfde9` | Moved the Markdown requirements documents into `Docs/`. |
| `78c45b0` | Added the development prompt pack and corrected recorded questionnaire answers. |
| `441d95f` | Added the Android Compose and Glance app shell and Gradle project. |
| `a97d2f5` | Fixed compile SDK API 37.1 configuration and Glance unit imports; ignored local Gradle daemon JVM metadata. |
| Current widget UI milestone | Added the responsive dark Glance presentation, per-widget accent/field customization, explicit quote states, and seven UI tests; actual quote/history data remains unconnected. |

The widget configuration and presentation changes are on `work` only. The other branches were not merged or updated by this implementation.

## 7. Guidance for transferring changes to another repository

Choose the files that fit the target repository instead of blindly overwriting its setup:

1. **For documentation only:** copy the relevant files from `Docs/`. They are independent of the app module. Keep relative links between the overview and questionnaire intact.
2. **For the Android scaffold:** copy the `app/` module and required root Gradle files together. Make sure the target project's `settings.gradle.kts` includes `:app`, and merge rather than replace any existing plugins, repositories, version catalog, or properties.
3. **Review the application ID before copying.** `com.llopezdev.stockwidgets` is the current app ID. A different project may need a different ID; changing it creates a different Android application identity.
4. **Review SDK and plugin versions.** The scaffold uses AGP `9.5.3`, Gradle `9.6.0`, compile SDK `37.1`, target SDK `36`, minimum SDK `26`, Kotlin Compose plugin `2.2.10`, and Glance `1.2.0`. Confirm these are compatible with the target project's Android Studio and installed SDK packages.
5. **Do not copy local files or outputs.** Do not transfer `local.properties`, `.idea/`, `.gradle/`, `build/`, the generated APK, daemon JVM metadata, API keys, or signing keys.
6. **Keep the current feature limits clear.** The app has local per-widget ticker/range/appearance settings and a quote-state UI, but it is not yet a live stock app. Provider research/approval, quote fetching, long-range chart data, stale-cache persistence, and refresh scheduling remain future implementation work.
7. **Build and test in the target repository** after resolving any project-specific Gradle conflicts. Do not copy Git metadata or force-push changes from one repository into another.

## 8. Next implementation milestones

1. Confirm a free provider's US quote freshness, request quota, terms, and historical coverage for 3-year/all-time charts.
2. Decide whether direct APK access to a provider credential is acceptable or whether a backend is necessary.
3. Add a provider-independent quote repository and mock-provider tests before connecting real data.
4. Add local quote/history caching, provider timestamps, stale states, and a best-effort refresh target.
5. Render a compact sparkline from actual provider history and verify multiple widget sizes on the Galaxy S25+.
