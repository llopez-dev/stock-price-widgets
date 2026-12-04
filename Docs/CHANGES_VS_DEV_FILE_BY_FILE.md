# File-by-File Analysis: `work` Compared with `dev`

This report is for reviewing the changes and writing a PR description manually. It does not create or merge a PR.

## Comparison baseline

- **Target branch:** `dev`
- **Last merged PR:** [#1 - Setup Kotlin Android App](https://github.com/llopez-dev/stock-price-widgets/pull/1)
- **PR #1 head:** `566ad591b7854d3506353dd6849798ad03a72828`
- **PR #1 merge commit on `dev`:** `677f2347c9247286b0a88ea7a825004bdf326089`
- **Current `work` implementation snapshot:** `363207c` (responsive widget UI)
- The commits after PR #1 added the next-steps roadmap, per-widget setup, and responsive widget presentation. The previous `PR_DESCRIPTION_WORK_TO_DEV.md` copy-ready draft is removed and replaced by this file-by-file analysis.

## Summary of the change

The app now lets each home-screen widget save its own ticker, range, accent color, and optional display fields. It has a dark, responsive Glance layout with explicit no-data and quote-state presentations.

No stock-data provider is connected. The live widget uses the no-data state and never displays fabricated prices or chart history. Ticker validation checks only the symbol's format, not whether an exchange lists it.

## File-by-file analysis

| File | Change vs `dev` | What changed and why |
|---|---|---|
| `Docs/PROJECT_CHANGES_FILE_BY_FILE.md` | Modified | Updated the implementation inventory, current feature limits, branch state, and validation record for widget configuration and presentation. |
| `Docs/PR_DESCRIPTION_WORK_TO_DEV.md` | Removed | Replaced the copy-ready PR body with the requested technical file-by-file comparison, so the PR description can be written manually. |
| `Docs/CHANGES_VS_DEV_FILE_BY_FILE.md` | Added | This comparison document. |
| `Docs/STOCK_WIDGET_APP_NEXT_STEPS.md` | Added | Records that widget setup and the responsive presentation layer are implemented. Identifies data-provider research, quote history, caching, and refresh as remaining work. |
| `Docs/STOCK_WIDGET_APP_OVERVIEW.md` | Modified | Documents per-widget settings, appearance/display options, and which quote states are currently only presentation paths. Clarifies that live data and historical charts are not connected. |
| `gradle/libs.versions.toml` | Modified | Adds the Glance UI-testing artifacts required to test the widget composable. |
| `app/build.gradle.kts` | Modified | Adds Glance testing dependencies and enables Android resources in local unit tests for Robolectric and Glance tests. |
| `app/src/main/AndroidManifest.xml` | Modified | Registers the widget configuration activity for Android's `APPWIDGET_CONFIGURE` action. |
| `app/src/main/res/xml/stock_widget_info.xml` | Modified | Associates the configuration activity with the widget and enables reconfiguration of an existing widget. |
| `app/src/main/res/values/strings.xml` | Modified | Adds localized labels for accent choices, display-field controls, and loading, unavailable, error, and stale widget states. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfiguration.kt` | Added | Defines the chart ranges, accent presets, ticker format normalization, and per-widget display options. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfigurationStore.kt` | Added | Persists ticker, range, accent, and visibility settings in app-private `SharedPreferences`, keyed by Android widget ID. Supplies defaults for newly added settings and removes all settings for deleted IDs. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetConfigurationActivity.kt` | Added | Provides the ticker/range setup UI, preloads values when reconfiguring, exposes accent and field controls, cancels incomplete setup, saves settings, requests the initial widget update, and returns the widget ID. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetReceiver.kt` | Modified | Keeps Glance's deletion handling and removes this widget's saved configuration when Android reports it deleted. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockPriceWidget.kt` | Modified | Loads the per-widget settings and declares responsive widget sizes. The production widget currently renders the no-data state because no quote source is connected. |
| `app/src/main/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetContent.kt` | Added | Implements the dark compact/expanded Glance UI. Renders ticker/range, configurable fields and accent, and loading, unavailable, error, available, and stale presentations. It displays a sparkline only when a quote model supplies an image. |
| `app/src/test/kotlin/com/llopezdev/stockwidgets/widget/WidgetConfigurationStoreTest.kt` | Modified | Verifies independent settings for two widget IDs, saved options across store recreation, isolated deletion, ticker validation, and canceled setup for an invalid widget ID. |
| `app/src/test/kotlin/com/llopezdev/stockwidgets/widget/StockWidgetContentTest.kt` | Added | Exercises Glance content at compact and expanded sizes, and checks no-data, loading, error, available, stale, and hidden-field behavior. Tests assert that unavailable data does not display a made-up price. |

## Validation and device testing

Command run:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

**Result:** Build succeeded; 12 tests passed (5 configuration/store tests and 7 Glance UI tests).

The user reports that the widget works on a Galaxy S25+. The `Available`, `Stale`, and provider-error data states are tested as UI presentations, but the app does not yet receive real quotes; the production widget currently displays “No market data source is connected.”

## Not included in this change

- Choosing or integrating a stock-data provider.
- Live or delayed quote fetching, quote history, or a generated sparkline.
- A local quote cache or a background refresh schedule.
- A backend, API key, account, cloud sync, or trading.
- Ticker validation against an exchange.

Those are separate follow-up decisions and should not be described in the PR as implemented.
