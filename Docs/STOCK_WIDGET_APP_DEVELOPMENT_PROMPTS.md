# Stock Widget App Development Prompts

Use these copy-paste prompts to build the app in small, reviewable steps with Copilot or another coding agent.

## Project references

Treat these documents as the product requirements:

- [App overview](./STOCK_WIDGET_APP_OVERVIEW.md)
- [Answered Q&A and remaining decisions](./STOCK_WIDGET_APP_QA.md)

The Q&A contains unanswered decisions. Do not silently turn an open question into a permanent product requirement.

## How to use this prompt pack

1. Paste the **shared context prompt** once at the start of the coding session.
2. Run one numbered prompt at a time, in order. Review the agent's summary and test results before continuing.
3. Complete the provider research prompt before integrating real market data. Do not give an agent API keys or ask it to put secrets in source code.
4. If a prompt discovers a blocking product or security decision, pause and answer it before moving on.
5. Keep the initial implementation simple. Add more customization after the basic widget works reliably.

## Shared context prompt

```text
We are building a personal Android stock-price widget app. Before changing code, read Docs/STOCK_WIDGET_APP_OVERVIEW.md and Docs/STOCK_WIDGET_APP_QA.md. Treat confirmed answers as requirements and identify unanswered items as open decisions.

Use the existing Kotlin/Android project conventions if a project already exists. Otherwise, propose the project structure before creating it. The intended app UI is Kotlin/Jetpack Compose and the home-screen widget is Jetpack Glance unless repository constraints require a different approach.

Work on the work branch only. Preserve the Docs folder. Do not switch branches, merge, or push to dev, test, prod, or main unless I explicitly ask. Never force-push. Do not add accounts, cloud sync, trading, paid services, or a backend unless I approve that scope.

The app is for US stocks, free data is required, real-time is preferred but not guaranteed, and widget refresh should target about 30 minutes. Always show the actual provider timestamp and mark old cached prices as stale. Android may defer background work.

Never put API keys, passwords, signing keys, or other credentials in source code, prompts, commits, or the APK. Do not create provider accounts or use credentials. Ask before choosing a market-data provider, adding a backend, changing the app ID, or taking another decision that is difficult to reverse.

For each step, make only the requested changes, run the smallest relevant tests/build, and report files changed, assumptions, commands run, and results. Do not claim a test or device check passed unless it actually ran.
```

## Prompt 1 - Review the project and make a plan

```text
Read Docs/STOCK_WIDGET_APP_OVERVIEW.md and Docs/STOCK_WIDGET_APP_QA.md, then inspect the repository and current Git branch.

Do not edit files yet. Summarize:
1. Confirmed product requirements and open decisions.
2. Whether an Android project already exists and whether the local Java, Gradle, and Android SDK setup appears sufficient.
3. A small sequence of implementation milestones for a first working widget.
4. Any decision that blocks the first milestone.

Do not select a market-data provider or invent a package/application ID. Ask me only for decisions that must be made before the first build.
```

## Prompt 2 - Scaffold a buildable Android app

```text
Using the approved plan and the two Docs requirements files, create the smallest buildable native Android app for this project.

Requirements:
- Use Kotlin, Jetpack Compose for the app screen, and Jetpack Glance for a basic home-screen widget.
- Keep the existing Docs folder and Git history intact.
- Add only the Gradle dependencies and Android components needed for the app shell and widget.
- Use mock/sample quote data only; do not connect to a real data provider or add a backend.
- Do not add an API key, account flow, or trading feature.
- If the application ID or minimum Android version has not been agreed, propose a value and ask before locking it into the project.

Build the project with the available Windows Gradle wrapper. Report the exact build command and result, and list the files created.
```

## Prompt 3 - Add per-widget configuration and local settings

```text
Implement the widget setup flow for the Android app.

Each home-screen widget instance must have its own saved configuration. At minimum, support a US stock ticker and the 3-year or all-time chart range. Keep settings on the phone and do not add sign-in or cloud sync.

Use the widget ID to associate settings with the correct instance. Handle setup cancellation, trigger the first widget update after configuration, and clean up settings when a widget is removed. Use mock data only.

Add focused tests proving that two widget IDs can keep different tickers and ranges, and that settings survive recreation/restart where the existing test setup permits. Do not implement the market-data API in this step.
```

## Prompt 4 - Build the first widget UI

```text
Implement a clear, dark-first home-screen widget using the current mock data and saved per-widget configuration.

Use the proposed MVP fields in the overview as a starting point: ticker, latest available price and currency, price and percentage change, chart, and last-updated time. Make the available fields and appearance customizable where practical, but keep the first version simple. Do not treat unconfirmed customization ideas as mandatory requirements.

The widget must have readable layouts at supported sizes and clear loading, error, and stale-data states. Do not show a fabricated price. Remember that Glance has AppWidget/RemoteViews limitations; use supported widget components and a compact image for a sparkline if needed.

Keep the widget useful without tapping it. If a tap opens the app, make that behavior a simple optional route to a detail screen. Add or update focused UI/state tests and run them.
```

