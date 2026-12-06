package com.llopezdev.stockwidgets.widget

import android.content.Context
import com.llopezdev.stockwidgets.R
import com.llopezdev.stockwidgets.marketdata.CachedQuoteEntry
import com.llopezdev.stockwidgets.marketdata.StockQuote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetQuoteStateMapperTest {
    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun freshQuoteDisplaysProviderPriceAndPercentageChange() {
        val nowMillis = 1_735_689_600_000L
        val state = WidgetQuoteStateMapper.map(
            context = context,
            cacheEntry = CachedQuoteEntry(testQuote(nowMillis - 60_000L), refreshFailed = false),
            apiKeyConfigured = true,
            nowMillis = nowMillis,
        )

        assertTrue(state is StockWidgetQuoteState.Available)
        val display = (state as StockWidgetQuoteState.Available).quote
        assertEquals("183.12", display.price)
        assertEquals("USD", display.currency)
        assertEquals("-0.61%", display.percentageChange)
        assertEquals(false, display.isPositiveChange)
    }

    @Test
    fun oldQuoteIsMarkedStale() {
        val nowMillis = 1_735_689_600_000L
        val oldQuote = testQuote(nowMillis - WidgetQuoteStateMapper.STALE_AFTER_MILLIS - 1L)

        val state = WidgetQuoteStateMapper.map(
            context = context,
            cacheEntry = CachedQuoteEntry(oldQuote, refreshFailed = false),
            apiKeyConfigured = true,
            nowMillis = nowMillis,
        )

        assertTrue(state is StockWidgetQuoteState.Stale)
    }

    @Test
    fun missingKeyShowsActionableErrorWithoutInventingAQuote() {
        val state = WidgetQuoteStateMapper.map(
            context = context,
            cacheEntry = CachedQuoteEntry(quote = null, refreshFailed = false),
            apiKeyConfigured = false,
            nowMillis = 1_735_689_600_000L,
        )

        assertTrue(state is StockWidgetQuoteState.Error)
        assertEquals(
            context.getString(R.string.widget_finnhub_key_missing),
            (state as StockWidgetQuoteState.Error).message,
        )
        assertEquals(null, state.cachedQuote)
    }

    private fun testQuote(timestampMillis: Long) = StockQuote(
        symbol = "AAPL",
        price = 183.12,
        change = -1.12,
        percentageChange = -0.61,
        timestampMillis = timestampMillis,
    )
}
