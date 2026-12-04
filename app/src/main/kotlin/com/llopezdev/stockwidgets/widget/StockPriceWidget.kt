package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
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

class StockPriceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF15171A)))
                    .padding(16.dp),
            ) {
                Text(
                    text = "Stock Widgets",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = "Demo shell",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB8BEC7)),
                        fontSize = 13.sp,
                    ),
                )
                Text(
                    text = "No live market data configured",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB8BEC7)),
                        fontSize = 12.sp,
                    ),
                )
            }
        }
    }
}
