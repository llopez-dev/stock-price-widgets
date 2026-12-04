# Stock Price Widget App

## Product and technical overview

**Status:** Requirements draft updated from the user's answers. Confirmed preferences are listed below; market-data provider and some customization details still need investigation. Use [the refinement questionnaire](./STOCK_WIDGET_APP_QA.md) to review or change decisions.

## 1. Purpose

The app will let a person add one or more configurable stock-price widgets to an Android phone's home screen. A widget could show a selected stock's current or latest available price, how it has changed, and a compact chart.

The app is intended for viewing market information. The initial scope does not include placing trades, managing a brokerage account, or giving investment recommendations.

### Confirmed preferences

- **Platform and install:** Android app for personal use on a Samsung Galaxy S25 Plus; install from a sideloaded APK for now.
- **Market:** US exchanges.
- **Widget model:** one stock per widget, with multiple widgets available for multiple stocks.
- **Market data:** free data is required; real-time is preferred, with the freshest free data available as a fallback.
- **Charts:** include 3-year and all-time ranges.
- **Refresh and stale data:** aim to refresh about every 30 minutes; keep the last successful quote and label it stale when a refresh fails or data is old.
- **Customization:** support many useful options, with a simple, reliable MVP first. Prefer a dark appearance.
- **Storage:** keep widget settings on the phone; no account or cloud sync.
- **Backend:** avoid a backend if possible, but consider one if required for provider access or safer API-key handling.
- **Tap behavior:** the widget should stand on its own; tapping it may optionally open the app.

## 2. Proposed user experience

1. The user opens the app and chooses a stock to follow.
2. The user adds the app's widget from the Android launcher's widget picker.
3. A configuration screen asks which ticker and chart range that widget should show.
4. The widget displays the selected stock. Adding a second widget can display a different stock with its own preferences.
5. The widget works on the home screen by itself. If useful, tapping it can open an app detail screen.

The widget should make it clear which stock it represents and when its data was last updated. If the displayed quote is old, the widget should label it as stale rather than implying it is current.

## 3. Proposed first release

A useful first version should stay simple while leaving room for more personalization:

- One stock symbol per widget, with support for adding multiple widget instances.
- A latest available price and its currency.
- The change in price and percentage change for a provider-defined period, such as the trading day.
- A compact sparkline with 3-year and all-time chart ranges. The chart interval and any additional ranges remain to be decided.
- A visible last-updated time.
- A configuration screen for the symbol, chart range, dark-first appearance, and a practical initial set of display and style options.
- A sensible offline state: keep the last successful quote visible, label it as old, and avoid showing invented data.
- Optional navigation to a minimal app detail screen when the widget is tapped.
- A free market-data source, using real-time data if its free plan and terms allow it; otherwise use the freshest available free data and show its timestamp.

The exact provider, precise data latency, chart granularity, and which extra customization controls belong in the MVP still need to be decided. Implement the highest-value options first rather than making the initial version difficult to use.

## 4. Suggested Android technology

### App screens

Use **Kotlin** and **Jetpack Compose** for the regular app screens, such as a watchlist, widget configuration, and a stock detail view.

### Home-screen widgets

Use **Jetpack Glance** to build the Android home-screen widgets with Kotlin APIs. Glance is designed for app widgets, but it is subject to Android AppWidget and RemoteViews limitations. It does not support every ordinary Compose UI component, so a chart library that works in a full app screen may not work directly in a widget.

For a small sparkline, one option is to render a compact chart image and display that image in the widget. The app can use a richer chart on its detail screen.

### Widget configuration and saved preferences

Each widget instance has its own platform widget ID. The configuration flow should save that instance's choices, for example:

- Ticker symbol
- Chart range
- Accent color
- Whether to display the change, chart, and last-updated fields

The current implementation uses an Android configuration activity and app-private `SharedPreferences`, with each widget's ticker, chart range, accent, and field visibility stored under its widget ID. It preloads settings when reconfiguring a widget, returns `RESULT_CANCELED` until setup succeeds, requests the initial Glance update after saving, and removes that widget's settings when Android reports it deleted. The ticker is format-checked locally; it cannot yet be validated against a market listing.

### Refresh work

Target an update about every 30 minutes, as requested. Use Android's widget update mechanism for initial and scheduled renders. If the app needs a custom recurring refresh policy, use **WorkManager** and respect Android's background-work scheduling. The operating system can delay work; a requested interval is not a promise that a quote will refresh at that exact time. Keep the last quote and its timestamp visible when an update is delayed.

The `updatePeriodMillis` widget setting does not support periods shorter than 30 minutes. Even with other scheduling approaches, widgets are not a reliable way to provide tick-by-tick market data.

## 5. Suggested architecture

Keep the data source separate from the widget UI so the quote provider can be changed without rewriting the widget.

```text
Widget configuration
        |
        v
Per-widget preferences (ticker, range, style)
        |
        v
Quote repository
        |
        +--> Market-data provider, directly or through a small backend
        |
        v
Validate and cache quote/history
        |
        +--> Glance widget with price, change, timestamp, and sparkline
        |
        +--> App detail screen
```

An implementation could use:

- `GlanceAppWidget` for widget content.
- `GlanceAppWidgetReceiver` to connect the widget to Android's AppWidget system.
- AppWidget provider metadata to describe widget sizes and configuration.
- A configuration activity or app screen to collect per-widget choices.
- App-private `SharedPreferences` currently stores small per-widget settings. A database may be unnecessary for the first version unless the app needs to keep more history or manage a larger watchlist.
- A quote repository that handles provider requests, response validation, caching, and errors.
- WorkManager for recurring background refreshes when suitable.

