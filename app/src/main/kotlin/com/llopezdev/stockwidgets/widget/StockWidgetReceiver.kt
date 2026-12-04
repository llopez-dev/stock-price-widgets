package com.llopezdev.stockwidgets.widget

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class StockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StockPriceWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        if (!WidgetConfigurationStore(context).delete(appWidgetIds)) {
            Log.e(TAG, "Failed to remove configuration for deleted widgets.")
        }
    }

    private companion object {
        const val TAG = "StockWidgetReceiver"
    }
}
