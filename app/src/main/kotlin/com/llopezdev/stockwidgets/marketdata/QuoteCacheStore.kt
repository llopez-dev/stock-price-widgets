package com.llopezdev.stockwidgets.marketdata

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.SharedPreferences

internal class QuoteCacheStore(context: Context) {
    private val preferences: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun load(widgetId: Int, symbol: String): CachedQuoteEntry {
        requireValidWidgetId(widgetId)
        val prefix = prefix(widgetId)
        val cachedSymbol = preferences.getString(symbolKey(prefix), null)
        val matchesSymbol = cachedSymbol == symbol
        val quote = if (matchesSymbol) {
            val price = preferences.getString(priceKey(prefix), null)?.toDoubleOrNull()
            val change = preferences.getString(changeKey(prefix), null)?.toDoubleOrNull()
            val percentageChange =
                preferences.getString(percentageChangeKey(prefix), null)?.toDoubleOrNull()
            val timestampMillis = preferences.getLong(timestampKey(prefix), 0L)
            if (price != null && price.isFinite() && price > 0.0 &&
                change != null && change.isFinite() &&
                percentageChange != null && percentageChange.isFinite() &&
                timestampMillis > 0L
            ) {
                StockQuote(
                    symbol = symbol,
                    price = price,
                    change = change,
                    percentageChange = percentageChange,
                    timestampMillis = timestampMillis,
                )
            } else {
                null
            }
        } else {
            null
        }

        return CachedQuoteEntry(
            quote = quote,
            refreshFailed = matchesSymbol && (
                preferences.getBoolean(refreshFailedKey(prefix), false) ||
                    quote == null && preferences.contains(priceKey(prefix))
                ),
        )
    }

    fun markRefreshStarted(widgetId: Int, symbol: String): Boolean {
        requireValidWidgetId(widgetId)
        val prefix = prefix(widgetId)
        val editor = preferences.edit()
        if (preferences.getString(symbolKey(prefix), null) != symbol) {
            removeQuoteFields(editor, prefix)
        }
        return editor
            .putString(symbolKey(prefix), symbol)
            .putBoolean(refreshFailedKey(prefix), false)
            .commit()
    }

    fun save(widgetId: Int, quote: StockQuote): Boolean {
        requireValidWidgetId(widgetId)
        val prefix = prefix(widgetId)
        return preferences.edit()
            .putString(symbolKey(prefix), quote.symbol)
            .putString(priceKey(prefix), quote.price.toString())
            .putString(changeKey(prefix), quote.change.toString())
            .putString(percentageChangeKey(prefix), quote.percentageChange.toString())
            .putLong(timestampKey(prefix), quote.timestampMillis)
            .putBoolean(refreshFailedKey(prefix), false)
            .commit()
    }

    fun markRefreshFailed(widgetId: Int, symbol: String): Boolean {
        requireValidWidgetId(widgetId)
        val prefix = prefix(widgetId)
        val editor = preferences.edit()
        if (preferences.getString(symbolKey(prefix), null) != symbol) {
            removeQuoteFields(editor, prefix)
        }
        return editor
            .putString(symbolKey(prefix), symbol)
            .putBoolean(refreshFailedKey(prefix), true)
            .commit()
    }

    fun delete(widgetIds: IntArray): Boolean {
        if (widgetIds.isEmpty()) {
            return true
        }

        val editor = preferences.edit()
        widgetIds.forEach { widgetId ->
            requireValidWidgetId(widgetId)
            val prefix = prefix(widgetId)
            editor.remove(symbolKey(prefix))
            removeQuoteFields(editor, prefix)
        }
        return editor.commit()
    }

    private fun removeQuoteFields(editor: SharedPreferences.Editor, prefix: String) {
        editor.remove(priceKey(prefix))
        editor.remove(changeKey(prefix))
        editor.remove(percentageChangeKey(prefix))
        editor.remove(timestampKey(prefix))
        editor.remove(refreshFailedKey(prefix))
    }

    private fun requireValidWidgetId(widgetId: Int) {
        require(widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            "A valid AppWidget ID is required."
        }
    }

    private fun prefix(widgetId: Int) = "widget.$widgetId."

    private fun symbolKey(prefix: String) = "${prefix}symbol"

    private fun priceKey(prefix: String) = "${prefix}price"

    private fun changeKey(prefix: String) = "${prefix}change"

    private fun percentageChangeKey(prefix: String) = "${prefix}percentage_change"

    private fun timestampKey(prefix: String) = "${prefix}timestamp"

    private fun refreshFailedKey(prefix: String) = "${prefix}refresh_failed"

    internal companion object {
        const val PREFERENCES_NAME = "stock_widget_quote_cache"
    }
}
