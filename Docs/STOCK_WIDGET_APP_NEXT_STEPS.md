# Stock Widget App: Recommended Next Steps

This roadmap describes what is already in place, what remains, and how to continue with the prompt pack without repeating completed work.

## Recommendation: continue with the existing prompts

Yes. Continue using [the development prompt pack](./STOCK_WIDGET_APP_DEVELOPMENT_PROMPTS.md), but **do not start from Prompt 1 or Prompt 2 again**:

- Prompt 1 (inspect and plan) is complete.
- Prompt 2 (create the Android project shell) is complete.
- Prompt 3 (configure and save independent settings for each widget) is implemented on `work`.
- Prompt 4's presentation layer is implemented: responsive dark layouts, configured ticker/range, customizable accent and field visibility, and loading/error/stale/no-data states are present. There is still no live quote source or historical data.

At the start of a new coding session, paste the pack's **Shared context prompt** once, then use one focused prompt at a time. Review its diff and test results before proceeding. The prompts are a checklist, not a reason to repeat work that is already done.

## Current project state

- The Android app uses Kotlin, Jetpack Compose, and Jetpack Glance.
- The app has a dark placeholder screen. The home-screen widget is responsive, configurable per instance, and displays its ticker, range, and explicit unavailable-data state.
- The user reports that the app launched and the widget was added successfully on a Galaxy S25+.
- The debug APK and 12 focused Robolectric/Glance tests build successfully with `.\gradlew.bat testDebugUnitTest assembleDebug`.
- Tests cover independent widget configuration and persistence, removal cleanup, UI states, compact/detailed layouts, and display-field customization.
- No quote provider, network requests, quote cache, chart history, or scheduled refresh has been implemented.
- Per-widget settings are local app-private `SharedPreferences`; ticker format is checked, but symbols are not verified against a market listing.
- The widget shows no fake price or sparkline. It renders a history image only if future quote data supplies one.
- The widget's update interval is intentionally disabled while there is no real data source.
- Provider, all-time history coverage, and credential handling remain open decisions.

### Branch snapshot

This implementation is on `work`; it does not update `dev`, `test`, `prod`, or `main`. Confirm the live GitHub branch/PR status before promoting anything. If the initial `work` → `dev` PR has not been merged, review and merge that baseline first; continue implementation on `work` and promote future milestones through PRs.

## Recommended implementation sequence

### Step 0 - Confirm the baseline is in `dev`

If you intend `dev` to be the integrated development branch, make sure the initial app scaffold and docs have been merged from `work` into `dev`. Use the PR rather than pushing feature work directly to `dev`. If that PR is already merged, skip this step.

### Step 1 - Prompt 3: per-widget configuration (implemented)

**Implemented:** A configuration activity lets the user enter a US-style ticker and choose 3 Years or All Time. Ticker and range are saved locally against the Android widget ID. Reconfiguration preloads saved values, successful setup requests the initial Glance update, and removal deletes only the removed widget's settings.

Focused Robolectric tests verify that two widget IDs keep different settings, a new store instance can read saved settings, and deleting one widget preserves the other. The full launcher setup/removal flow has not yet been independently device-tested.

No provider, account, cloud sync, backend, or API credential was added. The next step is to finish the widget's real layout/states and verify configuration and removal on the Galaxy.

### Step 2 - Prompt 4: widget presentation (implemented)

The widget now renders saved settings using dark-first compact and expanded Glance layouts. Each widget can select an accent color and show/hide change, chart, and last-updated fields. Loading, no-data, uncached-error, cached-error/stale, available, and stale quote presentations are separated and covered by Glance tests.

The application currently supplies the no-data state because no market-data provider is connected. The quote states accept formatted provider data and an optional sparkline image, but this milestone intentionally adds no quote endpoint, fabricated prices, or sample history. The widget remains useful without tapping; it currently has no tap action.

Glance unit tests cover compact/expanded sizes, no-data, loading, error, stale quote, unavailable chart, and hidden fields. When a provider is approved, test real resizing and visual readability on the emulator and Galaxy. Glance is constrained by AppWidget/RemoteViews, so keep the UI simple.

**Acceptance check:** Different widget instances show their own saved symbol, range, accent, and field options. No missing quote/history is shown as real data.

### Step 3 - Prompt 5: prototype the chart with clearly labeled fixtures

This step can be done before provider integration, but keep the historical data deterministic and visibly marked as demo data. Use this prototype to validate chart readability and range selection, not to claim market-data support.

Before deciding chart granularity, consider running Prompt 6 first: free providers may not offer all-time history or the desired resolution. For the long ranges, daily or weekly points are a reasonable starting point, but are not yet a confirmed requirement.

**Acceptance check:** 3-year and all-time selections handle empty, short, and malformed series without crashing. The widget never presents fixture data as a real quote.

### Step 4 - Prompt 6: research and choose a data source

This is the next decision gate before any live quote code. Ask the agent to research current official provider documentation, pricing, and terms without creating accounts or using credentials.

Compare:

- US coverage and the true quote delay/freshness on the free tier.
- Whether a snapshot endpoint fits an approximately 30-minute target.
- Free-plan call limits when several widgets are present.
- Historical coverage and resolution for 3-year and all-time charts.
- Personal display, caching, and redistribution restrictions.
- Whether a credential is required and whether direct use from a personal APK is allowed.

