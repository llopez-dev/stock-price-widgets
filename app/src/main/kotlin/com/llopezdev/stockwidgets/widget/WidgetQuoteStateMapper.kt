package com.llopezdev.stockwidgets.widget

import android.content.Context
import com.llopezdev.stockwidgets.R
import com.llopezdev.stockwidgets.marketdata.CachedQuoteEntry
import com.llopezdev.stockwidgets.marketdata.StockQuote
import java.text.NumberFormat
import java.util.Locale

internal object WidgetQuoteStateMapper {
    const val STALE_AFTER_MILLIS = 60L * 60L * 1_000L

    fun map(
        context: Context,
        cacheEntry: CachedQuoteEntry,
        apiKeyConfigured: Boolean,
        nowMillis: Long,
    ): StockWidgetQuoteState {
        val quote = cacheEntry.quote
        if (quote != null) {
            val display = quote.toDisplay()
            if (cacheEntry.refreshFailed) {
                return StockWidgetQuoteState.Error(cachedQuote = display)
            }
            val ageMillis = nowMillis - quote.timestampMillis
            return if (ageMillis < 0L || ageMillis > STALE_AFTER_MILLIS) {
                StockWidgetQuoteState.Stale(display)
            } else {
                StockWidgetQuoteState.Available(display)
            }
        }

        if (!apiKeyConfigured) {
            return StockWidgetQuoteState.Error(
                message = context.getString(R.string.widget_finnhub_key_missing),
            )
        }
        return if (cacheEntry.refreshFailed) {
            StockWidgetQuoteState.Error()
        } else {
            StockWidgetQuoteState.Loading
        }
    }

    private fun StockQuote.toDisplay(): WidgetQuoteDisplay {
        val priceFormat = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 4
        }
        return WidgetQuoteDisplay(
            price = priceFormat.format(price),
            currency = "USD",
            percentageChange = String.format(Locale.US, "%+.2f%%", percentageChange),
            isPositiveChange = when {
                percentageChange > 0.0 -> true
                percentageChange < 0.0 -> false
                else -> null
            },
        )
    }
}
