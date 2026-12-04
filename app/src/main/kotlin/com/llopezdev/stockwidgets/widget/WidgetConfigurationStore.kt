package com.llopezdev.stockwidgets.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.util.Log

internal class WidgetConfigurationStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun load(widgetId: Int): WidgetConfiguration? {
        requireValidWidgetId(widgetId)

        val rawTicker = preferences.getString(tickerKey(widgetId), null)
        val rawRange = preferences.getString(chartRangeKey(widgetId), null)
        if (rawTicker == null && rawRange == null) {
            return null
        }

        val ticker = rawTicker?.let(WidgetConfiguration::normalizeTicker)
        val chartRange = rawRange?.let(StockChartRange::fromStorageValue)
        if (ticker == null || chartRange == null) {
            Log.w(TAG, "Ignoring incomplete or invalid settings for widget ID $widgetId")
            return null
        }

        return WidgetConfiguration(ticker, chartRange)
    }

    fun save(widgetId: Int, configuration: WidgetConfiguration): Boolean {
        requireValidWidgetId(widgetId)
        val ticker = WidgetConfiguration.normalizeTicker(configuration.ticker) ?: return false

        return preferences.edit()
            .putString(tickerKey(widgetId), ticker)
            .putString(chartRangeKey(widgetId), configuration.chartRange.storageValue)
            .commit()
    }

    fun delete(widgetIds: IntArray): Boolean {
        if (widgetIds.isEmpty()) {
            return true
        }

        val editor = preferences.edit()
        widgetIds.forEach { widgetId ->
            requireValidWidgetId(widgetId)
            editor.remove(tickerKey(widgetId))
            editor.remove(chartRangeKey(widgetId))
        }
        return editor.commit()
    }

    private fun requireValidWidgetId(widgetId: Int) {
        require(widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            "A valid AppWidget ID is required."
        }
    }

    private fun tickerKey(widgetId: Int) = "widget.$widgetId.ticker"

    private fun chartRangeKey(widgetId: Int) = "widget.$widgetId.chart_range"

    internal companion object {
        const val PREFERENCES_NAME = "stock_widget_configurations"
        private const val TAG = "WidgetConfigurationStore"
    }
}
