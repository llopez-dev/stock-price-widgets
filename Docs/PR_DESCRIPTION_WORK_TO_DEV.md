# PR Description: `work` to `dev`

**Prepared:** 2026-12-04
**Previous merged PR:** [#1 - Setup Kotlin Android App](https://github.com/llopez-dev/stock-price-widgets/pull/1)
**Previous PR head:** `566ad59`
**Implementation snapshot summarized through:** `363207c` (before this note)
**Suggested base / compare:** `dev` / `work`

This note summarizes the changes made after PR #1 so they can be reviewed and described in a follow-up PR. The current implementation is still a personal-use app shell; it does not fetch live market data.

## Suggested PR title

**Add per-widget configuration and responsive stock widget UI**

## Suggested PR body

```markdown
## Summary

Adds a configurable, responsive Android home-screen widget. Each widget keeps its own ticker, chart range, appearance, and display-field settings on the device.

## Changes

- Add a widget configuration activity for a US-style ticker and 3-year or all-time range.
- Persist ticker, range, accent color, and optional field visibility by Android widget ID.
- Preload settings when reconfiguring; cancel setup when configuration is canceled; update the widget after saving; remove settings when a widget is deleted.
- Add compact and expanded dark Glance layouts with selectable accent colors and options to show or hide change, chart, and last-updated fields.
- Add explicit loading, no-data, error, fresh-quote, and stale-quote UI presentations.
- Add focused store and Glance UI tests.
- Update the product overview, next-steps roadmap, and file-by-file change record.

## Validation

- `.\gradlew.bat testDebugUnitTest assembleDebug` — passed.
- 12 tests passed: 5 configuration/store tests and 7 widget UI tests.
- Manual smoke test: the user reports that the updated widget works on a Galaxy S25+.

## Limitations

- No market-data provider, network access, API key, quote cache, background refresh, or historical data is included.
- The running widget displays an unavailable-data state; it does not invent a price or chart.
- Loading/error/stale/fresh quote layouts are presentation paths tested with Glance, not connected to a live provider.
- Ticker validation checks format only; it does not confirm that a symbol is listed on a US exchange.

## Follow-up

Research and approve a free data provider and credential approach before implementing quote fetching, historical charts, local quote caching, and scheduled refresh.
```

## Change inventory since PR #1

### Widget setup and local settings

- Added `StockWidgetConfigurationActivity` and linked it through the app widget manifest and provider metadata.
- Added ticker normalization and 3-year/all-time range choices.
- Saved each widget's ticker, range, accent, and display options in app-private `SharedPreferences`, keyed by the Android widget ID.
- Reconfiguration restores the current values. New options have defaults so existing saved widget settings continue to load.
- Successful setup requests the initial Glance update and returns the original widget ID. The activity starts with `RESULT_CANCELED`, so backing out cancels creation.
- Widget deletion removes that widget's settings without deleting another widget's preferences.

### Responsive widget presentation

- Added `SizeMode.Responsive` layouts for compact, medium, and expanded widget sizes.
- Kept a dark background and added blue, mint, and amber accent choices.
- Added user options to show or hide price change, chart, and last-updated fields.
- Added display paths for loading, unavailable data, uncached errors, available quotes, stale quotes, and cached quotes after refresh errors.
- The production widget currently uses the unavailable-data state. It accepts a sparkline image if future quote/history data supplies one, but generates no sample prices or history.

### Tests and dependencies

- Added Glance testing dependencies and enabled Android resources for local Robolectric tests.
- Added five tests for widget-ID separation, settings persistence through store recreation, deletion cleanup, ticker validation, and configuration cancellation.
- Added seven Glance UI tests for sizes, unavailable data, no fabricated quote text, quote display, stale/error/loading states, and display-field visibility.

### Documentation

- Updated [the app overview](./STOCK_WIDGET_APP_OVERVIEW.md) with the implemented configuration and widget UI behavior.
- Updated [the next-steps roadmap](./STOCK_WIDGET_APP_NEXT_STEPS.md) to mark widget setup and presentation as implemented and leave data integration as a future decision.
- Updated [the file-by-file change record](./PROJECT_CHANGES_FILE_BY_FILE.md) with implementation and validation details.
- Added this summary to make the changes since PR #1 easier to review.

## Scope explicitly not included

This PR does not select or integrate a data provider. It does not add a backend, account, cloud sync, trading, API credentials, real-time prices, or a refresh schedule. The Android widget update interval remains disabled until there is a real data source.
