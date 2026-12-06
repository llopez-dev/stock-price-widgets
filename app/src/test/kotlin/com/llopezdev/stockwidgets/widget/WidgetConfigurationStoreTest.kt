package com.llopezdev.stockwidgets.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetConfigurationStoreTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        assertTrue(
            context.getSharedPreferences(
                WidgetConfigurationStore.PREFERENCES_NAME,
                Context.MODE_PRIVATE,
            ).edit().clear().commit(),
        )
    }

    @Test
    fun configurationsAreIndependentAndAvailableFromARecreatedStore() {
        val store = WidgetConfigurationStore(context)
        val firstWidget = WidgetConfiguration(
            ticker = "AAPL",
            accent = WidgetAccent.MINT,
        )
        val secondWidget = WidgetConfiguration(
            ticker = "MSFT",
            accent = WidgetAccent.AMBER,
        )

        assertTrue(store.save(FIRST_WIDGET_ID, firstWidget))
        assertTrue(store.save(SECOND_WIDGET_ID, secondWidget))

        val recreatedStore = WidgetConfigurationStore(context)
        assertEquals(firstWidget, recreatedStore.load(FIRST_WIDGET_ID))
        assertEquals(secondWidget, recreatedStore.load(SECOND_WIDGET_ID))
    }

    @Test
    fun deletingOneWidgetLeavesOtherWidgetConfigurationIntact() {
        val store = WidgetConfigurationStore(context)
        assertTrue(store.save(FIRST_WIDGET_ID, WidgetConfiguration("AAPL", WidgetAccent.MINT)))
        assertTrue(store.save(SECOND_WIDGET_ID, WidgetConfiguration("MSFT", WidgetAccent.AMBER)))

        assertTrue(store.delete(intArrayOf(FIRST_WIDGET_ID)))

        assertNull(store.load(FIRST_WIDGET_ID))
        assertEquals(
            WidgetConfiguration("MSFT", WidgetAccent.AMBER),
            store.load(SECOND_WIDGET_ID),
        )
    }

    @Test
    fun saveNormalizesTickerAndRejectsInvalidSymbols() {
        val store = WidgetConfigurationStore(context)
        assertTrue(store.save(FIRST_WIDGET_ID, WidgetConfiguration(" brk.b ")))

        assertFalse(store.save(FIRST_WIDGET_ID, WidgetConfiguration("NOT A TICKER")))
        assertEquals(
            WidgetConfiguration("BRK.B"),
            store.load(FIRST_WIDGET_ID),
        )
    }

    @Test
    fun legacyDisplayOptionsDoNotAffectSavedTickerAndAppearance() {
        val preferences = context.getSharedPreferences(
            WidgetConfigurationStore.PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        )
        assertTrue(
            preferences.edit()
                .putString("widget.$FIRST_WIDGET_ID.ticker", "AAPL")
                .putString("widget.$FIRST_WIDGET_ID.chart_range", "all_time")
                .putString("widget.$FIRST_WIDGET_ID.accent", "mint")
                .putBoolean("widget.$FIRST_WIDGET_ID.show_change", false)
                .putBoolean("widget.$FIRST_WIDGET_ID.show_chart", true)
                .putBoolean("widget.$FIRST_WIDGET_ID.show_last_updated", false)
                .commit(),
        )

        assertEquals(
            WidgetConfiguration("AAPL", WidgetAccent.MINT),
            WidgetConfigurationStore(context).load(FIRST_WIDGET_ID),
        )
    }

    @Test
    fun invalidWidgetIdCancelsAndClosesConfiguration() {
        val intent = Intent(context, StockWidgetConfigurationActivity::class.java)
            .putExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID,
            )
        val activity = Robolectric.buildActivity(StockWidgetConfigurationActivity::class.java, intent)
            .create()
            .get()
        val shadowActivity = shadowOf(activity)

        assertTrue(activity.isFinishing)
        assertEquals(Activity.RESULT_CANCELED, shadowActivity.resultCode)
        assertEquals(
            AppWidgetManager.INVALID_APPWIDGET_ID,
            shadowActivity.resultIntent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID,
            ),
        )
    }

    @Test
    fun deletingNoWidgetIdsSucceeds() {
        assertTrue(WidgetConfigurationStore(context).delete(intArrayOf()))
    }

    private companion object {
        const val FIRST_WIDGET_ID = 101
        const val SECOND_WIDGET_ID = 202
    }
}
