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

enum class WidgetAccent(
    val storageValue: String,
    @field:StringRes val labelResource: Int,
    val colorArgb: Long,
) {
    BLUE("blue", R.string.widget_accent_blue, 0xFF82B1FF),
    MINT("mint", R.string.widget_accent_mint, 0xFF80CBC4),
    AMBER("amber", R.string.widget_accent_amber, 0xFFFFD180);

    companion object {
        fun fromStorageValue(value: String): WidgetAccent? =
            entries.firstOrNull { it.storageValue == value }
    }
}

data class WidgetConfiguration(
    val ticker: String,
    val chartRange: StockChartRange,
    val accent: WidgetAccent = WidgetAccent.BLUE,
    val showChange: Boolean = true,
    val showChart: Boolean = true,
    val showLastUpdated: Boolean = true,
) {
    companion object {
        private val tickerPattern = Regex("[A-Z0-9][A-Z0-9.-]{0,9}")

        fun normalizeTicker(value: String): String? {
            val normalized = value.trim().uppercase(Locale.US)
            return normalized.takeIf(tickerPattern::matches)
        }
    }
}
