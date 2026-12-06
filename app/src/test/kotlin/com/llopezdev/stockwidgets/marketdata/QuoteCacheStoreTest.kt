package com.llopezdev.stockwidgets.marketdata

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuoteCacheStoreTest {
    private lateinit var context: Context
    private lateinit var store: QuoteCacheStore

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences(
            QuoteCacheStore.PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        ).edit().clear().commit()
        store = QuoteCacheStore(context)
    }

    @Test
    fun cachedQuoteSurvivesRefreshFailureAndRemainsScopedToItsWidget() {
        val quote = testQuote("AAPL")
        assertTrue(store.markRefreshStarted(FIRST_WIDGET_ID, "AAPL"))
        assertTrue(store.save(FIRST_WIDGET_ID, quote))
        assertTrue(store.markRefreshFailed(FIRST_WIDGET_ID, "AAPL"))

        val cachedEntry = QuoteCacheStore(context).load(FIRST_WIDGET_ID, "AAPL")
        assertEquals(quote, cachedEntry.quote)
        assertTrue(cachedEntry.refreshFailed)
        assertNull(store.load(SECOND_WIDGET_ID, "AAPL").quote)
    }

    @Test
    fun changingTickerDoesNotExposeThePreviousTickerQuote() {
        assertTrue(store.save(FIRST_WIDGET_ID, testQuote("AAPL")))

        assertTrue(store.markRefreshFailed(FIRST_WIDGET_ID, "MSFT"))

        val newTickerEntry = store.load(FIRST_WIDGET_ID, "MSFT")
        assertNull(newTickerEntry.quote)
        assertTrue(newTickerEntry.refreshFailed)
        assertNull(store.load(FIRST_WIDGET_ID, "AAPL").quote)
    }

    @Test
    fun deletingWidgetRemovesItsCachedQuoteOnly() {
        assertTrue(store.save(FIRST_WIDGET_ID, testQuote("AAPL")))
        assertTrue(store.save(SECOND_WIDGET_ID, testQuote("MSFT")))

        assertTrue(store.delete(intArrayOf(FIRST_WIDGET_ID)))

        assertNull(store.load(FIRST_WIDGET_ID, "AAPL").quote)
        assertEquals(testQuote("MSFT"), store.load(SECOND_WIDGET_ID, "MSFT").quote)
        assertFalse(store.load(SECOND_WIDGET_ID, "MSFT").refreshFailed)
    }

    private fun testQuote(symbol: String) = StockQuote(
        symbol = symbol,
        price = 183.12,
        change = -1.12,
        percentageChange = -0.61,
        timestampMillis = 1_735_689_600_000L,
    )

    private companion object {
        const val FIRST_WIDGET_ID = 101
        const val SECOND_WIDGET_ID = 202
    }
}
