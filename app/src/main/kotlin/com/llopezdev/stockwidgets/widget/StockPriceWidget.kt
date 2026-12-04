package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.SizeMode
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

        provideContent {
            StockWidgetContent(
                context = context,
                configuration = configuration,
                quoteState = StockWidgetQuoteState.NoData,
            )
        }
    }

    private companion object {
        val SMALL_WIDGET_SIZE = DpSize(160.dp, 100.dp)
        val MEDIUM_WIDGET_SIZE = DpSize(250.dp, 160.dp)
        val LARGE_WIDGET_SIZE = DpSize(250.dp, 220.dp)
    }
}
