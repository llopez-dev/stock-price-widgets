package com.llopezdev.stockwidgets.marketdata

internal object QuoteRefreshPolicy {
    fun shouldRequestQuote(
        previousTicker: String?,
        currentTicker: String,
        cacheEntry: CachedQuoteEntry,
    ): Boolean =
        previousTicker != currentTicker || cacheEntry.quote == null || cacheEntry.refreshFailed
}
