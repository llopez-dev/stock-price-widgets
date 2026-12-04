# Stock Price Widget App

## Questions to refine the requirements

Your answers have been recorded below. Suggested defaults are only starting points; change or skip any answer. Remaining open points are called out so they can be resolved before implementation. Please do not include API keys, passwords, or other credentials in your answers.

## Your answers so far

- US exchanges; free market data, with real-time preferred and the best available free alternative acceptable.
- Charts should include 3-year and all-time ranges.
- One stock per widget; add multiple widgets for multiple stocks.
- Aim for a refresh about every 30 minutes; keep the last quote and mark it stale when needed.
- Personal use on a Samsung Galaxy S25 Plus for now, installed as an APK.
- Keep widget settings on the phone; no account or cloud sync.
- Prefer no backend, but consider one if required.
- Prefer a dark appearance and many customization options, while keeping the first release a simple working MVP.
- The widget should work by itself; it may optionally open the app when tapped.
- No additional restrictions were specified.

## A. First-release decisions

### 1. Which markets should the app support?

Examples: US exchanges, Canadian exchanges, another country, or multiple markets. Please include one or two example ticker symbols if you have them.

**Your answer:** US exchanges. Example ticker symbols have not been chosen yet.

**Suggested starting point:** Choose one market and a few symbols for the first prototype.

### 2. How fresh do the stock prices need to be?

- [ ] Delayed quotes are fine.
- [ ] End-of-day prices are enough.
- [x] I prefer real-time quotes if an appropriate free provider and plan are available.
- [ ] I am not sure yet.

**Your answer / notes:** If free real-time data is not available, use the freshest free data available and show its true timestamp/delay.

### 3. What data-source cost is acceptable?

- [x] Free data only; delayed data is acceptable if that is the best free option.
- [ ] A paid provider is acceptable; approximate monthly budget: ______
- [ ] I already have a provider in mind: ______
- [ ] Decide after comparing options.

**Your answer / notes:** No paid data source for the MVP.

### 4. What should the widget display?

- [ ] Ticker symbol
- [ ] Company name
- [ ] Latest available price and currency
- [ ] Price change
- [ ] Percentage change
- [ ] Small chart / sparkline
- [ ] Last-updated time
- [ ] Other: ______

**Your answer / notes:** You want as many useful customization options as possible. Exact fields to show and which options must be in the MVP still need prioritizing.

**Working MVP proposal, not yet confirmed:** ticker, latest available price and currency, price and percentage change, chart, and last-updated time. Allow customization of the most important display/style options first.

### 5. Which chart ranges do you want?

Examples: 1 day, 1 week, 1 month, 3 months, 1 year. Which range should be the default?

**Your answer:** Include a chart with 3-year and all-time ranges. Other ranges and the default range are not specified yet.

**Suggested starting point:** One compact default range, with a choice of one or two alternatives.

## B. Widget behavior and appearance

### 6. How should stocks be assigned to widgets?

- [x] One stock per widget; add multiple widgets for multiple stocks.
- [ ] One widget should show a list of several stocks.
- [ ] Support both eventually.

**Your answer:** One stock per widget; add multiple widgets for multiple stocks.

### 7. What should happen when you tap a widget?

- [ ] Open a detail screen in the app.
- [ ] Open a watchlist in the app.
- [ ] Open an external finance website or app.
- [ ] Other: ______

**Your answer:** No required tap action; the widget should work by itself. It may optionally open the app.

### 8. What should be customizable?

Examples: chart range, accent color, positive/negative colors, light/dark style, compact/detailed layout, or text size.

**Your answer:** Broad customization is desired, with a dark appearance. The specific controls for the MVP still need prioritizing.

**Suggested starting point:** Ticker, chart range, and a small number of readable color options.

### 9. How often should the widget try to refresh?

- [x] About every 30 minutes
- [ ] About every hour
- [ ] A few times a day
- [ ] Only when I open the app or request a refresh
- [ ] Other: ______

