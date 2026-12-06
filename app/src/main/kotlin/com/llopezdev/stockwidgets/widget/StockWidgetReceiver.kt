package com.llopezdev.stockwidgets.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.llopezdev.stockwidgets.marketdata.QuoteCacheStore

class StockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StockPriceWidget()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REQUEST_WIDGET_UPDATE) {
            val widgetIds = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            if (widgetIds == null || widgetIds.isEmpty()) {
                Log.e(TAG, "Received a widget update request without widget IDs.")
                super.onReceive(context, intent)
                return
            }
            Log.d(TAG, "Received a post-configuration update for widget IDs: ${widgetIds.toList()}")
            super.onReceive(
                context,
                Intent(intent).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                },
            )
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        QuoteRefreshScheduler.ensurePeriodicRefresh(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        QuoteRefreshScheduler.cancelWidgetRefreshes(context, appWidgetIds)
        if (!WidgetConfigurationStore(context).delete(appWidgetIds)) {
            Log.e(TAG, "Failed to remove configuration for deleted widgets.")
        }
        if (!QuoteCacheStore(context).delete(appWidgetIds)) {
            Log.e(TAG, "Failed to remove cached quotes for deleted widgets.")
        }
    }

    override fun onDisabled(context: Context) {
        QuoteRefreshScheduler.cancelRefreshes(context)
        super.onDisabled(context)
    }

    internal companion object {
        const val ACTION_REQUEST_WIDGET_UPDATE =
            "com.llopezdev.stockwidgets.action.REQUEST_WIDGET_UPDATE"
        const val TAG = "StockWidgetReceiver"

        fun requestWidgetUpdate(context: Context, widgetIds: IntArray) {
            if (widgetIds.isEmpty()) {
                return
            }
            val intent = Intent(context, StockWidgetReceiver::class.java).apply {
                action = ACTION_REQUEST_WIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            }
            context.applicationContext.sendBroadcast(intent)
        }
    }
}
