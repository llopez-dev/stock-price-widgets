package com.llopezdev.stockwidgets.widget

import android.content.Context
import android.util.Log
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.SizeMode
import com.llopezdev.stockwidgets.BuildConfig
import com.llopezdev.stockwidgets.marketdata.QuoteCacheStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StockPriceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(
        setOf(
            SMALL_WIDGET_SIZE,
            MEDIUM_WIDGET_SIZE,
            LARGE_WIDGET_SIZE,
        ),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val configuration = withContext(Dispatchers.IO) {
            WidgetConfigurationStore(context).load(appWidgetId)
        }
        Log.d(TAG, "Rendering app widget ID $appWidgetId; configured=${configuration != null}")
        val quoteState = if (configuration == null) {
            StockWidgetQuoteState.NoData
        } else {
            withContext(Dispatchers.IO) {
                val cacheEntry = QuoteCacheStore(context).load(appWidgetId, configuration.ticker)
                WidgetQuoteStateMapper.map(
                    context = context,
                    cacheEntry = cacheEntry,
                    apiKeyConfigured = BuildConfig.FINNHUB_API_KEY.isNotBlank(),
                    nowMillis = System.currentTimeMillis(),
                )
            }
        }

        provideContent {
            StockWidgetContent(
                context = context,
                configuration = configuration,
                quoteState = quoteState,
            )
        }
    }

    private companion object {
        const val TAG = "StockPriceWidget"
        val SMALL_WIDGET_SIZE = DpSize(160.dp, 100.dp)
        val MEDIUM_WIDGET_SIZE = DpSize(250.dp, 160.dp)
        val LARGE_WIDGET_SIZE = DpSize(250.dp, 220.dp)
    }
}
