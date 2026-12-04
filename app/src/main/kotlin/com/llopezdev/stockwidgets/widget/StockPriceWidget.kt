package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llopezdev.stockwidgets.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StockPriceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val configuration = withContext(Dispatchers.IO) {
            WidgetConfigurationStore(context).load(appWidgetId)
        }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF15171A)))
                    .padding(16.dp),
            ) {
                Text(
                    text = configuration?.ticker
                        ?: context.getString(R.string.widget_unconfigured_title),
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                if (configuration == null) {
                    Text(
                        text = context.getString(R.string.widget_unconfigured_message),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFB8BEC7)),
                            fontSize = 13.sp,
                        ),
                    )
                } else {
                    Text(
                        text = context.getString(
                            R.string.widget_chart_range_format,
                            context.getString(configuration.chartRange.labelResource),
                        ),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFB8BEC7)),
                            fontSize = 13.sp,
                        ),
                    )
                    Text(
                        text = context.getString(R.string.widget_market_data_unavailable),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFB8BEC7)),
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
    }
}
