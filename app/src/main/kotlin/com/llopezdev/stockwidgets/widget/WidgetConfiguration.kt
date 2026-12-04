package com.llopezdev.stockwidgets.widget

import androidx.annotation.StringRes
import com.llopezdev.stockwidgets.R
import java.util.Locale

enum class StockChartRange(
    val storageValue: String,
    @field:StringRes val labelResource: Int,
) {
    THREE_YEARS("three_years", R.string.widget_chart_range_three_years),
    ALL_TIME("all_time", R.string.widget_chart_range_all_time);

    companion object {
        fun fromStorageValue(value: String): StockChartRange? =
            entries.firstOrNull { it.storageValue == value }
    }
}

data class WidgetConfiguration(
    val ticker: String,
    val chartRange: StockChartRange,
) {
    companion object {
        private val tickerPattern = Regex("[A-Z0-9][A-Z0-9.-]{0,9}")

        fun normalizeTicker(value: String): String? {
            val normalized = value.trim().uppercase(Locale.US)
            return normalized.takeIf(tickerPattern::matches)
        }
    }
}