Review the evidence yourself and approve a provider before Prompt 7. If no free source meets the requirements, choose the acceptable fallback explicitly—for example, delayed data, end-of-day data, or only the maximum history available. Do not imply live prices or complete all-time history when the source cannot provide them.

### Step 5 - Approve credential handling before integration

The stated preference is to avoid a backend, but secrets embedded in an APK can be extracted. Do not put a private provider key in source code, `local.properties`, BuildConfig, or the APK and call it secure; those approaches do not make an installed-app secret private.

Before Prompt 7, decide between:

1. A provider/access method that needs no private client secret and whose terms allow this use.
2. A small backend to hold the provider secret and return only the required data.
3. Not integrating that provider, and keeping the app on mock or manually supplied data.

The user has said a backend may be acceptable if necessary. Still, get explicit approval before creating one or adding hosting, cost, or operational obligations. Never share credentials with an agent; add any approved secret through a secure local/deployment mechanism outside Git.

### Step 6 - Prompt 7: implement the approved provider behind a repository

Only after the provider and access approach are approved, implement quote/history fetching behind a small app-owned interface. Validate symbols and responses, handle missing fields and rate limits explicitly, preserve provider timestamps and delay metadata, and keep a fake provider for tests.

Start with the smallest useful request—one quote for one configured symbol—before adding historical endpoints or optimizations. Do not add a real credential to a commit or APK. Stop if provider terms or credential requirements conflict with the approved approach.

**Acceptance check:** Tests cover valid responses, invalid symbols, missing values, provider errors, and rate limiting. The UI cannot describe delayed data as real-time.

### Step 7 - Prompt 8: cache quotes and refresh best-effort

Keep the last successful quote/history locally. If a refresh fails, show the cached value with its actual timestamp and a stale indicator rather than blanking the widget or fabricating a new value.

Target an update around every 30 minutes, but explain that Android and the provider can delay or limit it. Avoid retry loops and duplicate fetches for multiple widgets using the same symbol. Refresh on initial configuration and when the app is opened as appropriate; use Android background scheduling for recurring work.

**Acceptance check:** Test offline use, stale transitions, retry behavior, provider limits, process restart, and duplicate widgets.

### Step 8 - Prompt 9: verify and produce the APK

Run focused tests and:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Then test on the Galaxy S25+:

- Add two widgets with different symbols and ranges.
- Reconfigure, resize, remove, and re-add a widget.
- Restart the app/phone and verify settings remain.
- Test online, offline, provider failure, and stale data.
- Confirm timestamps, chart ranges, and dark styling remain readable.

The debug APK should be built from the current source; do not rely on an old APK copied from another machine. Keep debug signing separate from any future release signing setup.

### Step 9 - Prompt 10: promote only reviewed milestones

When a coherent milestone is built and validated, open a PR from `work` to `dev`, include the build/test results and known limitations, and wait for review. Promote from `dev` toward `test` and `prod` only when those branches are being used for those stages. Keep `main` unchanged unless the repository owner explicitly changes that workflow.

## Prompt status quick reference

| Prompt | Status | Guidance |
|---|---|---|
| Shared context | Ready | Paste once at the beginning of a new coding session. |
| 1 - Review and plan | Complete | Do not repeat unless requirements or repository structure changes. |
| 2 - Scaffold app | Complete | The Compose/Glance shell exists and builds. |
| 3 - Widget configuration | Implemented | Local ticker/range settings per ID, reconfiguration, initial update, removal cleanup, and focused store tests. |
| 4 - First widget UI | Presentation implemented | Responsive dark Glance layouts, per-widget accent/field controls, no-data and quote-state rendering, and focused UI tests. Actual quote/history data still needs an approved provider. |
| 5 - Chart ranges | Not started | Prototype with clearly labeled fixtures; confirm history availability before finalizing granularity. |
| 6 - Provider research | Not started | Research only; obtain user approval before selecting a provider. |
| 7 - Provider integration | Blocked | Wait for provider and credential/backend approval. |
| 8 - Refresh/cache/stale | Not started | Do after an approved provider/repository exists. |
| 9 - Verify and APK | Basic smoke test only | Repeat after features are implemented; automated tests do not exist yet. |
| 10 - Branch promotion | Baseline promotion may be pending | Check GitHub PR status. Do not assume that `dev` contains the current `work` commit. |

## Decisions to resolve as they become relevant

Use [the refinement questionnaire](./STOCK_WIDGET_APP_QA.md) as the source for open requirements. The most important unresolved decisions are:

1. Which 1-3 US ticker symbols to use for initial tests.
2. Which free provider, quote freshness, request limits, history coverage, and data-display terms are acceptable.
3. Whether daily or weekly history is sufficient, and what “all time” should mean if a provider has limited coverage.
4. Whether to use a backend if one is required to protect a private provider key.
5. Which customization controls belong in the simple MVP, rather than trying to implement every option at once.
6. Whether tapping the widget should open a detail screen.

Do not block local configuration/UI work on decisions that do not affect it. Do block real network integration on provider and credential approval.

## What not to do yet

- Do not repeat the project scaffold or create a second Android project.
- Do not treat demo data as a real quote.
- Do not pick a provider merely because it appears in the overview; Finnhub is only a candidate to research.
- Do not put API keys or signing credentials in the repository or APK.
- Do not add a backend, paid tier, account, cloud sync, trading, or broad customization without approval.
- Do not promise exact 30-minute updates or real-time data.
- Do not merge directly into `prod` or `main` as part of ordinary feature work.
