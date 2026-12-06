package com.llopezdev.stockwidgets.marketdata

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteRefreshPolicyTest {
    @Test
    fun skipsProviderRequestForAppearanceOnlyChangesWithCachedQuote() {
        val cacheEntry = CachedQuoteEntry(
            quote = testQuote(),
            refreshFailed = false,
        )

        assertFalse(QuoteRefreshPolicy.shouldRequestQuote("AAPL", "AAPL", cacheEntry))
    }

    @Test
    fun requestsQuoteForNewTickerMissingCacheOrFailedRefresh() {
        val cachedQuote = CachedQuoteEntry(
            quote = testQuote(),
            refreshFailed = false,
        )

        assertTrue(QuoteRefreshPolicy.shouldRequestQuote(null, "AAPL", cachedQuote))
        assertTrue(QuoteRefreshPolicy.shouldRequestQuote("MSFT", "AAPL", cachedQuote))
        assertTrue(
            QuoteRefreshPolicy.shouldRequestQuote(
                previousTicker = "AAPL",
                currentTicker = "AAPL",
                cacheEntry = CachedQuoteEntry(quote = null, refreshFailed = false),
            ),
        )
        assertTrue(
            QuoteRefreshPolicy.shouldRequestQuote(
                previousTicker = "AAPL",
                currentTicker = "AAPL",
                cacheEntry = CachedQuoteEntry(quote = testQuote(), refreshFailed = true),
            ),
        )
    }

    private fun testQuote() = StockQuote(
        symbol = "AAPL",
        price = 183.12,
        change = -1.12,
        percentageChange = -0.61,
        timestampMillis = 1_735_689_600_000L,
    )
}
