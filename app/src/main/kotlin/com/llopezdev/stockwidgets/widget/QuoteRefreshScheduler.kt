package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

internal object QuoteRefreshScheduler {
    private const val PERIODIC_WORK_NAME = "finnhub_quote_refresh_periodic"
    private const val IMMEDIATE_WORK_NAME = "finnhub_quote_refresh_immediate"
    private const val IMMEDIATE_WORK_TAG = "finnhub_quote_refresh_immediate"
    private const val REFRESH_INTERVAL_HOURS = 1L
    private const val INITIAL_REFRESH_DELAY_SECONDS = 10L

    fun ensurePeriodicRefresh(context: Context) {
        val request = PeriodicWorkRequestBuilder<QuoteRefreshWorker>(
            REFRESH_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun requestImmediateRefresh(context: Context, widgetId: Int) {
        val request = OneTimeWorkRequestBuilder<QuoteRefreshWorker>()
            .setInitialDelay(INITIAL_REFRESH_DELAY_SECONDS, TimeUnit.SECONDS)
            .setInputData(workDataOf(QuoteRefreshWorker.INPUT_WIDGET_ID to widgetId))
            .addTag(IMMEDIATE_WORK_TAG)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            immediateWorkName(widgetId),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelWidgetRefreshes(context: Context, widgetIds: IntArray) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        widgetIds.forEach { widgetId ->
            workManager.cancelUniqueWork(immediateWorkName(widgetId))
        }
    }

    fun cancelRefreshes(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
        workManager.cancelUniqueWork(IMMEDIATE_WORK_NAME)
        workManager.cancelAllWorkByTag(IMMEDIATE_WORK_TAG)
    }

    private fun immediateWorkName(widgetId: Int) = "$IMMEDIATE_WORK_NAME.$widgetId"
}
