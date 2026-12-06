package com.llopezdev.stockwidgets.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.llopezdev.stockwidgets.BuildConfig
import com.llopezdev.stockwidgets.marketdata.FinnhubQuoteException
import com.llopezdev.stockwidgets.marketdata.FinnhubQuoteRepository
import com.llopezdev.stockwidgets.marketdata.QuoteCacheStore
import android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuoteRefreshWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val configurationStore = WidgetConfigurationStore(applicationContext)
        val receiver = ComponentName(applicationContext, StockWidgetReceiver::class.java)
        val requestedWidgetId = inputData.getInt(INPUT_WIDGET_ID, INVALID_APPWIDGET_ID)
        val widgetIds = if (requestedWidgetId != INVALID_APPWIDGET_ID) {
            listOf(requestedWidgetId)
        } else {
            AppWidgetManager.getInstance(applicationContext)
                .getAppWidgetIds(receiver)
                .toList()
        }
        val widgetConfigurations = widgetIds
            .mapNotNull { widgetId ->
                configurationStore.load(widgetId)?.let { configuration ->
                    ConfiguredWidget(widgetId, configuration.ticker)
                }
            }
        if (widgetConfigurations.isEmpty()) {
            Log.d(TAG, "No configured app widgets were available for refresh.")
            return Result.success()
        }
        Log.d(
            TAG,
            "Refreshing configured app widget IDs: ${widgetConfigurations.map(ConfiguredWidget::widgetId)}",
        )

        val cacheStore = QuoteCacheStore(applicationContext)
        val apiKey = BuildConfig.FINNHUB_API_KEY
        if (apiKey.isBlank()) {
            widgetConfigurations.forEach { widget ->
                if (!cacheStore.markRefreshFailed(widget.widgetId, widget.ticker)) {
                    Log.e(TAG, "Failed to save quote error state for widget ${widget.widgetId}.")
                }
            }
            refreshWidgets(widgetConfigurations)
            return Result.failure()
        }

        var retryRequired = false
        val repository = FinnhubQuoteRepository(apiKey)
        widgetConfigurations.groupBy(ConfiguredWidget::ticker).forEach { (ticker, widgets) ->
            widgets.forEach { widget ->
                if (!cacheStore.markRefreshStarted(widget.widgetId, ticker)) {
                    Log.e(TAG, "Failed to mark quote refresh started for widget ${widget.widgetId}.")
                }
            }

            try {
                val quote = withContext(Dispatchers.IO) {
                    repository.getQuote(ticker)
                }
                widgets.forEach { widget ->
                    if (!cacheStore.save(widget.widgetId, quote)) {
                        if (!cacheStore.markRefreshFailed(widget.widgetId, ticker)) {
                            Log.e(TAG, "Failed to record cache error for widget ${widget.widgetId}.")
                        }
                        Log.e(TAG, "Failed to cache the quote for widget ${widget.widgetId}.")
                        retryRequired = true
                    }
                }
            } catch (exception: FinnhubQuoteException) {
                markRefreshFailed(cacheStore, widgets, ticker)
                Log.w(TAG, "Finnhub quote request failed for $ticker.", exception)
                retryRequired = retryRequired || exception.retryable
            } catch (exception: IOException) {
                markRefreshFailed(cacheStore, widgets, ticker)
                Log.w(TAG, "Network error while loading Finnhub quote for $ticker.", exception)
                retryRequired = true
            }
        }

        refreshWidgets(widgetConfigurations)
        return if (retryRequired) Result.retry() else Result.success()
    }

    private suspend fun refreshWidgets(widgets: List<ConfiguredWidget>) {
        val glanceAppWidgetManager = GlanceAppWidgetManager(applicationContext)
        widgets.forEach { widget ->
            Log.d(TAG, "Submitting Glance update for widget ID ${widget.widgetId}.")
            val glanceId = glanceAppWidgetManager.getGlanceIdBy(widget.widgetId)
            StockPriceWidget().update(applicationContext, glanceId)
        }
    }

    private fun markRefreshFailed(
        cacheStore: QuoteCacheStore,
        widgets: List<ConfiguredWidget>,
        ticker: String,
    ) {
        widgets.forEach { widget ->
            if (!cacheStore.markRefreshFailed(widget.widgetId, ticker)) {
                Log.e(TAG, "Failed to record quote error for widget ${widget.widgetId}.")
            }
        }
    }

    private data class ConfiguredWidget(
        val widgetId: Int,
        val ticker: String,
    )

    internal companion object {
        const val INPUT_WIDGET_ID = "input_widget_id"
        private const val TAG = "QuoteRefreshWorker"
    }
}