**Your answer / notes:** Target about 30 minutes; Android may delay background refreshes.

Android may delay background updates, and the data provider may impose its own limits. The selected interval cannot guarantee that the widget updates at an exact time.

### 10. What should happen when the phone is offline or the provider fails?

- [x] Keep the last quote and show that it is stale.
- [ ] Hide the quote and show an error.
- [ ] Other: ______

**Your answer:** Keep the last successful quote and show that it is stale when offline or a refresh fails.

**Suggested starting point:** Keep the last successful quote, show its timestamp and mark it stale.

## C. App and data preferences

### 11. Is this app only for your own phone, or should other people be able to install it?

- [x] Personal use only; install a sideloaded APK for now.
- [ ] I may want to publish it on Google Play later.
- [ ] Not sure yet.

**Your answer:** Personal use only; install a sideloaded APK for now.

### 12. Should the app work without an account or cloud sync?

- [x] Yes, keep widget settings on this phone only.
- [ ] I want settings synchronized between devices.
- [ ] Not sure yet.

**Your answer:** Keep widget settings on this phone only; no account or cloud sync.

### 13. Would you accept a small backend if the quote provider requires a private API key?

A backend can keep a provider secret out of the APK, but it adds hosting, maintenance, and another service the app depends on.

- [ ] Yes, if needed to protect the key.
- [ ] No; prefer a data source that does not require a private key.
- [x] Prefer no backend, but accept one if required for provider access or safer API-key handling.

**Your answer:** Prefer not to have a backend, but accept one if needed for provider access or safer API-key handling.

Do not paste any API key here. Provider choice and credential setup can be handled later.

### 14. What Android phone and launcher will you use?

If known, include the phone model, Android version, and whether you use the default launcher or a custom one. It is okay to answer "not sure."

**Your answer:** Samsung Galaxy S25 Plus. Android version and launcher are not specified yet.

### 15. What language and visual style should the app use?

**Language:** Not specified yet.

**Style or colors:** Dark preferred.

**Accessibility preferences** (larger text, high contrast, etc.):

**Your answer:** Not specified yet.

## D. Priorities

### 16. What matters most for the first version?

Choose up to three:

- [ ] Simple setup
- [ ] Accurate/fresh data
- [ ] Low battery and network use
- [ ] Attractive charts
- [ ] Many customization options
- [ ] Supporting many markets
- [ ] No backend or account
- [ ] Easy to install on my phone
- [ ] Other: ______

**Your answer:** A simple working MVP.

### 17. Anything the app must not do?

Examples: no accounts, no notifications, no trading, no paid subscriptions, or no cloud service.

**Your answer:** No additional restrictions specified.

### 18. Additional ideas or constraints

**Your answer:**

## E. Remaining decisions before implementation

These are the most useful next details to settle. It is fine to defer some until a prototype exists.

1. **Example tickers:** Which 1-3 US stocks should be used to test the first widget?
2. **Provider and freshness:** Confirm that a free provider permits the quote endpoint, personal display, and desired refresh. A possible first provider to investigate is [Finnhub](https://finnhub.io/docs/api), but its current free-plan limits, history coverage, and terms must be verified before selecting it.
3. **History granularity:** For 3-year and all-time charts, are daily points acceptable, or do you expect intraday detail as well?
4. **Customization priorities:** Which controls matter most in the first version: colors, chart range, show/hide quote fields, text size, chart style, background, or widget density?
5. **Refresh outside market hours:** Should the app keep the last quote during nights/weekends, or also refresh other information such as the prior close?
6. **Widget tap:** Should tapping open an in-app detail screen, or should the widget have no action in the MVP?
7. **Device setup:** Which Android version and launcher are on the Galaxy S25 Plus?
8. **API-key tradeoff:** If the provider requires a key, would you prefer a personal key stored on the phone (simpler, but extractable from the app/device) or a small backend (safer for the key, but requires hosting)?