## Prompt 5 - Add 3-year and all-time chart ranges

```text
Implement the widget's 3-year and all-time history chart behavior using deterministic mock history only.

Before coding, inspect the existing widget layout and the limitations of its chart/rendering approach. Keep the widget chart compact and readable. Use daily or weekly points for long ranges unless the requirements have been clarified to need finer granularity. Clearly label mock data in development so it cannot be mistaken for real prices.

Handle empty, short, and malformed history without crashing. Add focused tests for range selection, point ordering, and empty history. Do not choose a data provider or imply that mock history is real market data.
```

## Prompt 6 - Research free market-data options

```text
Research, but do not implement, market-data providers for this app. Use current official provider documentation and pricing/terms pages; cite the links and the date checked.

Compare whether each candidate supports:
- US stock quotes at real-time or delayed freshness on a free plan.
- A request/snapshot suitable for one refresh about every 30 minutes; continuous streaming is not required.
- Daily or weekly history covering both 3 years and all time.
- Personal display and local caching under its terms.
- A reasonable request limit for multiple widgets on one phone.
- Direct use from a personal Android APK, or whether a backend is needed to protect the API key.

Include Finnhub as a candidate to verify, not as a pre-approved choice. Do not create provider accounts, call private endpoints, request or store credentials, or add paid services. If no free option meets every requirement, explain the best free fallback and the exact compromises. End with a recommendation and the decisions I need to approve. Do not edit code or documentation in this step.
```

## Prompt 7 - Integrate the approved quote provider

Run this only after choosing a provider and deciding whether direct app access or a backend is acceptable.

```text
Implement the market-data integration using only the provider and access approach I approved.

Requirements:
- Keep the provider behind a small interface/repository so widget UI does not depend on a vendor SDK.
- Parse and validate the provider's quote, currency, timestamp, and historical data.
- Preserve the provider's real timestamp and actual delay; never label delayed data as real-time.
- Keep a mock provider for tests and offline development.
- Do not hard-code credentials or commit secrets. If the approved approach would expose a private key in the APK contrary to the provider's terms or creates an unacceptable risk, stop and explain the issue instead of embedding it.
- Handle rate limits and provider errors explicitly.

Add focused tests for valid data, missing fields, invalid symbols, and provider errors. Run the relevant tests and build.
```

## Prompt 8 - Add refresh, caching, and stale behavior

```text
Implement local quote/history caching and a best-effort widget refresh target of about every 30 minutes.

Use Android-appropriate scheduling and explain its limits; do not promise an exact update time or tick-by-tick data. Avoid duplicate requests when multiple widget instances use the same ticker. Keep the last successful quote visible when offline or a request fails, include its timestamp, and mark it stale. Respect provider quotas and do not retry in a tight loop.

Test stale-state transitions, no network, rate limiting, and retry behavior with a fake provider or test scheduler. Keep all cached data and widget preferences local unless I explicitly approve otherwise.
```

## Prompt 9 - Verify the app and prepare a personal APK

```text
Review the implementation against the acceptance criteria in Docs/STOCK_WIDGET_APP_OVERVIEW.md and the answered requirements in Docs/STOCK_WIDGET_APP_QA.md.

Run the relevant unit tests and a debug APK build using the Windows Gradle wrapper. Check that:
- Two widgets can show different stocks and settings.
- The 3-year and all-time chart ranges work with available history.
- Offline/provider failures retain the last quote and clearly mark it stale.
- The dark-first layout remains readable at supported widget sizes.
- No API key, signing key, or other secret is committed or packaged.

If the Galaxy S25 Plus is connected and available, install and smoke-test the widget there; otherwise, do not claim device testing and provide concise manual test steps. Provide the APK output path and installation instructions. Do not upload to Google Play or create a release signing key.
```

## Prompt 10 - Promote a tested branch

```text
Prepare the requested branch promotion only after reviewing the diff, confirming the working tree is clean, and running the relevant tests.

Use this proposed flow:
- work: active implementation.
- dev: integrated development.
- test: QA candidate.
- prod: release-ready state.

Create a pull request from the current source branch to the requested next branch, summarize the tests and known limitations, and wait for review. Do not merge automatically, push directly to prod, force-push, or change the repository's main default branch. If I explicitly ask for a direct push instead of a pull request, push only the named branch.
```

## Important gates

- **Provider approval:** Prompt 6 is research-only. Review the recommendation before Prompt 7.
- **Backend approval:** the default preference is no backend. Do not create one without approval.
- **Data accuracy:** show the provider's real timestamp and freshness. A cached quote is stale when it is old.
- **Refresh cadence:** 30 minutes is a target, not a guarantee from Android or the provider.
- **Branch safety:** work on `work`; promote through reviewed changes. Keep `main` as the existing default unless the owner later changes that decision.
- **Secrets:** never paste API keys into these prompts or commit them to the repository.
