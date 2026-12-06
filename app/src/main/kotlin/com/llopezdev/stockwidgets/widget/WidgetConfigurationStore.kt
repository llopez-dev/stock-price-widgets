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
        val rawAccent = preferences.getString(accentKey(widgetId), null)
        if (rawTicker == null) {
            return null
        }

        val ticker = rawTicker?.let(WidgetConfiguration::normalizeTicker)
        if (ticker == null) {
            Log.w(TAG, "Ignoring incomplete or invalid settings for widget ID $widgetId")
            return null
        }

        val accent = if (rawAccent == null) {
            WidgetAccent.BLUE
        } else {
            WidgetAccent.fromStorageValue(rawAccent) ?: run {
                Log.w(TAG, "Ignoring invalid accent for widget ID $widgetId")
                WidgetAccent.BLUE
            }
        }

        return WidgetConfiguration(
            ticker = ticker,
            accent = accent,
        )
    }

    fun save(widgetId: Int, configuration: WidgetConfiguration): Boolean {
        requireValidWidgetId(widgetId)
        val ticker = WidgetConfiguration.normalizeTicker(configuration.ticker) ?: return false

        return preferences.edit()
            .putString(tickerKey(widgetId), ticker)
            .putString(accentKey(widgetId), configuration.accent.storageValue)
            .remove(chartRangeKey(widgetId))
            .remove(showChangeKey(widgetId))
            .remove(showChartKey(widgetId))
            .remove(showLastUpdatedKey(widgetId))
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
            editor.remove(accentKey(widgetId))
            editor.remove(showChangeKey(widgetId))
            editor.remove(showChartKey(widgetId))
            editor.remove(showLastUpdatedKey(widgetId))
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

    private fun accentKey(widgetId: Int) = "widget.$widgetId.accent"

    private fun showChangeKey(widgetId: Int) = "widget.$widgetId.show_change"

    private fun showChartKey(widgetId: Int) = "widget.$widgetId.show_chart"

    private fun showLastUpdatedKey(widgetId: Int) = "widget.$widgetId.show_last_updated"

    internal companion object {
        const val PREFERENCES_NAME = "stock_widget_configurations"
        private const val TAG = "WidgetConfigurationStore"
    }
}