## 6. Market data and freshness

The market-data provider is a major product decision. Before choosing one, check:

- Whether it covers US exchanges and the desired ticker symbols.
- Whether quotes are real-time, delayed, end-of-day, or otherwise limited.
- Request quotas, pricing, and rate-limit behavior.
- Whether its terms allow the intended display and caching.
- Whether the service provides daily or other historical points back far enough for 3-year and all-time charts.

Do not describe a quote as live unless the selected data source and its terms actually provide live data. A free provider may delay quotes, restrict history or refresh frequency, or limit display rights. Android may also delay background refreshes.

**Initial provider candidate to investigate:** [Finnhub's API documentation](https://finnhub.io/docs/api) advertises real-time US stock data and describes a US stock trade stream. This is not a provider selection. Verify that the free plan permits the quote endpoint needed for a 30-minute refresh, provides the required 3-year and all-time history, and allows the intended personal display and caching. For this app, request/snapshot quotes are a better fit than maintaining a continuous stream.

For a prototype, use mock data or a provider configuration that is safe for development. Avoid putting real credentials in this document or in source control. A key packaged in an APK can be extracted. Direct provider access may avoid operating a backend, but only use it if the provider's terms permit it and the key's exposure and quota risk are acceptable. If not, a small HTTPS backend can hold the key, request and cache quotes, and return only the data the app needs.

For 3-year and all-time charts, daily or weekly historical points are likely a better MVP choice than minute-by-minute history. Confirm the provider's coverage and the meaning of "all time" before implementing those ranges.

## 7. Widget data and display states

A quote model will likely need:

- Symbol and, if available, company name
- Price and currency
- Price change and percentage change
- Provider timestamp or market-data timestamp
- Historical points for the selected chart range

The widget should account for at least these states:

- **Loading:** the widget has just been configured and has no cached quote yet.
- **Available:** a valid quote was received and its timestamp is displayed.
- **Stale:** a previous quote is available, but a refresh failed or has not run recently.
- **Invalid symbol or unavailable data:** explain the issue and provide a way to edit the widget.

Never replace missing or failed data with a plausible-looking fake price. Keep the last known quote only if it is clearly identified as old.

The Glance UI has presentation paths for loading, unavailable, error, fresh quote, and stale cached quote states. The app currently supplies only the unavailable state because no quote source or local quote cache is connected. It shows unavailable labels instead of sample prices or a fabricated sparkline; a chart image is displayed only when quote/history data supplies one.

## 8. Privacy and security

For a personal first version, keep the design simple:

- Store widget preferences and cached quotes on the device.
- Avoid accounts and cloud sync unless they are specifically wanted.
- Use HTTPS for network requests.
- Prefer keeping any private market-data API key off the device. If avoiding a backend is more important for the personal APK, first verify that the provider permits direct use and accept that an app-held key is not fully secret.
- Request only the data the app needs and handle provider errors without exposing credentials.

If a backend is added, decide where it will run, what data it stores, and whether it is acceptable for the app to depend on that service.

## 9. Testing plan

Before relying on the widget, test:

- Adding two or more widgets with different symbols and settings.
- Removing a widget and making sure its saved configuration is cleaned up.
- Restarting the app and phone and checking that configuration persists.
- Resizing widgets and checking text and charts at different sizes.
- Dark appearance and any additional themes or styles included in the MVP.
- No network, invalid symbols, provider errors, and rate limits.
- Stale-data labeling and timestamps.
- Optional detail-screen navigation when a widget is tapped.
- Background behavior on the target phone; Android battery and launcher behavior can vary.
- Installation and widget behavior on the Samsung Galaxy S25 Plus.

## 10. Definition of a useful MVP

The first version is useful when:

1. The user can add a widget for a US stock and select its ticker.
2. The widget shows the selected ticker, available price, price change, and data timestamp.
3. The user can add another widget with different settings.
4. Widget preferences survive app restarts.
5. The widget attempts an update about every 30 minutes, subject to Android scheduling and provider limits.
6. A failed refresh leaves an understandable stale or error state rather than blank or fabricated data.
7. The charts include 3-year and all-time ranges using the historical data actually available from the selected provider.
8. The app describes the data's actual freshness and does not imply guaranteed real-time updates.
9. No private API secret is embedded in the installed app unless a deliberate, documented personal-use tradeoff is made.

## 11. Suggested build sequence

1. Resolve the remaining choices in [the refinement questionnaire](./STOCK_WIDGET_APP_QA.md), especially provider/key handling and the MVP customization controls.
2. Confirm the selected provider's free quote and 3-year/all-time history access before relying on it.
3. Create a Kotlin Android project and confirm it runs on the Galaxy S25 Plus.
4. Build a Glance widget using mock quote data, with one-stock-per-widget configuration stored locally.
5. Add the quote repository and provider integration, then test the actual latency, history, quotas, and terms.
6. Add caching, stale states, chart rendering, a dark-first design, and the approximate 30-minute refresh target.
7. Test multiple widgets, offline behavior, and sizing on the phone.
8. Build and install a sideloaded APK.

## 12. Official Android references

- [Jetpack Glance: create an app widget](https://developer.android.com/develop/ui/compose/glance/create-app-widget)
- [Configure users' app widgets with Glance](https://developer.android.com/develop/ui/compose/glance/configuration)
- [Create an advanced widget and manage updates](https://developer.android.com/develop/ui/views/appwidgets/advanced)
- [Finnhub API documentation](https://finnhub.io/docs/api) (provider candidate; check current free-plan access and terms)
